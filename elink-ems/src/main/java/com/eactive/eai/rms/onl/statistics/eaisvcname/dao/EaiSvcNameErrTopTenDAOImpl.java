package com.eactive.eai.rms.onl.statistics.eaisvcname.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.EaiSvcNameErrTopTenVO;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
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
 * @spring.bean id="eaiSvcNameErrTopTenDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("eaiSvcNameErrTopTenDAO")
public class EaiSvcNameErrTopTenDAOImpl
        extends SqlMapClientTemplateDao
        implements EaiSvcNameErrTopTenDAO {

    /**
     * <pre>
     * 1. 기능 : 서비스별 장애 발생 상위 TOP 10 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see com.eactive.eai.rts.biz.statistics.eaisvcname.dao.EaiSvcNameErrTopTenDAO#findByErrEaiSvcNameTopTen(com.eactive.eai.rts.biz.statistics.eaisvcname.vo.StatisticsForm)
     * @param statisticsForm
     * @return
     */
    public List findByErrEaiSvcNameTopTen(StatisticsForm statisticsForm) throws Exception{
    	final ArrayList<EaiSvcNameErrTopTenVO> al = new ArrayList<EaiSvcNameErrTopTenVO>();
 
        final HashMap<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("startDate", statisticsForm.getStartDate());
        paramMap.put("endDate", statisticsForm.getEndDate());
        template.queryWithRowHandler("EaiSvcNameErrTopTen.findByErrEaiSvcNameTopTen", paramMap,
    			new RowHandler(){
            		@SuppressWarnings("unchecked")
                    public void handleRow(Object valueObject) {
            			EaiSvcNameErrTopTenVO vo = (EaiSvcNameErrTopTenVO)valueObject;
                        al.add(vo);
        }});
        return al;
    }
}
