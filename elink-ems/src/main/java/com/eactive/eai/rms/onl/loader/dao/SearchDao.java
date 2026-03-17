package com.eactive.eai.rms.onl.loader.dao;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

/**
 * ÀÚ¿ø Á¶È¸
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 */
@Repository("searchDao")
@SuppressWarnings("unchecked")
public class SearchDao extends SqlMapClientTemplateDao {
	 
    public List<LinkedHashMap> selectList(HashMap<String,Object> param) {
    	return this.template.queryForList("Search.selectList", param);
    } 

}
