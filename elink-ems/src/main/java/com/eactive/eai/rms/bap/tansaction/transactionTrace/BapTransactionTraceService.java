package com.eactive.eai.rms.bap.tansaction.transactionTrace;

import com.eactive.eai.rms.bap.common.base.BapBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("bapTransactionTraceService")
public class BapTransactionTraceService extends BapBaseService {

	@Autowired
	@Qualifier("bapTransactionTraceDao")
	private BapTransactionTraceDao dao;

	public HashMap<String, Object> selectList(int startNum,int endNum, HashMap<String, Object> paramMap) throws Exception {
 
		// 전체 목록수 얻기
		int totalCount = dao.selectListCount(paramMap);

		paramMap.put("startNum" , startNum);// 시작 record
		paramMap.put("endNum"   , endNum);// 끝 record

		List<Map<String, Object>> list = dao.selectList(paramMap);
		HashMap<String, Object> map = new HashMap<String, Object>();

		map.put("totalCount", totalCount);
		map.put("list", list);

		return map;
	}	

	public HashMap<String, Object> errorList(int startNum,int endNum, HashMap<String, Object> paramMap) throws Exception {
		
		// 전체 목록수 얻기
		int totalCount = dao.errorListCount(paramMap);
		
		paramMap.put("startNum" , startNum);// 시작 record
		paramMap.put("endNum"   , endNum);// 끝 record
		
		// 조회기간 내에 "전송성공"이 없는 전송파일 마지막 로그 리스트 
		List<Map<String, Object>> list = dao.errorList(paramMap);
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		map.put("totalCount", totalCount);
		map.put("list", list);
		
		return map;
	}	
	
	public Map<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {

		Map<String, Object> detail = dao.selectDetail(param);
		
		return detail;
	}

}