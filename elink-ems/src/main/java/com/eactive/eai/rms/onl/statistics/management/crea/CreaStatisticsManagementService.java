package com.eactive.eai.rms.onl.statistics.management.crea;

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
 * @spring.property name="eaiBzwkDstcdDailyDAO" ref="eaiBzwkDstcdDailyDAO"
 */
@Service("creaStatisticsManagementService")
public class CreaStatisticsManagementService {
	@Autowired
	@Qualifier("creaStatisticsManagementDAO")
    private CreaStatisticsManagementDAO dao = null;
    
    public List selectStatisticsManagement(HashMap<String,Object> param) throws Exception{
        return dao.selectStatisticsManagement(param);
    }

    public void insert(HashMap paramMap) throws Exception {
		dao.insert(paramMap);
	}
}
