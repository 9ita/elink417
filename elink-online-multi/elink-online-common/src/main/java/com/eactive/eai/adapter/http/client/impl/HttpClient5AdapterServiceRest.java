package com.eactive.eai.adapter.http.client.impl;

import com.eactive.eai.adapter.AdapterErrorCodeThreadLocal;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.HttpMethodType;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.client.HttpClient5TempPropVO;
import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.common.TransactionContextKeys;
import com.eactive.eai.common.authoutbound.AccessTokenManagerByDB;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.message.MessageType;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.message.service.InterfaceMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.openbanking.eai.common.token.AccessTokenManager;
import com.openbanking.eai.common.token.AccessTokenVO;
import com.openbanking.eai.common.token.OAuth2AccessTokenVO;

import ch.qos.logback.classic.Level;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.net.URIBuilder;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 1. 기능 : EAI HTTP OutBound 용 어댑터로 수동 시스템의 HTTP 웹 컴포넌트를 GET/POST 방식으로 호출할 수 있는
 * 기능을 제공한다.<br>
 * 2. 처리 개요 : <br>
 * * - 2020-09-25: Http Header 받아서 처리할 수 있게 기능 추가<br>
 * 3. 주의사항 <br>
 *
 * @author :
 * @version : v 1.0.0
 * @see : HttpClientAdapterServiceFactory.java,
 *      HttpClientAdapterServiceSupport.java
 * @since :
 * 
 */
public class HttpClient5AdapterServiceRest extends HttpClient5AdapterServiceSupport
		implements HttpClientAdapterServiceKey {
	public static final String TYPE_VARIABLE_URL_REQUEST = "variableUrlRequest";
	public static final String TYPE_SIMPLE_REQUEST = "simpleRequest";

	public static final String REST_OPTION = "REST_OPTION";

	////public static final String HEADER_CONTENT_TYPE = "Content-Type";
//	public static final String HEADER_GROUP = "HEADER_GROUP";
	public static final String HTTP_STATUS = "HTTP_STATUS";
//	public static final String HEADER_KEYS = "HEADER_KEYS";

	/**
	 * 1. 기능 : REST API 통신에 사용 <br>
	 * 2. 처리 개요 : - 속성 정보를 설정 하고 수동 시스템 서비스를 호출 한다. <br>
	 * 3. 주의사항 <br>
	 *
	 * @param prop    Http Adapter 속성 정보
	 * @return 반환 된 Object
	 * @exception Exception 수동 시스템 간 통신 중 발생
	 **/
	@SuppressWarnings({ "unchecked" })
	public Object execute(Properties prop, Object data, Properties tempProp) throws Exception {
		HttpClient5TempPropVO tempPropVo = super.setting(prop, tempProp);

//		String headerGroupName = prop.getProperty(HEADER_GROUP);
//		String relayResponseHeaderKeys = prop.getProperty(HEADER_KEYS, "");
//		boolean useAdapterToken = StringUtils.equalsIgnoreCase(prop.getProperty("ADAPTER_TOKEN_USE_YN", "N"), "Y");
		String relayResponseHeaderKeys = context.getHeaderKeys();
		boolean useAdapterToken = context.isAdapterTokenUse();

//		boolean useForwardProxy = StringUtils.equalsIgnoreCase(prop.getProperty("FORWARD_PROXY_USE_YN", "N"), "Y");
//		String forwardProxyUrl = prop.getProperty("FORWARD_PROXY_URL");

		// ex) $.dataHeader.GW_RSLT_CD
		String tokenErrorCodeKey = prop.getProperty("ADAPTER_TOKEN_ERROR_CODE_KEY");
		String tokenErrorCodeValues = prop.getProperty("ADAPTER_TOKEN_ERROR_CODE_VALUES");
		String tokenErrorHttpStatusCode = prop.getProperty("ADAPTER_TOKEN_ERROR_HTTP_STATUS_CODE"); // 200 or 400번대

		// 레이아웃 메시지 타입 REST URL 추출 시 활용. Default JSON
//		String messageType = prop.getProperty("MESSAGE_TYPE", MessageType.JSON);
		String inboundMethod = tempProp.getProperty(HttpAdapterServiceKey.INBOUND_METHOD, "POST");

		/**
		 * @formatter:off
		 * TSEAIHE02.RESTOPTION 정보 => JSON 형태로 구성
		 * - type : simpleRequest, variableUrlRequest
		 * - extraPath : 어댑터 프로퍼티 URL에 추가될 HTTP REST URL
		 * - method : get, delete, post, put
		 * - contentType: application/json(default), application/x-www-form-urlencoded
		 * - adapterTokenUseYn: Y, N(default)
		 * ex)
		 * {"type":"simpleRequest","extraPath":"v2.0/accout/balance","method":"post"}
		 * @formatter:on
		 */

		String restOptionData = tempProp.getProperty(REST_OPTION);

		JSONObject restOptionObject = parseJson(restOptionData);
		if (restOptionObject == null) {
			throw new Exception("OptionData parsing result is NULL");
		}

		String rmethod = (String) restOptionObject.getOrDefault("method", inboundMethod);
		String contentType = (String) restOptionObject.getOrDefault("contentType", "application/json");
		String adapterTokenUseYn = (String) restOptionObject.get("adapterTokenUseYn");
		if (StringUtils.isNotBlank(adapterTokenUseYn)) { // interface 에 설정된게 우선한다.
			useAdapterToken = StringUtils.equalsIgnoreCase(adapterTokenUseYn, "Y");
		}

		HttpClient mclient = this.client;
		String sendData = "";
		if (data instanceof String) {
			sendData = (String) data;
		} else if (data instanceof byte[]) {
			sendData = new String((byte[]) data, context.getMessageEncode());
		}

		////mclient.getParams().setContentCharset(vo.getEncode());

		JSONObject dataObject = null;
		Object httpHeader = null;
		if (MessageType.JSON.equals(context.getMessageType())) {
			dataObject = parseJson(sendData);
			if (dataObject != null && StringUtils.isNotBlank(context.getHeaderGroup())) {
				httpHeader = dataObject.get(context.getHeaderGroup());
				dataObject.remove(context.getHeaderGroup());
			}
		}

		if (logger.isTrace()) {
			logger.debug("HttpClientAdapterServiceRest] dataObject1 =  [" + dataObject + "]");
		}

		// interface 에 설정된게 우선한다.
		String uri = null;
		if (dataObject == null) {
			uri = changeUrl(context.getMessageType(), tempPropVo.getChangeUrl(), restOptionData, sendData);
		} else {
			uri = changeUrl(context.getMessageType(), tempPropVo.getChangeUrl(), restOptionData, dataObject);
		}

		if (logger.isTrace()) {
			logger.debug("HttpClientAdapterServiceRest] dataObject2 =  [" + dataObject + "]");
		}

//		////if (vo.getConnectionTimeout() != 0) {
//			mclient.getHttpConnectionManager().getParams().setConnectionTimeout(vo.getConnectionTimeout());
//		}

		if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") URL=[" + tempPropVo.getChangeUrl() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") PARAMETER_NAME=[" + context.getParameterName() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") ENCODE=[" + context.getMessageEncode() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") RESPONSE_TYPE=[" + context.getResponseType() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") URL_ENCODE_YN=[" + context.isUrlEncodeUse() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") CONNECTION_TIMEOUT=[" + context.getConnectionTimeout() + "] ");
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") REST_OPTION=["	+ restOptionData + "] ");
		}

		HttpUriRequestBase method = null;


		// 메소드 타입에 따라 HttpRequestBase 인스턴스 생성
		switch (HttpMethodType.getValue(rmethod)) {
			case GET:
				method = new HttpGet(uri);
				break;
			case DELETE:
				method = new HttpDelete(uri);
				break;
			case POST:
				method = new HttpPost(uri);
				break;
			case PUT:
				method = new HttpPut(uri);
				break;
			default:
				method = new HttpGet(uri);
				break;
		}

		RequestConfig.Builder requestConfigBuilder = RequestConfig.custom();

		if(context.isForwardProxyUse()) {
			java.net.URL proxyUrl = new java.net.URL(context.getForwardProxyUrl());

			// 프로토콜, 호스트, 포트 추출
			String protocol = proxyUrl.getProtocol();
			String host = proxyUrl.getHost();
			int port = proxyUrl.getPort();
			HttpHost proxy = new HttpHost(protocol,host, port);
			requestConfigBuilder.setProxy(proxy);
		}
		AdapterErrorCodeThreadLocal.setRequestHeader(tempProp.getProperty(InterfaceMapper.SEND_RECV_DIVISION),method);
		configureHttpClient(requestConfigBuilder, tempPropVo, method);

		switch (HttpMethodType.getValue(rmethod)) {
			case GET:
			case DELETE:
				HashMap<String, String> h = getParameters(dataObject);
				URIBuilder uriBuilder = new URIBuilder(uri);
				for (Map.Entry<String, String> entry : h.entrySet()) {
					uriBuilder.addParameter(entry.getKey(), entry.getValue());
				}
				URI fullUri = uriBuilder.build();
				if (method instanceof HttpGet) {
					((HttpGet) method).setUri(fullUri);
				} else if (method instanceof HttpDelete) {
					((HttpDelete) method).setUri(fullUri);
				}
				if (logger.isDebug()) {
					logger.debug("HttpClientAdapterServiceRest] (get Method) QueryString = [" + fullUri.getQuery() + "]");
				}
				break;
			case PUT:
			case POST:
					assignPostBody(dataObject, contentType, context.getMessageEncode(), method);
				break;
			default:
				break;
		}

		if (logger.isDebugEnabled()) {
			logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") method.getParams()=["
					+ method.getEntity() + "] ");
		}

		OAuth2AccessTokenVO accessToken = null;
		if (useAdapterToken) {
			AccessTokenManagerByDB tokenManager = AccessTokenManagerByDB.getInstance();
			accessToken = (OAuth2AccessTokenVO) tokenManager.getAccessTokenVO(context.getAdapterGroupName());

			// 토큰이 없거나 만료 됐으면 재발급
			if (accessToken == null || accessToken.isExpired()) {
				String oldToken = accessToken == null ? null : accessToken.getAccessToken();
				accessToken = (OAuth2AccessTokenVO) tokenManager.retryAccessTokenVO(context.getAdapterGroupName(), prop,
						oldToken);
			}

			if (logger.isDebug()) {
				logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") TOKEN = ["
						+ accessToken + "]");
			}

			setAuthHeaders(method, accessToken);

			if (logger.isDebug()) {
				logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName()
						+ ") RequestHeader [Authorization=" + method.getHeader("Authorization") + "]");
			}
		}

		// 전달 header 셋팅
		// Adapter 레벨 header 보다 data로 넘어온 httpHeader를 우선 적용(header명이 같다면 덮어씀)
		assignRequestHeaders(method, httpHeader);

		int status = -1;
		if (context.isWireLog()) {
			setWireLogLevel(Level.DEBUG);
		}

		try {
			byte[] responseMessage = null;
			Header[] responseHeaders;

			if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
				if (dataObject != null) {
					logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = ["
							+ dataObject.toJSONString() + "]");
					logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = "
							+ CommonLib.getDumpMessage(dataObject.toJSONString(),context.getMessageEncode()));
				} else {
					logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = [" + sendData
							+ "]");
					logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = "
							+ CommonLib.getDumpMessage(sendData,context.getMessageEncode()));
				}
			}
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"SEND [" + sendData + "]" + CommonLib.getDumpMessage(sendData,context.getMessageEncode()));
			}

			String uuid = tempProp.getProperty(TransactionContextKeys.TRANSACTION_UUID);
			HttpContext httpcontext = createHttpContext(uuid,null,null);

			try {
				if (logger.isDebug()) {
					logger.debug("[method getName]" + method.getMethod());
					logger.debug("[method getEntity]" + method.getEntity());
					logger.debug("[method getRequestHeaders]" + method.getHeaders().toString());
					logger.debug("[method getURI]" + method.getPath());
				}
				try (CloseableHttpResponse response = (CloseableHttpResponse) mclient.execute(method, httpcontext)) {
					status = response.getCode();
					responseMessage = EntityUtils.toByteArray(response.getEntity());
					responseHeaders = response.getHeaders();

					if (logger.isTrace()) {
						logger.debug("[received status]" + status);
						logger.debug("HttpClientAdapterServiceRest] RECV (" + context.getAdapterGroupName() + ") = [" + new String(responseMessage,context.getMessageEncode()) + "]"
								+ CommonLib.getDumpMessage(responseMessage));
					}
				}
			} catch (ConnectException e) {
				if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
					logger.debug("HttpClientAdapterServiceRest] responseType =" + context.getResponseType());
				}
				throw new Exception("excuteMethod java.net.ConnectException = " + e.getMessage());
			}

			stopWatch.stop();

			/**
			 * @formatter:off
			 * OAuth 토큰 응답 체크(Adapter properties로 설정)
			 * 응답코드에 따라 유효한 토큰 확인(토큰 재발급 여부 확인)
			 * API 서비스 마다 정책이 다름(보통 400대에서 체크하나 200에서도 체크할 수 있음)
			 * 
			 * TOKEN_ERROR_CODE_KEY: 응답 json error code key
			 * __ex) $.dataHeader.resultCode
			 * TOKEN_ERROR_CODE_VALUES: 토큰 재발급이 필요한 응답 error codes(ex: O0001,O0002,O0003)
			 * TOKEN_ERROR_HTTP_STATUS_CODE: 보통 400대에서 체크하나 API 제공자에 따라 200에서도 체클할수 있음
			 * ex) TOKEN_ERROR_HTTP_STATUS_CODE = 200
			 * @formatter:on
			 */
			boolean needReissue = false;

			if (status == 200) {
				if (useAdapterToken && StringUtils.equals(tokenErrorHttpStatusCode, "200")) {
					needReissue = checkTokenRetry(responseMessage, tokenErrorCodeKey, tokenErrorCodeValues,
							context.getMessageEncode());
				}
			} else if (status == 302) {
				if (!StringUtils.contains(relayResponseHeaderKeys, "Location")) {
					relayResponseHeaderKeys += ",Location";
				}
			} else if (status >= 400 && status < 500) {
				if (useAdapterToken) {
					needReissue = checkTokenRetry(responseMessage, tokenErrorCodeKey, tokenErrorCodeValues,
							context.getMessageEncode());
				}

				if (!needReissue) {
					String errMsg = String.format(
							"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
							status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod, responseMessage);
					throw new Exception(errMsg);
				}
			} else {
				String errMsg = String.format(
						"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
						status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod, responseMessage);
				throw new Exception(errMsg);
			}

			// ----------------------------------------------------------
			if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
				logger.debug("HttpClientAdapterServiceRest] responseType =" + context.getResponseType());
				logger.debug("HttpClientAdapterServiceRest] RECV " + context.getMessageEncode() + "(" + context.getAdapterGroupName() + ") = [" + new String(responseMessage, context.getMessageEncode()) + "]");
				logger.debug("HttpClientAdapterServiceRest] RECV MS949 (" + context.getAdapterGroupName() + ") = ["	+ new String(responseMessage, "MS949") + "]");
				logger.debug("HttpClientAdapterServiceRest] RECV euc-kr (" + context.getAdapterGroupName() + ") = [" + new String(responseMessage, "euc-kr") + "]");
				logger.debug("HttpClientAdapterServiceRest] RECV (" + context.getAdapterGroupName() + ") = " + CommonLib.getDumpMessage(responseMessage));
			}

			if (useAdapterToken) {
				if (responseMessage == null) {
					throw new Exception("responseMessage is NULL, HttpStatus=" + status);
				}

				// OAuth 토큰 재요청 코드 확인
				if (needReissue) {
					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClientAdapterServiceRest] retry access token response code = ["
								+ context.getResponseType() + "] message = [" + new String(responseMessage, context.getMessageEncode())
								+ "]");
					}

					// 토큰 재발급
					AccessTokenManager tokenManager = AccessTokenManager.getInstance();
					String oldToken = accessToken == null ? null : accessToken.getAccessToken();
					OAuth2AccessTokenVO newaccessToken = (OAuth2AccessTokenVO) tokenManager
							.retryAccessTokenVO(context.getAdapterGroupName(), prop, oldToken);
					method.setHeader("Authorization", newaccessToken.getAuthorization());

					setAuthHeaders(method, newaccessToken);

					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClientAdapterServiceRest] SEND (" + context.getAdapterGroupName()
								+ ") RETRY TOKEN = [" + newaccessToken + "]");
					}

					try (CloseableHttpResponse response = (CloseableHttpResponse) mclient.execute(method)) {
						status = response.getCode();
						responseMessage = EntityUtils.toByteArray(response.getEntity());

						if (logger.isDebug()) {
							logger.debug("[received status]" + status);
							logger.debug("HttpClientAdapterServiceRest] RECV (" + context.getAdapterGroupName() + ") = [" + responseMessage + "]");
						}
					}catch (IOException e){
						throw new Exception("retry excuteMethod Exceptioin = " + e.getMessage());
					}


					if (status == 302) {
						if (!StringUtils.contains(relayResponseHeaderKeys, "Location")) {
							relayResponseHeaderKeys += ",Location";
						}
					} else {
						String errMsg = String.format(
								"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
								status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod, responseMessage);
						throw new Exception(errMsg);
					}

					// ----------------------------------------------------------
					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClientAdapterServiceRest] RETRY responseType =" + context.getResponseType());
						logger.debug("HttpClientAdapterServiceRest] RETRY RECV " + context.getMessageEncode() + "("
								+ context.getAdapterGroupName() + ") = [" + new String(responseMessage, context.getMessageEncode())
								+ "]");
						logger.debug("HttpClientAdapterServiceRest] RETRY RECV (" + context.getAdapterGroupName() + ") = "
								+ CommonLib.getDumpMessage(responseMessage));
					}
					// ----------------------------------------------------------
				}
			}

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"RECV [" + new String(responseMessage, context.getMessageEncode()) + "]"
								+ CommonLib.getDumpMessage(responseMessage));
			}

			Properties responseHeaderProp = assignRelayDataToInbound(tempProp, responseHeaders);

			return assignResponseHeaders(method, responseMessage, context.getHeaderGroup(), context.getMessageEncode(), context.getMessageType(),
					relayResponseHeaderKeys, status, responseHeaderProp);
		} catch (SocketTimeoutException ste) { // Read Timeout :: HttpClient 3.1일 경우
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClientAdapterServiceRest] SocketTimeoutException (" + context.getAdapterGroupName() + ") : "
								+ ste.toString(),
						ste);
			}
			logger.error("HttpClientAdapterServiceRest] SocketTimeoutException (" + context.getAdapterGroupName() + ") : "
					+ ste.toString(), ste);
			throw ste;
		} catch (ConnectException ce) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClientAdapterServiceRest] Connection Exception (" + context.getAdapterGroupName() + ") : "
								+ ce.toString(),
						ce);
			}
			logger.error("HttpClientAdapterServiceRest] Connection Exception (" + context.getAdapterGroupName() + ") : "
					+ ce.toString(), ce);
			throw ce;
		} catch (Exception e) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(), e.toString(), e);
			}
			logger.error("HttpClientAdapterServiceRest] Exception (" + context.getAdapterGroupName() + ") : " + e.toString(),
					e);
			throw e;
		} finally {
			// wirelog OFF
			if (context.isWireLog()) {
				setWireLogLevel(Level.ERROR);
			}
			
			if (status != HttpStatus.SC_OK) {
				String[] msgArgs = new String[1];
				msgArgs[0] = String.valueOf(status);
				String resMsg = ExceptionUtil.make("RDCEAIAHA013", msgArgs);
				if (logger.isDebug()) {
					logger.debug(resMsg);
				}
			}
		}
	}

	private Properties assignRelayDataToInbound(Properties prop, Header[] responseHeaders) {
		Properties headerProp = new Properties();
		if (responseHeaders == null || responseHeaders.length == 0) {
			return headerProp;
		}

		for (Header header : responseHeaders) {
			headerProp.put(header.getName(), header.getValue());
		}

		Map<String, Object> map = new HashMap<String, Object>();
		map.put(HttpAdapterServiceKey.OUTBOUND_RESPONSE_HEADERS, headerProp);

		prop.put(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP, map);

		return headerProp;
	}

	/**
	 * 현재 1단계 레이아웃에만 적용되도록 구현됨.
	 * 
	 * @param method
	 * @param responseMessage
	 * @param headerGroupName
	 * @param encode
	 * @param messageType
	 * @param relayHeaderKeys
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	private String assignResponseHeaders(HttpUriRequestBase method, byte[] responseMessage, String headerGroupName,
			String encode, String messageType, String relayHeaderKeys, int status, Properties responseHeaderProp) throws Exception {
		if (!MessageType.JSON.equals(messageType) || StringUtils.isBlank(headerGroupName)
				|| StringUtils.isBlank(relayHeaderKeys)) {
			return new String(responseMessage, encode);
		}

		String[] relayKeyArr = org.springframework.util.StringUtils.tokenizeToStringArray(relayHeaderKeys, ",");
		JSONObject headerJson = new JSONObject();
		for (String key : relayKeyArr) {
			String value = responseHeaderProp.getProperty(key);
			if (StringUtils.isNotBlank(value)) {
				headerJson.put(key, value);
			}
		}

		headerJson.put(HTTP_STATUS, String.valueOf(status));

		if (headerJson.size() <= 0) {
			return new String(responseMessage, encode);
		}

		JSONObject message = null;
		if (responseMessage == null || responseMessage.length == 0) {
			message = new JSONObject();
		} else {
			message = parseJson(new String(responseMessage, encode));
			if (message == null) {
				message = new JSONObject();
				message.put("Malformed_Response_Message", new String(responseMessage, encode));
			}
		}

		if (StringUtils.isNotBlank(headerGroupName) && message != null)
			message.put(headerGroupName, headerJson);
		return message.toJSONString();
	}

	private void setAuthHeaders(HttpUriRequestBase method, OAuth2AccessTokenVO accessToken) throws Exception {
		method.setHeader("Authorization",
				String.format("%s %s", AccessTokenVO.BEARER_TYPE, accessToken.getAccessToken()));
	}

	private boolean checkTokenRetry(byte[] responseMessage, String tokenErrorCodeKey, String tokenErrorCodeValues,
			String encode) {
		if (responseMessage == null) {
			return false;
		}

		if (StringUtils.isBlank(tokenErrorCodeKey)) {
			return false;
		}

		if (StringUtils.isBlank(tokenErrorCodeValues)) {
			return false;
		}

		try {
			DocumentContext jsonContext = JsonPath.parse(new String(responseMessage, encode));
			String responseCode = jsonContext.read(tokenErrorCodeKey);
			if (StringUtils.isBlank(responseCode)) {
				return false;
			}

			String[] arr = org.springframework.util.StringUtils.tokenizeToStringArray(tokenErrorCodeValues, ",");
			return ArrayUtils.contains(arr, responseCode);
		} catch (Exception e) {
			logger.error("HttpClientAdapterServiceRest] checkTokenRetry error=" + e.getMessage());
		}

		return false;
	}

	private void assignRequestHeaders(HttpUriRequestBase method, Object httpHeader) {
		if (httpHeader == null) {
			return;
		}

		if (httpHeader instanceof JSONObject) {
			JSONObject jsonObject = (JSONObject) httpHeader;
			for (Object key : jsonObject.keySet()) {
				Object obj = jsonObject.get(key);
				if ((obj instanceof JSONObject) || (obj instanceof JSONArray)) {
					continue;
				}

				method.setHeader((String) key, (String) obj);

				if (logger.isDebugEnabled()) {
					logger.debug("Request Header :" + (String) key + "=[" + (String) obj + "]");
				}

			}
		}
	}

	@SuppressWarnings("deprecation")
	private void assignPostBody(Object eaiBody, String contentType, String charset, HttpUriRequestBase method) {
		if (eaiBody == null) {
			return;
		}

		if (StringUtils.contains(contentType, "application/x-www-form-urlencoded")) {
			if (eaiBody instanceof JSONObject) {
				List<NameValuePair> params = new ArrayList<>();
				JSONObject jsonObject = (JSONObject) eaiBody;
				for (Object key : jsonObject.keySet()) {
					params.add(new BasicNameValuePair((String) key, (String) jsonObject.get(key)));
				}

				UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, StandardCharsets.UTF_8);
				method.setEntity(entity);
			}

		} else {
			ContentType contentTypeObj = ContentType.create(contentType, charset);

			// 요청 본문을 StringEntity 객체로 생성
			StringEntity entity = new StringEntity(eaiBody.toString(), contentTypeObj);

			// 요청에 본문 추가
			method.setEntity(entity);
		}
	}

	private HashMap<String, String> getParameters(Object message) throws Exception {

		HashMap<String, String> result = new HashMap<String, String>();

		if (message != null) {
			if (message instanceof JSONObject) {
				JSONObject jsonObject = (JSONObject) message;
				for (Object key : jsonObject.keySet()) {
					Object obj = jsonObject.get(key);
					if ((obj instanceof JSONObject) || (obj instanceof JSONArray)) {
						continue;
					}
					result.put((String) key, getStringValue(obj));
				}
			} else {
				String[] messages = ((String) message).split("&");
				String[] data = null;

				for (int i = 0; i < messages.length; i++) {
					data = messages[i].split("=", 2);
					if (data.length == 2) {
						result.put(data[0], data[1]);
					}
				}
			}
		}

		return result;
	}
	
	public String getStringValue(Object obj) {
		if (obj == null) {
			return null;
		}

		if (obj instanceof String) {
			return (String) obj;
		} else if (obj instanceof Long) {
			return Long.toString((Long) obj);
		} else if (obj instanceof BigDecimal) {
			return ((BigDecimal) obj).toPlainString();
		} else {
			return (String) obj;
		}
	}

	@SuppressWarnings("deprecation")
	private JSONObject parseJson(String message) throws Exception {
		if (message == null) {
			return null;
		}

		return (JSONObject) JSONValue.parse(message);
	}

	private Document convertXmlDocument(String message) throws Exception {
		SAXReader builder = new SAXReader();
		Document document = builder.read(new StringReader(message));
		return document;
	}

	@SuppressWarnings("deprecation")
	private String changeUrl(String messageType, String url, String restOption, Object sendData) {
		if ((MessageType.JSON.equals(messageType) || MessageType.XML.equals(messageType))) {
			try {
				if (StringUtils.isBlank(restOption)) {
					return url;
				}
				List<String> urlVariableList = new ArrayList<String>();
				JSONObject restOptionObject = parseJson(restOption);

				if (restOptionObject == null)
					throw new Exception("restOption is NULL");

				String type = (String) restOptionObject.get("type");
				String requestExtraPath = (String) restOptionObject.get("extraPath");
				url = getUrl(url, requestExtraPath);
				if (TYPE_VARIABLE_URL_REQUEST.equals(type)) {
					Pattern p = Pattern.compile("\\{(.*?)\\}");
					Matcher m = p.matcher(requestExtraPath);
					List<String> uriVariables = new ArrayList<>();
					while(m.find()){
						String fieldName = m.group(1);
						uriVariables.add(fieldName);
					}

					if (MessageType.JSON.equals(messageType)) {
						JSONObject jsonObject;
						if (sendData instanceof JSONObject) {
							jsonObject = (JSONObject) sendData;
						} else {
							jsonObject = (JSONObject) JSONValue.parse((String) sendData);
						}
						for (Object tempObject : uriVariables) {
							String urlVaribleId = (String) tempObject;
							String uriVariable = (String) jsonObject.get(urlVaribleId);
							urlVariableList.add(uriVariable);
							jsonObject.remove(urlVaribleId);
						}
					} else if (MessageType.XML.equals(messageType)) {
						Document doc;
						if (sendData instanceof Document) {
							doc = (Document) sendData;
						} else {
							doc = convertXmlDocument((String) sendData);
						}
						for (Object tempObject : uriVariables) {
							String urlVaribleId = (String) tempObject;
							Element element = (Element) doc.selectSingleNode("//" + urlVaribleId);
							urlVariableList.add(element.getText());
							if (doc.getRootElement() == element) {
								doc = null;
							} else {
								element.getParent().remove(element);
							}
						}
					}
					if (urlVariableList.size() > 0) {
						UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
						Object[] urls = urlVariableList.toArray();
						url = uriComponents.expand(urls).toUriString();
						logger.debug("HttpClientAdapterServiceRest] after extand url=[" + url + "] ");
					}
				}
			} catch (Exception e) {
				logger.error("Failed to change url", e);
			}
		}
		return url;
	}

	private String getUrl(String baseUrl, String extraPath) {
		if (StringUtils.isBlank(extraPath)) {
			return baseUrl;
		}

		if (StringUtils.contains(extraPath, "http://") || StringUtils.contains(extraPath, "https://")) {
			return extraPath;
		}

		String targetUrl = baseUrl;
		if (!targetUrl.endsWith("/")) {
			targetUrl += "/";
		}
		if (extraPath.startsWith("/")) {
			targetUrl += extraPath.substring(1);
		} else {
			targetUrl += extraPath;
		}

		logger.debug("HttpClientAdapterServiceRest] after concatenate url=[" + targetUrl + "] ");
		return targetUrl;
	}
}
