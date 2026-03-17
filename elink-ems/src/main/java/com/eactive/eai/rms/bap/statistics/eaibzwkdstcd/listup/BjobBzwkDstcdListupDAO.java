package com.eactive.eai.rms.bap.statistics.eaibzwkdstcd.listup;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bjobBzwkDstcdListupDAO")
public class BjobBzwkDstcdListupDAO extends SqlMapClientTemplateDao {

    @SuppressWarnings({ "deprecation", "unchecked" })
	public List<HashMap<String, Object>> selectList(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("BjobBzwkDstcdListup.selectList", paramMap);
    }

}
