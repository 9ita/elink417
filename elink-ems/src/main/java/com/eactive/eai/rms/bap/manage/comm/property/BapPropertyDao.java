package com.eactive.eai.rms.bap.manage.comm.property;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapPropertyDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BapPropertyDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BapProperty.selectListCount", param);
    }	

	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapProperty.selectList", param);
    }	

	public HashMap<String, Object> propertyGroupDetail(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BapProperty.propertyGroupDetail", param);
    }	

	public List<Map<String, Object>> propertyDetail(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapProperty.propertyDetail", param);
    }	

	public HashMap<String, Object> getProperties(HashMap<String, Object> param) throws Exception {
    	return (HashMap<String, Object>)template.queryForObject("BapProperty.getProperties", param);
    }
	
    public void insert(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BapProperty.insert", paramMap);
    }      

    public void insertProperty(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BapProperty.insertProperty", paramMap);
    }      
    
    public void update(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BapProperty.update", paramMap);
    }

    public void delete(HashMap<String, Object> paramMap) throws Exception{
        this.template.delete("BapProperty.delete", paramMap);
    }

    public void deleteProperty(HashMap<String, Object> paramMap) throws Exception{
        this.template.delete("BapProperty.deleteProperty", paramMap);
    }
}