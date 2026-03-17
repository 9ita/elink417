package com.eactive.eai.rms.onl.statistics.company.quarterly;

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
@Repository("companyQuarterlyDAO")
public class CompanyQuarterlyDAO extends SqlMapClientTemplateDao {

   	public int selectListCount(HashMap paramMap) throws Exception {
    	return (Integer)template.queryForObject("CompanyQuarterly.selectListCount", paramMap);
    }	
    public List selectList(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanyQuarterly.selectList", paramMap);
    }
    public List selectListToExcel(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanyQuarterly.selectListToExcel", paramMap);
    }
    public HashMap<String, Object> selectDetail(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("CompanyQuarterly.selectDetail", paramMap);
    }
}
