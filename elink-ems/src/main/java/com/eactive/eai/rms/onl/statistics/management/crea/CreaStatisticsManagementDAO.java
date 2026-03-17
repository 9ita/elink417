package com.eactive.eai.rms.onl.statistics.management.crea;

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
 * @spring.bean id="eaiSvcNameDailyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("creaStatisticsManagementDAO")
public class CreaStatisticsManagementDAO extends SqlMapClientTemplateDao {

    /**
     * <pre>
     * 1. 기능 : 통계자료 생성 현황 리스트 조회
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
    public List selectStatisticsManagement(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("StatisticsManagement.selectStatisticsManagement", paramMap);
    }
    
    /**
     * <pre>
     * 1. 기능 : 통계자료 생성 현황 입력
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
    public void insert(HashMap paramMap) throws Exception{
        this.template.insert("StatisticsManagement.insert", paramMap);
    }
}
