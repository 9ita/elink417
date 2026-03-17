package com.eactive.eai.rms.common.logging;

import java.util.HashMap;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientForMonitoringTemplateDao;

@Repository("userAccessLoggerDao")
public class UserAccessLoggerDaoImpl extends SqlMapClientForMonitoringTemplateDao {

	public void addUserAccessLog(HashMap<String, String> log) throws Exception {
		//template.insert("UserAccessLogger.addUserAccessLog", log);
	}
}
