package com.eactive.eai.rms.onl.manage.serviceinfo.resourceConn;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("resourceConnDao")
public class ResourceConnDao extends SqlMapClientTemplateDao {
    public List selectListForEaiSvcName(HashMap paramMap) throws Exception {
    	return template.queryForList("resourceConn.selectListForEaiSvcName", paramMap);
    } 
    public List selectListForTransForm(HashMap paramMap) throws Exception {
    	return template.queryForList("resourceConn.selectListForTransForm", paramMap);
    } 
    public List selectListForLayout(HashMap paramMap) throws Exception {
    	return template.queryForList("resourceConn.selectListForLayout", paramMap);
    } 
}
