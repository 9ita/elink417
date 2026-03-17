package com.eactive.eai.rms.onl.statistics.statisticinfo.daily;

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
 * @author  : yk
 * @version : $Revision: 1.1 $
 */
@Repository("dailyStatisticDAO")
public class DailyStatisticDAO extends SqlMapClientTemplateDao {

    public List selectList(HashMap paramMap) throws Exception {
    	return template.queryForList("DailyStatistic.selectList", paramMap);
    }
    
    public List selectListByTranType(HashMap paramMap) throws Exception {
    	return template.queryForList("DailyStatistic.selectListByTranType", paramMap);
    }
    
    public List selectIsgList(HashMap paramMap) throws Exception {
    	return template.queryForList("DailyStatistic.selectIsgList", paramMap);
    }
    
    public HashMap selectTotalProcCount(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("DailyStatistic.selectTotalProcCount", paramMap);
    }
    
    public HashMap selectTotalProcCountByTranType(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("DailyStatistic.selectTotalProcCountByTranType", paramMap);
    }
    
    public HashMap selectIsgTotalProcCount(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("DailyStatistic.selectIsgTotalProcCount", paramMap);
    }
    
    public List selectListToExcel(HashMap paramMap) throws Exception {
    	return template.queryForList("DailyStatistic.selectListToExcel", paramMap);
    }
}
