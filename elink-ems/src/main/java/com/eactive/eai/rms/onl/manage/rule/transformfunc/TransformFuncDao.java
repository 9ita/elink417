package com.eactive.eai.rms.onl.manage.rule.transformfunc;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

/**
 * The Class LayoutDao.
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 */
@Repository("transformFuncDao")
@SuppressWarnings("unchecked")
@Deprecated
public class TransformFuncDao extends SqlMapClientTemplateDao {

//    public int selectListCount(HashMap param) throws Exception {
//    	return (Integer)template.queryForObject("TransformFunc.selectListCount", param);
//    }	
//    public List selectList(HashMap param) throws Exception {
//    	return template.queryForList("TransformFunc.selectList", param);
//    }	
//	
//    public HashMap selectDetail(HashMap param) throws Exception {
//    	return (HashMap)template.queryForObject("TransformFunc.selectDetail", param);
//    }	
//
//    public void insert(HashMap paramMap) throws Exception{
//        this.template.insert("TransformFunc.insert", paramMap);
//    }      
//    public void update(HashMap paramMap) throws Exception{
//        this.template.update("TransformFunc.update", paramMap);
//    }      
//    public void delete(HashMap paramMap) throws Exception{
//        this.template.delete("TransformFunc.delete", paramMap);
//    }	
    public List selectListAll(HashMap param) throws Exception {
    	return template.queryForList("TransformFunc.selectListAll", param);
    }	
//    public List selectRuleDetail(HashMap param) throws Exception {
//    	return template.queryForList("TransformFunc.selectRuleDetail", param);
//    }	
//    
//    public void deleteRuleAll(HashMap paramMap) throws Exception{
//        this.template.delete("TransformFunc.deleteRuleAll", paramMap);
//    }	
//    public void insertRule(HashMap paramMap) throws Exception{
//        this.template.insert("TransformFunc.insertRule", paramMap);
//    }      
    
    

}
