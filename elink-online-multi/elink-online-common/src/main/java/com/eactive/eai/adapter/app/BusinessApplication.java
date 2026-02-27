package com.eactive.eai.adapter.app;

import java.util.Properties;

public interface BusinessApplication {
	public static final String EAI_SVC_NAME = "eaiSvcName";
	
	public Object executeApplication(Properties prop, Object message, Properties tempProp) throws Exception;
}
