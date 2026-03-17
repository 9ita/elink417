package com.eactive.eai.rms.bat.monitoring.eimsrcvlog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("eimsRcvLogMonitorDao")
@SuppressWarnings({"deprecation","unchecked"})
public class EimsRcvLogMonitorDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("EimsRcvLogMonitor.selectListCount", param);
    }	
	
	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("EimsRcvLogMonitor.selectList", param);
    }	

	public HashMap<String, Object> selectLogDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("EimsRcvLogMonitor.selectLogDetail", param);
    }
	
}