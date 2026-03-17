package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.dao.EaiBzwkDstcdCompareMonthlyDAO;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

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
 * @spring.bean id="eaiBzwkDstcdCompareMonthlyServiceImpl" 
 * @spring.property name="eaiBzwkDstcdCompareMonthlyDAO" ref="eaiBzwkDstcdCompareMonthlyDAO"
 */
@Service("eaiBzwkDstcdCompareMonthlyService")
public class EaiBzwkDstcdCompareMonthlyServiceImpl
        implements EaiBzwkDstcdCompareMonthlyService {
    @Autowired
    @Qualifier("eaiBzwkDstcdCompareMonthlyDAO")
    private EaiBzwkDstcdCompareMonthlyDAO eaiBzwkDstcdCompareMonthlyDAO = null;

    public List getFindEaiBzwkDstcdMonthlyData(StatisticsForm statisticsForm) throws Exception {
        return eaiBzwkDstcdCompareMonthlyDAO.findByTransactionEaiBzwkDstcdMonthly(statisticsForm);
    }
 

}
