package com.eactive.eai.adapter.http.client.filter;

import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.springframework.http.HttpStatus;

import com.eactive.eai.adapter.http.HttpStatusException;
import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;
import com.eactive.eai.util.PropertiesUtil;

public class ApiKeyRequestFilter implements HttpClientAdapterRequestFilter {
	public static final String KEY_NAME = "apiKeyName";
	public static final String KEY_VALUE = "apiKeyValue";

	@Override
	public boolean beforeRequestLogging() {
		return true;
	}

	@Override
	public Object doRequestFilter(HttpClientAdapterContext context, HttpUriRequestBase method, Object bodyObj,
			Properties prop) throws Exception {
		// ApiKey(apiKeyName,apiKeyValue)
		Properties params = PropertiesUtil.tokenizeToProp(context.getAdapterFilterParameters());
		String apiKeyName = params.getProperty(KEY_NAME);
		String apiKeyValue = params.getProperty(KEY_VALUE);
		if (StringUtils.isBlank(apiKeyName) || StringUtils.isBlank(apiKeyValue)) {
			throw new HttpStatusException(String.format("ADAPTER_FILTER_PARAMETERS set error(%s, %s)",
					context.getAdapterGroupName(), "ApiKey"), "RECEAIFLT001", HttpStatus.BAD_GATEWAY.value());
		}

		method.setHeader(apiKeyName, apiKeyValue);
		return bodyObj;
	}
}
