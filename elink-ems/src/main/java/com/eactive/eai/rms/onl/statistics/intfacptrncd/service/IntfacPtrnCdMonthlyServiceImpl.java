package com.eactive.eai.rms.onl.statistics.intfacptrncd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.intfacptrncd.dao.IntfacPtrnCdMonthlyDAO;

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
 * @spring.bean id = "intfacPtrnCdMonthlyServiceImpl"
 * @spring.property name = "intfacPtrnCdMonthlyDAO" ref = "intfacPtrnCdMonthlyDAO"
 */
@Service("intfacPtrnCdMonthlyService")
public class IntfacPtrnCdMonthlyServiceImpl
        implements IntfacPtrnCdMonthlyService {
    
	@Autowired
	@Qualifier("intfacPtrnCdMonthlyDAO")
    private IntfacPtrnCdMonthlyDAO intfacPtrnCdMonthlyDAO = null;

    public List getFindMonthlyData(StatisticsForm statisticsForm)  throws Exception{
        return intfacPtrnCdMonthlyDAO.findByIntfacPtrnCd(statisticsForm);
    }
    
    public void setIntfacPtrnCdMonthlyDAO(IntfacPtrnCdMonthlyDAO intfacPtrnCdMonthlyDAO){
        this.intfacPtrnCdMonthlyDAO = intfacPtrnCdMonthlyDAO;
    }
}



