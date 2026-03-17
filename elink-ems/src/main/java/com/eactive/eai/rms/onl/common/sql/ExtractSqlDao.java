package com.eactive.eai.rms.onl.common.sql;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository
public class ExtractSqlDao extends SqlMapClientTemplateDao {

	public List<Map<String, Object>> selectByKey(Map<String, Object> paramMap) {
		return mapToUpperCase(template.queryForList("ExtractSql.selectByKey", paramMap));
	}
	
	public List<Map<String, Object>> selectByKeys(Map<String, Object> paramMap) {
		return mapToUpperCase(template.queryForList("ExtractSql.selectByKeys", paramMap));
	}

	private List<Map<String, Object>> mapToUpperCase(List<Map<String, Object>> origin) {
		List<Map<String, Object>> result = new ArrayList<>();
		for(Map<String, Object> row : origin) {
			Map<String, Object> row_upperCased = new HashMap<>();
			row.forEach((key, value) -> row_upperCased.put(key.toUpperCase(), value));
			result.add(row_upperCased);
		}
		return result;
	}

}
