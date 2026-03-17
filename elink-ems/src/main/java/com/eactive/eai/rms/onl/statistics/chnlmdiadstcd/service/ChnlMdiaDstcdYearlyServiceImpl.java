package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.dao.ChnlMdiaDstcdYearlyDAO;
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
 * @spring.bean id="chnlMdiaDstcdYearlyServiceImpl" 
 * @spring.property name="chnlMdiaDstcdYearlyDAO" ref="chnlMdiaDstcdYearlyDAO"
 */
@Service("chnlMdiaDstcdYearlyService")
public class ChnlMdiaDstcdYearlyServiceImpl
        implements ChnlMdiaDstcdYearlyService {

	@Autowired
	@Qualifier("chnlMdiaDstcdYearlyDAO")
    private ChnlMdiaDstcdYearlyDAO chnlMdiaDstcdYearlyDAO = null;
    
    public List getFindYearlyData(StatisticsForm statisticsForm) throws Exception {
        return chnlMdiaDstcdYearlyDAO.findByChnlMdiaDstcdYearly(statisticsForm);
    }

    public List getFindYearlyDataObject2_1(StatisticsForm statisticsForm) throws Exception {
        return chnlMdiaDstcdYearlyDAO.findByChnlMdiaDstcdYearlyObject2_1(statisticsForm);
    }

    public List getFindYearlyDataObject2_2(StatisticsForm statisticsForm) throws Exception {
        return chnlMdiaDstcdYearlyDAO.findByChnlMdiaDstcdYearlyObject2_2(statisticsForm);
    }

}


