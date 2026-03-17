package com.eactive.eai.rms.onl.common.dao;//package com.eactive.eai.rms.onl.common.dao;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import org.apache.commons.logging.Log;
//import org.apache.commons.logging.LogFactory;
//import org.springframework.stereotype.Repository;
//
//import com.eactive.eai.rms.onl.common.base.SqlMapClientTemplateDao;
//import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
//import com.eactive.eai.rms.common.datasource.DataSourceType;
//
///**
// * <pre>
// * 1. ��� : ��ú��忡�� ����ϱ� ���� DB Query ����
// *          �ŷ��αװǼ�, Ÿ�Ӿƿ��Ǽ�, �����α� �Ǽ��� ��ȸ�Ͽ� �����Ѵ�.
// * 2. ó�� ���� :
// *     -
// * 3. ���ǻ��� :
// * </pre>
// * 
// * @author : ������
// * @version : $Revision: 1.12.2.3 $
// * @since : rts 1.0
// * @spring.bean id="DashboardTargetDao"
// * @spring.property name="dataSource" ref="dataSource"
// */
//@Repository("adapterDao")
//public class AdapterDaoImpl extends SqlMapClientTemplateDao implements AdapterDao {
//
//	
//    /**
//    * Logger for this class
//    */
//    final Logger logger = Logger.getLogger(AdapterDaoImpl.class);
//    
//	public List selectAdapterList(DataSourceType dt)throws Exception {
//		DataSourceContextHolder.setDataSourceType(dt);
//        Map<String, String> paramMap = new HashMap<String, String>();
//        paramMap.put("schemaId", dt.getSchema());
//        return this.template.queryForList("Adapter.selectAdapterList",paramMap);
//	}
//
//
//
//}
