package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.Base64;
import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.Keys;

public class Example1ResponseFilter implements HttpAdapterResponseFilter {

	@Override
	public boolean beforeResponseLogging() {
		return false;
	}

	@Override
	public Object doResponseFilter(AdapterVO adapterVo, Properties adapterProp, Object resultMessage, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		System.out.println("=============================================================");
		System.out.println("= Inbound Example1ResponseFilter");
		System.out.println("=============================================================");

		// header 추가
		response.setHeader("responseAddHeader", "xxxxxxxxxxxx");

		if (resultMessage == null) {
			return null;
		}

		// body 수정
		byte[] bodyBytes = null;
		if (resultMessage instanceof byte[]) {
			bodyBytes = (byte[]) resultMessage;
		} else if (resultMessage instanceof String) {
			bodyBytes = ((String) resultMessage).getBytes(prop.getProperty(Keys.CHARSET_KEY_IN));
		}

		return Base64.getEncoder().encode(bodyBytes);
	}

}
