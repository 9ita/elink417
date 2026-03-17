package com.eactive.eai.rms.onl.common.service;

import java.util.List;
import java.util.Map;

public interface EaiServerInfoService {

	public List<Map<String, String>> getEaiServerIpList();

	public List<Map<String, String>> getEaiServerIpListDB();

	public List<Map<String, String>> getEaiServerIpListByHostName(String hostName);

	public List<Map<String, String>> findEaiSevrInstncNames();

	public List<Map<String, String>> getBapServerIpList();

	public List<Map<String, String>> getBapServerIpListByHostName(String hostName);

	public List<Map<String, String>> getBatServerIpList();

	public List<Map<String, String>> getBatServerIpListByHostName(String hostName);

}
