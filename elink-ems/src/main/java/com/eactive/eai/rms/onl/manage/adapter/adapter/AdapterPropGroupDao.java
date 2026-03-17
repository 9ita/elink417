package com.eactive.eai.rms.onl.manage.adapter.adapter;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository
public class AdapterPropGroupDao extends SqlMapClientTemplateDao {

	/**
	 * Default Logger
	 */
	protected final Logger logger = Logger.getLogger(getClass());

	public void insertAdapterProp(Map paramMap) throws Exception {
		this.template.insert("AdapterPropGroup.insertAdapterProp", paramMap);
	}

	public void deleteForPrptyName(HashMap paramMap) throws Exception {
		this.template.delete("AdapterPropGroup.deleteForPrptyName", paramMap);
	}

}
