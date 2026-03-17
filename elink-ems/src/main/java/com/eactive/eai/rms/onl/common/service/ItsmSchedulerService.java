package com.eactive.eai.rms.onl.common.service;

import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public interface ItsmSchedulerService {
	
	public Vector<String[]> getItsmErrorLogList(String owner, String logDate, 
			String errCodeLIst, String allBList) throws Exception;
	
	public List getRecvTranCdErrorLogList(HashMap paramMap) throws Exception ;
	
	public void insertErrorRecvTranCdSmsSendLog(HashMap paramMap) throws Exception ;
	
	public HashMap getRecvTranCdErrorSendSmsInfo(HashMap paramMap) throws Exception ;
	
	public void insertErrorSmsSendLog(HashMap paramMap) throws Exception ;
	
	public HashMap getErrorSmsSendYmd(HashMap paramMap) throws Exception ;
	
	
	
	
}
