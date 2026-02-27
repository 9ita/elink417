package com.eactive.eai.adapter.http.client.filter;

import java.util.Properties;

import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;

import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;

public interface HttpClientAdapterRequestFilter {
	public boolean beforeRequestLogging();

	public Object doRequestFilter(HttpClientAdapterContext context, HttpUriRequestBase method, Object bodyObj,
			Properties prop) throws Exception;
}
