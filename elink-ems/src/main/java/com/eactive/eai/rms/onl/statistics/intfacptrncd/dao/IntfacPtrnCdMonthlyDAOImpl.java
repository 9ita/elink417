package com.eactive.eai.rms.onl.statistics.intfacptrncd.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.intfacptrncd.vo.IntfacPtrnCdMonthlyVO;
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
 * @spring.bean id="intfacPtrnCdMonthlyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("intfacPtrnCdMonthlyDAO")
public class IntfacPtrnCdMonthlyDAOImpl
        extends SqlMapClientTemplateDao
        implements IntfacPtrnCdMonthlyDAO {

    /**
     * <pre>
     * 1. 기능 : 인터페이스 유형별 월별 통계 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see com.eactive.eai.rts.biz.statistics.eaisvcname.dao.IntfacPtrnCdMonthlyDAO#findByIntfacPtrnCd(com.eactive.eai.rts.biz.statistics.eaisvcname.vo.StatisticsForm)
     * @param statisticsForm
     * @return
     */
    public List findByIntfacPtrnCd(StatisticsForm statisticsForm) {
        final ArrayList<IntfacPtrnCdMonthlyVO> al = new ArrayList<IntfacPtrnCdMonthlyVO>();

        final HashMap<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("intfacPtrnCd", statisticsForm.getIntfacPtrnCd());
        paramMap.put("startDate", statisticsForm.getStartDate());
        paramMap.put("endDate", statisticsForm.getEndDate());
        template.queryWithRowHandler("IntfacPtrnCdMonthly.findByIntfacPtrnCd", paramMap,
    			new RowHandler(){
            		@SuppressWarnings("unchecked")
                    public void handleRow(Object valueObject) {
            			IntfacPtrnCdMonthlyVO vo = (IntfacPtrnCdMonthlyVO)valueObject;
                        al.add(vo);
        }});
        return al;
    }
}
