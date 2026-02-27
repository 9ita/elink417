package com.eactive.eai.rms.client.service; 

import java.util.Properties;

public interface JMXMonitoring 
{ 
	public void init (Properties properties) throws Exception;
	public Object getState(String instance) throws Exception;
} 
