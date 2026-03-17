package com.eactive.eai.rms.ext.tran.epb;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository
public class TranResultExtractDao extends SqlMapClientTemplateDao {
	
	public List<String> selectTranResultList(HashMap paramMap) throws Exception {
		return template.queryForList("TranResultExtract.selectTranResultList", paramMap);
	}
	
}
