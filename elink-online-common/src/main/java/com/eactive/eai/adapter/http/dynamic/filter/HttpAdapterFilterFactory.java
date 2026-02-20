package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.concurrent.ConcurrentHashMap;

import com.eactive.eai.common.util.Logger;

public class HttpAdapterFilterFactory {
	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);

	static private ConcurrentHashMap<String, HttpAdapterRequestFilter> requestFilters = new ConcurrentHashMap<String, HttpAdapterRequestFilter>();
	static private ConcurrentHashMap<String, HttpAdapterResponseFilter> responseFilters = new ConcurrentHashMap<String, HttpAdapterResponseFilter>();

	/**
	 * 공통코드 HTTP_ADAPTER_REQUEST_FILTER_CLASS 에 정의된 구현체를 생성 한다.
	 * 
	 * @param className
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static HttpAdapterRequestFilter createRequestFilter(String type) {
		if (requestFilters.containsKey(type)) {
			return (HttpAdapterRequestFilter) requestFilters.get(type);
		}

		HttpAdapterRequestFilter filter = null;

		try {
			Class cl = Class.forName(type);
			filter = (HttpAdapterRequestFilter) cl.newInstance();
			if (filter != null) {
				requestFilters.put(type, filter);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpAdapterRequestFilter. - {}", type);
		}

		return filter;
	}

	/**
	 * 공통코드 HTTP_ADAPTER_RESPONSE_FILTER_CLASS 에 정의된 구현체를 생성 한다.
	 * 
	 * @param className
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static HttpAdapterResponseFilter createResponseFilter(String type) {
		if (responseFilters.containsKey(type)) {
			return (HttpAdapterResponseFilter) responseFilters.get(type);
		}

		HttpAdapterResponseFilter filter = null;

		try {
			Class cl = Class.forName(type);
			filter = (HttpAdapterResponseFilter) cl.newInstance();
			if (filter != null) {
				responseFilters.put(type, filter);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpAdapterResponseFilter. - {}", type);
		}

		return filter;
	}
}
