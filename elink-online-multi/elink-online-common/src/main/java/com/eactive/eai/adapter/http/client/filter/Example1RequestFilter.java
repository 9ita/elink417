package com.eactive.eai.adapter.http.client.filter;

import java.util.Properties;

import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;

import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;

public class Example1RequestFilter implements HttpClientAdapterRequestFilter {

	@Override
	public boolean beforeRequestLogging() {
		return true;
	}

	@Override
	public Object doRequestFilter(HttpClientAdapterContext context, HttpUriRequestBase method, Object bodyObj,
			Properties prop) throws Exception {
		System.out.println("=============================================================");
		System.out.println("= Example1RequestFilter");
		System.out.println("=============================================================");

		// header 추가
		method.setHeader("requestAddHeader", "aaaaaaaaaa");

		// body 수정
		String bodyStr = "";
		if (bodyObj instanceof byte[]) {
			bodyStr = new String((byte[]) bodyObj, context.getMessageEncode());
		} else if (bodyObj instanceof String) {
			bodyStr = (String) bodyObj;
		}

		return "[" + bodyStr + "]";
	}
}
