package com.eactive.eai.rms.onl.statistics.etc.dao;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.etc.vo.TransactionHourlyVO;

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
 * @spring.bean id="transactionHourlyDAO"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("transactionHourlyDAO")
public class TransactionHourlyDAOImpl
        extends SqlMapClientTemplateDao
        implements TransactionHourlyDAO {

    /**
     * <pre>
     * 1. 기능 : 시간별 거래현황 통계 리스트 조회
     * 2. 처리 개요 : 
     *     - 
     * 3. 주의사항 : Overriden 
     * </pre>
     * @author  : music75
     * @version : $Revision: 1.1 $
     * @since : rts 1.0
     * @see com.eactive.eai.rts.biz.statistics.etc.dao.TransactionHourlyDAO#findByTransactionHourly(com.eactive.eai.rts.biz.statistics.eaisvcname.vo.StatisticsForm)
     * @param statisticsForm
     * @return
     */
    public List<TransactionHourlyVO> findByTransactionHourly(StatisticsForm statisticsForm) throws Exception {
        //final ArrayList<TransactionHourlyVO> al = new ArrayList<TransactionHourlyVO>();

        final HashMap<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("startDate", statisticsForm.getStartDate());
        paramMap.put("endDate", statisticsForm.getEndDate());
        return template.queryForList("TransactionHourly.findByTransactionHourly", paramMap);
    }
}
