package com.eactive.eai.adapter.http.dynamic.impl;

import java.io.StringReader;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.http.HttpHeaders;
import org.springframework.util.AntPathMatcher;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.eactive.eai.adapter.AdapterErrorCodeThreadLocal;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
import com.eactive.eai.common.message.MessageType;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.inbound.action.ActionFactory;
import com.eactive.eai.inbound.action.RequestAction;
import com.eactive.eai.inbound.processor.Processor;
import com.eactive.eai.message.StandardMessageUtil;

public class HttpAdapterServiceRest extends HttpAdapterServiceSupport {
	public static final String HEADER_GROUP = "HEADER_GROUP";
	// HEADER_GROUP JSON에 추가할 항목 정의
	public static final String HEADER_KEYS = "HEADER_KEYS";
	public static final String RELAY_RESPONSE_HEADER_KEYS = "RELAY_RESPONSE_HEADER_KEYS";
	public static final String PROPERTIES_NAME_HTTP_REQUEST_METHOD = "httpRequestMethod";

	private static final String JSON_CONTENT_TYPE = "application/json";
	private static final String XML_CONTENT_TYPE = "application/xml";
	public static final String TEMP_XML_ROOT = "XML_ROOT_TEMPLATE";
	public static final String QUERY_PARAM = "HTTP_QUERY_PARAM";
	public static final String PATH_VAR = "HTTP_PATH_PARAM";

	public HttpAdapterServiceRest() {
		super.logNewBody = true; // body 데이터가 조작되는지 여부
	}

	@SuppressWarnings("deprecation")
	@Override
	public Object serviceMain(String adptGrpName, String adptName, HttpServletRequest request,
			HttpServletResponse response, byte[] bodyBytes, Properties prop) throws Exception {
		AdapterManager adapterManager = AdapterManager.getInstance();
		AdapterPropManager manager = AdapterPropManager.getInstance();
		AdapterVO adptVO = adapterManager.getAdapterVO(adptGrpName, adptName);

		Properties httpProp = manager.getProperties(adptVO.getPropGroupName());
		int traceLevel = NumberUtils.toInt(httpProp.getProperty(TRACE_LEVEL), 0);
		String responseType = httpProp.getProperty(RESPONSE_TYPE, "SYNC");
		String encode = StringUtils.defaultIfBlank(adapterManager.getAdapterGroupVO(adptGrpName).getMessageEncode(),
				Charset.defaultCharset().name());
		String headerGroupName = httpProp.getProperty(HEADER_GROUP);
		String relayResponseHeaderKeys = httpProp.getProperty(RELAY_RESPONSE_HEADER_KEYS);
		String adptMsgType = adptVO.getAdapterGroupVO().getMessageType();

		Object dataObject = null;
		if (bodyBytes != null && bodyBytes.length > 0) {
			String dataStr = new String(bodyBytes, encode);
			if (MessageType.JSON.equals(adptMsgType)) {
				if (StringUtils.contains(request.getContentType(), "application/x-www-form-urlencoded")) {
					dataObject = convertQueryStringToJson(dataStr, encode);
				} else {
					dataObject = JSONValue.parse(dataStr);
				}
			} else if (MessageType.XML.equals(adptMsgType)) {
				if (StringUtils.contains(request.getContentType(), "application/x-www-form-urlencoded")) {
					dataObject = convertXmlDocument(String.format("<%s></%s>", TEMP_XML_ROOT, TEMP_XML_ROOT));
					for (String pair : dataStr.split("&")) {
						String[] keyValue = pair.split("=", 2);
						if (keyValue.length == 2) {
							Node paramNode = ((Document) dataObject)
									.createElement(URLDecoder.decode(keyValue[0], encode));
							paramNode.setTextContent(URLDecoder.decode(keyValue[1], encode));
							((Document) dataObject).appendChild(paramNode);
						}
					}
				} else {
					dataObject = convertXmlDocument(dataStr);
				}
			}
		}

		dataObject = assignRequestHeaders(dataObject, request, httpProp, adptMsgType, encode);
		dataObject = assignQueryString(dataObject, request, httpProp, adptMsgType, encode);
		dataObject = assignPathVariables(dataObject, request, adptMsgType, adptGrpName, adptName, prop, encode);

		String message = "";
		if (MessageType.JSON.equals(adptMsgType)) {
			if (dataObject != null) {
				message = ((JSONObject) dataObject).toJSONString();
			}
		} else if (MessageType.XML.equals(adptMsgType)) {
			message = documentToString((Document) dataObject, encode, true);
		}

		if (traceLevel >= 3) {
			HttpMemoryLogger.txlog(adptGrpName + adptName,
					"RECV " + "[" + message + "]" + CommonLib.getDumpMessage(message));
		}

		if (logger.isTrace()) {
			logger.debug("HttpAdapterServiceRest] RECV (" + adptGrpName + ") = [" + message + "]\n"
					+ CommonLib.getDumpMessage(message));
		}

		if (StringUtils.equals(adptMsgType, MessageType.JSON)) {
			response.setContentType(JSON_CONTENT_TYPE + "; charset=" + encode);
		} else if (StringUtils.equals(adptMsgType, MessageType.XML)) {
			response.setContentType(XML_CONTENT_TYPE + "; charset=" + encode);
		}

		// [해당 class 확장 시 해당메서드 구현]
		// message = (String) customizeBeforeService(adptGrpName, adptName, message,
		// prop, request);

		// 로컬 서비스 호출
		Object result = service(adptGrpName, adptName, message, prop, request, response);
		String responseData = "";
		if (result instanceof byte[]) {
			responseData = new String((byte[]) result, encode);
		} else if (result instanceof String) {
			responseData = (String) result;
		}

		if (logger.isTrace()) {
			logger.debug(
					"HttpAdapterServiceRest] result " + encode + " (" + adptGrpName + ") = [" + responseData + "]");
		}

		if (RESPONSE_TYPE_ASYNC.equals(responseType)) {
			return responseData;
		} else {
			logger.info("종료 >> encode = [" + encode + "]");

			Object responseObject = null;
			if (MessageType.JSON.equals(adptMsgType)) {
				responseObject = JSONValue.parse(responseData);
			} else if (MessageType.XML.equals(adptMsgType)) {
				responseObject = convertXmlDocument(responseData);
			}

			// HEADER_GROUP 하위 필드를 response Header에 세팅한다.
			HashMap<String, String> header = new HashMap<>();
			boolean redirect1 = assignRelayResponseHeaders(header, prop, relayResponseHeaderKeys);
			boolean redirect2 = assignHttpHeaders(header, responseObject, headerGroupName, encode);

			if (MessageType.XML.equals(adptMsgType) && responseObject != null) {
				Element rootElement = ((Document) responseObject).getDocumentElement();
				if (rootElement.getNodeName().equals(TEMP_XML_ROOT)) {
					responseObject = null;
				}
			}

			if (logger.isDebug()) {
				logger.debug("HttpAdapterServiceRest] response header field (" + adptGrpName + ") = ["
						+ header.toString() + "]");
			}

			if (redirect1 || redirect2) {
				response.setStatus(302);
				logger.debug("HttpAdapterServiceRest] set response status_code: 302");
			} else {
				String httpStatus = header.get(HttpClient5AdapterServiceSupport.HTTP_STATUS);
				if (StringUtils.isNotBlank(httpStatus)) {
					response.setStatus(Integer.parseInt(httpStatus));
					header.remove(HttpClient5AdapterServiceSupport.HTTP_STATUS);
				}
			}

			// response header 셋팅
			for (Map.Entry<String, String> entry : header.entrySet()) {
				response.setHeader(entry.getKey(), entry.getValue());
			}

			AdapterErrorCodeThreadLocal.setHeader(response);

			// [해당 class 확장 시 해당메서드 구현]
			// return customizeAfterService(adptGrpName, adptName, responseData, prop,
			// response);
			return getBodyString(responseObject, encode);
		}
	}

	@SuppressWarnings("unchecked")
	private Object assignRequestHeaders(Object dataObject, HttpServletRequest request, Properties adapterProp,
			String adptMsgType, String encode) throws Exception {
		String relayRequestHeaderKeys = adapterProp.getProperty(HEADER_KEYS);
		String headerGroupName = adapterProp.getProperty(HEADER_GROUP);
		if (StringUtils.isBlank(headerGroupName) || StringUtils.isBlank(relayRequestHeaderKeys)) {
			return dataObject;
		}

		if (MessageType.JSON.equals(adptMsgType)) {
			JSONObject headerJson = new JSONObject();
			if (StringUtils.equalsIgnoreCase(relayRequestHeaderKeys, "ALL")) {
				for (Enumeration<String> e = request.getHeaderNames(); e.hasMoreElements();) {
					String key = e.nextElement();
					String value = request.getHeader(key);
					if (StringUtils.equalsAnyIgnoreCase(key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
							|| StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
						continue;
					}
					if (StringUtils.isNotBlank(value)) {
						headerJson.put(key, value);
					}
				}
			} else {
				String[] relayKeyArr = org.springframework.util.StringUtils
						.tokenizeToStringArray(relayRequestHeaderKeys, ",");
				for (String key : relayKeyArr) {
					String headerValue = request.getHeader(key);
					if (StringUtils.isNotBlank(headerValue)) {
						headerJson.put(key, headerValue);
					}
				}
			}

			if (headerJson.size() > 0) {
				JSONObject jsonObject = (JSONObject) dataObject;
				if (jsonObject == null) {
					jsonObject = new JSONObject();
				}
				jsonObject.put(headerGroupName, headerJson);
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(100): {}", headerGroupName, headerJson.toJSONString());
				}
				return jsonObject;
			}
		} else if (MessageType.XML.equals(adptMsgType)) {
			Document doc = (Document) dataObject;
			if (doc == null) {
				doc = convertXmlDocument(String.format("<%s></%s>", TEMP_XML_ROOT, TEMP_XML_ROOT));
			}

			Node headerGroupNode = doc.createElement(headerGroupName);
			if (StringUtils.equalsIgnoreCase(relayRequestHeaderKeys, "ALL")) {
				for (Enumeration<String> e = request.getHeaderNames(); e.hasMoreElements();) {
					String key = e.nextElement();
					String value = request.getHeader(key);
					if (StringUtils.equalsAnyIgnoreCase(key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
							|| StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
						continue;
					}
					if (StringUtils.isNotBlank(value)) {
						Node headerNode = doc.createElement(key);
						headerNode.setTextContent(value);
						headerGroupNode.appendChild(headerNode);
					}
				}
			} else {
				String[] relayKeyArr = org.springframework.util.StringUtils
						.tokenizeToStringArray(relayRequestHeaderKeys, ",");
				for (String key : relayKeyArr) {
					String value = request.getHeader(key);
					if (StringUtils.isNotBlank(value)) {
						Node headerNode = doc.createElement(key);
						headerNode.setTextContent(value);
						headerGroupNode.appendChild(headerNode);
					}
				}
			}

			if (headerGroupNode.getChildNodes().getLength() > 0) {
				Element rootElement = doc.getDocumentElement();
				if (rootElement != null) {
					rootElement.appendChild(headerGroupNode);
				}
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(100): {}", headerGroupName, nodeToString(headerGroupNode, encode));
				}
				return doc;
			}
		}

		return dataObject;
	}

	@SuppressWarnings("unchecked")
	private Object assignQueryString(Object dataObject, HttpServletRequest request, Properties adapterProp,
			String adptMsgType, String encode) throws Exception {
		String queryStr = request.getQueryString();
		if (StringUtils.startsWith(queryStr, "?")) {
			queryStr = queryStr.substring(1);
		}

		if (StringUtils.isBlank(queryStr)) {
			return dataObject;
		}

		if (MessageType.JSON.equals(adptMsgType)) {
			JSONObject queryStringObject = convertQueryStringToJson(queryStr, encode);
			if (queryStringObject != null && queryStringObject.size() > 0) {
				JSONObject jsonObject = (JSONObject) dataObject;
				if (jsonObject == null) {
					jsonObject = new JSONObject();
				}
				jsonObject.put(QUERY_PARAM, queryStringObject);
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(100): {}", QUERY_PARAM, queryStringObject.toJSONString());
				}
				return jsonObject;
			}
		} else if (MessageType.XML.equals(adptMsgType)) {
			Document doc = (Document) dataObject;
			if (doc == null) {
				doc = convertXmlDocument(String.format("<%s></%s>", TEMP_XML_ROOT, TEMP_XML_ROOT));
			}

			Node queryGroupNode = doc.createElement(QUERY_PARAM);
			for (String pair : queryStr.split("&")) {
				String[] keyValue = pair.split("=", 2);
				if (keyValue.length == 2) {
					Node paramNode = doc.createElement(URLDecoder.decode(keyValue[0], encode));
					paramNode.setTextContent(URLDecoder.decode(keyValue[1], encode));
					queryGroupNode.appendChild(paramNode);
				}
			}

			if (queryGroupNode.getChildNodes().getLength() > 0) {
				Element rootElement = doc.getDocumentElement();
				if (rootElement != null) {
					rootElement.appendChild(queryGroupNode);
				}
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(100): {}", QUERY_PARAM, nodeToString(queryGroupNode, encode));
				}
				return doc;
			}
		}

		return dataObject;
	}

	@SuppressWarnings("unchecked")
	private Object assignPathVariables(Object dataObject, HttpServletRequest request, String adptMsgType,
			String adptGrpName, String adptName, Properties prop, String encode) throws Exception {
		Map<String, String> pathVarMap = getPathVariablesMap(request, adptGrpName, adptName, null, prop);
		if (pathVarMap == null || pathVarMap.size() == 0) {
			return dataObject;
		}

		if (MessageType.JSON.equals(adptMsgType)) {
			JSONObject jsonObject = (JSONObject) dataObject;
			if (jsonObject == null) {
				jsonObject = new JSONObject();
			}
			JSONObject pathObject = new JSONObject();
			for (Map.Entry<String, String> entry : pathVarMap.entrySet()) {
				pathObject.put(entry.getKey(), entry.getValue());
			}
			jsonObject.put(PATH_VAR, pathObject);
			if (logger.isDebugEnabled()) {
				logger.debug("- {}(100): {}", PATH_VAR, pathObject.toJSONString());
			}
			return jsonObject;
		} else if (MessageType.XML.equals(adptMsgType)) {
			Document doc = (Document) dataObject;
			if (doc == null) {
				doc = convertXmlDocument(String.format("<%s></%s>", TEMP_XML_ROOT, TEMP_XML_ROOT));
			}

			Node pathGroupNode = doc.createElement(PATH_VAR);
			for (Map.Entry<String, String> entry : pathVarMap.entrySet()) {
				Node pathNode = doc.createElement(entry.getKey());
				pathNode.setTextContent(entry.getValue());
				pathGroupNode.appendChild(pathNode);
			}

			if (pathGroupNode.getChildNodes().getLength() > 0) {
				Element rootElement = doc.getDocumentElement();
				if (rootElement != null) {
					rootElement.appendChild(pathGroupNode);
				}
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(100): {}", PATH_VAR, nodeToString(pathGroupNode, encode));
				}
			}
		}

		return dataObject;
	}

	private Map<String, String> getPathVariablesMap(HttpServletRequest request, String adptGrpName, String adptName,
			Object requestBytes, Properties prop) {
		Map<String, String> returnMap = null;
		try {
			String actionName = prop.getProperty(Processor.REQUEST_ACTION);
			RequestAction action = ActionFactory.createAction(actionName);
			action.setAdapterInfo(adptGrpName, adptName, prop);
			String[] keys = action.perform(requestBytes);
			String requestPath = keys[0];

			// PathVariable 지원 추가
			String ruledPath = StandardMessageUtil.getMatchedKey(requestPath, actionName);
			if (StringUtils.isNotBlank(ruledPath)) {
				prop.put(HttpAdapterServiceSupport.PROPERTIES_NAME_SERVICE_KEY, ruledPath);
			}

			if (!StringUtils.equals(requestPath, ruledPath) && StringUtils.contains(ruledPath, "{")) {
				Map<String, String> variablesMap = new AntPathMatcher().extractUriTemplateVariables(ruledPath,
						requestPath);
				if (variablesMap != null && variablesMap.size() > 0) {
					returnMap = new HashMap<>();
					for (String key : variablesMap.keySet()) {
						if (StringUtils.equalsIgnoreCase(key, "method")) {
							continue;
						}
						returnMap.put(key, variablesMap.get(key));
					}
				}
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
		}

		return returnMap;
	}

	@SuppressWarnings("unchecked")
	public static JSONObject convertQueryStringToJson(String queryStr, String encode)
			throws UnsupportedEncodingException {
		if (StringUtils.startsWith(queryStr, "?")) {
			queryStr = queryStr.substring(1);
		}

		if (StringUtils.isBlank(queryStr)) {
			return null;
		}

		JSONObject queryObject = new JSONObject();
		for (String pair : queryStr.split("&")) {
			String[] keyValue = pair.split("=", 2);
			if (keyValue.length == 2) {
				String key = URLDecoder.decode(keyValue[0], encode);
				String value = URLDecoder.decode(keyValue[1], encode);
				Object existing = queryObject.get(key);
				if (existing == null) {
					queryObject.put(key, value);
				} else if (existing instanceof JSONArray) {
					((JSONArray) existing).add(value);
				} else {
					JSONArray arr = new JSONArray();
					arr.add(existing);
					arr.add(value);
					queryObject.put(key, arr);
				}
			}
		}
		return queryObject;
	}

	public static String getBodyString(Object dataObject, String encode) throws TransformerException {
		if (dataObject == null) {
			return "";
		}

		if (dataObject instanceof JSONObject) {
			return dataObject.toString();
		} else if (dataObject instanceof Document) {
			return documentToString((Document) dataObject, encode, false);
		} else {
			return dataObject.toString();
		}
	}

	public static Document convertXmlDocument(String message) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		if (StringUtils.isBlank(message)) {
			// return builder.newDocument();
			return null;
		} else {
			InputSource is = new InputSource(new StringReader(message));
			return builder.parse(is);
		}
	}

	public static String documentToString(Document doc, String encode, boolean omitXmlDeclaration)
			throws TransformerException {
		if (doc == null) {
			return "";
		}

		TransformerFactory tf = TransformerFactory.newInstance();
		Transformer transformer = tf.newTransformer();

		// 출력 옵션 설정
		transformer.setOutputProperty(OutputKeys.ENCODING, encode); // 인코딩
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, omitXmlDeclaration ? "yes" : "no"); // XML 선언 생략

		StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(doc), new StreamResult(writer));

		return writer.toString();
	}

	public static String nodeToString(Node node, String encode) throws TransformerException {
		if (node == null) {
			return "";
		}

		TransformerFactory tf = TransformerFactory.newInstance();
		Transformer transformer = tf.newTransformer();

		// 출력 옵션 설정
		transformer.setOutputProperty(OutputKeys.ENCODING, encode); // 인코딩

		StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(node), new StreamResult(writer));

		return writer.toString();
	}

	/**
	 * adapter property의 HEADER_GROUP으로 정의된 (MFE_HEADER) 그룹의 하위 필드를 http Header에
	 * 세팅한다.
	 * 
	 * @param header
	 * @param object
	 * @throws Exception
	 */
	private boolean assignHttpHeaders(HashMap<String, String> header, Object msg, String headerGroupName, String encode)
			throws Exception {
		boolean redirect = false;

		if (msg == null || StringUtils.isBlank(headerGroupName)) {
			return false;
		}

		if (msg instanceof JSONObject) {
			JSONObject headerObject = (JSONObject) ((JSONObject) msg).get(headerGroupName);

			if (headerObject == null) {
				return false;
			}

			if (logger.isDebugEnabled()) {
				logger.debug("- {}(400): {}", headerGroupName, headerObject.toJSONString());
			}

			for (Object key : headerObject.keySet()) {

				Object obj = headerObject.get(key);
				if ((obj instanceof JSONObject) || (obj instanceof JSONArray)) {
					continue;
				}

				if (StringUtils.equalsAnyIgnoreCase((String) key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
						|| StringUtils.equalsIgnoreCase((String) key, HttpHeaders.CONTENT_LENGTH)) {
					continue;
				}

				header.put((String) key, (String) obj);

				if (StringUtils.equalsIgnoreCase((String) key, "Location")) {
					redirect = true;
				}
			}

			((JSONObject) msg).remove(headerGroupName);
		} else if (msg instanceof Document) {
			XPath xpath = XPathFactory.newInstance().newXPath();

			// root 밑에서 찾음(2 depth 에서)
			Node headerGroupNode = (Node) xpath.evaluate("/*/" + headerGroupName, (Document) msg, XPathConstants.NODE);
			if (headerGroupNode != null) {
				if (logger.isDebugEnabled()) {
					logger.debug("- {}(400): {}", headerGroupName, nodeToString(headerGroupNode, encode));
				}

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

						header.put(key, value);

						if (StringUtils.equalsIgnoreCase(key, "Location")) {
							redirect = true;
						}
					}

					headerGroupNode.getParentNode().removeChild(headerGroupNode);
				}
			}
		}

		return redirect;
	}

	/**
	 * 아웃바운드에서 전달된 응답 헤더 중 인바운드 응답헤더에 전달한다(HEADER_GROUP 과는 무관)
	 * 
	 * @param header
	 * @param prop
	 * @param relayResponseHeaderKeys
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private boolean assignRelayResponseHeaders(HashMap<String, String> header, Properties prop,
			String relayResponseHeaderKeys) {
		Map<String, Object> outboundPropertyMap = (Map<String, Object>) prop.get(OUTBOUND_PROPERTY_MAP);
		if (outboundPropertyMap == null) {
			return false;
		}

		String httpStatus = (String) outboundPropertyMap.get(HttpClient5AdapterServiceSupport.HTTP_STATUS);
		Properties headerProp = (Properties) outboundPropertyMap.get(OUTBOUND_RESPONSE_HEADERS);
		if (headerProp == null && StringUtils.isBlank(httpStatus)) {
			return false;
		}

		header.put(HttpClient5AdapterServiceSupport.HTTP_STATUS, httpStatus);

		if (StringUtils.isBlank(relayResponseHeaderKeys)) {
			return false;
		}

		boolean redirect = false;

		if (StringUtils.equalsIgnoreCase(relayResponseHeaderKeys, "ALL")) {
			for (Entry<Object, Object> e : headerProp.entrySet()) {
				String key = (String) e.getKey();
				if (StringUtils.equalsAnyIgnoreCase((String) key, HttpAdapterServiceBypass.HOP_BY_HOP_HEADERS)
						|| StringUtils.equalsIgnoreCase((String) key, HttpHeaders.CONTENT_LENGTH)) {
					continue;
				}

				header.put((String) key, (String) e.getValue());

				if (StringUtils.equalsIgnoreCase((String) key, "Location")) {
					redirect = true;
				}
			}
		} else {
			String[] relayKeyArr = org.springframework.util.StringUtils.tokenizeToStringArray(relayResponseHeaderKeys,
					",");
			for (String key : relayKeyArr) {
				String headerValue = headerProp.getProperty(key);
				if (StringUtils.isNotBlank(headerValue)) {
					header.put(key, headerValue);

					if (StringUtils.equalsIgnoreCase(key, "Location")) {
						redirect = true;
					}
				}
			}
		}

		return redirect;
	}
}
