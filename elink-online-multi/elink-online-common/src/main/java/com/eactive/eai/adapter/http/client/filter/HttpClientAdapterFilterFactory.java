package com.eactive.eai.adapter.http.client.filter;

import java.util.concurrent.ConcurrentHashMap;

import com.eactive.eai.common.util.Logger;

public class HttpClientAdapterFilterFactory {
	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	static private ConcurrentHashMap<String, HttpClientAdapterRequestFilter> requestFilters = new ConcurrentHashMap<String, HttpClientAdapterRequestFilter>();
	static private ConcurrentHashMap<String, HttpClientAdapterResponseFilter> responseFilters = new ConcurrentHashMap<String, HttpClientAdapterResponseFilter>();

	/**
	 * 공통코드 HTTP_CLIENT_ADAPTER_REQUEST_FILTER_CLASS 에 정의된 구현체를 생성 한다.
	 * 
	 * @param className
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static HttpClientAdapterRequestFilter createRequestFilter(String type) {
		if (requestFilters.containsKey(type)) {
			return (HttpClientAdapterRequestFilter) requestFilters.get(type);
		}

		HttpClientAdapterRequestFilter filter = null;

		try {
			Class cl = Class.forName(type);
			filter = (HttpClientAdapterRequestFilter) cl.newInstance();
			if (filter != null) {
				requestFilters.put(type, filter);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpClientAdapterRequestFilter. - {}", type);
		}

		return filter;
	}

	/**
	 * 공통코드 HTTP_CLIENT_ADAPTER_RESPONSE_FILTER_CLASS 에 정의된 구현체를 생성 한다.
	 * 
	 * @param className
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static HttpClientAdapterResponseFilter createResponseFilter(String type) {
		if (responseFilters.containsKey(type)) {
			return (HttpClientAdapterResponseFilter) responseFilters.get(type);
		}

		HttpClientAdapterResponseFilter filter = null;

		try {
			Class cl = Class.forName(type);
			filter = (HttpClientAdapterResponseFilter) cl.newInstance();
			if (filter != null) {
				responseFilters.put(type, filter);
			}
		} catch (Exception e) {
			logger.error("Cannot create a HttpClientAdapterResponseFilter. - {}", type);
		}

		return filter;
	}
}
