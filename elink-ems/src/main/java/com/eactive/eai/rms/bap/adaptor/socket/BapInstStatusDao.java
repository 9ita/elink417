package com.eactive.eai.rms.bap.adaptor.socket;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapInstStatusDao")
public class BapInstStatusDao extends SqlMapClientTemplateDao {


    @SuppressWarnings({ "deprecation", "unchecked" })
	public List<HashMap<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return template.queryForList("BapInstStatus.findInstStatusList", param);
    }	
}
