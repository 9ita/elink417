package com.eactive.eai.adapter.http.client;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.common.util.Logger;
import org.apache.commons.lang3.StringUtils;

public class HttpClientAdapterServiceFactory {
	private static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	private static ConcurrentHashMap<String, HttpClientAdapterService> adapters = new ConcurrentHashMap<>();
	private static ConcurrentHashMap<String, String> adapterClass = new ConcurrentHashMap<>();

	private HttpClientAdapterServiceFactory() {
		super();
	}

	public static HttpClientAdapterService getHttpClientService(AdapterVO info) throws Exception {
		String adapterName = info.getName();
		AdapterPropManager manager = AdapterPropManager.getInstance();
		Properties outboundProp = manager.getProperties(info.getPropGroupName());
		String className = outboundProp.getProperty(HttpClientAdapterServiceKey.HTTP_TYPE);
		
		String classNameSuffix = outboundProp.getProperty(HttpClientAdapterServiceKey.HTTP_TYPE_SUFFIX);
		if (StringUtils.isNotBlank(classNameSuffix)) {
			className += classNameSuffix.trim();
		}
		
		HttpClientAdapterService service = null;
		if (adapters.containsKey(adapterName)) {
			service = adapters.get(adapterName);
			if (className.equals(adapterClass.get(adapterName))) {
				return service;
			}
			else {
				service.close();
				service = null;
			}
		}
		return service;
	}
	public static HttpClientAdapterService createFactory(AdapterVO info) throws Exception {
		AdapterPropManager manager = AdapterPropManager.getInstance();
		Properties outboundProp = manager.getProperties(info.getPropGroupName());
		String className = outboundProp.getProperty(HttpClientAdapterServiceKey.HTTP_TYPE);
		
		String classNameSuffix = outboundProp.getProperty(HttpClientAdapterServiceKey.HTTP_TYPE_SUFFIX);
		if (StringUtils.isNotBlank(classNameSuffix)) {
			className += classNameSuffix.trim();
		}
		
		//Context type 과 Properties type 분기
		if (className.contains("HttpClient5")){
			return createFactoryForContext(className, info);
		}else{
			return createFactoryForProperties(className, info.getAdapterGroupName(), info.getName());
		}
	}
	private static HttpClientAdapterService createFactoryForContext(String className, AdapterVO info) throws Exception {
		String adapterName = info.getName();
		HttpClientAdapterService service = null;
//		if (adapters.containsKey(adapterName)) {
//			service = adapters.get(adapterName);
//			if (className.equals(adapterClass.get(adapterName))) {
//				return service;
//			}
//			else {
//				service.close();
//				service = null;
//			}
//		}
		try {
			Class cl = Class.forName(className);
			service = (HttpClientAdapterService) cl.newInstance();

			service.init(createContext(info));
			if (service != null) {
				adapters.put(adapterName, service);
				adapterClass.put(adapterName, className);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpClientAdapterService. : {}, adatperName : {}", className, adapterName, e);
			throw e;
		}
		return service;
	}
	private static HttpClientAdapterService createFactoryForProperties(String className, String adapterGroupName, String adapterName) throws Exception {
		HttpClientAdapterService service = null;
//		if (adapters.containsKey(adapterName)) {
//			service = adapters.get(adapterName);
//			if (className.equals(adapterClass.get(adapterName))) {
//				return service;
//			}
//			else {
//				service.close();
//				service = null;
//			}
//		}

		try {
			Class cl = Class.forName(className);
			service = (HttpClientAdapterService) cl.newInstance();

			int maxTotalConnections = HttpClientAdapterServiceKey.DEFAULT_MAX_TOTAL_CONNECTIONS;
			int maxHostConnections = HttpClientAdapterServiceKey.DEFAULT_MAX_CONNECTION_PER_HOST;
			AdapterVO adapterVo = AdapterManager.getInstance().getAdapterVO(adapterGroupName, adapterName);
			AdapterPropManager manager = AdapterPropManager.getInstance();
			Properties outboundProp = manager.getProperties(adapterVo.getPropGroupName());

			try {
				maxTotalConnections = Integer.parseInt(outboundProp.getProperty(HttpClientAdapterServiceKey.MAX_TOTAL_CONNECTIONS));
			}
			catch(NumberFormatException ex) {
				maxTotalConnections = HttpClientAdapterServiceKey.DEFAULT_MAX_TOTAL_CONNECTIONS;
				if(logger.isWarn()) {
					logger.warn("HttpClientAdapterService. : {}, adatperName : {} UseDefault {}={}, {}"
							, className, adapterName,HttpClientAdapterServiceKey.MAX_TOTAL_CONNECTIONS, maxTotalConnections, ex.toString());
				}
			}

			try {
				maxHostConnections = Integer.parseInt(outboundProp.getProperty(HttpClientAdapterServiceKey.MAX_CONNECTION_PER_HOST));
			}
			catch(NumberFormatException ex) {
				maxHostConnections = HttpClientAdapterServiceKey.DEFAULT_MAX_CONNECTION_PER_HOST;
				if(logger.isWarn()) {
					logger.warn("HttpClientAdapterService. : {}, adatperName : {} UseDefault {}={}, {}"
							, className, adapterName,HttpClientAdapterServiceKey.MAX_CONNECTION_PER_HOST, maxHostConnections, ex.toString());
				}
			}

			service.init(adapterName, maxTotalConnections, maxHostConnections);
			if (service != null) {
				adapters.put(adapterName, service);
				adapterClass.put(adapterName, className);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpClientAdapterService. : {}, adatperName : {}", className, adapterName, e);
			throw e;
		}
		return service;
	}

	public static void removeFactory(String adapterName) {
		String className = null;
		if (adapters.containsKey(adapterName)) {
			adapters.remove(adapterName);
			className = adapterClass.remove(adapterName);
			if(logger.isWarn()) {
				logger.warn("Remove HttpClientAdapterService. : {}, adatperName : {}", className, adapterName);
			}
		}
	}
	private static HttpClientAdapterContext createContext(AdapterVO config) throws Exception {
		HttpClientAdapterContext context = new HttpClientAdapterContext();
		context.setAdapterGroupName(config.getAdapterGroupName());
		context.setAdapterName(config.getName());

		AdapterManager adapterManager = AdapterManager.getInstance();
		AdapterGroupVO vo  = adapterManager.getAdapterGroup(config.getAdapterGroupName());
		AdapterPropManager manager = AdapterPropManager.getInstance();
		Properties prop = manager.getProperties(config.getPropGroupName());
		context.setMessageEncode(vo.getMessageEncode());
		context.setMessageType(vo.getMessageType());

		/**
		 * CONNECTION_TIMEOUT
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.CONNECTION_TIMEOUT, "").trim())) {
			try {
				context.setConnectionTimeout(Integer.parseInt(prop.getProperty(HttpClientAdapterContext.CONNECTION_TIMEOUT, Integer.toString(context.getConnectionTimeout())).trim()));
				if (context.getConnectionTimeout() <= 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.CONNECTION_TIMEOUT + " must be > 0, but - '" + context.getConnectionTimeout() + "'");
				}

				if (context.getConnectionTimeout() > 60 * 1000) {
					logger.warn(context.getAdapterName() + " | connection timeout is to big '" + context.getConnectionTimeout() + "' -> connection timeout is reset to 60 (sec)");
					context.setConnectionTimeout(60 * 1000);
				}
			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.CONNECTION_TIMEOUT+ " | " + e.getMessage());
			}
		} else {
			context.setConnectionTimeout(HttpClientAdapterServiceKey.DEFAULT_CONNECTION_TIMEOUT);
		}
		/**
		 * HTTP_TIME_OUT
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.HTTP_TIME_OUT, "").trim())) {
			try {
				context.setTimeout(Integer.parseInt(prop.getProperty(HttpClientAdapterContext.HTTP_TIME_OUT, Integer.toString(context.getTimeout())).trim()));
				if (context.getTimeout() <= 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.HTTP_TIME_OUT + " must be > 0, but - '" + context.getTimeout() + "'");
				}
			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.HTTP_TIME_OUT+ " | " + e.getMessage());
			}
		} else {
			context.setTimeout(HttpClientAdapterServiceKey.DEFAULT_TIME_OUT);
		}
		/**
		 * CONTENT_TYPE
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.CONTENT_TYPE, "").trim())) {
			context.setContentType(prop.getProperty(HttpClientAdapterContext.CONTENT_TYPE, context.getContentType()).trim());
		}

		/**
		 * HTTP_TYPE
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.HTTP_TYPE, "").trim())) {
			context.setHttpType(prop.getProperty(HttpClientAdapterContext.HTTP_TYPE, context.getHttpType()).trim());
		}else{
			throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.HTTP_TYPE + " is empty ");
		}
		/**
		 * HTTP_VERSION
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.HTTP_VERSION, "").trim())) {
			String httpVersion = prop.getProperty(HttpClientAdapterContext.HTTP_VERSION, context.getVersion()).trim();
			if (StringUtils.equalsAny(httpVersion, HttpClientAdapterContext.HTTP_VERSION_FULL_1_1, HttpClientAdapterContext.HTTP_VERSION_1_1)) {
				context.setVersion(HttpClientAdapterContext.HTTP_VERSION_1_1);
			}
			else if (StringUtils.equals(httpVersion, HttpClientAdapterContext.HTTP_VERSION_2_0)) {
				context.setVersion(HttpClientAdapterContext.HTTP_VERSION_2_0);
			}
			else {
				context.setVersion(HttpClientAdapterContext.HTTP_VERSION_1_0);
			}
		}
		/**
		 * MAX_TOTAL_CONNECTIONS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.MAX_TOTAL_CONNECTIONS, "").trim())) {
			try {
				context.setMaxTotalConnections(Integer.parseInt(prop.getProperty(HttpClientAdapterContext.MAX_TOTAL_CONNECTIONS, Integer.toString(context.getMaxTotalConnections())).trim()));
				if (context.getMaxTotalConnections() < 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.MAX_TOTAL_CONNECTIONS + " must be > 0, but - '" + context.getMaxTotalConnections() + "'");
				}
			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.MAX_TOTAL_CONNECTIONS + " | " + e.getMessage());
			}
		}else{
			context.setMaxTotalConnections(HttpClientAdapterServiceKey.DEFAULT_MAX_TOTAL_CONNECTIONS);
		}
		/**
		 * MAX_CONNECTION_PER_HOST
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.MAX_CONNECTION_PER_HOST, "").trim())) {
			try {
				context.setMaxConnectinoPerHost(Integer.parseInt(prop.getProperty(HttpClientAdapterContext.MAX_CONNECTION_PER_HOST, Integer.toString(context.getMaxConnectinoPerHost())).trim()));
				if (context.getMaxConnectinoPerHost() < 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.MAX_CONNECTION_PER_HOST + " must be > 0, but - '" + context.getMaxConnectinoPerHost() + "'");
				}
			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.MAX_CONNECTION_PER_HOST + " | " + e.getMessage());
			}
		}else{
			//context.setMaxConnectinoPerHost(10);
			context.setMaxConnectinoPerHost(context.getMaxTotalConnections());
		}
		/**
		 * PARAMETER_NAME
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.PARAMETER_NAME, "").trim())) {
			context.setParameterName(prop.getProperty(HttpClientAdapterContext.PARAMETER_NAME, context.getParameterName()).trim());
		}
		/**
		 * RESPONSE_TYPE
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.RESPONSE_TYPE, "").trim())) {
			context.setResponseType(prop.getProperty(HttpClientAdapterContext.RESPONSE_TYPE, context.getResponseType()).trim());
			if ("SYNC,ASYN".indexOf(context.getResponseType()) < 0) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.RESPONSE_TYPE + " must be one of (SYNC|ASYN), but - '" + context.getResponseType() + "'");
			}
		}
		/**
		 * TEST_CALL_URL
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.TEST_CALL_URL, "").trim())) {
			context.setTestCallUrl(prop.getProperty(HttpClientAdapterContext.TEST_CALL_URL, context.getTestCallUrl()).trim());
		}
		/**
		 * TRACE_LEVEL
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.TRACE_LEVEL, "").trim())) {
			try {
				context.setTraceLevel(Integer.parseInt(prop.getProperty(HttpClientAdapterContext.TRACE_LEVEL, Integer
						.toString(context.getTraceLevel())).trim()));
				if ("0,1,2,3".indexOf(Integer.toString(context.getTraceLevel())) < 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.TRACE_LEVEL + " must be one of [0|1|2|3], but - '" + context.getTraceLevel() + "'");
				}
			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.TRACE_LEVEL + " | " + e.getMessage());
			}
		}
		/**
		 * URL
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.URL, "").trim())) {
			context.setUrl(prop.getProperty(HttpClientAdapterContext.URL, context.getUrl()).trim());
		}

		/**
		 * ADAPTER_TOKEN_ISSUING_CLIENT_TYPE
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.ADAPTER_TOKEN_ISSUING_CLIENT_TYPE, "").trim())) {
			context.setAdapterTokenIssuingClientType(prop.getProperty(HttpClientAdapterContext.ADAPTER_TOKEN_ISSUING_CLIENT_TYPE, context.getAdapterTokenIssuingClientType()).trim());
		}
		/**
		 * ADAPTER_TOKEN_USE_YN
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.ADAPTER_TOKEN_USE_YN, "").trim())) {
			context.setAdapterTokenUse(prop.getProperty(HttpClientAdapterContext.ADAPTER_TOKEN_USE_YN, context.getAdapterTokenUse()).trim());
			if (!context.getAdapterTokenUse().matches("[Y|N]")) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.ADAPTER_TOKEN_USE_YN + " must be one of [Y|N], but - '" + context.getAdapterTokenUse() + "'");
			}
		}
		/**
		 * HEADER_GROUP
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.HEADER_GROUP, "").trim())) {
			context.setHeaderGroup(prop.getProperty(HttpClientAdapterContext.HEADER_GROUP, context.getHeaderGroup()).trim());
		}
		/**
		 * HEADER_KEYS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.HEADER_KEYS, "").trim())) {
			context.setHeaderKeys(prop.getProperty(HttpClientAdapterContext.HEADER_KEYS, context.getHeaderKeys()).trim());
		}
		/**
		 * URL_ENCODE_YN
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.URL_ENCODE_YN, "").trim())) {
			context.setUrlEncodeUse(prop.getProperty(HttpClientAdapterContext.URL_ENCODE_YN, context.getUrlEncodeUse()).trim());
			if (!context.getUrlEncodeUse().matches("[Y|N]")) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.URL_ENCODE_YN + " must be one of [Y|N], but - '" + context.getUrlEncodeUse() + "'");
			}
		}
		/**
		 * SLOW_TRAN_TIME
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.SLOW_TRAN_TIME, "").trim())) {
			try {
				context.setSlowTranTime(Long.parseLong(prop.getProperty(HttpClientAdapterContext.SLOW_TRAN_TIME, Long.toString(context.getSlowTranTime())).trim()));
				if (context.getSlowTranTime() < 0) {
					throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.SLOW_TRAN_TIME + " must be > 0, but - '" + context.getSlowTranTime() + "'");
				}

			} catch (NumberFormatException e) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.SLOW_TRAN_TIME+ " | " + e.getMessage());
			}
		}
		/**
		 * METHOD
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.METHOD, "").trim())) {
			context.setMethod(prop.getProperty(HttpClientAdapterContext.METHOD, context.getMethod()).trim());
		}
		/**
		 * FORWARD_PROXY_URL
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.FORWARD_PROXY_URL, "").trim())) {
			context.setForwardProxyUrl(prop.getProperty(HttpClientAdapterContext.FORWARD_PROXY_URL, context.getForwardProxyUrl()).trim());
		}

		/**
		 * FORWARD_PROXY_USE_YN
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.FORWARD_PROXY_USE_YN, "").trim())) {
			context.setForwardProxyUse(prop.getProperty(HttpClientAdapterContext.FORWARD_PROXY_USE_YN, context.getForwardProxyUse()).trim());
			if (!context.getForwardProxyUse().matches("[Y|N]")) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.FORWARD_PROXY_USE_YN + " must be one of [Y|N], but - '" + context.getForwardProxyUse() + "'");
			}
		}
		/**
		 * STATUS_VALIDATION_SKIP
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.STATUS_VALIDATION_SKIP, "").trim())) {
			context.setStatusValidationSkip(prop.getProperty(HttpClientAdapterContext.STATUS_VALIDATION_SKIP, context.getStatusValidationSkip()).trim());
			if (!context.getStatusValidationSkip().matches("[Y|N]")) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.STATUS_VALIDATION_SKIP + " must be one of [Y|N], but - '" + context.getStatusValidationSkip() + "'");
			}
		}
		/**
		 * CONNECTION_HEADER(keep-alive, close)
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.CONNECTION_HEADER, "").trim())) {
			context.setConnectionHeader(prop.getProperty(HttpClientAdapterContext.CONNECTION_HEADER, context.getConnectionHeader()).trim());
		}
		/**
		 * WIRE_LOG_YN
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.WIRE_LOG_YN, "").trim())) {
			context.setWireLog(prop.getProperty(HttpClientAdapterContext.WIRE_LOG_YN, context.getWireLog()).trim());
			if (!context.getForwardProxyUse().matches("[Y|N]")) {
				throw new Exception(context.getAdapterName() + " | " + HttpClientAdapterContext.WIRE_LOG_YN + " must be one of [Y|N], but - '" + context.getWireLog() + "'");
			}
		}
		/**
		 * ADAPTER_REQUEST_FILTERS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.ADAPTER_REQUEST_FILTERS, "").trim())) {
			context.setAdapterRequestFilters(prop.getProperty(HttpClientAdapterContext.ADAPTER_REQUEST_FILTERS, context.getAdapterRequestFilters()).trim());
		}
		/**
		 * ADAPTER_RESPONSE_FILTERS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.ADAPTER_RESPONSE_FILTERS, "").trim())) {
			context.setAdapterResponseFilters(prop.getProperty(HttpClientAdapterContext.ADAPTER_RESPONSE_FILTERS, context.getAdapterResponseFilters()).trim());
		}
		/**
		 * ADAPTER_FILTER_PARAMETERS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.ADAPTER_FILTER_PARAMETERS, "").trim())) {
			context.setAdapterFilterParameters(prop.getProperty(HttpClientAdapterContext.ADAPTER_FILTER_PARAMETERS, context.getAdapterFilterParameters()).trim());
		}
		/**
		 * RELAY_REQUEST_HEADER_KEYS
		 */
		if (!"".equals(prop.getProperty(HttpClientAdapterContext.RELAY_REQUEST_HEADER_KEYS, "").trim())) {
			context.setRelayRequestHeaderKeys(prop.getProperty(HttpClientAdapterContext.RELAY_REQUEST_HEADER_KEYS, context.getRelayRequestHeaderKeys()).trim());
		}

		return context;
	}
}
