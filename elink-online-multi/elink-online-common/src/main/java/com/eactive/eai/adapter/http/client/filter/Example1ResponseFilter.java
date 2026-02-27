package com.eactive.eai.adapter.http.client.filter;

import java.util.Properties;

import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.message.BasicHeader;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.eactive.eai.adapter.http.client.HttpClient5ResponseVO;
import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;

public class Example1ResponseFilter implements HttpClientAdapterResponseFilter {

	@Override
	public boolean beforeResponseLogging() {
		return false;
	}

	@Override
	public void doResponseFilter(HttpClientAdapterContext context, HttpClient5ResponseVO responseVo, Properties prop)
			throws Exception {
		System.out.println("=============================================================");
		System.out.println("= Example1ResponseFilter");
		System.out.println("=============================================================");

		Header[] newHeaders = new Header[responseVo.getHeaders().length + 1];
		System.arraycopy(responseVo.getHeaders(), 0, newHeaders, 0, responseVo.getHeaders().length);
		newHeaders[newHeaders.length - 1] = new BasicHeader("response-filter-gen", "bbbbbbbb");
		responseVo.setHeaders(newHeaders);

		JSONObject json = (JSONObject) JSONValue
				.parse(new String(responseVo.getMessageBytes(), context.getMessageEncode()));
		json.put("ddd11", "modified by filter");

		responseVo.setMessageBytes(json.toJSONString().getBytes(context.getMessageEncode()));
	}
}
