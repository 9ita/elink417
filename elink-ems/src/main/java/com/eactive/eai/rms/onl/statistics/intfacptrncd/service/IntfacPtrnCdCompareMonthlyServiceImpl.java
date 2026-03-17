package com.eactive.eai.rms.onl.statistics.intfacptrncd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.intfacptrncd.dao.IntfacPtrnCdCompareMonthlyDAO;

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
 * @spring.bean id="intfacPtrnCdCompareMonthlyServiceImpl" 
 * @spring.property name="intfacPtrnCdCompareMonthlyDAO" ref="intfacPtrnCdCompareMonthlyDAO"
 */
@Service("intfacPtrnCdCompareMonthlyService")
public class IntfacPtrnCdCompareMonthlyServiceImpl
        implements IntfacPtrnCdCompareMonthlyService {

	@Autowired
	@Qualifier("intfacPtrnCdCompareMonthlyDAO")
    private IntfacPtrnCdCompareMonthlyDAO intfacPtrnCdCompareMonthlyDAO = null;

    public List getFindIntfacPtrnCdMonthlyData(StatisticsForm statisticsForm) throws Exception {
        return intfacPtrnCdCompareMonthlyDAO.findByTransactionIntfacPtrnCdMonthly(statisticsForm);
    }

    public void setIntfacPtrnCdCompareMonthlyDAO(IntfacPtrnCdCompareMonthlyDAO intfacPtrnCdCompareMonthlyDAO) {
        this.intfacPtrnCdCompareMonthlyDAO = intfacPtrnCdCompareMonthlyDAO; 
    }
}
