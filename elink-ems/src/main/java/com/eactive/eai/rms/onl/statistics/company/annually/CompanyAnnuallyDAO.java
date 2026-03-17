package com.eactive.eai.rms.onl.statistics.company.annually;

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
@Repository("companyAnnuallyDAO")
public class CompanyAnnuallyDAO extends SqlMapClientTemplateDao {
    public int selectListCount(HashMap paramMap) throws Exception {
    	return (Integer)template.queryForObject("CompanyAnnually.selectListCount", paramMap);
    }	
    public List selectList(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanyAnnually.selectList", paramMap);
    }
    public List selectListToExcel(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanyAnnually.selectListToExcel", paramMap);
    }
    public HashMap<String, Object> selectDetail(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("CompanyAnnually.selectDetail", paramMap);
    }
}
