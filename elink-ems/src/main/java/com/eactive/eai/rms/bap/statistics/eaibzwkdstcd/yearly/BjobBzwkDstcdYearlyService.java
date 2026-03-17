package com.eactive.eai.rms.bap.statistics.eaibzwkdstcd.yearly;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;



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
 * @spring.bean id ="eaiBzwkDstcdDailyService" 
 * @spring.property name="eaiBzwkDstcdMonthlyDAO" ref="eaiBzwkDstcdMonthlyDAO"
 */
@Service("bjobBzwkDstcdYearlyService")
public class BjobBzwkDstcdYearlyService {
	@Autowired
	@Qualifier("bjobBzwkDstcdYearlyDAO")
    private BjobBzwkDstcdYearlyDAO dao = null;
    
    public List selectByEaiBzwkDstcdYearly(HashMap<String,Object> param) throws Exception{
        return dao.selectByEaiBzwkDstcdYearly(param);
    }

}
