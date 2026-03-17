package com.eactive.eai.rms.onl.common.service;

import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.common.dao.ItsmSchedulerDAO;

@Service("itsmSchedulerService")
public class ItsmSchedulerServiceImpl implements ItsmSchedulerService {


	/** The repository. */
	@Autowired
	@Qualifier("itsmScheduler")
	private ItsmSchedulerDAO itsmSchedulerDao;
	
	public Vector<String[]> getItsmErrorLogList(String owner, String dateTime, 
			String errCodeList, String allBList) throws Exception {
		return itsmSchedulerDao.getItsmErrorLogList(owner, dateTime, errCodeList, allBList);
	}
	
	public List getRecvTranCdErrorLogList(HashMap paramMap) throws Exception {
		return itsmSchedulerDao.getRecvTranCdErrorLogList(paramMap);
	}	
	
	public void insertErrorRecvTranCdSmsSendLog(HashMap paramMap) throws Exception {
		 itsmSchedulerDao.insertErrorRecvTranCdSmsSendLog(paramMap);
	}	
	
	public HashMap getRecvTranCdErrorSendSmsInfo(HashMap paramMap) throws Exception {
		 return itsmSchedulerDao.getRecvTranCdErrorSendSmsInfo(paramMap);
	}	
	
	public void insertErrorSmsSendLog(HashMap paramMap) throws Exception {
		 itsmSchedulerDao.insertErrorSmsSendLog(paramMap);
	}	
	
	public HashMap getErrorSmsSendYmd(HashMap paramMap) throws Exception {
		 return itsmSchedulerDao.getErrorSmsSendYmd(paramMap);
	}	
	
	
	
	
}
