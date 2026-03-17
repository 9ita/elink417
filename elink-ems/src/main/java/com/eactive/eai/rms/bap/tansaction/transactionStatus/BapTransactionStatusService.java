package com.eactive.eai.rms.bap.tansaction.transactionStatus;

import com.eactive.eai.rms.bap.common.base.BapBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("bapTransactionStatusService")
public class BapTransactionStatusService extends BapBaseService {

	@Autowired
	@Qualifier("bapTransactionStatusDao")
	private BapTransactionStatusDao dao;

	public HashMap<String, Object> selectList(int startNum,int endNum, HashMap<String, Object> paramMap) throws Exception {
 
		String activeTab = (String)paramMap.get("activeTab");
		ArrayList<String> tranPrcssDstcds = new ArrayList<String>();
		
		paramMap.put("startNum" , startNum);
		paramMap.put("endNum"   , endNum);

		HashMap<String, Object> map = new HashMap<String, Object>();
		if ( activeTab.equals("tabE")){
			tranPrcssDstcds.add("T");
			tranPrcssDstcds.add("R");
			paramMap.put("tranPrcssDstcds", tranPrcssDstcds);
			List<Map<String, Object>> listNomal = dao.findStatusList(paramMap);
			List<Map<String, Object>> listError = dao.findErrorList(paramMap);
			map.put("rows", processErrorList(listNomal, listError));
			map.put("totalCount", dao.findErrorListCount(paramMap));
		}else if ( activeTab.equals("tabF")){
			List<Map<String, Object>> listF = dao.findFutureList(paramMap);
			map.put("rows", listF);
			map.put("totalCount", dao.findFutureListCount(paramMap));
		}else if ( activeTab.equals("tabQ")){
			tranPrcssDstcds.add("Q");
			paramMap.put("tranPrcssDstcds", tranPrcssDstcds);
			List<Map<String, Object>> waitlist = dao.findStatusList(paramMap);
			map.put("rows", waitlist);
			map.put("totalCount", dao.findStatusListCount(paramMap));
		}else if ( activeTab.equals("tabS")){
			tranPrcssDstcds.add("S");
			paramMap.put("tranPrcssDstcds", tranPrcssDstcds);
			List<Map<String, Object>> sendlist = dao.findStatusList(paramMap);
			@SuppressWarnings("unchecked")
			List<Map<String, Serializable>> memList = (List<Map<String, Serializable>>)paramMap.get("procList");
			
			//** 20200115 장권진 null 체크
			if(memList != null) {
				processMemList(sendlist, memList);
				map.put("rows", sendlist);
				map.put("totalCount", dao.findStatusListCount(paramMap));
			} else {
				map.put("rows", sendlist);
				map.put("totalCount", dao.findStatusListCount(paramMap));
			}
		}else if ( activeTab.equals("tabA")){
			List<Map<String, Object>> listA = dao.findSpecList(paramMap);
			map.put("rows", listA);
			map.put("totalCount", dao.findSpecListCount(paramMap));
		}

		return map;
	}	

	public HashMap<String, Object> selectDetail(int startNum,int endNum, HashMap<String, Object> param) throws Exception {

      List<Map<String, Object>> detail        = dao.selectDetail(param);
      List<Map<String, Object>> file          = dao.getFilelog(param);
		
      // 전송현황 전체 목록수 얻기
      int totalCount = dao.getStagelogCount(param);
      
      param.put("startNum" , startNum);
      param.put("endNum"   , endNum);
      
      List<Map<String, Object>> stage         = dao.getStagelog(param);
		
      HashMap<String, Object> map = new HashMap<String, Object>();
      map.put("detail", detail);
      map.put("file", file);
      map.put("stage", stage);
      map.put("totalCount", totalCount);

		return map;

	}

	public List<Map<String, Object>> selectOsidInstiDstcd(String bjobBzwkDstcd) throws Exception {

		HashMap<String, Object> param = new HashMap<String, Object>();
		param.put("bjobBzwkDstcd", bjobBzwkDstcd);

		return dao.selectOsidInstiDstcd(param);
	}
	private List<Map<String, Object>> processErrorList( List<Map<String, Object>> listNomal, List<Map<String, Object>> listError){
//		List<Map<String, Object>> result = new ArrayList<Map<String, Object>> ();
//		return result;
		return listError;
	}
	
	private List<Map<String, Object>> processMemList( List<Map<String, Object>> dbList, List<Map<String, Serializable>> memList){
		logger.info("[BapTransactionStatusService]dblist-->" + dbList.size());
		logger.info("[BapTransactionStatusService]memList-->" + memList.size());
		for (Map<String, Object> map : dbList) {
			String bjobDmndMsgID    = (String)map.get("BJOBDMNDMSGID");
			String bjobDmndSubMsgID = (String)map.get("BJOBDMNDSUBMSGID");
			for (Map<String, Serializable> mem : memList) {
				String uuid    = (String)mem.get("Uuid");
				String subUuid = (String)mem.get("SubUuid");
				if(bjobDmndMsgID != null && bjobDmndSubMsgID != null){
					if ( bjobDmndMsgID.equals(uuid) && bjobDmndSubMsgID.equals(subUuid)){
						map.put( "RATE", mem.get("Rate"));
						map.put( "CURRENTFILESIZE", mem.get("CurrFileSize"));
						break;
					}
				}
				
			}
		}
		logger.info("[BapTransactionStatusService]return list-->" + dbList.size());
		return dbList;
	}

}