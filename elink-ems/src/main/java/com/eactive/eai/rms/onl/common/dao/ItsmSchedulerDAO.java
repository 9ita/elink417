package com.eactive.eai.rms.onl.common.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public interface ItsmSchedulerDAO {

	public Vector<String[]> getItsmErrorLogList(String owner, String logDate, 
			String errCodeList, String allBList) throws Exception;
	
	public List getRecvTranCdErrorLogList(HashMap param) throws Exception;

	public void insertErrorRecvTranCdSmsSendLog(HashMap paramMap) throws Exception;
	
	public HashMap getRecvTranCdErrorSendSmsInfo(HashMap paramMap) throws Exception;
	
	public void insertErrorSmsSendLog(HashMap paramMap) throws Exception;
	
	public HashMap getErrorSmsSendYmd(HashMap paramMap) throws Exception;
}
