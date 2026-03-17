package com.eactive.eai.rms.onl.statistics.jspforselectlist;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("jspForSelectListDao")
@SuppressWarnings("unchecked")
public class JspForSelectListDao extends SqlMapClientTemplateDao {

    public List<Map<String,Object>> selectLogList(HashMap param) throws Exception {
        return (List<Map<String, Object>>)template.queryForList("JspForSelectList.selectLogList", param);
    }
    public List<Map<String,Object>> selectLogList2(HashMap param) throws Exception {
    	return (List<Map<String,Object>>)template.queryForList("JspForSelectList.selectLogList2", param);
    }	
    public List<Map<String,Object>> selectEaiMsgList(HashMap param) throws Exception {
        return (List<Map<String, Object>>)template.queryForList("JspForSelectList.selectEaiMsgList", param);
    }
    public List<Map<String,Object>> selectEaiMsgList2(HashMap param) throws Exception {
    	return (List<Map<String,Object>>)template.queryForList("JspForSelectList.selectEaiMsgList2", param);
    }	
}
