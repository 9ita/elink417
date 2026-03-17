package com.eactive.eai.rms.common.context;

import java.util.Map;
import java.util.Properties;

public interface MonitoringContextDAO {

	public abstract String getProperty(String key, String hostIp);

	public abstract Map<String, String> getPortMap();

	public abstract Properties getProperties(String hostIp);

}