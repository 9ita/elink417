package com.eactive.eai.adapter.http.client.filter;

import java.util.Base64;
import java.util.Properties;

import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;

import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;

public class Example2RequestFilter implements HttpClientAdapterRequestFilter {

	@Override
	public boolean beforeRequestLogging() {
		return false;
	}

	@Override
	public Object doRequestFilter(HttpClientAdapterContext context, HttpUriRequestBase method, Object bodyObj,
			Properties prop) throws Exception {
		System.out.println("=============================================================");
		System.out.println("= Example2RequestFilter");
		System.out.println("=============================================================");

		// header 추가
		method.setHeader("requestAddHeader", "bbbbbbbbbb");

		if (bodyObj == null) {
			return null;
		}

		// body 수정
		byte[] bodyBytes = null;
		if (bodyObj instanceof byte[]) {
			bodyBytes = (byte[]) bodyObj;
		} else if (bodyObj instanceof String) {
			bodyBytes = ((String) bodyObj).getBytes(context.getMessageEncode());
		}

		return Base64.getEncoder().encode(bodyBytes);
	}
}
