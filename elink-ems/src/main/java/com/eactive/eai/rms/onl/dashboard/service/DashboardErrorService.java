package com.eactive.eai.rms.onl.dashboard.service;

import java.util.HashMap;
import java.util.Vector;

public interface DashboardErrorService {

	public Vector getLogList(String owner, String logTime, String nodeIndex,
			String errorType, String commDiv) throws Exception;

	public Vector getLogListBranchTest(String owner, String logTime,
			String nodeIndex, String errorType, String commDiv) throws Exception;
	
	public HashMap<String, Object> getDSGTelno(String owner, String adt) throws Exception;
}
