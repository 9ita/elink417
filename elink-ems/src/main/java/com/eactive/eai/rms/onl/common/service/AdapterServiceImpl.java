package com.eactive.eai.rms.onl.common.service;//package com.eactive.eai.rms.onl.common.service;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.apache.commons.logging.Log;
//import org.apache.commons.logging.LogFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import com.eactive.eai.rms.onl.common.base.SqlMapClientTemplateDao;
//import com.eactive.eai.rms.onl.common.dao.AdapterDao;
//import com.eactive.eai.rms.common.datasource.DataSourceType;
//
///**
// * ��ú��忡�� ����ϱ� ���� DB Query ����
// * �ŷ��αװǼ�, Ÿ�Ӿƿ��Ǽ�, �����α� �Ǽ��� ��ȸ�Ͽ� �����Ѵ�.
// */
//
//@Service("adapterService")
//public class AdapterServiceImpl extends SqlMapClientTemplateDao implements AdapterManService {
//
//    @Autowired
//    @Qualifier("adapterDao")       
//    private AdapterDao adapterDao;
//
//    /**
//     * Logger for this class
//     */
//    private static final Logger logger = Logger.getLogger(AdapterServiceImpl.class);
//
//	public List<String> selectAdapterList(DataSourceType dt) {
//
//		try{
//			return adapterDao.selectAdapterList(dt);
//		}catch(Exception e){
//			e.printStackTrace();
//		}
//		return new ArrayList<String>();
//	}
//
//
//}
