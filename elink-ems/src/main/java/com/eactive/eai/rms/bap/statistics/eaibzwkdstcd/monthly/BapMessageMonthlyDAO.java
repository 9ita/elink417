package com.eactive.eai.rms.bap.statistics.eaibzwkdstcd.monthly;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapMessageMonthlyDAO")
public class BapMessageMonthlyDAO extends SqlMapClientTemplateDao {

	public HashMap<String, Object> selectListCount(HashMap<String, Object> param) throws Exception {
    	return (HashMap)template.queryForObject("BapMessageMonthly.selectListCount", param);
    }
	
    public List<HashMap<String, Object>> selectByIntfId(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("BapMessageMonthly.selectByIntfIdMonthly", paramMap);
    }
}
