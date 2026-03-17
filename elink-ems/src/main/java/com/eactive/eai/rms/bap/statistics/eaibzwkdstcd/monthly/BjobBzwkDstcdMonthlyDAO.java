package com.eactive.eai.rms.bap.statistics.eaibzwkdstcd.monthly;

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
 * @spring.bean id="eaiBzwkDstcdMonthlyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("bjobBzwkDstcdMonthlyDAO")
public class BjobBzwkDstcdMonthlyDAO extends SqlMapClientTemplateDao {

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
	public HashMap<String, Object> selectListCount(HashMap<String, Object> param) throws Exception {
    	return (HashMap)template.queryForObject("BjobBzwkDstcdMonthly.selectListCount", param);
    }
	
    public List<HashMap<String, Object>> selectByEaiBzwkDstcdMon(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("BjobBzwkDstcdMonthly.selectByEaiBzwkDstcdMonthly", paramMap);
    }
}
