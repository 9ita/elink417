package com.eactive.eai.adapter.http.dynamic;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface HttpAdapterService {
	public abstract void service(String adptGrpName, String adptName, HttpServletRequest request,
			HttpServletResponse response);
	
	public void customizeBeforeService(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request) throws Exception;

	public Object customizeAfterService(String adptGrpName, String adptName, Object responseMsg, Properties prop,
			HttpServletResponse response) throws Exception;
}
