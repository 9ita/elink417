package com.eactive.eai.rms.onl.statistics.statisticinfo.transaction;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.base.BaseService;



/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : yk
 * @version : $Revision: 1.1 $
 */
@Service("transactionStatisticService")
public class TransactionStatisticService extends BaseService  {
	@Autowired
	@Qualifier("transactionStatisticDAO")
    private TransactionStatisticDAO dao = null;
	
	public List<HashMap<String, Object>> selectTpsByService(HashMap paramMap) throws Exception {
		return dao.selectTpsByService(paramMap);
	}	
	
	public List<HashMap<String, Object>> selectPeakByService(HashMap paramMap) throws Exception {
		return dao.selectPeakByService(paramMap);
	}	
	
	public List<HashMap<String, Object>> selectTPSAll(HashMap paramMap) throws Exception {
		return dao.selectTPSAll(paramMap);
	}	
	
}
