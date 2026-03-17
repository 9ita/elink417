package com.eactive.eai.rms.onl.statistics.etc.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.etc.dao.TransactionHourlyDAO;
import com.eactive.eai.rms.onl.statistics.etc.vo.TransactionHourlyVO;
/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.1 $
 * @since : rts 1.0
 * @spring.bean id="transactionHourlyServiceImpl" 
 * @spring.property name="transactionHourlyDAO" ref="transactionHourlyDAO"
 */
@Service("transactionHourlyService")
public class TransactionHourlyServiceImpl
        implements TransactionHourlyService {

	@Autowired
	@Qualifier("transactionHourlyDAO")
    private TransactionHourlyDAO transactionHourlyDAO = null;
    
    public List<TransactionHourlyVO> getFindHourlyData(StatisticsForm statisticsForm) throws Exception {
        return transactionHourlyDAO.findByTransactionHourly(statisticsForm);        
    }


}



