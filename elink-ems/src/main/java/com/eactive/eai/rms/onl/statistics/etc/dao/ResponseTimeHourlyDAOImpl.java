package com.eactive.eai.rms.onl.statistics.etc.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.etc.vo.ResponseTimeHourlyVO;
import com.ibatis.sqlmap.client.event.RowHandler;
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
 * @spring.bean id="responseTimeHourlyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("responseTimeHourlyDAO")
public class ResponseTimeHourlyDAOImpl
        extends SqlMapClientTemplateDao
        implements ResponseTimeHourlyDAO {

    /**
     * <pre>
     * 1. 기능 : 시간대별 응답시간 통계 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see com.eactive.eai.rts.biz.statistics.etc.dao.ResponseTimeHourlyDAO#findByResponseTimeHourly(com.eactive.eai.rts.biz.statistics.eaisvcname.vo.StatisticsForm)
     * @param statisticsForm
     * @return
     */
    public List findByResponseTimeHourly(StatisticsForm statisticsForm) throws Exception{
        final ArrayList<ResponseTimeHourlyVO> al = new ArrayList<ResponseTimeHourlyVO>();

        final HashMap<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("startDate", statisticsForm.getStartDate());
        paramMap.put("endDate", statisticsForm.getEndDate());
        template.queryWithRowHandler("ResponseTimeHourly.findByResponseTimeHourly", paramMap,
    			new RowHandler(){
            		@SuppressWarnings("unchecked")
                    public void handleRow(Object valueObject) {
            			ResponseTimeHourlyVO vo = (ResponseTimeHourlyVO)valueObject;
                        al.add(vo);
        }});
        return al;

    }
}
