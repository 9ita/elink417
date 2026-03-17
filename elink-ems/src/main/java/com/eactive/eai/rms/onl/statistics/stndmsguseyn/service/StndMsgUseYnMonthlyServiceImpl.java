package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.stndmsguseyn.dao.StndMsgUseYnMonthlyDAO;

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
 * @spring.bean id = "stndMsgUseYnMonthlyServiceImpl"
 * @spring.property name = "stndMsgUseYnMonthlyDAO" ref="stndMsgUseYnMonthlyDAO"
 */
@Service("stndMsgUseYnMonthlyService")
public class StndMsgUseYnMonthlyServiceImpl
        implements StndMsgUseYnMonthlyService {
    
	@Autowired
    @Qualifier("stndMsgUseYnMonthlyDAO")
    private StndMsgUseYnMonthlyDAO stndMsgUseYnMonthlyDAO = null;

    public List getFindMonthlyData(StatisticsForm statisticsForm) throws Exception {
        return stndMsgUseYnMonthlyDAO.findByStndMsgUseYn(statisticsForm);
    }

}

