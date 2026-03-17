package com.eactive.eai.rms.onl.dashboard.dao;

import java.util.HashMap;
import java.util.Vector;

public interface DashboardErrorDAO {

	public Vector<String[]> getLogList(String owner, String logTime, String nodeIndex,
			String errorType, String commDiv) throws Exception ;
	
	public Vector<String[]> getLogListBranchTest(String owner, String logTime,
			String nodeIndex, String errorType, String commDiv)
			throws Exception;
	
	public HashMap<String, Object> getDSGTelno(String owner, String adt) throws Exception;

	
	public int getMobileMonitorLogListCount(String owner, String logTime, String nowTime) throws Exception;
	
	public Vector<String[]> getMobileMonitorLogList(String owner,String logDate,String errorType,String commDiv) throws Exception; 
	
	public Vector<String[]> getMobileMonitorBatchLogList(String owner, String logTime ,String errorType) throws Exception ;
	
	public Vector getDetailInfomation(String owner,String eaiGuid,String startConvCal,String endConvCal, String apCd) throws Exception; 
	
}
