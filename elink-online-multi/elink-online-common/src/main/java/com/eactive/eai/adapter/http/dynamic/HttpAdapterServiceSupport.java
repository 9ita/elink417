package com.eactive.eai.adapter.http.dynamic;

import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.mina.common.ByteBuffer;
import org.json.simple.JSONObject;
import org.springframework.http.HttpStatus;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.Keys;
import com.eactive.eai.adapter.RequestDispatcher;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.HttpStatusException;
import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterFilterFactory;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterRequestFilter;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterResponseFilter;
import com.eactive.eai.adapter.http.dynamic.filter.JwtAuthException;
import com.eactive.eai.adapter.http.dynamic.impl.HttpAdapterServiceRest;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.logger.EAILogSender;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.common.util.InboundErrorLogger;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.common.util.TranLogUtil;
import com.eactive.eai.common.util.UUIDGenerator;
import com.eactive.eai.env.ElinkConfig;
import com.eactive.eai.inbound.processor.Processor;

public abstract class HttpAdapterServiceSupport implements HttpAdapterService, HttpAdapterServiceKey {
	public static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	protected long slowTranTime = 2000L;
	public static final String PROP_GROUP_API_GATEWAY = "ApiGateway";
	public static final String PROP_HEADER_NAME_CLIENT_ID = "http.headerName.clientId";
	public static String HEADER_NAME_CLIENT_ID = null;
	public static final String PROPERTIES_NAME_CLIENT_ID = "clientId";
	public static final String PROPERTIES_NAME_SERVICE_KEY = "bizServiceKeyName";
	protected boolean logNewBody = false;

	public Object service(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		initTransactionProperties(request, prop);
		Object obj = RequestDispatcher.getRequestDispatcher(adptGrpName).handle(adptName, message, prop);
		if (obj == null) {
			return null;
		} else if (obj instanceof byte[]) {
			return (byte[]) obj;
		} else if (obj instanceof String) {
			return (String) obj;
		} else {
			throw new Exception("RECEAIAHA001");
		}
	}

	public void initTransactionProperties(HttpServletRequest request, Properties prop) {
		try {
			if (HEADER_NAME_CLIENT_ID == null) {
				HEADER_NAME_CLIENT_ID = PropManager.getInstance().getProperty(PROP_GROUP_API_GATEWAY,
						PROP_HEADER_NAME_CLIENT_ID, "x-elink-client-id");
			}

			if (StringUtils.isBlank(prop.getProperty(PROPERTIES_NAME_CLIENT_ID))) {
				String clientId = request.getHeader(HEADER_NAME_CLIENT_ID);
				if (StringUtils.isNotBlank(clientId)) {
					prop.put(PROPERTIES_NAME_CLIENT_ID, clientId);
				}
			}

			if (StringUtils.isBlank(prop.getProperty(HttpClientAdapterServiceKey.TRANSACTION_ID))) {
				String transactionId = request.getHeader(HttpClientAdapterServiceKey.TRANSACTION_ID);
				if (StringUtils.isNotBlank(transactionId)) {
					prop.put(HttpClientAdapterServiceKey.TRANSACTION_ID, transactionId);
				}
			}

			if (StringUtils.isBlank(prop.getProperty(HttpClientAdapterServiceKey.INSTANCE_ID))) {
				String instanceId = request.getHeader(HttpClientAdapterServiceKey.INSTANCE_ID);
				if (StringUtils.isNotBlank(instanceId)) {
					prop.put(HttpClientAdapterServiceKey.INSTANCE_ID, instanceId);
				}
			}
		} catch (Exception e) {
		}
	}

	public void resetResponseContentLength(HttpServletResponse response, Object result, String encode)
			throws UnsupportedEncodingException {
		if (response.getHeader(HttpHeaders.CONTENT_LENGTH) == null) {
			return;
		}

		if (result == null) {
			response.setHeader(HttpHeaders.CONTENT_LENGTH, "0");
		} else if (result instanceof byte[]) {
			response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(((byte[]) result).length));
		} else if (result instanceof String) {
			response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(((String) result).getBytes(encode).length));
		}
	}

	@Override
	public void service(String adptGrpName, String adptName, HttpServletRequest request, HttpServletResponse response) {
		AdapterManager adapterManager = AdapterManager.getInstance();
		AdapterPropManager adapterPropManager = AdapterPropManager.getInstance();
		Properties adapterProp = null;
		Properties prop = new Properties();
		String messageType = null;
		String encode = null;
		String responseType = null;
		String errorResponseFormat = null;
		int traceLevel = 0;
		initTransactionProperties(request, prop);

		try {
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			AdapterGroupVO adapterGroupVO = adapterManager.getAdapterGroupVO(adptGrpName);
			AdapterVO adapterVo = adapterManager.getAdapterVO(adptGrpName, adptName);
			if (adapterVo == null) {
				throw new Exception("Adapter not found error: " + adptName);
			}
			adapterProp = adapterPropManager.getProperties(adapterVo.getPropGroupName());
			initRestProperties(request, adapterVo, adapterProp, prop);

			byte[] bodyBytes = null;
			if (request.getHeader(HttpHeaders.CONTENT_LENGTH) != null
					|| request.getHeader(HttpHeaders.TRANSFER_ENCODING) != null) {
				ServletInputStream sis = request.getInputStream();
				ByteBuffer bb = ByteBuffer.allocate(1024).setAutoExpand(true);
				int i = 0;
				byte[] cbuf = new byte[1024];
				while ((i = sis.read(cbuf, 0, 1024)) != -1) {
					if (i == 1024) {
						bb.put(cbuf);
					} else {
						byte[] tail = new byte[i];
						System.arraycopy(cbuf, 0, tail, 0, i);
						bb.put(tail);
					}
				}
				bodyBytes = new byte[bb.position()];
				bb.position(0);
				bb.get(bodyBytes);
				try {
					bb.release();
				} catch (Exception e) {
				}

				if (traceLevel >= 3) {
					HttpMemoryLogger.txlog(adptGrpName + adptName, "RECV " + CommonLib.getDumpMessage(bodyBytes));
				}
			}

			messageType = adapterGroupVO.getMessageType();
			encode = StringUtils.defaultIfBlank(adapterGroupVO.getMessageEncode(), Charset.defaultCharset().name());
			prop.put(Keys.CHARSET_KEY_IN, encode);
			responseType = adapterProp.getProperty(RESPONSE_TYPE, "SYNC");
			errorResponseFormat = adapterProp.getProperty(ERROR_RESPONSE_FORMAT);
			traceLevel = NumberUtils.toInt(adapterProp.getProperty(TRACE_LEVEL), 0);

			// request filter(beforeLogging=true)
			bodyBytes = doRequestFilters(adapterVo, adapterProp, bodyBytes, prop, request, response, true);

			// 100 logging
			if (TranLogUtil.requiredLoggingByProperty()) {
				assignRequestLoggingData(bodyBytes, encode, request, prop);
			}

			// request filter(beforeLogging=false)
			bodyBytes = doRequestFilters(adapterVo, adapterProp, bodyBytes, prop, request, response, false);

			// 본로직 호출
			Object result = serviceMain(adptGrpName, adptName, request, response, bodyBytes, prop);

			// response filter(beforeLogging=true)
			result = doResponseFilters(adapterVo, adapterProp, result, prop, request, response, true);

			// 400 logging
			EAIMessage resEaiMsg = (EAIMessage) prop.get("EAI_MESSAGE_FOR_LOGGING");
			if (resEaiMsg != null) {
				writeResponseLog(result, encode, resEaiMsg, request, response, adptGrpName);
			}

			// response filter(beforeLogging=false)
			result = doResponseFilters(adapterVo, adapterProp, result, prop, request, response, false);

			stopWatch.stop();

			if (RESPONSE_TYPE_ASYNC.equals(responseType)) {
				if (stopWatch.getTime() > slowTranTime) {
					if (logger.isWarn()) {
//            			logger.warn("HttpAdapterServiceSupport] lazy async response time = " + stopWatch.toString() + ", message = "+new String(requestBytes, encode));
					}
				}

				if (result == null) {
					result = ElinkConfig.getAsyncDummyDataForAdapterGroup(adptGrpName);
				}
			}

			response.setCharacterEncoding(encode);
			resetResponseContentLength(response, result, encode);
			if (result instanceof byte[]) {
				OutputStream os = response.getOutputStream();
				try {
					os.write((byte[]) result);
					os.flush();
				} finally {
					os.close();
				}
			} else if (result instanceof String) {
				response.getWriter().print((String) result);
			}

			if (traceLevel >= 3) {
				HttpMemoryLogger.txlog(adptGrpName + adptName, "SEND " + CommonLib.getDumpMessage(result));
			}
		} catch (HttpStatusException e) {
			if (traceLevel >= 3) {
				HttpMemoryLogger.error(adptGrpName + adptName, e.toString(), e);
			}
			logger.warn("HttpAdapterServiceSupport] " + adptGrpName + "-" + adptName + ">>" + e.getMessage());
			response.setStatus(e.getStatus());
			response.setCharacterEncoding(encode);
			try {
				String errorMsg = MessageUtil.makeErrorMessageByMessageType(messageType, encode, e.getCode(),
						e.getMessage(), errorResponseFormat);
				response.getWriter().println(errorMsg);
			} catch (Exception ex) {
				// IGNORE
			}
		} catch (JwtAuthException e) {
			if (traceLevel >= 3) {
				HttpMemoryLogger.error(adptGrpName + adptName, e.toString(), e);
			}
			logger.error("HttpAdapterServiceSupport] " + adptGrpName + "-" + adptName + ">>" + e.getMessage(), e);
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setCharacterEncoding(encode);
			try {
				String errorMsg = MessageUtil.makeErrorMessageByMessageType(messageType, encode, e.getCode(),
						e.getMessage(), errorResponseFormat);
				response.getWriter().println(errorMsg);
			} catch (Exception ex) {
				// IGNORE
			}
		} catch (Exception e) {
			if (traceLevel >= 3) {
				HttpMemoryLogger.error(adptGrpName + adptName, e.toString(), e);
			}
			logger.error("HttpAdapterServiceSupport] " + adptGrpName + "-" + adptName + ">>" + e.getMessage(), e);
			response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setCharacterEncoding(encode);
			try {
				response.getWriter().println(e.getMessage());
				String errCode = ExceptionUtil.getErrorCode(e, "RECEAIAHA003");
				throw new Exception(errCode);
			} catch (Exception ex) {
				// IGNORE
				logger.warn("HttpAdapterServiceSupport] " + adptGrpName + "-" + adptName + ">>" + e.getMessage(), e);
			}
		}
	}

	private void initRestProperties(HttpServletRequest request, AdapterVO adapterVo, Properties adapterProp,
			Properties prop) {
		prop.put(INBOUND_METHOD, request.getMethod());
		prop.put(INBOUND_URI, request.getRequestURI());
		prop.put(INBOUND_QUERY_STRING, StringUtils.defaultString(request.getQueryString()));
		prop.put(INBOUND_HEADER, getHeaders(request));
		if (StringUtils.equals(adapterVo.getAdapterGroupVO().getType(), Keys.TYPE_REST)
				|| StringUtils.equals(adapterVo.getAdapterGroupVO().getType(), Keys.TYPE_HTTP_CUSTOM)) {
			// /api/v1/public/getUserInfo.svc
			String extUrl = StringUtils.removeStart(request.getRequestURI(), request.getContextPath());
			prop.put(INBOUND_EXTURI, extUrl);
		} else {
			prop.put(INBOUND_EXTURI, getExtUri(request));
		}
		if (StringUtils.isNotBlank(adapterVo.getAdapterGroupVO().getRefClass())) {
			prop.put(Processor.REQUEST_ACTION, adapterVo.getAdapterGroupVO().getRefClass());
		}
		prop.put(API_PATH, adapterProp.getProperty(API_PATH, ""));
		prop.put(HttpAdapterServiceRest.PROPERTIES_NAME_HTTP_REQUEST_METHOD, request.getMethod());
		prop.put(ALLOW_IP, adapterProp.getProperty(ALLOW_IP, ""));
	}

	/**
	 * request header 를 hashmap으로 조립
	 * 
	 * @param request
	 * @return
	 */
	private Properties getHeaders(HttpServletRequest request) {
		Properties prop = new Properties();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = headerNames.nextElement();
			String value = request.getHeader(key);
			prop.setProperty(key, value);
		}

		return prop;
	}

	/**
	 * 어댑터 명 이후의 URI값을 가져온다.
	 * 
	 * @param request
	 * @return
	 */
	private String getExtUri(HttpServletRequest request) {
		String orgUri = request.getRequestURI().replaceAll(request.getContextPath(), "");
		String uri = getExtUri(orgUri, 3);
		if (uri != null && uri.trim().length() > 0) {
			return "/" + uri;
		} else {
			return "";
		}
	}

	private static String getExtUri(String url, int length) {
		String[] urls = url.split("/");
		List<String> newUrls = new ArrayList<>();
		Collections.addAll(newUrls, urls);
		return StringUtils.join(newUrls.subList(length, urls.length).toArray(), "/");
	}

	private byte[] doRequestFilters(AdapterVO adapterVo, Properties adapterProp, byte[] bodyBytes, Properties prop,
			HttpServletRequest request, HttpServletResponse response, boolean beforeLogging) throws Exception {
		String errCode = "RECEAIFLT001";
		String errMsg = "";
		try {
			if (beforeLogging) {
				String allowIp = prop.getProperty(ALLOW_IP);
				if (StringUtils.isNotBlank(allowIp)) {
					HttpAdapterRequestFilter adapterFilter = HttpAdapterFilterFactory.createRequestFilter(
							"com.eactive.eai.adapter.http.dynamic.filter.AdapterAllowIPListRequestFilter");
					if (adapterFilter != null) {
						bodyBytes = adapterFilter.doRequestFilter(adapterVo, adapterProp, bodyBytes, prop, request,
								response);
					}
				}
			}

			String requestFiltersStr = adapterProp.getProperty(ADAPTER_REQUEST_FILTERS);
			if (StringUtils.isBlank(requestFiltersStr)) {
				return bodyBytes;
			}

			String[] requestFilters = StringUtils.split(requestFiltersStr, ",");
			for (String filterName : requestFilters) {
				if (StringUtils.isBlank(filterName)) {
					continue;
				}

				HttpAdapterRequestFilter requestFilter = HttpAdapterFilterFactory
						.createRequestFilter(filterName.trim());
				if (requestFilter != null) {
					if (requestFilter.beforeRequestLogging() == beforeLogging) {
						bodyBytes = requestFilter.doRequestFilter(adapterVo, adapterProp, bodyBytes, prop, request,
								response);
					}
				} else {
					throw new Exception("Failed get Filter Class: " + filterName);
				}
			}
			return bodyBytes;
		} catch (JwtAuthException jae) {
			errCode = jae.getCode();
			errMsg = jae.getMessage();
			throw jae;
		} catch (HttpStatusException hse) {
			errCode = hse.getCode();
			errMsg = hse.getMessage();
			throw hse;
		} catch (Exception e) {
			errMsg = e.getMessage();
			throw e;
		} finally {
			String serverName = EAIServerManager.getInstance().getLocalServerName();
			String uuid = StringUtils.left(serverName, 2) + StringUtils.right(serverName, 2) + UUIDGenerator.getUUID();
			InboundErrorLogger.error(uuid, adapterVo.getAdapterGroupName(), adapterVo.getName(), errCode, errMsg,
					System.currentTimeMillis(), serverName, "ND", bodyBytes);
		}
	}

	private Object doResponseFilters(AdapterVO adapterVo, Properties adapterProp, Object result, Properties prop,
			HttpServletRequest request, HttpServletResponse response, boolean beforeLogging) throws Exception {
		String responseFiltersStr = adapterProp.getProperty(ADAPTER_RESPONSE_FILTERS);
		if (StringUtils.isBlank(responseFiltersStr)) {
			return result;
		}

		String[] responseFilters = StringUtils.split(responseFiltersStr, ",");
		for (String filterName : responseFilters) {
			if (StringUtils.isBlank(filterName)) {
				continue;
			}

			HttpAdapterResponseFilter responseFilter = HttpAdapterFilterFactory.createResponseFilter(filterName.trim());
			if (responseFilter != null) {
				if (responseFilter.beforeResponseLogging() == beforeLogging) {
					result = responseFilter.doResponseFilter(adapterVo, adapterProp, result, prop, request, response);
				}
			} else {
				throw new Exception("Failed get Filter Class: " + filterName);
			}
		}
		return result;
	}

	@SuppressWarnings("unchecked")
	public void writeResponseLog(Object result, String encode, EAIMessage resEaiMsg, HttpServletRequest request,
			HttpServletResponse response, String adapterGroupName) {
		try {
			Properties resLoggingProp = new Properties();
			if (TranLogUtil.requiredLogging(resEaiMsg)) {
				resLoggingProp.put(Processor.ADAPTER_GROUP_NAME, adapterGroupName);

				// body
				if (TranLogUtil.requiredBodyLogging()) {
					if (TranLogUtil.isFileResponse(response.getContentType(),
							response.getHeader(HttpHeaders.CONTENT_DISPOSITION))) {
						resLoggingProp.setProperty("LOGGING_HTTP_BODY", "Skip Binary Datas..");
						resLoggingProp.setProperty(HttpHeaders.CONTENT_TYPE, response.getContentType());
					} else {
						if (logNewBody) {
							try {
								if (result != null) {
									if (result instanceof String) {
										resLoggingProp.setProperty("LOGGING_HTTP_BODY", (String) result);
									} else if (result instanceof byte[]) {
										resLoggingProp.setProperty("LOGGING_HTTP_BODY",
												new String((byte[]) result, encode));
									} else {
										resLoggingProp.setProperty("LOGGING_HTTP_BODY", result.toString());
									}
								} else {
									resLoggingProp.setProperty("LOGGING_HTTP_BODY", "");
								}
							} catch (Exception e) {
								logger.error("Read response body error: " + e.getMessage());
							}
						}
					}
				} else {
					resLoggingProp.setProperty("LOGGING_HTTP_BODY", "");
				}

				// http meta
				try {
					JSONObject httpInfo = new JSONObject();
					httpInfo.put("Method", request.getMethod());
					String uri = request.getRequestURI();
					String query = request.getQueryString();
					if (query != null) {
						uri += "?" + query;
					}
					httpInfo.put("Url", uri);
					httpInfo.put("Status", String.valueOf(response.getStatus()));

					JSONObject headerInfo = new JSONObject();
					Collection<String> headerNames = response.getHeaderNames();
					if (headerNames != null) {
						Map<String, List<String>> headerMap = new HashMap<>();
						for (String headerName : headerNames) {
							Collection<String> headerValues = response.getHeaders(headerName);
							headerMap.computeIfAbsent(headerName, k -> new ArrayList<>()).addAll(headerValues);
						}
						headerMap.forEach((key, valueList) -> headerInfo.put(key, valueList));
					}

					httpInfo.put("Headers", headerInfo);

					resLoggingProp.setProperty("LOGGING_HTTP_META", httpInfo.toJSONString());
				} catch (Exception e) {
					logger.error("Read response http-meta error: " + e.getMessage());
				}
			}

			// send log
			EAILogSender.send(resEaiMsg, resLoggingProp);
		} catch (Exception e) {
			String rspErrorCode = "RECEAIIRP100";
			logger.error(ExceptionUtil.make(e, rspErrorCode, new String[] { resEaiMsg.getEAISvcCd() }));
		}
	}

	@SuppressWarnings("unchecked")
	public void assignRequestLoggingData(Object bodyObj, String encode, HttpServletRequest request, Properties prop) {
		// body
		if (TranLogUtil.requiredBodyLogging()) {
			if (TranLogUtil.isFileRequest(request.getHeader(HttpHeaders.CONTENT_TYPE))) {
				prop.setProperty("LOGGING_HTTP_BODY", "Skip Binary Datas..");
				prop.setProperty(HttpHeaders.CONTENT_TYPE, request.getHeader(HttpHeaders.CONTENT_TYPE));
			} else {
				if (logNewBody) {
					if (bodyObj instanceof byte[]) {
						try {
							prop.setProperty("LOGGING_HTTP_BODY", new String((byte[]) bodyObj, encode));
						} catch (UnsupportedEncodingException e) {
							prop.setProperty("LOGGING_HTTP_BODY", new String((byte[]) bodyObj));
							logger.error("error: " + e.getMessage());
						}
					} else if (bodyObj instanceof String) {
						prop.setProperty("LOGGING_HTTP_BODY", (String) bodyObj);
					} else {
						prop.setProperty("LOGGING_HTTP_BODY", "");
					}
				}
			}
		} else {
			prop.setProperty("LOGGING_HTTP_BODY", "");
		}

		// http meta
		try {
			JSONObject httpInfo = new JSONObject();
			httpInfo.put("Method", request.getMethod());

			String uri = request.getRequestURI();
			String query = request.getQueryString();
			if (query != null) {
				uri += "?" + query;
			}
			httpInfo.put("Url", uri);

			JSONObject headerInfo = new JSONObject();
			Enumeration<String> headerNames = request.getHeaderNames();
			if (headerNames != null) {
				Map<String, List<String>> headerMap = new HashMap<>();
				while (headerNames.hasMoreElements()) {
					String headerName = headerNames.nextElement();
					Enumeration<String> headerValues = request.getHeaders(headerName);
					List<String> values = new ArrayList<>();
					while (headerValues.hasMoreElements()) {
						values.add(headerValues.nextElement());
					}
					headerMap.put(headerName, values);
				}
				headerMap.forEach((key, valueList) -> headerInfo.put(key, valueList));
			}

			httpInfo.put("Headers", headerInfo);

			prop.setProperty("LOGGING_HTTP_META", httpInfo.toJSONString());
		} catch (Exception e) {
			logger.error("Read request http-meta error: " + e.getMessage());
		}
	}

	@Override
	public Object serviceMain(String adptGrpName, String adptName, HttpServletRequest request,
			HttpServletResponse response, byte[] bodyBytes, Properties prop) throws Exception {
		// 구현클래스에서 작성
		// 어댑터 성격에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
		logger.error("You must implement this method(serviceMain()) in your adapter class.");
		throw new Exception("No have service method(serviceMain())");
	}

	@Override
	public Object customizeBeforeService(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request) throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
		return message;
	}

	@Override
	public Object customizeAfterService(String adptGrpName, String adptName, Object responseMsg, Properties prop,
			HttpServletResponse response) throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
		return responseMsg;
	}
}
