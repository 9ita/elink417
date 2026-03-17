package com.eactive.eai.rms.common.meta;

import java.util.HashMap;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientForMetaTemplateDao;

/**
 * <pre>
 * 1. 기능 : 대시보드에서 사용하기 위한 DB Query 서비스
 *          거래로그건수, 타임아웃건수, 에러로그 건수를 조회하여 리턴한다.
 * 2. 처리 개요 :
 *     -
 * 3. 주의사항 :
 * </pre>
 * 
 * @author : 윤영주
 * @version : $Revision: 1.12.2.3 $
 * @since : rts 1.0
 * @spring.bean id="DashboardTargetDao"
 * @spring.property name="dataSource" ref="dataSource"
 */
@Repository("metaSelectDao")
public class MetaSelectDao extends SqlMapClientForMetaTemplateDao {

	
    /**
    * Logger for this class
    */
    final Logger logger = Logger.getLogger(MetaSelectDao.class);
    
	public List<HashMap<String, String>> selectSyncItem( HashMap<String,Object> paramMap) throws Exception {
		return null;
//		return this.template.queryForList("MetaSelect.selectSyncItem", paramMap);
	}
	public List<HashMap<String, String>> selectSyncTelegram( HashMap<String,Object> paramMap) throws Exception {
		return null;
//		return this.template.queryForList("MetaSelect.selectSyncTelegram", paramMap);
	}
	public List<HashMap<String, String>> selectSyncStdErrMsg( HashMap<String,Object> paramMap) throws Exception {
		return null;
//		return this.template.queryForList("MetaSelect.selectSyncStdErrMsg", paramMap);
	}
	public List<HashMap<String, String>> selectSyncCode( HashMap<String,Object> paramMap) throws Exception {
		return null;
//		return this.template.queryForList("MetaSelect.selectSyncCode", paramMap);
	}
	public List<HashMap<String, String>> selectSyncActnMsg( HashMap<String,Object> paramMap) throws Exception {
		return null;
//		return this.template.queryForList("MetaSelect.selectSyncActnMsg", paramMap);
	}	


}
