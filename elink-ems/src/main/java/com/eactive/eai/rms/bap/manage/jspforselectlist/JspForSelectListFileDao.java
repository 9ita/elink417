package com.eactive.eai.rms.bap.manage.jspforselectlist;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("jspForSelectListFileDao")
@SuppressWarnings({"unchecked","deprecation"})
public class JspForSelectListFileDao extends SqlMapClientTemplateDao {
    
	public List<Map<String,Object>> selectLogList(HashMap<String, Object> param) throws Exception {
        return (List<Map<String, Object>>)template.queryForList("JspForSelectListFile.selectLogListFile", param);
    }
}
