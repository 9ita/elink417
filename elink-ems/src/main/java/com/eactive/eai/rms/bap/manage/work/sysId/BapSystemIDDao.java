package com.eactive.eai.rms.bap.manage.work.sysId;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapSystemIDDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BapSystemIDDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BapSystemID.selectListCount", param);
    }	
	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapSystemID.selectList", param);
    }	
	public HashMap<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BapSystemID.selectDetail", param);
    }	
    public void insert(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BapSystemID.insert", paramMap);
    }

    public void update(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BapSystemID.update", paramMap);
    }

    public void delete(HashMap<String, Object> paramMap) throws Exception{
        this.template.delete("BapSystemID.delete", paramMap);
    }
}