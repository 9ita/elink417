package com.eactive.eai.rms.common.util.callservice;

import java.util.Map;

public interface SyncAgentCallService {

	public String callService(String ip, String port, String targetUrl, Map<String, String> paramMap) throws Exception;

}
