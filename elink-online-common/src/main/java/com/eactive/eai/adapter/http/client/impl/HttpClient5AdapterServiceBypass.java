package com.eactive.eai.adapter.http.client.impl;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Formatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpStatus;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.http.HttpHeaders;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import com.eactive.eai.adapter.AdapterErrorCodeThreadLocal;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.client.HttpClient5ResponseVO;
import com.eactive.eai.adapter.http.client.HttpClient5TempPropVO;
import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.impl.HttpAdapterServiceBypass;
import com.eactive.eai.authoutbound.OutboundOAuthCredentialVo;
import com.eactive.eai.common.authoutbound.AccessTokenManagerByDB;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.message.service.InterfaceMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.openbanking.eai.common.token.AccessTokenVO;
import com.openbanking.eai.common.token.OAuth2AccessTokenVO;

import ch.qos.logback.classic.Level;

public class HttpClient5AdapterServiceBypass extends HttpClient5AdapterServiceSupport
		implements HttpClientAdapterServiceKey {
	private static final boolean LOG_NEW_BODY = false; // body 데이터가 조작되는지 여부
	public static final String TYPE_BYPASS_REQUEST = "bypassRequest";
	public static final String REST_OPTION = "REST_OPTION";

	protected boolean doSendUrlFragment = true;
	protected boolean doHandleCompression = false;
	protected boolean doForwardIP = true;

	@SuppressWarnings("unchecked")
	public Object execute(Properties prop, Object data, Properties tempProp) throws Exception {
		HttpClient5TempPropVO tempPropVo = super.setting(prop, tempProp);
		boolean useAdapterToken = context.isAdapterTokenUse();

		/**
		 * @formatter:off
		 * TSEAIHE02.RESTOPTION 정보 => JSON 형태로 구성
		 * - type : simpleRequest, variableUrlRequest
		 * - extraPath : 어댑터 프로퍼티 URL에 추가될 HTTP REST URL
		 * - method : get, delete, post, put
		 * - contentType : application/json, application/x-www-form-urlencoded
		 * - adapterTokenUseYn: Y, N(default)
		 * ex)
		 * {"type":"variableUrlRequest","extraPath":"/aaa/{userId}","uriVariables":["userId"]}
		 * @formatter:on
		 */
		String restOptionData = StringUtils.defaultIfBlank(tempProp.getProperty(REST_OPTION), "{}");

		JSONObject restOptionObject = parseJson(restOptionData);

		String adapterTokenUseYn = (String) restOptionObject.get("adapterTokenUseYn");
		if (StringUtils.isNotBlank(adapterTokenUseYn)) { // interface 에 설정된게 우선한다.
			useAdapterToken = StringUtils.equalsIgnoreCase(adapterTokenUseYn, "Y");
		}

		String inboundMethod = tempProp.getProperty(HttpAdapterServiceKey.INBOUND_METHOD, "POST");
		String inboundRewritePath = tempProp.getProperty(HttpAdapterServiceKey.INBOUND_REWRITE_PATH, "");
		String inboundQueryString = tempProp.getProperty(HttpAdapterServiceKey.INBOUND_QUERY_STRING, "");
		Properties inboundHeaders = (Properties) tempProp.get(HttpAdapterServiceKey.INBOUND_HEADER);
		Map<String, String> inboundPathVariables = (Map<String, String>) tempProp
				.get(HttpAdapterServiceKey.INBOUND_PATH_VARIABLES);

		String restMethod = (String) restOptionObject.get("method");
		if (StringUtils.isBlank(restMethod)) {
			restMethod = inboundMethod;
		}

		String url = getRewriteUrl(tempPropVo.getChangeUrl(), inboundRewritePath, inboundQueryString, restOptionObject,
				inboundPathVariables);
		if (logger.isDebug()) {
			logger.debug("HttpClient5AdapterServiceBypass] url =  [" + url + "]");
		}

		HttpClient mclient = this.client;

		HttpUriRequestBase method = new HttpUriRequestBase(StringUtils.upperCase(restMethod), URI.create(url));

		assignRequestHeaders(method, inboundHeaders, tempProp);

		AdapterErrorCodeThreadLocal.setRequestHeader(tempProp.getProperty(InterfaceMapper.SEND_RECV_DIVISION), method);
		configureHttpClient(RequestConfig.custom(), tempPropVo, method);

		ContentType contentTypeObj = null;
		if (hasBody(data, inboundHeaders)) {
			String contentType = (String) restOptionObject.get("contentType");
			if (StringUtils.isBlank(contentType) && inboundHeaders != null) {
				contentType = getIgnoreCaseProp(inboundHeaders, HttpHeaders.CONTENT_TYPE);
			}

			contentTypeObj = ContentType.parse(contentType);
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
				logger.debug("HttpClient5AdapterServiceBypass] SEND (" + context.getAdapterGroupName() + ") TOKEN = ["
						+ accessToken + "]");
			}

			setAuthHeaders(method, accessToken);

			if (logger.isDebug()) {
				logger.debug("HttpClient5AdapterServiceBypass] SEND (" + context.getAdapterGroupName()
						+ ") RequestHeader [Authorization=" + method.getHeader("Authorization") + "]");
			}
		}

		int status = -1;
		if (context.isWireLog()) {
			setWireLogLevel(Level.DEBUG);
		}

		try {
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			byte[] responseMessage = null;
			Header[] responseHeaders;

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"SEND [Bypass Request..]" + CommonLib.getDumpMessage(data));
			}
			try {
				if (logger.isDebug()) {
					logger.debug("[method getMethod]" + method.getMethod());
					logger.debug("[method getHeaders().toString]" + method.getHeaders().toString());
					logger.debug("[method getUri().getQuery]" + method.getUri().getQuery());
					logger.debug("[method getRequestUri]" + method.getRequestUri());
				}

				customizeBeforeCall(method, null, prop, tempProp);

				HttpClient5ResponseVO response = executeHttpClient5(mclient, method, data, contentTypeObj, tempProp,
						LOG_NEW_BODY);
				status = response.getStatus();
				responseMessage = response.getMessageBytes();
				responseHeaders = response.getHeaders();
			} catch (ConnectException e) {
				if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
					logger.debug("HttpClient5AdapterServiceBypass] responseType =" + context.getResponseType());
				}
				throw e;
			}

			stopWatch.stop();

			/**
			 * @formatter:off
			 * OAuth 토큰 응답 체크(OutboundOAuthCredential로 설정)
			 * 응답코드에 따라 유효한 토큰 확인(토큰 재발급 여부 확인)
			 * API 서비스 마다 정책이 다름(보통 400대에서 체크하나 200에서도 체크할 수 있음)
			 * 
			 * ReissueTokenErrorCodeKey: 응답 json error code key
			 * __ex) $.dataHeader.resultCode
			 * ReissueTokenErrorCodeValues: 토큰 재발급이 필요한 응답 error codes(ex: O0001,O0002,O0003)
			 * ReissueTokenErrorHttpStatusCode: 보통 400대에서 체크하나 API 제공자에 따라 200에서도 체클할수 있음
			 * ex) ReissueTokenErrorHttpStatusCode = 200
			 * @formatter:on
			 */
			boolean needReissue = false;
			String tokenErrorCodeKey = null;
			String tokenErrorCodeValues = null;
			String tokenErrorHttpStatusCode = null;
			if (useAdapterToken) {
				OutboundOAuthCredentialVo oocVo = AccessTokenManagerByDB.getInstance()
						.getOutboundOAuthCredentialVo(context.getAdapterGroupName());
				tokenErrorCodeKey = oocVo.getReissueTokenErrorCodeKey(); // ex) $.dataHeader.GW_RSLT_CD
				tokenErrorCodeValues = oocVo.getReissueTokenErrorCodeValues();
				tokenErrorHttpStatusCode = oocVo.getReissueTokenErrorHttpStatusCode(); // 보통 200 or 400번대
			}

			if (status == 200) {
				if (useAdapterToken && StringUtils.equals(tokenErrorHttpStatusCode, "200")) {
					needReissue = checkTokenRetry(responseMessage, tokenErrorCodeKey, tokenErrorCodeValues,
							context.getMessageEncode());
				}
			} else if (status > 200 && status < 300) {
				// success
			} else if (status >= 400 && status < 500) {
				if (useAdapterToken) {
					needReissue = checkTokenRetry(responseMessage, tokenErrorCodeKey, tokenErrorCodeValues,
							context.getMessageEncode());
				}

				if (!needReissue) {
					// body 값이 없을때만 exception 처리하고, body가 있으면 bypass 한다.
					if (responseMessage == null || responseMessage.length == 0) {
						String errMsg = String.format(
								"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
								status, context.getAdapterGroupName(), context.getAdapterName(), url, method,
								responseMessage);
						throw new Exception(errMsg);
					}
				}
			} else {
				// body 값이 없을때만 exception 처리하고, body가 있으면 bypass 한다.
				if (responseMessage == null || responseMessage.length == 0) {
					String errMsg = String.format(
							"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
							status, context.getAdapterGroupName(), context.getAdapterName(), url, method,
							responseMessage);
					throw new Exception(errMsg);
				}
			}

			if (useAdapterToken) {
				if (responseMessage == null) {
					throw new Exception("responseMessage is NULL, HttpStatus=" + status);
				}

				// OAuth 토큰 재요청 코드 확인
				if (needReissue) {
					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClient5AdapterServiceBypass] retry access token response code = ["
								+ context.getResponseType() + "] message = ["
								+ new String(responseMessage, context.getMessageEncode()) + "]");
					}

					// 토큰 재발급
					AccessTokenManagerByDB tokenManager = AccessTokenManagerByDB.getInstance();
					String oldToken = accessToken == null ? null : accessToken.getAccessToken();
					OAuth2AccessTokenVO newAccessToken = (OAuth2AccessTokenVO) tokenManager
							.retryAccessTokenVO(context.getAdapterGroupName(), prop, oldToken);
					method.setHeader("Authorization", newAccessToken.getAuthorization());

					setAuthHeaders(method, newAccessToken);

					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClient5AdapterServiceBypass] SEND (" + context.getAdapterGroupName()
								+ ") RETRY TOKEN = [" + newAccessToken + "]");
					}

					try {
						HttpClient5ResponseVO response = executeHttpClient5(mclient, method, data, contentTypeObj,
								tempProp, true);
						status = response.getStatus();
						responseMessage = response.getMessageBytes();
						responseHeaders = response.getHeaders();
					} catch (IOException e) {
						throw new Exception("retry excuteMethod Exceptioin = " + e.getMessage());
					}

					if (status != 200) {
						// body 값이 없을때만 exception 처리하고, body가 있으면 bypass 한다.
						if (responseMessage == null || responseMessage.length == 0) {
							String errMsg = String.format(
									"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
									status, context.getAdapterGroupName(), context.getAdapterName(), url, method,
									responseMessage);
							throw new Exception(errMsg);
						}
					}

					if (logger.isTrace() && !tempPropVo.isTestCallYn()) {
						logger.debug(
								"HttpClient5AdapterServiceBypass] RETRY responseType =" + context.getResponseType());
						logger.debug("HttpClient5AdapterServiceBypass] RETRY RECV (" + context.getAdapterGroupName()
								+ ") = " + CommonLib.getDumpMessage(responseMessage));
					}
				}
			}

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"RECV [Bypass Request..]" + CommonLib.getDumpMessage(responseMessage));
			}
			assignRelayDataToInbound(tempProp, responseHeaders);
			return customizeAfterCall(responseMessage, method, null, prop, tempProp);
		} catch (SocketTimeoutException ste) { // Read Timeout :: HttpClient 3.1일 경우
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClient5AdapterServiceBypass] SocketTimeoutException (" + context.getAdapterGroupName()
								+ ") : " + ste.toString(),
						ste);
			}
			logger.error("HttpClient5AdapterServiceBypass] SocketTimeoutException (" + context.getAdapterGroupName()
					+ ") : " + ste.toString(), ste);
			throw ste;
		} catch (ConnectException ce) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClient5AdapterServiceBypass] Connection Exception (" + context.getAdapterGroupName()
								+ ") : " + ce.toString(),
						ce);
			}
			logger.error("HttpClient5AdapterServiceBypass] Connection Exception (" + context.getAdapterGroupName()
					+ ") : " + ce.toString(), ce);
			throw ce;
		} catch (Exception e) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(), e.toString(), e);
			}
			logger.error("HttpClient5AdapterServiceBypass] Exception (" + context.getAdapterGroupName() + ") : "
					+ e.toString(), e);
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

	private boolean hasBody(Object data, Properties inboundHeaders) {
		if (data == null) {
			return false;
		}

//		// spec: RFC 2616, sec 4.3
//		String contentLength = getIgnoreCaseProp(inboundHeaders, HttpHeaders.CONTENT_LENGTH);
//		String transferEncoding = getIgnoreCaseProp(inboundHeaders, HttpHeaders.TRANSFER_ENCODING);
//		if (StringUtils.isNotBlank(contentLength) || StringUtils.isNotBlank(transferEncoding)) {
//			return true;
//		}
//		return false;

		// client adapter 단독으로 사용 가능하게 수정
		return true;
	}

	private String getRewriteUrl(String orgUrl, String inboundRewritePath, String queryString,
			JSONObject restOptionObject, Map<String, String> inboundPathVariables) {
		String fragment = null;
		if (StringUtils.isNotBlank(queryString)) {
			int fragIdx = queryString.indexOf('#');
			if (fragIdx >= 0) {
				fragment = queryString.substring(fragIdx + 1);
				queryString = queryString.substring(0, fragIdx);
			}
		}

		String restExtraPath = (String) restOptionObject.get("extraPath");
		if (StringUtils.isBlank(restExtraPath)) {
			StringBuilder uri = new StringBuilder(1000);
			uri.append(orgUrl).append(inboundRewritePath);

			if (StringUtils.isNotBlank(queryString)) {
				uri.append('?');
				uri.append(encodeUriQuery(queryString, false));
			}

			if (doSendUrlFragment && fragment != null) {
				uri.append('#');
				uri.append(encodeUriQuery(fragment, false));
			}

			return uri.toString();
		} else {
			String type = (String) restOptionObject.get("type");
			String url = getUrl(orgUrl, restExtraPath);

			if (StringUtils.equalsIgnoreCase(type, HttpClientAdapterServiceRest.TYPE_VARIABLE_URL_REQUEST)) {
				inboundPathVariables = mergeInboundPathVariables(inboundPathVariables, queryString);
				List<String> urlVariableValueList = new ArrayList<>();
				List<String> uriVariables = new ArrayList<>();
				Pattern p = Pattern.compile("\\{(.*?)\\}");
				Matcher m = p.matcher(restExtraPath);
				while (m.find()) {
					String fieldName = m.group(1);
					uriVariables.add(fieldName);
				}

				if (uriVariables != null && !uriVariables.isEmpty() && inboundPathVariables != null
						&& !inboundPathVariables.isEmpty()) {
					for (Object tempObject : uriVariables) {
						String urlVaribleId = (String) tempObject;
						String uriVariableValue = inboundPathVariables.get(urlVaribleId);
						urlVariableValueList.add(uriVariableValue);
					}

					if (!urlVariableValueList.isEmpty()) {
						UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
						Object[] urls = urlVariableValueList.toArray();
						url = uriComponents.expand(urls).toUriString();
					}
				}
			} else {
				if (StringUtils.isNotBlank(queryString)) {
					url += "?" + encodeUriQuery(queryString, false);
				}

				if (doSendUrlFragment && fragment != null) {
					url += "#" + encodeUriQuery(fragment, false);
				}
			}

			return url;
		}
	}

	private Map<String, String> mergeInboundPathVariables(Map<String, String> inboundPathVariables,
			String queryString) {
		if (StringUtils.isBlank(queryString)) {
			return inboundPathVariables;
		}

		if (inboundPathVariables == null) {
			inboundPathVariables = new LinkedHashMap<>();
		}

		String[] pairs = queryString.split("&");
		for (String pair : pairs) {
			int idx = pair.indexOf("=");
			// URLDecoder.decode 필요??
			inboundPathVariables.put(pair.substring(0, idx), pair.substring(idx + 1));
		}

		return inboundPathVariables;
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

		return targetUrl;
	}

	protected CharSequence encodeUriQuery(CharSequence in, boolean encodePercent) {
		// Note that I can't simply use URI.java to encode because it will escape
		// pre-existing escaped things.
		StringBuilder outBuf = null;
		Formatter formatter = null;
		for (int i = 0; i < in.length(); i++) {
			char c = in.charAt(i);
			boolean escape = true;
			if (c < 128) {
				if (asciiQueryChars.get(c) && !(encodePercent && c == '%')) {
					escape = false;
				}
			} else if (!Character.isISOControl(c) && !Character.isSpaceChar(c)) {// not-ascii
				escape = false;
			}
			if (!escape) {
				if (outBuf != null)
					outBuf.append(c);
			} else {
				// escape
				if (outBuf == null) {
					outBuf = new StringBuilder(in.length() + 5 * 3);
					outBuf.append(in, 0, i);
					formatter = new Formatter(outBuf);
				}
				// leading %, 0 padded, width 2, capital hex
				formatter.format("%%%02X", (int) c);// TODO
			}
		}
		return outBuf != null ? outBuf : in;
	}

	protected static final BitSet asciiQueryChars;
	static {
		char[] c_unreserved = "_-!.~'()*".toCharArray();// plus alphanum
		char[] c_punct = ",;:$&+=".toCharArray();
		char[] c_reserved = "/@".toCharArray();// plus punct. Exclude '?'; RFC-2616 3.2.2. Exclude '[', ']';
												// https://www.ietf.org/rfc/rfc1738.txt, unsafe characters
		asciiQueryChars = new BitSet(128);
		for (char c = 'a'; c <= 'z'; c++)
			asciiQueryChars.set(c);
		for (char c = 'A'; c <= 'Z'; c++)
			asciiQueryChars.set(c);
		for (char c = '0'; c <= '9'; c++)
			asciiQueryChars.set(c);
		for (char c : c_unreserved)
			asciiQueryChars.set(c);
		for (char c : c_punct)
			asciiQueryChars.set(c);
		for (char c : c_reserved)
			asciiQueryChars.set(c);

		asciiQueryChars.set('%');// leave existing percent escapes in place
	}

	@SuppressWarnings("unchecked")
	private void assignRelayDataToInbound(Properties prop, Header[] responseHeaders) {
		if (responseHeaders == null || responseHeaders.length == 0) {
			return;
		}

		List<String> setCookieValueList = new ArrayList<>();
		Properties headerProp = new Properties();
		for (Header header : responseHeaders) {
			if (StringUtils.equalsIgnoreCase(header.getName(), HttpHeaders.SET_COOKIE)) {
				setCookieValueList.add(header.getValue());
			} else {
				headerProp.put(header.getName(), header.getValue());
			}
		}

		if (setCookieValueList.size() > 0) {
			headerProp.put(HttpHeaders.SET_COOKIE, setCookieValueList.toArray(new String[0]));
		}

		Map<String, Object> outPropMap = (Map<String, Object>) prop.get(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP);
		if (outPropMap == null) {
			outPropMap = new HashMap<String, Object>();
		}
		outPropMap.put(HttpAdapterServiceKey.OUTBOUND_RESPONSE_HEADERS, headerProp);

		prop.put(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP, outPropMap);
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
			logger.error("HttpClient5AdapterServiceBypass] checkTokenRetry error=" + e.getMessage());
		}

		return false;
	}

	private void assignRequestHeaders(HttpUriRequestBase method, Properties headerProp, Properties inProp) {
		if (headerProp == null) {
			return;
		}

		for (Entry<Object, Object> e : headerProp.entrySet()) {
			String key = (String) e.getKey();
			String value = (String) e.getValue();

			if (StringUtils.equalsAnyIgnoreCase(key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
					|| StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
				continue;
			}

			if (doHandleCompression && StringUtils.equalsIgnoreCase(key, HttpHeaders.ACCEPT_ENCODING)) {
				continue;
			}

			method.addHeader(key, value);

			if (logger.isDebugEnabled()) {
				logger.debug("Request Header :" + key + "=[" + value + "]");
			}
		}

		if (doForwardIP) {
			String forHeaderName = "X-Forwarded-For";
			String forHeader = inProp.getProperty(HttpAdapterServiceKey.INBOUND_REMOTE_ADDR);
			if (StringUtils.isNotBlank(forHeader)) {
				String existingForHeader = getIgnoreCaseProp(headerProp, forHeaderName);
				if (existingForHeader != null) {
					forHeader = existingForHeader + ", " + forHeader;
				}
				method.setHeader(forHeaderName, forHeader);
			}

			String protoHeaderName = "X-Forwarded-Proto";
			String protoHeader = inProp.getProperty(HttpAdapterServiceKey.INBOUND_SCHEME);
			if (StringUtils.isNotBlank(protoHeader)) {
				method.setHeader(protoHeaderName, protoHeader);
			}
		}
	}

	@SuppressWarnings("deprecation")
	private JSONObject parseJson(String message) throws Exception {
		if (message == null) {
			return null;
		}

		return (JSONObject) JSONValue.parse(message);
	}

	public static final String getIgnoreCaseProp(Properties prop, String key) {
		if (prop == null) {
			return null;
		}

		for (Entry<Object, Object> e : prop.entrySet()) {
			if (StringUtils.equalsIgnoreCase(key, (String) e.getKey())) {
				return (String) e.getValue();
			}
		}

		return null;
	}

	public static void main(String[] args) {
		String aaa = "aaa";
		String[] arr = StringUtils.split(aaa, "=", 2);
		System.out.println(arr[0]);
		System.out.println(arr[1]);
	}
}
