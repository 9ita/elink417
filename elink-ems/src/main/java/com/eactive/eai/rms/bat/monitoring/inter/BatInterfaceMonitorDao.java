package com.eactive.eai.rms.bat.monitoring.inter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("batInterfaceMonitorDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BatInterfaceMonitorDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BatInterfaceMonitor.selectListCount", param);
    }	
	
	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatInterfaceMonitor.selectList", param);
    }	

	public HashMap<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BatInterfaceMonitor.selectDetail", param);
    }	

	public List<Map<String, Object>> dbAdapterLogList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatInterfaceMonitor.dbAdapterLogList", param);
    }	

	public List<Map<String, Object>> fileAdapterLogList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatInterfaceMonitor.fileAdapterLogList", param);
    }
}