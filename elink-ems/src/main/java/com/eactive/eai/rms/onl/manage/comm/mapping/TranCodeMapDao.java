package com.eactive.eai.rms.onl.manage.comm.mapping;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
/**
 *  JMS Queue 관리 DAO 클래스
 *
 */

@Repository("tranCodeMapDao")
@SuppressWarnings("unchecked")
public class TranCodeMapDao extends SqlMapClientTemplateDao {
	
	public int selectListCount(HashMap param) throws Exception {
    	return (Integer)template.queryForObject("TranCodeMap.selectListCount", param);
    }
	
    public List selectList(HashMap param) throws Exception {
    	return template.queryForList("TranCodeMap.selectList", param);
    }
}
