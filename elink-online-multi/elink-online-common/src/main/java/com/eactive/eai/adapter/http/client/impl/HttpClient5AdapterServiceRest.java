package com.eactive.eai.adapter.http.client.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.transform.TransformerException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.collections.keyvalue.DefaultKeyValue;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPatch;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.http.HttpHeaders;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.eactive.eai.adapter.AdapterErrorCodeThreadLocal;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.HttpMethodType;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.client.HttpClient5ResponseVO;
import com.eactive.eai.adapter.http.client.HttpClient5TempPropVO;
import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.impl.HttpAdapterServiceBypass;
import com.eactive.eai.adapter.http.dynamic.impl.HttpAdapterServiceRest;
import com.eactive.eai.authoutbound.OutboundOAuthCredentialVo;
import com.eactive.eai.common.authoutbound.AccessTokenManagerByDB;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.message.MessageType;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.message.service.InterfaceMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.openbanking.eai.common.token.AccessTokenVO;
import com.openbanking.eai.common.token.OAuth2AccessTokenVO;

import ch.qos.logback.classic.Level;

public class HttpClient5AdapterServiceRest extends HttpClient5AdapterServiceSupport
		implements HttpClientAdapterServiceKey {
	private static final boolean LOG_NEW_BODY = true; // body 데이터가 조작되는지 여부
	public static final String TYPE_VARIABLE_URL_REQUEST = "variableUrlRequest";
	public static final String TYPE_SIMPLE_REQUEST = "simpleRequest";
	public static final String REST_OPTION = "REST_OPTION";

	/**
	 * @formatter:off
	 * {
	 *     "HTTP_QUERY_PARAM": { },
	 *     "HTTP_PATH_PARAM": { },
	 *     "HTTP_HEADER": { },
	 *     "aaa": "aaa",
	 *     "bbb": "bbb"
	 * }
	 * @formatter:on
	 **/
	public Object execute(Properties prop, Object data, Properties tempProp) throws Exception {
		HttpClient5TempPropVO tempPropVo = super.setting(prop, tempProp);
		String relayResponseHeaderKeys = context.getHeaderKeys();
		boolean useAdapterToken = context.isAdapterTokenUse();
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

		String rmethod = (String) restOptionObject.get("method");
		rmethod = StringUtils.defaultIfBlank(rmethod, inboundMethod);
		String contentType = (String) restOptionObject.get("contentType");
		contentType = StringUtils.defaultIfBlank(contentType, "application/json");
		String adapterTokenUseYn = (String) restOptionObject.get("adapterTokenUseYn");
		if (StringUtils.isNotBlank(adapterTokenUseYn)) { // interface 에 설정된게 우선한다.
			if (useAdapterToken) {
				useAdapterToken = !StringUtils.equalsIgnoreCase(adapterTokenUseYn, "N");
			} else {
				useAdapterToken = StringUtils.equalsIgnoreCase(adapterTokenUseYn, "Y");
			}
		}

		HttpClient mclient = this.client;
		String sendData = "";
		if (data instanceof String) {
			sendData = (String) data;
		} else if (data instanceof byte[]) {
			sendData = new String((byte[]) data, context.getMessageEncode());
		}

		Object dataObject = null;
		Object httpHeader = null;
		Object pathVarObject = null;
		Object queryParamObject = null;
		if (MessageType.JSON.equals(context.getMessageType())) {
			dataObject = parseJson(sendData);
			if (dataObject != null) {
				if (StringUtils.isNotBlank(context.getHeaderGroup())) {
					httpHeader = ((JSONObject) dataObject).get(context.getHeaderGroup());
					if (httpHeader != null) {
						((JSONObject) dataObject).remove(context.getHeaderGroup());
						if (logger.isDebugEnabled()) {
							logger.debug("- {}(200): {}", context.getHeaderGroup(),
									((JSONObject) httpHeader).toJSONString());
						}
					}
				}

				pathVarObject = ((JSONObject) dataObject).get(HttpAdapterServiceRest.PATH_VAR);
				if (pathVarObject != null) {
					((JSONObject) dataObject).remove(HttpAdapterServiceRest.PATH_VAR);
					if (logger.isDebugEnabled()) {
						logger.debug("- {}(200): {}", HttpAdapterServiceRest.PATH_VAR,
								((JSONObject) pathVarObject).toJSONString());
					}
				}

				queryParamObject = ((JSONObject) dataObject).get(HttpAdapterServiceRest.QUERY_PARAM);
				if (queryParamObject != null) {
					((JSONObject) dataObject).remove(HttpAdapterServiceRest.QUERY_PARAM);
					if (logger.isDebugEnabled()) {
						logger.debug("- {}(200): {}", HttpAdapterServiceRest.QUERY_PARAM,
								((JSONObject) queryParamObject).toJSONString());
					}
				}
			}
		} else if (MessageType.XML.equals(context.getMessageType())) {
			dataObject = HttpAdapterServiceRest.convertXmlDocument(sendData);
			if (dataObject != null) {
				XPath xpath = XPathFactory.newInstance().newXPath();
				if (StringUtils.isNotBlank(context.getHeaderGroup())) {
					// root 밑에서 찾음(2 depth 에서)
					httpHeader = xpath.evaluate("/*/" + context.getHeaderGroup(), dataObject, XPathConstants.NODE);
					if (httpHeader != null) {
						((Node) httpHeader).getParentNode().removeChild((Node) httpHeader);
						if (logger.isDebugEnabled()) {
							logger.debug("- {}(200): {}", context.getHeaderGroup(),
									HttpAdapterServiceRest.nodeToString((Node) httpHeader, context.getMessageEncode()));
						}
					}
				}

				pathVarObject = xpath.evaluate("/*/" + HttpAdapterServiceRest.PATH_VAR, dataObject,
						XPathConstants.NODE);
				if (pathVarObject != null) {
					((Node) pathVarObject).getParentNode().removeChild((Node) pathVarObject);
					if (logger.isDebugEnabled()) {
						logger.debug("- {}(200): {}", HttpAdapterServiceRest.PATH_VAR,
								HttpAdapterServiceRest.nodeToString((Node) pathVarObject, context.getMessageEncode()));
					}
				}

				queryParamObject = xpath.evaluate("/*/" + HttpAdapterServiceRest.QUERY_PARAM, dataObject,
						XPathConstants.NODE);
				if (queryParamObject != null) {
					((Node) queryParamObject).getParentNode().removeChild((Node) queryParamObject);
					if (logger.isDebugEnabled()) {
						logger.debug("- {}(200): {}", HttpAdapterServiceRest.QUERY_PARAM, HttpAdapterServiceRest
								.nodeToString((Node) queryParamObject, context.getMessageEncode()));
					}
				}
			}
		}

		if (logger.isTrace()) {
			logger.debug("HttpClient5AdapterServiceRest] dataObject1 =  [" + dataObject + "]");
		}

		// interface 에 설정된게 우선한다.
		URI uri = null;
		if (dataObject == null) {
			uri = changeUrl(context.getMessageType(), tempPropVo.getChangeUrl(), HttpMethodType.getValue(rmethod),
					restOptionData, sendData, null, null);
		} else {
			uri = changeUrl(context.getMessageType(), tempPropVo.getChangeUrl(), HttpMethodType.getValue(rmethod),
					restOptionData, dataObject, pathVarObject, queryParamObject);
		}

		// queryParam 설정 후 body 제거
		if (queryParamObject == null && StringUtils.equalsAnyIgnoreCase(rmethod, "GET", "DELETE")) {
			dataObject = null;
		}

		if (logger.isTrace()) {
			logger.debug("HttpClient5AdapterServiceRest] dataObject2 =  [" + dataObject + "]");
		}

		if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") URL=["
					+ tempPropVo.getChangeUrl() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") PARAMETER_NAME=["
					+ context.getParameterName() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") ENCODE=["
					+ context.getMessageEncode() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") RESPONSE_TYPE=["
					+ context.getResponseType() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") URL_ENCODE_YN=["
					+ context.isUrlEncodeUse() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName()
					+ ") CONNECTION_TIMEOUT=[" + context.getConnectionTimeout() + "] ");
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") REST_OPTION=["
					+ restOptionData + "] ");
		}

		// 메소드 타입에 따라 HttpRequestBase 인스턴스 생성
		HttpUriRequestBase method = null;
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
		case PATCH:
			method = new HttpPatch(uri);
			break;
		default:
			method = new HttpGet(uri);
			break;
		}

		AdapterErrorCodeThreadLocal.setRequestHeader(tempProp.getProperty(InterfaceMapper.SEND_RECV_DIVISION), method);
		configureHttpClient(RequestConfig.custom(), tempPropVo, method);

		// 임시 템플릿 태그 삭제
		if (dataObject instanceof JSONObject) {
			if (((JSONObject) dataObject).isEmpty() && StringUtils.equalsAnyIgnoreCase(rmethod, "GET", "DELETE")) {
				dataObject = null;
			}
		} else if (dataObject instanceof Document) {
			Element rootElement = ((Document) dataObject).getDocumentElement();
			if (rootElement.getNodeName().equals(HttpAdapterServiceRest.TEMP_XML_ROOT)) {
				dataObject = null;
			}
		}

		Object bodyObj = assignPostBody(dataObject, contentType, context.getMessageEncode(), method);

		if (logger.isDebugEnabled()) {
			logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName()
					+ ") method.getParams()=[" + method.getEntity() + "] ");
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
				logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") TOKEN = ["
						+ accessToken + "]");
			}

			setAuthHeaders(method, accessToken);

			if (logger.isDebug()) {
				logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName()
						+ ") RequestHeader [Authorization=" + method.getHeader("Authorization") + "]");
			}
		}

		// 전달 header 셋팅
		// Adapter 레벨 header 보다 data로 넘어온 httpHeader를 우선 적용(header명이 같다면 덮어씀)
		assignRelayRequestHeaders(method, tempProp, context.getRelayRequestHeaderKeys());
		assignRequestHeaders(method, httpHeader);

		int status = -1;
		if (context.isWireLog()) {
			setWireLogLevel(Level.DEBUG);
		}

		try {
			byte[] responseMessage = null;
			Header[] responseHeaders;

			if (logger.isTrace() && !tempPropVo.isTestCallYn()) {
				if (dataObject != null) {
					logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = ["
							+ HttpAdapterServiceRest.getBodyString(dataObject, context.getMessageEncode()) + "]");
					logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = "
							+ CommonLib.getDumpMessage(
									HttpAdapterServiceRest.getBodyString(dataObject, context.getMessageEncode())));
				} else {
					logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = ["
							+ sendData + "]");
					logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName() + ") = "
							+ CommonLib.getDumpMessage(sendData));
				}
			}
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"SEND [" + sendData + "]" + CommonLib.getDumpMessage(sendData));
			}

			try {
				if (logger.isDebug()) {
					logger.debug("[method getName]" + method.getMethod());
					logger.debug("[method getEntity]" + method.getEntity());
					logger.debug("[method getRequestHeaders]" + method.getHeaders().toString());
					logger.debug("[method getURI]" + method.getPath());
				}

				ContentType contentTypeObj = ContentType.create(StringUtils.substringBefore(contentType, ";"),
						context.getMessageEncode());
				HttpClient5ResponseVO response = executeHttpClient5(mclient, method, bodyObj, contentTypeObj, tempProp,
						LOG_NEW_BODY);
				status = response.getStatus();
				responseMessage = response.getMessageBytes();
				responseHeaders = response.getHeaders();
			} catch (ConnectException e) {
				if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
					logger.debug("HttpClient5AdapterServiceRest] responseType =" + context.getResponseType());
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
			} else if (status == 302 || status == 307) {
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
							status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod,
							responseMessage);
					throw new Exception(errMsg);
				}
			} else {
				String errMsg = String.format(
						"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
						status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod, responseMessage);
				throw new Exception(errMsg);
			}

			// ----------------------------------------------------------
			if (logger.isTrace() && !tempPropVo.isTestCallYn()) {
				logger.debug("HttpClient5AdapterServiceRest] responseType =" + context.getResponseType());
				logger.debug("HttpClient5AdapterServiceRest] RECV " + context.getMessageEncode() + "("
						+ context.getAdapterGroupName() + ") = ["
						+ new String(responseMessage, context.getMessageEncode()) + "]");
				logger.debug("HttpClient5AdapterServiceRest] RECV MS949 (" + context.getAdapterGroupName() + ") = ["
						+ new String(responseMessage, "MS949") + "]");
				logger.debug("HttpClient5AdapterServiceRest] RECV euc-kr (" + context.getAdapterGroupName() + ") = ["
						+ new String(responseMessage, "euc-kr") + "]");
				logger.debug("HttpClient5AdapterServiceRest] RECV (" + context.getAdapterGroupName() + ") = "
						+ CommonLib.getDumpMessage(responseMessage));
			}

			if (useAdapterToken) {
				if (responseMessage == null) {
					throw new Exception("responseMessage is NULL, HttpStatus=" + status);
				}

				// OAuth 토큰 재요청 코드 확인
				if (needReissue) {
					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClient5AdapterServiceRest] retry access token response code = ["
								+ context.getResponseType() + "] message = ["
								+ new String(responseMessage, context.getMessageEncode()) + "]");
					}

					// 토큰 재발급
					AccessTokenManagerByDB tokenManager = AccessTokenManagerByDB.getInstance();
					String oldToken = accessToken == null ? null : accessToken.getAccessToken();
					OAuth2AccessTokenVO newaccessToken = (OAuth2AccessTokenVO) tokenManager
							.retryAccessTokenVO(context.getAdapterGroupName(), prop, oldToken);
					method.setHeader("Authorization", newaccessToken.getAuthorization());

					setAuthHeaders(method, newaccessToken);

					if (logger.isDebug() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClient5AdapterServiceRest] SEND (" + context.getAdapterGroupName()
								+ ") RETRY TOKEN = [" + newaccessToken + "]");
					}

					try {
						ContentType contentTypeObj = ContentType.create(StringUtils.substringBefore(contentType, ";"),
								context.getMessageEncode());
						HttpClient5ResponseVO response = executeHttpClient5(mclient, method, bodyObj, contentTypeObj,
								tempProp, true);
						status = response.getStatus();
						responseMessage = response.getMessageBytes();
						responseHeaders = response.getHeaders();
					} catch (IOException e) {
						throw new Exception("retry excuteMethod Exceptioin = " + e.getMessage());
					}

					if (status == 302) {
						if (!StringUtils.contains(relayResponseHeaderKeys, "Location")) {
							relayResponseHeaderKeys += ",Location";
						}
					} else {
						String errMsg = String.format(
								"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
								status, context.getAdapterGroupName(), context.getAdapterName(), uri, rmethod,
								responseMessage);
						throw new Exception(errMsg);
					}

					// ----------------------------------------------------------
					if (logger.isTrace() && !tempPropVo.isTestCallYn()) {
						logger.debug("HttpClient5AdapterServiceRest] RETRY responseType =" + context.getResponseType());
						logger.debug("HttpClient5AdapterServiceRest] RETRY RECV " + context.getMessageEncode() + "("
								+ context.getAdapterGroupName() + ") = ["
								+ new String(responseMessage, context.getMessageEncode()) + "]");
						logger.debug("HttpClient5AdapterServiceRest] RETRY RECV (" + context.getAdapterGroupName()
								+ ") = " + CommonLib.getDumpMessage(responseMessage));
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

			return assignResponseHeaders(method, responseMessage, context.getHeaderGroup(), context.getMessageEncode(),
					context.getMessageType(), relayResponseHeaderKeys, status, responseHeaderProp);
		} catch (SocketTimeoutException ste) { // Read Timeout :: HttpClient 3.1일 경우
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClient5AdapterServiceRest] SocketTimeoutException (" + context.getAdapterGroupName()
								+ ") : " + ste.toString(),
						ste);
			}
			logger.error("HttpClient5AdapterServiceRest] SocketTimeoutException (" + context.getAdapterGroupName()
					+ ") : " + ste.toString(), ste);
			throw ste;
		} catch (ConnectException ce) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"HttpClient5AdapterServiceRest] Connection Exception (" + context.getAdapterGroupName() + ") : "
								+ ce.toString(),
						ce);
			}
			logger.error("HttpClient5AdapterServiceRest] Connection Exception (" + context.getAdapterGroupName()
					+ ") : " + ce.toString(), ce);
			throw ce;
		} catch (Exception e) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(), e.toString(), e);
			}
			logger.error("HttpClient5AdapterServiceRest] Exception (" + context.getAdapterGroupName() + ") : "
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

	@SuppressWarnings("unchecked")
	private Properties assignRelayDataToInbound(Properties prop, Header[] responseHeaders) {
		Properties headerProp = new Properties();
		if (responseHeaders == null || responseHeaders.length == 0) {
			return headerProp;
		}

		for (Header header : responseHeaders) {
			headerProp.put(header.getName(), header.getValue());
		}

		Map<String, Object> outPropMap = (Map<String, Object>) prop.get(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP);
		if (outPropMap == null) {
			outPropMap = new HashMap<String, Object>();
		}
		outPropMap.put(HttpAdapterServiceKey.OUTBOUND_RESPONSE_HEADERS, headerProp);
		prop.put(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP, outPropMap);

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
			String encode, String messageType, String relayHeaderKeys, int status, Properties responseHeaderProp)
			throws Exception {
		if (MessageType.XML.equals(messageType)) {
			return assignResponseHeadersForXml(method, responseMessage, headerGroupName, encode, messageType,
					relayHeaderKeys, status, responseHeaderProp);
		}

		if (!MessageType.JSON.equals(messageType) || StringUtils.isBlank(headerGroupName)
				|| StringUtils.isBlank(relayHeaderKeys)) {
			return new String(responseMessage, encode);
		}

		JSONObject headerJson = new JSONObject();
		if (StringUtils.equalsIgnoreCase(relayHeaderKeys, "ALL")) {
			if (responseHeaderProp != null) {
				responseHeaderProp.forEach((key, value) -> {
					if (!StringUtils.equalsIgnoreCase((String) key, HttpHeaders.CONTENT_LENGTH)
							&& StringUtils.isNotBlank((String) value)) {
						headerJson.put(key, value);
					}
				});
			}
		} else {
			String[] relayKeyArr = org.springframework.util.StringUtils.tokenizeToStringArray(relayHeaderKeys, ",");
			for (String key : relayKeyArr) {
				String value = responseHeaderProp.getProperty(key);
				if (StringUtils.isNotBlank(value)) {
					headerJson.put(key, value);
				}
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

		if (StringUtils.isNotBlank(headerGroupName) && message != null) {
			message.put(headerGroupName, headerJson);
			if (logger.isDebugEnabled()) {
				logger.debug("- {}(300): {}", headerGroupName, headerJson.toJSONString());
			}
		}
		return message.toJSONString();
	}

	private String assignResponseHeadersForXml(HttpUriRequestBase method, byte[] responseMessage,
			String headerGroupName, String encode, String messageType, String relayHeaderKeys, int status,
			Properties responseHeaderProp) throws Exception {
		if (!MessageType.XML.equals(messageType) || StringUtils.isBlank(headerGroupName)
				|| StringUtils.isBlank(relayHeaderKeys)) {
			return new String(responseMessage, encode);
		}

		Document doc = null;
		if (responseMessage == null || responseMessage.length == 0) {
			doc = HttpAdapterServiceRest.convertXmlDocument(String.format("<%s></%s>",
					HttpAdapterServiceRest.TEMP_XML_ROOT, HttpAdapterServiceRest.TEMP_XML_ROOT));
		} else {
			doc = HttpAdapterServiceRest.convertXmlDocument(new String(responseMessage, encode));
			if (doc == null) {
				logger.error("Malformed_Response_XMLMessage: " + new String(responseMessage, encode));
				return new String(responseMessage, encode);
			}
		}

		Node headerGroupNode = doc.createElement(headerGroupName);
		if (StringUtils.equalsIgnoreCase(relayHeaderKeys, "ALL")) {
			if (responseHeaderProp != null) {
				for (Map.Entry<Object, Object> entry : responseHeaderProp.entrySet()) {
					String key = (String) entry.getKey();
					String value = (String) entry.getValue();

					if (!StringUtils.equalsIgnoreCase((String) key, HttpHeaders.CONTENT_LENGTH)
							&& StringUtils.isNotBlank(value)) {
						Node headerNode = doc.createElement(key);
						headerNode.setTextContent(value);
						headerGroupNode.appendChild(headerNode);
					}
				}
			}
		} else {
			String[] relayKeyArr = org.springframework.util.StringUtils.tokenizeToStringArray(relayHeaderKeys, ",");
			for (String key : relayKeyArr) {
				String value = responseHeaderProp.getProperty(key);
				if (StringUtils.isNotBlank(value)) {
					Node headerNode = doc.createElement(key);
					headerNode.setTextContent(value);
					headerGroupNode.appendChild(headerNode);
				}
			}
		}

		Node statusNode = doc.createElement(HTTP_STATUS);
		statusNode.appendChild(doc.createTextNode(String.valueOf(status)));
		headerGroupNode.appendChild(statusNode);

		Element rootElement = doc.getDocumentElement();
		if (rootElement != null) {
			rootElement.appendChild(headerGroupNode);
		}

		if (logger.isDebugEnabled()) {
			logger.debug("- {}(300): {}", headerGroupName,
					HttpAdapterServiceRest.nodeToString(headerGroupNode, encode));
		}

		return HttpAdapterServiceRest.documentToString(doc, encode, true);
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
			logger.error("HttpClient5AdapterServiceRest] checkTokenRetry error=" + e.getMessage());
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

				if (StringUtils.isBlank(getStringValue(obj))
						|| StringUtils.equalsAnyIgnoreCase((String) key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
						|| StringUtils.equalsIgnoreCase((String) key, HttpHeaders.CONTENT_LENGTH)) {
					continue;
				}

				method.setHeader((String) key, getStringValue(obj));

				if (logger.isDebugEnabled()) {
					logger.debug("Request Header :" + (String) key + "=[" + getStringValue(obj) + "]");
				}
			}
		} else if (httpHeader instanceof Node) {
			Node headerGroupNode = (Node) httpHeader;
			NodeList headerNodeList = headerGroupNode.getChildNodes();
			if (headerNodeList != null) {
				for (int i = 0; i < headerNodeList.getLength(); i++) {
					Node headerNode = headerNodeList.item(i);
					String key = headerNode.getNodeName();
					String value = headerNode.getTextContent();

					if (StringUtils.isBlank(value)
							|| StringUtils.equalsAnyIgnoreCase(key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
							|| StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
						continue;
					}

					method.setHeader(key, value);

					if (logger.isDebugEnabled()) {
						logger.debug("Request Header :" + key + "=[" + value + "]");
					}
				}
			}
		}
	}

	public static void assignRelayRequestHeaders(HttpUriRequestBase method, Properties tempProp,
			String relayRequestHeaderKeys) {
		Properties headerProp = (Properties) tempProp.get(HttpAdapterServiceKey.INBOUND_HEADER);

		if (headerProp == null || StringUtils.isBlank(relayRequestHeaderKeys)) {
			return;
		}

		if (StringUtils.equalsIgnoreCase(relayRequestHeaderKeys, "ALL")) {
			for (Entry<Object, Object> e : headerProp.entrySet()) {
				String key = (String) e.getKey();
				String value = (String) e.getValue();

				if (StringUtils.equalsAnyIgnoreCase(key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
						|| StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
					continue;
				}

				method.setHeader(key, value);

				if (logger.isDebugEnabled()) {
					logger.debug("Request Header :" + key + "=[" + value + "]");
				}
			}
		} else {
			String[] relayKeyArr = org.springframework.util.StringUtils.tokenizeToStringArray(relayRequestHeaderKeys,
					",");

			for (String key : relayKeyArr) {
				String headerValue = headerProp.getProperty(key);
				if (StringUtils.isNotBlank(headerValue)) {
					method.setHeader(key, headerValue);
				}
			}
		}
	}

	private String assignPostBody(Object eaiBody, String contentType, String charset, HttpUriRequestBase method)
			throws TransformerException {
		String bodyStr = null;
		if (eaiBody == null) {
			return null;
		}

		if (eaiBody instanceof JSONObject) {
			if (StringUtils.contains(contentType, "application/x-www-form-urlencoded")) {
				List<NameValuePair> params = new ArrayList<>();
				JSONObject jsonObject = (JSONObject) eaiBody;
				for (Object key : jsonObject.keySet()) {
					params.add(new BasicNameValuePair((String) key, getStringValue(jsonObject.get(key))));
				}

				UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, Charset.forName(charset));
				method.setEntity(entity);
			} else {
				bodyStr = ((JSONObject) eaiBody).toJSONString();
			}
		} else if (eaiBody instanceof Document) {
			if (StringUtils.contains(contentType, "application/x-www-form-urlencoded")) {
				Node rootNode = ((Document) eaiBody).getDocumentElement();
				NodeList nodeList = rootNode.getChildNodes();
				if (nodeList != null) {
					List<NameValuePair> params = new ArrayList<>();
					for (int i = 0; i < nodeList.getLength(); i++) {
						Node node = nodeList.item(i);
						if (node.getNodeType() == Node.ELEMENT_NODE) {
							params.add(new BasicNameValuePair(node.getNodeName(), node.getTextContent()));
						}
					}
					UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, Charset.forName(charset));
					method.setEntity(entity);
				}
			} else {
				bodyStr = HttpAdapterServiceRest.documentToString((Document) eaiBody, charset, false);
			}
		} else {
			bodyStr = eaiBody.toString();
		}

		return bodyStr;
	}

	private List<DefaultKeyValue> getParameters(Object message) throws Exception {
		List<DefaultKeyValue> list = new ArrayList<>();

		if (message != null) {
			if (message instanceof JSONObject) {
				JSONObject jsonObject = (JSONObject) message;
				for (Object key : jsonObject.keySet()) {
					Object obj = jsonObject.get(key);
					if (obj instanceof JSONObject) {
						continue;
					} else if (obj instanceof JSONArray) {
						for (int i = 0; i < ((JSONArray) obj).size(); i++) {
							Object valueObj = ((JSONArray) obj).get(i);
							if ((valueObj instanceof JSONObject) || (valueObj instanceof JSONArray)) {
								continue;
							}
							list.add(new DefaultKeyValue((String) key, getStringValue(valueObj)));
						}
					} else {
						list.add(new DefaultKeyValue((String) key, getStringValue(obj)));
					}
				}
			} else if (message instanceof Document) {
				Node rootNode = ((Document) message).getDocumentElement();
				NodeList nodeList = rootNode.getChildNodes();
				if (nodeList != null) {
					for (int i = 0; i < nodeList.getLength(); i++) {
						Node node = nodeList.item(i);
						if (node.getNodeType() == Node.ELEMENT_NODE) {
							list.add(new DefaultKeyValue(node.getNodeName(), node.getTextContent()));
						}
					}
				}
			} else if (message instanceof Node) {
				NodeList nodeList = ((Node) message).getChildNodes();
				if (nodeList != null) {
					for (int i = 0; i < nodeList.getLength(); i++) {
						Node node = nodeList.item(i);
						if (node.getNodeType() == Node.ELEMENT_NODE) {
							list.add(new DefaultKeyValue(node.getNodeName(), node.getTextContent()));
						}
					}
				}
			} else {
				String[] messages = ((String) message).split("&");
				String[] data = null;

				for (int i = 0; i < messages.length; i++) {
					data = messages[i].split("=", 2);
					if (data.length == 2) {
						list.add(new DefaultKeyValue(data[0], data[1]));
					}
				}
			}
		}

		return list;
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
		if (StringUtils.isBlank(message)) {
			return null;
		}

		return (JSONObject) JSONValue.parse(message);
	}

	@SuppressWarnings("deprecation")
	private URI changeUrl(String messageType, String url, HttpMethodType method, String restOption, Object sendData,
			Object pathVarObject, Object queryParamObject) throws Exception {
		URI fullUri = null;

		// path variable 조립
		if (StringUtils.isNotBlank(restOption)
				&& (MessageType.JSON.equals(messageType) || MessageType.XML.equals(messageType))) {
			try {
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
					while (m.find()) {
						String fieldName = m.group(1);
						uriVariables.add(fieldName);
					}

					if (MessageType.JSON.equals(messageType)) {
						JSONObject bodyObject;
						if (sendData instanceof JSONObject) {
							bodyObject = (JSONObject) sendData;
						} else {
							bodyObject = (JSONObject) JSONValue.parse((String) sendData);
						}

						JSONObject varObject = (JSONObject) pathVarObject;
						for (String varKey : uriVariables) {
							String varValue = "";
							if (varObject != null) {
								varValue = getStringValue(varObject.get(varKey));
								if (StringUtils.isBlank(varValue)) { // PATH_VAR에 없으면 Body에서
									varValue = (String) bodyObject.get(varKey);
								}
							} else {
								varValue = getStringValue(bodyObject.get(varKey));
								bodyObject.remove(varKey);
							}
							urlVariableList.add(varValue);
						}
					} else if (MessageType.XML.equals(messageType)) {
						Document bodyDoc;
						if (sendData instanceof Document) {
							bodyDoc = (Document) sendData;
						} else {
							bodyDoc = HttpAdapterServiceRest.convertXmlDocument((String) sendData);
						}

						XPath xpath = XPathFactory.newInstance().newXPath();
						Node varGroupNode = (Node) pathVarObject;
						for (String varKey : uriVariables) {
							String varValue = "";
							if (varGroupNode != null) {
								Node varNode = (Node) xpath.evaluate("./" + varKey, varGroupNode, XPathConstants.NODE);
								if (varNode != null) {
									varValue = varNode.getTextContent();
								}
								if (StringUtils.isBlank(varValue)) { // PATH_VAR에 없으면 Body에서
									Node varNode2 = (Node) xpath.evaluate("/*/" + varKey, bodyDoc, XPathConstants.NODE);
									if (varNode2 != null) {
										varValue = varNode2.getTextContent();
									}
								}
							} else {
								Node varNode2 = (Node) xpath.evaluate("/*/" + varKey, bodyDoc, XPathConstants.NODE);
								if (varNode2 != null) {
									varValue = varNode2.getTextContent();
									varNode2.getParentNode().removeChild(varNode2);
								}
							}
							urlVariableList.add(varValue);
						}
					}
					if (urlVariableList.size() > 0) {
						UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
						Object[] urls = urlVariableList.toArray();
						url = uriComponents.expand(urls).toUriString();
						if (logger.isDebug()) {
							logger.debug("HttpClient5AdapterServiceRest] after extand url=[" + url + "] ");
						}
					}
				}
			} catch (Exception e) {
				logger.error("Failed to change url", e);
			}
		}

		// query param 조립
		if (queryParamObject != null) {
			List<DefaultKeyValue> list = getParameters(queryParamObject);
			URIBuilder uriBuilder = new URIBuilder(url);
			for (DefaultKeyValue keyValue : list) {
				uriBuilder.addParameter((String) keyValue.getKey(), (String) keyValue.getValue());
			}
			fullUri = uriBuilder.build();
		} else {
			if (method == HttpMethodType.GET || method == HttpMethodType.DELETE) {
				List<DefaultKeyValue> list = getParameters(sendData);
				URIBuilder uriBuilder = new URIBuilder(url);
				for (DefaultKeyValue keyValue : list) {
					uriBuilder.addParameter((String) keyValue.getKey(), (String) keyValue.getValue());
				}
				fullUri = uriBuilder.build();
			}
		}

		if (fullUri == null) {
			fullUri = new URIBuilder(url).build();
		}

		if (logger.isDebug()) {
			logger.debug("HttpClient5AdapterServiceRest] (get Method) QueryString = [" + fullUri.getQuery() + "]");
		}

		return fullUri;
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

		logger.debug("HttpClient5AdapterServiceRest] after concatenate url=[" + targetUrl + "] ");
		return targetUrl;
	}
}
