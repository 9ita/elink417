package com.eactive.eai.adapter.http.client.filter;

import java.util.Properties;

import com.eactive.eai.adapter.http.client.HttpClient5ResponseVO;
import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;

public interface HttpClientAdapterResponseFilter {
	public boolean beforeResponseLogging();

	public void doResponseFilter(HttpClientAdapterContext context, HttpClient5ResponseVO responseVo, Properties prop)
			throws Exception;
}
