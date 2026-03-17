package com.eactive.eai.rms.onl.statistics.company.semiannually;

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
@Repository("companySemiannuallyDAO")
public class CompanySemiannuallyDAO extends SqlMapClientTemplateDao {

   	public int selectListCount(HashMap paramMap) throws Exception {
    	return (Integer)template.queryForObject("CompanySemiannually.selectListCount", paramMap);
    }	
    public List selectList(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanySemiannually.selectList", paramMap);
    }
    public List selectListToExcel(HashMap paramMap) throws Exception {
    	return template.queryForList("CompanySemiannually.selectListToExcel", paramMap);
    }
    public HashMap<String, Object> selectDetail(HashMap paramMap) throws Exception {
    	return (HashMap)template.queryForObject("CompanySemiannually.selectDetail", paramMap);
    }
}
