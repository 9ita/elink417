package com.eactive.eai.rms.onl.common.service;//package com.eactive.eai.rms.onl.common.service;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import com.eactive.eai.rms.onl.manage.acl.UserDao;
//
//@Service
//@Qualifier("syncUserForCBSService")
//public class SyncUserForCBSService {
//    @Autowired
//    private UserDao inboundErrorInfoDao;
//    
//    public List<Map<String, String>> getUserForCBS(String schema) throws Exception {
//        final HashMap<String, String>   paramMap = new HashMap<String, String>();
//        paramMap.put("schemaId", schema);
//    	return inboundErrorInfoDao.getUserForCBS(paramMap);
//    }
//
//    public void userSave(String schema, HashMap<String, String> param) throws Exception {
//    	param.put("schemaId", schema);
//    	inboundErrorInfoDao.userSave(param);
//    }
//    
//    public Map<String, String> getUserInfo(String schema, String empNum) throws Exception {
//    	return inboundErrorInfoDao.getUserInfo(schema, empNum);
//    }
//}
