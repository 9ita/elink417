package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.trand.vo.TransitionVO;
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
 * @spring.bean id="eaiBzwkDstcdTransitionDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("eaiBzwkDstcdTransitionDAO")
public class EaiBzwkDstcdTransitionDAOImpl
        extends SqlMapClientTemplateDao
        implements EaiBzwkDstcdTransitionDAO {

    /**
     * <pre>
     * 1. 기능 : 업무별 전월대비 증감현황 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see com.eactive.eai.rts.biz.statistics.eaisvcname.dao.EaiBzwkDstcdTransitionDAO#findByTransitionEaiBzwkDstcd(com.eactive.eai.rts.biz.statistics.eaisvcname.vo.StatisticsForm)
     * @param statisticsForm
     * @return
     */
    public List findByTransitionEaiBzwkDstcd(StatisticsForm statisticsForm) {
        final ArrayList<TransitionVO> al = new ArrayList<TransitionVO>();
        final HashMap<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("eaiBzwkDstcd", statisticsForm.getEaiBzwkDstcd());

        template.queryWithRowHandler("EaiBzwkDstcdTransition.findByTransitionEaiBzwkDstcd", paramMap,
    			new RowHandler(){
            		@SuppressWarnings("unchecked")
                    public void handleRow(Object valueObject) {
            			TransitionVO vo = (TransitionVO)valueObject;
                        al.add(vo);
        }});
        return al;
    }
}
