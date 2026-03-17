package com.eactive.eai.rms.onl.common.service.jspcall;

import java.util.List;
import java.util.Map;

public interface JspCallAgentUtilService {
	public List<Map<String, Object>> agentCallByGetMethod(String resourceName, Map<String, String> parameters,
			Map<String, String> filter);

	public List<Map<String, Object>> agentCallByGetMethod(String resourceName, List<String> specificInstanceNames,
			Map<String, String> parameters, Map<String, String> filter);
}