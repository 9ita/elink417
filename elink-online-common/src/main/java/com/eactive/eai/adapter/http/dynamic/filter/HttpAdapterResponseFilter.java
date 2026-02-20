package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.adapter.AdapterVO;

public interface HttpAdapterResponseFilter {
	public boolean beforeResponseLogging();

	public Object doResponseFilter(AdapterVO adapterVo, Properties adapterProp, Object resultMessage, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception;
}
