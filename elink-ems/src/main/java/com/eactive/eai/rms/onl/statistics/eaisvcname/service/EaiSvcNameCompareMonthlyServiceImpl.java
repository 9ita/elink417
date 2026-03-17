package com.eactive.eai.rms.onl.statistics.eaisvcname.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.dao.EaiSvcNameCompareMonthlyDAO;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * 
 * @author : music75
 * @version : $Revision: 1.1 $
 * @since : rts 1.0
 * @spring.bean id ="eaiSvcNameCompareMonthlyServiceImpl"
 * @spring.property name="eaiSvcNameCompareMonthlyDAO" ref="eaiSvcNameCompareMonthlyDAO"
 */
@Service("eaiSvcNameCompareMonthlyService")
public class EaiSvcNameCompareMonthlyServiceImpl implements EaiSvcNameCompareMonthlyService {
	@Autowired
	@Qualifier("eaiSvcNameCompareMonthlyDAO")
	
	private EaiSvcNameCompareMonthlyDAO eaiSvcNameCompareMonthlyDAO = null;

	public List getFindEaiSvcNameMonthlyData(StatisticsForm statisticsForm) throws Exception{
		return eaiSvcNameCompareMonthlyDAO.findByTransactionEaiSvcNameMonthly(statisticsForm);
	}

}
