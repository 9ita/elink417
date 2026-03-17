package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.dao.ChnlMdiaDstcdCompareMonthlyDAO;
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
 * @spring.bean id="chnlMdiaDstcdCompareMonthlyServiceImpl" 
 * @spring.property name="chnlMdiaDstcdCompareMonthlyDAO" ref="chnlMdiaDstcdCompareMonthlyDAO"
 */
@Service("chnlMdiaDstcdCompareMonthlyService")
public class ChnlMdiaDstcdCompareMonthlyServiceImpl
        implements ChnlMdiaDstcdCompareMonthlyService {
    
    @Autowired
    @Qualifier("chnlMdiaDstcdCompareMonthlyDAO")
	private ChnlMdiaDstcdCompareMonthlyDAO chnlMdiaDstcdCompareMonthlyDAO = null; 

    public List getFindChnlMdiaDstcdMonthlyData(StatisticsForm statisticsForm) throws Exception {
        return chnlMdiaDstcdCompareMonthlyDAO.findByTransactionChnlMdiaDstcdMonthly(statisticsForm);
    }

}
