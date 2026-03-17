package com.eactive.eai.rms.bap.statistics.eaibzwkdstcd.daily;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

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
 * @spring.bean id="bjobBzwkDstcdDailyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("bjobBzwkDstcdDailyDAO")
public class BjobBzwkDstcdDailyDAO extends SqlMapClientTemplateDao {

    /**
     * <pre>
     * 1. 기능 : 업무별 일별 통계 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see 
     * @param statisticsForm
     * @return
     */
    public List<HashMap<String, Object>> selectByEaiBzwkDstcd(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("BjobBzwkDstcdDaily.selectByEaiBzwkDstcd", paramMap);
    }
    
    public HashMap<String, Object> selectListCount(HashMap param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BjobBzwkDstcdDaily.selectListCount", param);
    }
}
