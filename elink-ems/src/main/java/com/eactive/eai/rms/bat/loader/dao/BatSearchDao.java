package com.eactive.eai.rms.bat.loader.dao;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

/**
 * 자원 조회
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 */
@Repository("batSearchDao")
@SuppressWarnings("unchecked")
public class BatSearchDao extends SqlMapClientTemplateDao {
	 
    public List<LinkedHashMap> selectList(HashMap<String,Object> param) {
    	return this.template.queryForList("BatSearch.selectList", param);
    } 

}
