package com.eactive.eai.rms.onl.admin.terminal;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository
public class TerminalStatusDao extends SqlMapClientTemplateDao {
	
	public int selectListCount(HashMap param) throws Exception {
    	return (Integer) template.queryForObject("TerminalStatus.selectListCount", param);
    }	
	
    public List selectList(HashMap param) throws Exception {
    	return template.queryForList("TerminalStatus.selectList", param);
    }

}
