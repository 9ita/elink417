
package com.eactive.eai.adapter.http.client;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.SSLContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpVersion;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.TimeValue;
import org.json.simple.JSONObject;
import org.slf4j.LoggerFactory;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.http.client.filter.HttpClientAdapterFilterFactory;
import com.eactive.eai.adapter.http.client.filter.HttpClientAdapterRequestFilter;
import com.eactive.eai.adapter.http.client.filter.HttpClientAdapterResponseFilter;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.logger.EAILogSender;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.testcall.TestCallManager;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.TranLogUtil;
import com.eactive.eai.util.PropertiesUtil;

import ch.qos.logback.classic.Level;

public abstract class HttpClient5AdapterServiceSupport implements HttpClientAdapterService, HttpClientAdapterServiceKey {
	protected static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	public static final String PROP_HEADER_NAME_TRUST_ALL_YN = "httpclient.ssl.trustAllYn";
	public static final String PROP_HEADER_NAME_HOSTNAME_VERIFY_YN = "httpclient.ssl.hostnameVerifyYn";
	public static final String HTTP_STATUS = "HTTP_STATUS";
	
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
	@SuppressWarnings("deprecation")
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
		
		PoolingHttpClientConnectionManagerBuilder cmBuilder = PoolingHttpClientConnectionManagerBuilder.create();
		if (StringUtils.startsWith(context.getUrl(), "https")) {
			try {
				String trustAllYn = PropManager.getInstance().getProperty(
						HttpAdapterServiceSupport.PROP_GROUP_API_GATEWAY, PROP_HEADER_NAME_TRUST_ALL_YN, "Y");
				String hostVerifyYn = PropManager.getInstance().getProperty(
						HttpAdapterServiceSupport.PROP_GROUP_API_GATEWAY, PROP_HEADER_NAME_HOSTNAME_VERIFY_YN, "N");

				SSLContext sslContext = null;
				if (StringUtils.equalsIgnoreCase(trustAllYn, "N")) {
					// 기본 시스템 인증서 신뢰
					sslContext = SSLContexts.createSystemDefault();
				} else {
					sslContext = SSLContextBuilder.create().loadTrustMaterial(new TrustAllStrategy()).build();
				}

				SSLConnectionSocketFactory csf = new SSLConnectionSocketFactory(sslContext,
//		                new String[]{TLS.V_1_3.id, TLS.V_1_2.id}, // 지원할 TLS 버전
						null, null,
						StringUtils.equalsIgnoreCase(hostVerifyYn, "Y") ? null : NoopHostnameVerifier.INSTANCE);

				cmBuilder.setSSLSocketFactory(csf);
			} catch (Exception e) {
				logger.error(e.getMessage());
				throw new RuntimeException(e);
			}
		}
		
		this.connectionManager = cmBuilder.build();
		connectionManager.setMaxTotal(maxTotalConnections);
		connectionManager.setDefaultMaxPerRoute(maxHostConnections);
		
//		HttpRequestInterceptor requestLogInterceptor = (request, entity, context) -> {
//            try {
//				String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
//				String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
//				String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
//                String url = request.getUri().toString();
//				String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
//				String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);
//
//				if (transactionPattern != null && sendRecvDivision != null){
//					if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)){
//						return;
//					}else if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.SYNC_SVC).equals(transactionPattern) && "R".equals(sendRecvDivision)){
//						//async-sync 의 응답 이란말은 svc 의 2번째
//						return;
//					}
//				}
//                HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, 200,
//                		contextAdapterGroupName, contextAdapterName, request.getHeaders(), url, request.getMethod());
//            } catch (URISyntaxException e) {
//                throw new RuntimeException(e);
//            }
//        };
//
//		HttpResponseInterceptor responseLogInterceptor = (response, entity, context) -> {
//			try{
//				HttpRequest request = (HttpRequest)context.getAttribute("http.request");
//				String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
//				String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
//				String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
//				String url = request.getUri().toString();
//				String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
//				String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);
//				int serviceProcessNumber = 300;
//				if (transactionPattern != null &&  sendRecvDivision != null){
//					if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)){
//						serviceProcessNumber = 200;
//						if ("R".equals(sendRecvDivision)) { //응답
//							serviceProcessNumber = 400;
//						}
//					}else if ((EAIMessageKeys.ASYNC_SVC+"-"+EAIMessageKeys.SYNC_SVC).equals(transactionPattern) && "R".equals(sendRecvDivision)){
//						serviceProcessNumber = 400;
//					}
//				}
//				HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, serviceProcessNumber,
//						contextAdapterGroupName, contextAdapterName, response.getHeaders(), url, request.getMethod(), response.getCode());
//
//			} catch (URISyntaxException e) {
//				throw new RuntimeException(e);
//			}
//		};
//		HttpRequestRetryStrategy retryStrategy = new HttpRequestRetryStrategy() {
//			@Override
//			public boolean retryRequest(HttpRequest request, IOException exception, int execCount, HttpContext context) {
//				try{
//					if (exception instanceof SocketTimeoutException || exception instanceof ConnectException) {
//						String uuid = (String) context.getAttribute(TransactionContextKeys.TRANSACTION_UUID);
//						String contextAdapterGroupName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
//						String contextAdapterName = (String) context.getAttribute(HttpClientAdapterServiceKey.ADAPTER_NAME);
//						String url = request.getUri().toString();
//						String transactionPattern = (String) context.getAttribute(HttpClientAdapterServiceKey.TRANSACTION_SVC_PATTERN);
//						String sendRecvDivision = (String) context.getAttribute(InterfaceMapper.SEND_RECV_DIVISION);
//						if (transactionPattern != null && sendRecvDivision != null ){
//							int serviceProcessNumber = 300;
//							if ((EAIMessageKeys.ASYNC_SVC + "-" + EAIMessageKeys.ASYNC_SVC).equals(transactionPattern)
//									&& "R".equals(sendRecvDivision)) {
//								serviceProcessNumber = 900;
//							}else if ((EAIMessageKeys.ASYNC_SVC + "-" + EAIMessageKeys.SYNC_SVC).equals(transactionPattern)
//									&& "R".equals(sendRecvDivision)) {
//								serviceProcessNumber = 900;
//							}
//							HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, serviceProcessNumber,
//									contextAdapterGroupName, contextAdapterName, request.getHeaders(), url, request.getMethod(), 999);
//						}
//					}
//				} catch (URISyntaxException e) {
//					throw new RuntimeException(e);
//				}
//				return false;
//			}
//
//			@Override
//			public boolean retryRequest(HttpResponse response, int execCount, HttpContext context) {
//				return false;
//			}
//
//			@Override
//			public TimeValue getRetryInterval(HttpResponse response, int execCount, HttpContext context) {
//				return null;
//			}
//		};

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
//					.addRequestInterceptorLast(requestLogInterceptor)
//					.addResponseInterceptorFirst(responseLogInterceptor)
					.setConnectionManager(connectionManager)
//					.setRetryStrategy(retryStrategy)
					.evictExpiredConnections()
					.evictIdleConnections(TimeValue.ofSeconds(60)) // 1분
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

	public void configureHttpClient(RequestConfig.Builder requestConfigBuilder, HttpClient5TempPropVO tempPropVo, HttpUriRequestBase method) throws Exception {

		if (tempPropVo.isTestCallYn()){
			Properties testCallProp  = PropManager.getInstance().getProperties(TestCallManager.PROP_GROUP);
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
			// TODO 
			requestConfigBuilder.setConnectionRequestTimeout(connectionTimeout, TimeUnit.MILLISECONDS);
			requestConfigBuilder.setResponseTimeout(httpTimeout, TimeUnit.MILLISECONDS);
		}else{
			if (context.getConnectionTimeout() != 0) {
				requestConfigBuilder.setConnectTimeout(context.getConnectionTimeout(), TimeUnit.MILLISECONDS);
				// TODO 
				requestConfigBuilder.setConnectionRequestTimeout(context.getConnectionTimeout(), TimeUnit.MILLISECONDS);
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
		
		requestConfigBuilder.setRedirectsEnabled(false);
		
		if (context.isForwardProxyUse() && StringUtils.isNotBlank(context.getForwardProxyUrl())) {
			java.net.URL proxyUrl = new java.net.URL(context.getForwardProxyUrl());
			String protocol = proxyUrl.getProtocol();
			String host = proxyUrl.getHost();
			int port = proxyUrl.getPort();

			requestConfigBuilder.setProxy(new HttpHost(protocol, host, port));
		}
		
		RequestConfig requestConfig = requestConfigBuilder.build();

		method.setConfig(requestConfig);
	}

	public abstract Object execute(Properties prop, Object message, Properties tempProp) throws Exception;
	
	@SuppressWarnings("unchecked")
	public HttpClient5ResponseVO executeHttpClient5(HttpClient mclient, HttpUriRequestBase method, Object bodyObj,
			ContentType contentType, Properties tempProp, boolean logNewBody) throws Exception {
		// request filter(beforeLogging=true)
		bodyObj = doRequestFilters(method, bodyObj, tempProp, true);

		// 200 logging
		EAIMessage reqEaiMsg = (EAIMessage) tempProp.get("EAI_MESSAGE_FOR_LOGGING");
		if (reqEaiMsg != null) {
			try {
				Properties reqLoggingProp = new Properties();
				if (TranLogUtil.requiredLogging(reqEaiMsg)) {
					PropertiesUtil.copyPropertyIfPresent(tempProp, reqLoggingProp,
							HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);

					// body
					if (TranLogUtil.requiredBodyLogging()) {
						Header contentTypeHeader = method.getFirstHeader(HttpHeaders.CONTENT_TYPE);
						if (TranLogUtil.isFileRequest(contentTypeHeader)) {
							reqLoggingProp.setProperty("LOGGING_HTTP_BODY", "Skip Binary Datas..");
							reqLoggingProp.setProperty(HttpHeaders.CONTENT_TYPE, contentTypeHeader.getValue());
						} else {
							if (logNewBody) {
								try {
									if (bodyObj instanceof byte[]) {
										reqLoggingProp.setProperty("LOGGING_HTTP_BODY",
												new String((byte[]) bodyObj, context.getMessageEncode()));
									} else if (bodyObj instanceof String) {
										reqLoggingProp.setProperty("LOGGING_HTTP_BODY", (String) bodyObj);
									} else {
										if (method.getEntity() != null) {
											reqLoggingProp.setProperty("LOGGING_HTTP_BODY", EntityUtils
													.toString(method.getEntity(), context.getMessageEncode()));
										} else {
											reqLoggingProp.setProperty("LOGGING_HTTP_BODY", "");
										}
									}
								} catch (Exception e) {
									logger.error("Read request body error: " + e.getMessage());
								}
							}
						}
					} else {
						reqLoggingProp.setProperty("LOGGING_HTTP_BODY", "");
					}

					// http meta
					try {
						JSONObject httpInfo = new JSONObject();
						httpInfo.put("Method", method.getMethod());
						httpInfo.put("Url", method.getUri().toString());

						JSONObject headerInfo = new JSONObject();
						Header[] headers = method.getHeaders();
						if (headers != null && headers.length > 0) {
							Map<String, List<String>> headerMap = new HashMap<>();
							for (Header header : headers) {
								headerMap.computeIfAbsent(header.getName(), k -> new ArrayList<>())
										.add(header.getValue());
							}
							headerMap.forEach((key, valueList) -> headerInfo.put(key, valueList));
						}

						httpInfo.put("Headers", headerInfo);

						reqLoggingProp.setProperty("LOGGING_HTTP_META", httpInfo.toJSONString());
					} catch (Exception e) {
						logger.error("Read request http-meta error: " + e.getMessage());
					}
				}

				// send log
				EAILogSender.send(reqEaiMsg, reqLoggingProp);
			} catch (Exception e) {
				String[] msgArgs = new String[1];
				msgArgs[0] = reqEaiMsg.getEAISvcCd();
				String rspErrorCode = "RECEAIOHP021";
				String rspErrorMsg = ExceptionUtil.make(e, rspErrorCode, msgArgs);
				if (logger.isWarn()) {
					logger.warn(rspErrorMsg);
				}
			}
		}
		
		// request filter(beforeLogging=false)
		bodyObj = doRequestFilters(method, bodyObj, tempProp, false);

		if (bodyObj != null) {
			if (contentType == null) {
				Header contentTypeHeader = method.getFirstHeader(HttpHeaders.CONTENT_TYPE);
				if (contentTypeHeader != null) {
					contentType = ContentType.parse(contentTypeHeader.getValue());
				} else {
					contentType = ContentType.create("application/json", context.getMessageEncode());
				}
			}
			if (bodyObj instanceof byte[]) {
				ByteArrayEntity entity = new ByteArrayEntity((byte[]) bodyObj, contentType);
				method.setEntity(entity);
			} else if (bodyObj instanceof String) {
				StringEntity entity = new StringEntity((String) bodyObj, contentType);
				method.setEntity(entity);
			}
		}
		HttpClient5ResponseVO responseVo = new HttpClient5ResponseVO();
		boolean isSuccess = false;
		try (CloseableHttpResponse response = (CloseableHttpResponse) mclient.execute(method)) {
			if (response != null) {
				responseVo.setHeaders(response.getHeaders());
				responseVo.setMessageBytes(EntityUtils.toByteArray(response.getEntity()));
				responseVo.setStatus(response.getCode());

				Header contentTypeHeader = response.getFirstHeader(HttpHeaders.CONTENT_TYPE);
				if (contentTypeHeader != null) {
					responseVo.setContentType(contentTypeHeader.getValue());
				}
				Header contentDispositionHeader = response.getFirstHeader(HttpHeaders.CONTENT_DISPOSITION);
				if (contentDispositionHeader != null) {
					responseVo.setContentDisposition(contentDispositionHeader.getValue());
				}

				if (logger.isDebug()) {
					logger.debug("[received status]" + responseVo.getStatus());
				}
				if (logger.isTrace()) {
					logger.debug("HttpClient5AdapterServiceSupport] RECV (" + context.getAdapterGroupName() + ") = ["
							+ new String(responseVo.getMessageBytes(), context.getMessageEncode()) + "]"
							+ CommonLib.getDumpMessage(responseVo.getMessageBytes()));
				}
				
				// http status code 전달
				Map<String, Object> outPropMap = new HashMap<String, Object>();
				outPropMap.put(HTTP_STATUS, String.valueOf(response.getCode()));
				tempProp.put(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP, outPropMap);
				
				// 성공이 아니면 responseFilter와 성공 로깅을 하지않는다.
//				if (!(response.getCode() == 200 || (response.getCode() > 200 && response.getCode() < 300)
//						|| response.getCode() == 302 || response.getCode() == 307)) {
//					if (logger.isDebug()) {
//						logger.debug("skip ResponseFilter and Success Logging");
//					}
//					return responseVo;
//				}
				if (response.getCode() == 200 || (response.getCode() > 200 && response.getCode() < 300)
						|| response.getCode() == 302 || response.getCode() == 307) {
					isSuccess = true;
				}
			}
		}
		
		// response filter(beforeLogging=true)
		if (isSuccess) {
			doResponseFilters(responseVo, tempProp, true);
		}

		// 300 logging
		if (reqEaiMsg != null) {
			try {
				if (TranLogUtil.requiredLogging(reqEaiMsg.getSvcLogLvl(), reqEaiMsg.getLogPssSno() + 100,
						reqEaiMsg.getSvcTsmtUsgTp())) {
					// body
					if (TranLogUtil.requiredBodyLogging()) {
						if (TranLogUtil.isFileResponse(responseVo.getContentType(),
								responseVo.getContentDisposition())) {
							tempProp.setProperty("LOGGING_HTTP_BODY", "Skip Binary Datas..");
							tempProp.setProperty(HttpHeaders.CONTENT_TYPE, responseVo.getContentType());
						} else {
							if (logNewBody) {
								try {
									if (responseVo.getMessageBytes() != null) {
										tempProp.setProperty("LOGGING_HTTP_BODY",
												new String(responseVo.getMessageBytes(), context.getMessageEncode()));
									} else {
										tempProp.setProperty("LOGGING_HTTP_BODY", "");
									}
								} catch (Exception e) {
									logger.error("Read response body error: " + e.getMessage());
								}
							}
						}
					} else {
						tempProp.setProperty("LOGGING_HTTP_BODY", "");
					}

					// http meta
					try {
						JSONObject httpInfo = new JSONObject();
						httpInfo.put("Method", method.getMethod());

						httpInfo.put("Url", method.getUri().toString());
						httpInfo.put("Status", String.valueOf(responseVo.getStatus()));

						JSONObject headerInfo = new JSONObject();
						Header[] headers = responseVo.getHeaders();
						if (headers != null && headers.length > 0) {
							Map<String, List<String>> headerMap = new HashMap<>();
							for (Header header : headers) {
								headerMap.computeIfAbsent(header.getName(), k -> new ArrayList<>())
										.add(header.getValue());
							}
							headerMap.forEach((key, valueList) -> headerInfo.put(key, valueList));
						}

						httpInfo.put("Headers", headerInfo);

						tempProp.setProperty("LOGGING_HTTP_META", httpInfo.toJSONString());
					} catch (Exception e) {
						logger.error("Read response http-meta error: " + e.getMessage());
					}
				}
			} catch (Exception e) {
				String[] msgArgs = new String[1];
				msgArgs[0] = reqEaiMsg.getEAISvcCd();
				String rspErrorCode = "RECEAIOHP021";
				String rspErrorMsg = ExceptionUtil.make(e, rspErrorCode, msgArgs);
				if (logger.isWarn()) {
					logger.warn(rspErrorMsg);
				}
			}
		}

		// response filter(beforeLogging=false)
		if (isSuccess) {
			doResponseFilters(responseVo, tempProp, false);
		}

		return responseVo;
	}
	
	private Object doRequestFilters(HttpUriRequestBase method, Object bodyObj, Properties tempProp,
			boolean beforeLogging) throws Exception {
		if (StringUtils.isBlank(context.getAdapterRequestFilters())) {
			return bodyObj;
		}

		String[] requestFilters = StringUtils.split(context.getAdapterRequestFilters(), ",");
		for (String filterName : requestFilters) {
			if (StringUtils.isBlank(filterName)) {
				continue;
			}

			HttpClientAdapterRequestFilter requestFilter = HttpClientAdapterFilterFactory
					.createRequestFilter(filterName.trim());
			if (requestFilter != null) {
				if (requestFilter.beforeRequestLogging() == beforeLogging) {
					bodyObj = requestFilter.doRequestFilter(this.context, method, bodyObj, tempProp);
				}
			} else {
				throw new Exception("Failed get Filter Class: " + filterName);
			}
		}
		return bodyObj;
	}
	
	private void doResponseFilters(HttpClient5ResponseVO responseVo, Properties tempProp, boolean beforeLogging)
			throws Exception {
		if (StringUtils.isBlank(context.getAdapterResponseFilters())) {
			return;
		}

		String[] responseFilters = StringUtils.split(context.getAdapterResponseFilters(), ",");
		for (String filterName : responseFilters) {
			if (StringUtils.isBlank(filterName)) {
				continue;
			}

			HttpClientAdapterResponseFilter responseFilter = HttpClientAdapterFilterFactory
					.createResponseFilter(filterName.trim());
			if (responseFilter != null) {
				if (responseFilter.beforeResponseLogging() == beforeLogging) {
					responseFilter.doResponseFilter(this.context, responseVo, tempProp);
				}
			} else {
				throw new Exception("Failed get Filter Class: " + filterName);
			}
		}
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