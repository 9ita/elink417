package com.eactive.eai.rms.bap.tansaction.transactionTrace;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository("bapTransactionTraceDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BapTransactionTraceDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BapTransactionTrace.selectListCount", param);
    }	

	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapTransactionTrace.selectList", param);
    }	

	public int errorListCount(HashMap<String, Object> param) throws Exception {
		return (Integer)template.queryForObject("BapTransactionTrace.errorListCount", param);
	}	
	
	public List<Map<String, Object>> errorList(HashMap<String, Object> param) throws Exception {
		return (List<Map<String, Object>>)template.queryForList("BapTransactionTrace.errorList", param);
	}	

	public Map<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
		return (Map<String, Object>)template.queryForObject("BapTransactionTrace.remoteTransferLog", param);
	}	
}