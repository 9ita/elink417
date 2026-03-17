package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.stndmsguseyn.dao.StndMsgUseYnYearlyDAO;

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
 * @spring.bean id = "stndMsgUseYnYearlyServiceImpl"
 * @spring.property name="stndMsgUseYnYearlyDAO" ref="stndMsgUseYnYearlyDAO" 
 */
@Service("stndMsgUseYnYearlyService")
public class StndMsgUseYnYearlyServiceImpl
        implements StndMsgUseYnYearlyService {
    
	@Autowired
    @Qualifier("stndMsgUseYnYearlyDAO")
    private StndMsgUseYnYearlyDAO stndMsgUseYnYearlyDAO = null;

    public List getFindYearlyData(StatisticsForm statisticsForm) throws Exception {
        return stndMsgUseYnYearlyDAO.findByStndMsgUseYnYearly(statisticsForm);
    }

    public List getFindYearlyDataObject2_1(StatisticsForm statisticsForm) throws Exception {
        return stndMsgUseYnYearlyDAO.findByStndMsgUseYnYearlyObject2_1(statisticsForm);
    }

    public List getFindYearlyDataObject2_2(StatisticsForm statisticsForm) throws Exception {
        return stndMsgUseYnYearlyDAO.findByStndMsgUseYnYearlyObject2_2(statisticsForm);
    }
    

}
