package com.eactive.eai.rms.bat.monitoring.message;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository("batMessageMonitorDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BatMessageMonitorDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BatMessageMonitor.selectListCount", param);
    }	
	
	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatMessageMonitor.selectList", param);
    }	

	public HashMap<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BatMessageMonitor.selectDetail", param);
    }	

	public List<Map<String, Object>> dbAdapterLogList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatMessageMonitor.dbAdapterLogList", param);
    }	

	public List<Map<String, Object>> fileAdapterLogList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BatMessageMonitor.fileAdapterLogList", param);
    }

   public List<Map<String, Object>> stepLogList(HashMap<String, Object> paramMap) {
      return template.queryForList("BatMessageMonitor.stepLogList", paramMap);
   }   

}