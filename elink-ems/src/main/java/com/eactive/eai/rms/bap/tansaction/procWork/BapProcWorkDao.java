package com.eactive.eai.rms.bap.tansaction.procWork;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapProcWorkDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BapProcWorkDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BapProcWork.selectListCount", param);
    }
	
	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
		return (List<Map<String, Object>>)template.queryForList("BapProcWork.selectList", param);
	}

	public HashMap<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BapProcWork.selectDetail", param);
    }
    
    public void delete(HashMap<String,Object> paramMap) throws Exception{
        this.template.delete("BapProcWork.delete", paramMap);
    }
}