package com.eactive.eai.rms.common.acl.user;

import java.util.HashMap;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientForMonitoringTemplateDao;

@Repository
@SuppressWarnings({"deprecation","unchecked"})
public class UserDao extends SqlMapClientForMonitoringTemplateDao {
	public HashMap<String, Object> selectDetail(HashMap<String, Object> paramMap) throws Exception {
		return (HashMap<String, Object>) this.template.queryForObject("User.selectDetail", paramMap);
	}
}
