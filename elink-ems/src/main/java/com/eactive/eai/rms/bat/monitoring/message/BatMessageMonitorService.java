package com.eactive.eai.rms.bat.monitoring.message;

import com.eactive.eai.rms.bat.common.base.BatBaseService;
import com.eactive.eai.rms.bat.manage.rule.inter.BatInterfaceDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("batMessageMonitorService")
public class BatMessageMonitorService extends BatBaseService {

	@Autowired
	@Qualifier("batMessageMonitorDao")
	private BatMessageMonitorDao dao;
	
	@Autowired
	@Qualifier("batInterfaceDao")
	private BatInterfaceDao interfaceDao;


	public HashMap<String, Object> selectList(int startNum,int endNum, HashMap<String,Object> paramap) throws Exception {
 
		// 전체 목록수 얻기
		int totalCount = dao.selectListCount(paramap);

		paramap.put("startNum" , startNum);// 시작 record
		paramap.put("endNum"   , endNum);// 끝 record

		List<Map<String, Object>> list = dao.selectList(paramap);

		HashMap<String, Object> map = new HashMap<String, Object>();

		map.put("totalCount", totalCount);

		map.put("list", list);

		return map;
	}	

	public HashMap<String, Object> selectDetail(String bjobDmndMsgID) throws Exception {

		HashMap<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("bjobDmndMsgID", bjobDmndMsgID);

		HashMap<String, Object>   detail   = dao.selectDetail(paramMap);
		paramMap.put("intfId", detail.get("INTFID"));
	
      List<Map<String, Object>> stepList = interfaceDao.selectStepListByInterfaceName(paramMap);
      List<Map<String, Object>> stepLogList = dao.stepLogList(paramMap);
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("detail"   , detail);
      map.put("stepList" , stepList);
      map.put("stepLogList" , stepLogList);

		return map;
	}	

}
