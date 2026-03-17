package com.eactive.eai.rms.onl.statistics.intfacptrncd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.intfacptrncd.dao.IntfacPtrnCdDailyDAO;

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
 * @spring.bean id ="intfacPtrnCdDailyServiceImpl" 
 * @spring.property name="intfacPtrnCdDailyDAO" ref="intfacPtrnCdDailyDAO"
 */
@Service("intfacPtrnCdDailyService")
public class IntfacPtrnCdDailyServiceImpl
        implements IntfacPtrnCdDailyService {

	@Autowired
	@Qualifier("intfacPtrnCdDailyDAO")
    private IntfacPtrnCdDailyDAO intfacPtrnCdDailyDAO = null;

    public List getFindDailyData(StatisticsForm statisticsForm) throws Exception {
        return intfacPtrnCdDailyDAO.findByIntfacPtrnCd(statisticsForm);
    }

    public void setIntfacPtrnCdDailyDAO(IntfacPtrnCdDailyDAO intfacPtrnCdDailyDAO) {
        this.intfacPtrnCdDailyDAO = intfacPtrnCdDailyDAO;
    }
 
}
