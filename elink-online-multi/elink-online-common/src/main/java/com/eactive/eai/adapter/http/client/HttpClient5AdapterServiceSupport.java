
package com.eactive.eai.adapter.http.client;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eactive.eai.common.message.EAIMessageKeys;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.testcall.TestCallManager;
import com.eactive.eai.message.service.InterfaceMapper;

import ch.qos.logback.classic.Level;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.hc.client5.http.HttpRequestRetryStrategy;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.*;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.common.TransactionContextKeys;
import com.eactive.eai.common.util.HttpAdapterExtraLogUtil;
import com.eactive.eai.common.util.Logger;
import org.apache.hc.core5.http.protocol.BasicHttpContext;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.util.TimeValue;
import org.slf4j.LoggerFactory;

public abstract class HttpClient5AdapterServiceSupport implements HttpClientAdapterService, HttpClientAdapterServiceKey {
	protected static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	protected HttpClient client;
	protected HttpClientAdapterContext context;
	PoolingHttpClientConnectionManager connectionManager;
	
	public synchronized void close() {
		if(connectionManager != null) {
			connectionManager.close();
		}
	}
	
	protected HttpClient5TempPropVO setting(Properties prop, Properties tempProp) {
		String changeUrl=null;
		boolean isTestCallYn = false;
		// client 중 BODY,POST,GET,NexCore 방식만 적용
		HashMap<String, String> adapterHeaders = new HashMap<>();
		int changeTimeout = 0;

		String encode = null;


		changeUrl = context.getUrl();
		String url2grp = tempProp.getProperty(URL);
		if (!StringUtils.isEmpty(url2grp)) {
			changeUrl = url2grp;
		}

		int timeoutTemp = context.getTimeout();
		// 인터페이스 정보에 설정된 타임아웃
		String interfaceTimeout = tempProp.getProperty("INTERFACE_TIME_OUT");
		if (StringUtils.isNotBlank(interfaceTimeout) && NumberUtils.toInt(interfaceTimeout) > 0) {
			try {
				changeTimeout = Integer.parseInt(interfaceTimeout);
			} catch (NumberFormatException e) {
				logger.warn("HttpClient5AdapterSupport] timeoutTemp not int", e);
			}
		}else{
			changeTimeout = timeoutTemp;
		}

		String testCallYn = tempProp.getProperty(TESTCALL_YN, "N");
		isTestCallYn = testCallYn.equals("Y")? true: false;

		Properties inboundHeader = (Properties)tempProp.get(INBOUND_HEADER);
		if (inboundHeader != null){
			String [] keys = context.getInboundHeaderTransKeys().toUpperCase().split(",");
			if (keys != null && keys.length >0 ) {
				HashSet hKeys = new HashSet<>(Arrays.asList(keys));

				Enumeration<?> headerNames = inboundHeader.propertyNames();
				while (headerNames.hasMoreElements()) {
					String key = (String) headerNames.nextElement();
					if (hKeys.contains(key.toUpperCase())) {
						String value = (String) inboundHeader.get(key);
						adapterHeaders.put(key, value);
					} else {
						continue;
					}
				}
			}
		}

		String adapterHeader = tempProp.getProperty(ADAPTER_HEADER, "");
		if (StringUtils.isNotBlank(adapterHeader)) {
			try {
				Matcher matcher = Pattern
						.compile("\\{[ ]*\"[ ]*([a-zA-Z0-9_-]+)[ ]*\"[ ]*,[ ]*\"[ ]*([a-zA-Z0-9/;,\\*=_ -]+)[ ]*\"[ ]*\\}[ ]*")
						.matcher(adapterHeader.trim());
				while (matcher.find()) {
					String key = matcher.group(1).trim();
					String value = matcher.group(2).trim();
					adapterHeaders.put(key, value);
				}
			} catch (Exception e) {
				if (logger.isDebug())
					logger.debug("HttpClient5AdapterSupport] adapter header parsing error " + adapterHeader);
			}
		}
		// GW 전달 로직 추가
		// tempProp로 넘겨서 하는 이유는 outboundProp가 clone 안하는 로직이라 outboundProp로 넘길시 문제의 소지가있음
		String transactionId = tempProp.getProperty(HttpClientAdapterServiceKey.TRANSACTION_ID);
		String instanceId = tempProp.getProperty(HttpClientAdapterServiceKey.INSTANCE_ID);
		if (StringUtils.isNotBlank(transactionId) && StringUtils.isNotBlank(instanceId)) {
			adapterHeaders.put(HttpClientAdapterServiceKey.TRANSACTION_ID, transactionId);
			adapterHeaders.put(HttpClientAdapterServiceKey.INSTANCE_ID, instanceId);
		}

		HttpClient5TempPropVO vo = new HttpClient5TempPropVO();
		vo.setChangeUrl(changeUrl);
		vo.setTestCallYn(isTestCallYn);
		vo.setChangeTimeout(changeTimeout);
		vo.setAdapterHeaders(adapterHeaders);

		return vo;
	}

	protected HttpClient5AdapterServiceSupport() {
	}
	public synchronized void init(HttpClientAdapterContext context){
		this.context = context;
		init(context.getAdapterName(), context.getMaxTotalConnections(), context.getMaxConnectinoPerHost());
	}
	public synchronized void init(String adapterName, int maxTotalConnections, int maxHostConnections) {
		if(connectionManager != null) {
			if( (connectionManager.getMaxTotal() == maxTotalConnections)
				&& (connectionManager.getDefaultMaxPerRoute() == maxHostConnections) ) {
				if(logger.isInfo()) {
					logger.info("ConnectionManager REUSE :  AdapterName=" + adapterName
					+ " MaxTotalConnection (" + connectionManager.getMaxTotal()
					+ ") MaxHostConnections (" + connectionManager.getDefaultMaxPerRoute()
					+ ")"
					);
				}
				return;
			}
			else {
				if(logger.isWarn()) {
					logger.warn("ConnectionManager RELOAD :  AdapterName=" + adapterName
					+ " MaxTotalConnection (" + connectionManager.getMaxTotal()  + " -> " + maxTotalConnections
					+ ") MaxHostConnections (" + connectionManager.getDefaultMaxPerRoute() + " -> " + maxHostConnections
					+ ")"
					);
				}
				connectionManager.close();
				connectionManager = null;
				this.client = null;
			}
		}
		if(logger.isWarn()) {
			logger.warn("ConnectionManager INIT :  AdapterName=" + adapterName
			+ " MaxTotalConnection (" + maxTotalConnections
			+ ") MaxHostConnections (" + maxHostConnections
			+ ")"
			);
		}
		this.connectionManager = new PoolingHttpClientConnectionManager();
		connectionManager.setMaxTotal(maxTotalConnections);
		connectionManager.setDefaultMaxPerRoute(maxHostConnections);
		
		
		HttpRequestInterceptor requestLogInterceptor = (request, entity, context) -> {
            try {
				String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
				String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
				String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
                String url = request.getUri().toString();
				String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
				String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);

				if (transactionPattern != null && sendRecvDivision != null){
					if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)){
						return;
					}else if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.SYNC_SVC).equals(transactionPattern) && "R".equals(sendRecvDivision)){
						//async-sync 의 응답 이란말은 svc 의 2번째
						return;
					}
				}
                HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, 200,
                		contextAdapterGroupName, contextAdapterName, request.getHeaders(), url, request.getMethod());
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        };

		HttpResponseInterceptor responseLogInterceptor = (response, entity, context) -> {
			try{
				HttpRequest request = (HttpRequest)context.getAttribute("http.request");
				String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
				String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
				String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
				String url = request.getUri().toString();
				String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
				String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);
				int serviceProcessNumber = 300;
				if (transactionPattern != null &&  sendRecvDivision != null){
					if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)){
						serviceProcessNumber = 200;
						if ("R".equals(sendRecvDivision)) { //응답
							serviceProcessNumber = 400;
						}
					}else if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.SYNC_SVC).equals(transactionPattern) && "R".equals(sendRecvDivision)){
						serviceProcessNumber = 400;
					}
				}
				HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, serviceProcessNumber,
						contextAdapterGroupName, contextAdapterName, request.getHeaders(), url, request.getMethod(), response.getCode());

			} catch (URISyntaxException e) {
				throw new RuntimeException(e);
			}
		};
		HttpRequestRetryStrategy retryStrategy = new HttpRequestRetryStrategy() {
			@Override
			public boolean retryRequest(HttpRequest request, IOException exception, int execCount, HttpContext context) {
				try{
					if (exception instanceof SocketTimeoutException || exception instanceof ConnectException) {
						String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
						String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
						String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
						String url = request.getUri().toString();
						String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
						String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);
						if (transactionPattern != null && sendRecvDivision != null ){
							int serviceProcessNumber = 300;
							if ((EAIMessageKeys.ASYNC_SVC + "-" + EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)
									&& "R".equals(sendRecvDivision)) {
								serviceProcessNumber = 900;
							}else if ((EAIMessageKeys.ASYNC_SVC + "-" + EAIMessageKeys.SYNC_SVC).equals(transactionPattern)
									&& "R".equals(sendRecvDivision)) {
								serviceProcessNumber = 900;
							}
							HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, serviceProcessNumber,
									contextAdapterGroupName, contextAdapterName, request.getHeaders(), url, request.getMethod(), 999);
						}
					}
				} catch (URISyntaxException e) {
					throw new RuntimeException(e);
				}
				return false;
			}

			@Override
			public boolean retryRequest(HttpResponse response, int execCount, HttpContext context) {
				return false;
			}

			@Override
			public TimeValue getRetryInterval(HttpResponse response, int execCount, HttpContext context) {
				return null;
			}
		};

		boolean isGW = Arrays.stream(System.getProperty("spring.profiles.active", "").split(","))
				.map(String::trim)
				.anyMatch(profile -> profile.equalsIgnoreCase("GW"));
		if (isGW){
			this.client = HttpClients.custom()
					//.addRequestInterceptorLast(requestLogInterceptor)
					//.addResponseInterceptorFirst(responseLogInterceptor)
					.setConnectionManager(connectionManager)
					//.setRetryStrategy(retryStrategy)
					.build();

		}else{
			this.client = HttpClients.custom()
					.addRequestInterceptorLast(requestLogInterceptor)
					.addResponseInterceptorFirst(responseLogInterceptor)
					.setConnectionManager(connectionManager)
					.setRetryStrategy(retryStrategy)
					.evictExpiredConnections()
					.build();
		}
	}

	public int getConnectionsInPool() {
		if (this.client == null || this.connectionManager == null)
			return 0;
		return this.connectionManager.getTotalStats().getAvailable() + this.connectionManager.getTotalStats().getLeased();
	}

	public int getMaxTotalConnections() {
		if (this.client == null || this.connectionManager == null)
			return 0;
		return this.connectionManager.getMaxTotal();
	}

	public int getMaxConnectionsPerHost() {
		if (this.client == null || this.connectionManager == null)
			return 0;
		return this.connectionManager.getDefaultMaxPerRoute();
	}

	public String getResponseCharSet(String httpResponseCharset, String adapterGroupName) {
		if (StringUtils.isNotBlank(httpResponseCharset)) {
			return httpResponseCharset;
		} else {
			AdapterManager m = AdapterManager.getInstance();
			AdapterGroupVO agvo = m.getAdapterGroupVO(adapterGroupName);
			return agvo.getMessageEncode();
		}
	}

	/**
	 * encoding에 대한 정의 필요 고려할 문제
	 * 1. 어댑터그룹이 UJN 타입일경우 return 은 UTF-8 로 getBytes 된
	 * 데이터여야됨.
	 * 2. http response에 받은 encoding 타입은 고려대상임. 결론 : response Encoding 과
	 * 어댑터의 MESSAGE_TYPE 다르면 변환, 나머지면 return 어댑터의 ENCODE은 요청전문 encoding에서만 사용
	 *
	 * 예) 어댑터의 ENCODE, 어댑터의 MESSAGE TYPE, RESPNSE ENCODING TYPE, 처리내용
	 * 예) ,ECU-KR ,JSN , EUC-KR , 응답받은 메시지를 return 예) ,ECU-KR , JSN , UTF-8 , 응답받은 메시지를 new
	 * String(xxx,"UTF-8") => getBytes("EUC-KR") 예) ,ECU-KR , UJN , EUC-KR , 응답받은
	 * 메시지를 new String(xxx,"EUC-KR") => getBytes("UTF-8") 예) ,ECU-KR , UJN , UTF-8 ,
	 * 응답받은 메시지를 return 예) ,UTF-8 , JSN , EUC-KR , 응답받은 메시지를 return
	 * 예) ,UTF-8 , JSN , UTF-8 , 응답받은 메시지를 new String(xxx,"UTF-8") => getBytes(EUC-KR") 예) ,UTF-8 ,
	 * UJN , EUC-KR , 응답받은 메시지를 new String(xxx,"EUC-KR") => getBytes("UTF-8") 예)
	 * ,UTF-8 , UJN , UTF-8 , 응답받은 메시지를 return
	 *
	 *
	 */
	public byte[] getEncodingConvert(String httpResponseCharset, String adapterGroupName, byte[] message) {
		byte[] responseMessage = null;
		if (StringUtils.isNotBlank(httpResponseCharset)) {
			AdapterManager m = AdapterManager.getInstance();
			AdapterGroupVO agvo = m.getAdapterGroupVO(adapterGroupName);
			String adapterTypeEncoding = StringUtils.defaultIfBlank(agvo.getMessageEncode(),
					Charset.defaultCharset().name());
			Charset responseCharset = null;
			Charset adapterCharset = null;
			try {
				responseCharset = Charset.forName(httpResponseCharset);
				adapterCharset = Charset.forName(adapterTypeEncoding);
				if (responseCharset.compareTo(adapterCharset) == 0) {
					responseMessage = message;
				} else {// http 응답 charset 과 어댑터의 charset 이 다를경우 charset 변환 필요
					String encodingString = new String(message, httpResponseCharset);
					responseMessage = encodingString.getBytes(adapterTypeEncoding);
				}
			} catch (UnsupportedCharsetException | UnsupportedEncodingException e) {
				responseMessage = message;
			}
		} else {
			responseMessage = message;
		}
		return responseMessage;
	}

	public void configureHttpClient(RequestConfig.Builder requestConfigBuilder, HttpClient5TempPropVO tempPropVo, HttpUriRequestBase method) {

		if (tempPropVo.isTestCallYn()){
			Properties testCallProp  = PropManager.getInstance().getProperties(TestCallManager.PROP_GROUP);
			String responseType      = testCallProp.getProperty(TestCallManager.RESPONSE_TYPE, "SYNC");
			String tempConnectionTimeout = testCallProp.getProperty(TestCallManager.CONNECTION_TIMEOUT, "3000");
			String tempHttpTimeout       = testCallProp.getProperty(TestCallManager.HTTP_TIME_OUT, "5000");
			long connectionTimeout = 3 * 1000;
			try{
				connectionTimeout = Long.parseLong(tempConnectionTimeout);
			}catch(NumberFormatException n){

			}
			long httpTimeout = 5 * 1000;
			try{
				httpTimeout = Long.parseLong(tempHttpTimeout);
			}catch(NumberFormatException n){

			}
			requestConfigBuilder.setConnectTimeout(connectionTimeout, TimeUnit.MILLISECONDS);
			requestConfigBuilder.setResponseTimeout(httpTimeout, TimeUnit.MILLISECONDS);
		}else{
			if (context.getConnectionTimeout() != 0) {
				requestConfigBuilder.setConnectTimeout(context.getConnectionTimeout(), TimeUnit.MILLISECONDS);
			}
			//INTERFACE_TIME_OUT 때문에 주의 필요
			if (tempPropVo.getChangeTimeout() > -1) {
				requestConfigBuilder.setResponseTimeout(tempPropVo.getChangeTimeout(), TimeUnit.MILLISECONDS);
			}
		}
		
		HttpVersion httpVersion ;
		if (HTTP_VERSION_1_0.equals(context.getVersion())) {
			httpVersion = HttpVersion.HTTP_1_0;
		}
		else if (HTTP_VERSION_2_0.equals(context.getVersion())) {
			httpVersion = HttpVersion.HTTP_2_0;
		}
		else {
			httpVersion = HttpVersion.HTTP_1_1;
		}
		method.setVersion(httpVersion);
		
		if (StringUtils.isNotBlank(context.getConnectionHeader())) {
			method.addHeader("Connection", context.getConnectionHeader());
		} else {
			if (HttpVersion.HTTP_1_1.equals(httpVersion)) {
				// 1.1일 경우 디폴트가 keep-alive 이나 elink에서는 close로 동작하게 함
				method.addHeader("Connection", "close");
			}
		}

		RequestConfig requestConfig = requestConfigBuilder.build();

		method.setConfig(requestConfig);
	}

	public abstract Object execute(Properties prop, Object message, Properties tempProp) throws Exception;

	public HttpContext createHttpContext(String uuid, String transactionPattern, String sendRecvDivision){
		HttpContext httpcontext = new BasicHttpContext();
		httpcontext.setAttribute(TransactionContextKeys.TRANSACTION_UUID, uuid);
		httpcontext.setAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME, context.getAdapterGroupName());
		httpcontext.setAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME, context.getAdapterName());
		if (transactionPattern != null) {
			httpcontext.setAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN, transactionPattern);
		}
		if (sendRecvDivision != null) {
			httpcontext.setAttribute(InterfaceMapper.SEND_RECV_DIVISION, sendRecvDivision);
		}
		return httpcontext;
	}
	
	/**
	 * httpclient.wire 로그 수준을 설정한다.
	 */
	public void setWireLogLevel(Level logLevel) {
		ch.qos.logback.classic.Logger wireLogger = (ch.qos.logback.classic.Logger) LoggerFactory
				.getLogger("org.apache.hc.client5.http.wire");
		wireLogger.setLevel(logLevel);
	}
	
	@Override
	public void customizeBeforeCall(Object method, HttpClientAdapterVO vo, Properties adapterProp, Properties relayProp)
			throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
	}
	
	@Override
	public Object customizeAfterCall(Object responseMsg, Object method, HttpClientAdapterVO vo, Properties adapterProp,
			Properties relayProp) throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
		return responseMsg;
	}
}