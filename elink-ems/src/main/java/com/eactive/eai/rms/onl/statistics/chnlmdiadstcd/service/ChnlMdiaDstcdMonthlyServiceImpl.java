package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.dao.ChnlMdiaDstcdMonthlyDAO;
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
 * @spring.bean id = "chnlMdiaDstcdMonthlyServiceImpl"
 * @spring.property name = "chnlMdiaDstcdMonthlyDAO" ref = "chnlMdiaDstcdMonthlyDAO"
 */
@Service("chnlMdiaDstcdMonthlyService")
public class ChnlMdiaDstcdMonthlyServiceImpl
        implements ChnlMdiaDstcdMonthlyService {
    
	@Autowired
	@Qualifier("chnlMdiaDstcdMonthlyDAO")
    private ChnlMdiaDstcdMonthlyDAO chnlMdiaDstcdMonthlyDAO = null;

    public List getFindMonthlyData(StatisticsForm statisticsForm) throws Exception  {
        return chnlMdiaDstcdMonthlyDAO.findByChnlMdiaDstcd(statisticsForm);
    }

}
