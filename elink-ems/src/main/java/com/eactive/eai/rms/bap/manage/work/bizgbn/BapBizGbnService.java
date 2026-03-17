package com.eactive.eai.rms.bap.manage.work.bizgbn;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.bap.common.base.BapBaseService;
import com.eactive.eai.rms.bap.manage.comm.property.BapPropertyDao;
import com.eactive.eai.rms.common.util.SqlUtil;

@Service("bapBizGbnService")
public class BapBizGbnService extends BapBaseService {

	@Autowired
	@Qualifier("bapBizGbnDao")
	private BapBizGbnDao dao;
	
	@Autowired
	@Qualifier("bapPropertyDao")
	private BapPropertyDao propDao;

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

	public HashMap<String, Object> selectDetail(String bjobBzwkDstcd) throws Exception {

		HashMap<String, Object>   detail = dao.selectDetail(bjobBzwkDstcd);
		List<Map<String, Object>> list   = dao.jobpropinfo(bjobBzwkDstcd);

		HashMap<String, Object> map = new HashMap<String, Object>();

		map.put("detail", detail);
		map.put("rows", list);

		return map;

	}	

	public HashMap<String, Object> selectProp(String bjobBzwkDstcd) throws Exception {
		
		List<Map<String, Object>> propList   = dao.jobpropinfo(bjobBzwkDstcd);
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		map.put("prop", propList);
		
		return map;
		
	}	

	public void update(HashMap<String, Object> paramMap, HashMap<String, Object>[] list) throws Exception {
		dao.update(paramMap);
		dao.deletePropInfo(paramMap);
		HashMap<String, Object> data ;
		for(HashMap<String, Object> map : list){
			data = new HashMap<String, Object>();
			data.putAll(paramMap);
			data.put("prptyTypDstcd",map.get("PRPTYTYPDSTCD"));
			data.put("prptyName",map.get("PRPTYNAME"));
			data.put("prptyDesc",map.get("PRPTYDESC"));
			dao.insertPropInfo(data);
		}
	}

	public void insert(HashMap<String, Object> paramMap, HashMap<String, Object>[] list) throws Exception {
		dao.insert(paramMap);
		dao.deletePropInfo(paramMap);
		HashMap<String, Object> data ;
		for(HashMap<String, Object> map : list){
			data = new HashMap<String, Object>();
			data.putAll(paramMap);
			data.put("prptyTypDstcd",map.get("PRPTYTYPDSTCD"));
			data.put("prptyName",map.get("PRPTYNAME"));
			data.put("prptyDesc",map.get("PRPTYDESC"));
			dao.insertPropInfo(data);
		}

	}

	public void delete(HashMap<String, Object> paramMap) throws Exception {
		dao.delete(paramMap);
		dao.deletePropInfo(paramMap);
	}
	
	@SuppressWarnings("unchecked")
	public HashMap<String,String> mkInsertSqlForBizGbn(HashMap<String, Object> bizGbnDetail) throws Exception {
		
		StringBuffer bizGbnInsertSql = new StringBuffer();
		
		HashMap<String, Object>   detail      = (HashMap<String, Object>)bizGbnDetail.get("detail");
		List<Map<String, Object>> propList    = (List<Map<String, Object>>)bizGbnDetail.get("rows");

		String[] columnUserId = {"THISMSGREGSNTID","THISMSGAMNDRID"};  // userID 입력컬럼 구분
		String[] columnDateTime = {"THISMSGREGIHMS","THISMSGAMNDHMS"};  // DateTime 입력컬럼 구분
		String userid = bizGbnDetail.get("userid") != null ? bizGbnDetail.get("userid").toString() : "";
		
		// 업무구분코드 into BJ02
		List<String> columnArr = new ArrayList<String>();
		String[] columnList = {"BJOBBZWKDSTCD","BJOBBZWKNAME","THISMSGUSEYN","THISMSGREGSNTID","THISMSGREGIHMS","THISMSGAMNDRID","THISMSGAMNDHMS"};
		columnArr = Arrays.asList(columnList);
		bizGbnInsertSql.append("INSERT INTO EAIPKG.TSEAIBJ02 (");
		
		// 필드명 입력
		for (String column : columnArr) {
			bizGbnInsertSql.append((column.equals(columnArr.get(columnArr.size()-1))) ? column : column+",");
		}
		bizGbnInsertSql.append(") VALUES (");
		// 필드값 입력
		for (String column : columnArr) {
			if (column.equals(columnArr.get(columnArr.size()-1))) {
				if (Arrays.asList(columnUserId).contains(column)) {
					bizGbnInsertSql.append("'"+userid+"');\n");
				} else if (Arrays.asList(columnDateTime).contains(column)) {
					bizGbnInsertSql.append("TO_CHAR(LOCALTIMESTAMP, 'YYYYMMDDHH24MISSFF3'));\n");
				} else {
					bizGbnInsertSql.append("'"+(detail.get(column) != null ? detail.get(column) : "")+"');\n");
				}
			} else {
				if (Arrays.asList(columnUserId).contains(column)) {
					bizGbnInsertSql.append("'"+userid+"',");
				} else if (Arrays.asList(columnDateTime).contains(column)) {
					bizGbnInsertSql.append("TO_CHAR(LOCALTIMESTAMP, 'YYYYMMDDHH24MISSFF3'),");
				} else {
					bizGbnInsertSql.append("'"+(detail.get(column) != null ? detail.get(column) : "")+"',");
				}
			}
		}

		// TELEGRAM PROP into BP06 (공통코드에서 별도로 입력됨)
		for (Map<String, Object> propMap : propList) {
			List<String> columnPropGrpArr = new ArrayList<String>();
			String[] columnPropGrpList = {"BJOBBZWKDSTCD","PRPTYNAME","PRPTYTYPDSTCD","PRPTYDESC"};
			columnPropGrpArr = Arrays.asList(columnPropGrpList);
			bizGbnInsertSql.append("INSERT INTO EAIPKG.TSEAIBP06 (");
			
			// 필드명 입력
			for (String column : columnPropGrpArr) {
				bizGbnInsertSql.append((column.equals(columnPropGrpArr.get(columnPropGrpArr.size()-1))) ? column : column+",");
			}
			bizGbnInsertSql.append(") VALUES (");
			// 필드값 입력
			for (String column : columnPropGrpArr) {
				if (column.equals(columnPropGrpArr.get(columnPropGrpArr.size()-1))) {
					bizGbnInsertSql.append("'"+(propMap.get(column) != null ? propMap.get(column) : "")+"');\n");
				} else {
					bizGbnInsertSql.append("'"+(propMap.get(column) != null ? propMap.get(column) : "")+"',");
				}
			}
		}
		
		HashMap<String,String> retMap = new HashMap<String,String>(); 
		if (bizGbnDetail.get("fileName") != null) {
			OutputStream output = null;
			try {
				String sqlDownloadPath = getProperties("SQL_DOWNLOAD", "DOWNLOAD_PATH");
				String sqlDownloadFile = sqlDownloadPath+bizGbnDetail.get("fileName");
				output = new FileOutputStream(sqlDownloadFile);
				if (sqlDownloadPath != null) {
					byte[] bt = bizGbnInsertSql.toString().getBytes();
					output.write(bt);
					output.close();
				}
				retMap.put("path", sqlDownloadPath);
			} catch (Exception e) {
				logger.error( e.getMessage(), e);
			} finally {
				if(output != null) try { output.close(); } catch(Exception ee) {logger.error( ee.getMessage(), ee);}
			}
		} else {
			retMap = SqlUtil.executeSql(bizGbnInsertSql.toString(), "BAP_"+bizGbnDetail.get("svrType").toString().toUpperCase());
		}
		
		return retMap;
	}
	
	private String getProperties(String propGroup, String propName) throws Exception {
		HashMap<String,Object> params = new HashMap<String,Object>();
		params.put("prptyGroupName", propGroup);
		params.put("prptyName", propName);
		
		HashMap<String, Object> props = propDao.getProperties(params);
		
		return props.get("PRPTY2VAL").toString();
	}
}