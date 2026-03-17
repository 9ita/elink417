package com.eactive.eai.rms.onl.manage.rule.aurora;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("iocmRstDao")
public class IocmRstDao extends SqlMapClientTemplateDao {

	public List<Map> selectIocmRst(Map params) {
		return template.queryForList("Layout.selectIocmRst", params);
	}
	
	public List<Map> selectIocmFaultList(Map params) {
		return template.queryForList("Layout.selectIocmFaultList", params);
	}
}
