package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.Keys;

public class Example1RequestFilter implements HttpAdapterRequestFilter {

	@Override
	public boolean beforeRequestLogging() {
		return false;
	}

	@Override
	public byte[] doRequestFilter(AdapterVO adapterVo, Properties adapterProp, byte[] message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		System.out.println("=============================================================");
		System.out.println("= Inbound Example1RequestFilter");
		System.out.println("=============================================================");

		JSONObject json = (JSONObject) JSONValue.parse(new String(message, prop.getProperty(Keys.CHARSET_KEY_IN)));
		json.put("aaa", "modified by filter aaa");

		return json.toJSONString().getBytes(prop.getProperty(Keys.CHARSET_KEY_IN));
	}
}
