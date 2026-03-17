package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.stndmsguseyn.dao.StndMsgUseYnCompareMonthlyDAO;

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
 * @spring.bean id="stndMsgUseYnCompareMonthlyServiceImpl" 
 * @spring.property name="stndMsgUseYnCompareMonthlyDAO" ref="stndMsgUseYnCompareMonthlyDAO"
 */
@Service("stndMsgUseYnCompareMonthlyService")
public class StndMsgUseYnCompareMonthlyServiceImpl
        implements StndMsgUseYnCompareMonthlyService {

	@Autowired
    @Qualifier("stndMsgUseYnCompareMonthlyDAO")
    private StndMsgUseYnCompareMonthlyDAO stndMsgUseYnCompareMonthlyDAO = null;

    public List getFindStndMsgUseYnMonthlyData(StatisticsForm statisticsForm) throws Exception {
        return stndMsgUseYnCompareMonthlyDAO.findByTransactionStndMsgUseYnMonthly(statisticsForm);
    }
    

}
