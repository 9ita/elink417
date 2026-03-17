package com.eactive.eai.rms.onl.admin.session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository
public class SessionHistoryDao extends SqlMapClientTemplateDao {

	public Integer selectListCount(HashMap paramMap) {
		return (Integer) template.queryForObject("SessionHistory.selectListCount", paramMap);
	}

	public List<Map<String, Object>> selectList(HashMap paramMap) {
		return template.queryForList("SessionHistory.selectList", paramMap);
	}

}
