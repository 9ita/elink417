package com.eactive.eai.rms.bap.manage.schedule.shedule;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("bapScheduleDao")
@SuppressWarnings({"deprecation","unchecked"})
public class BapScheduleDao extends SqlMapClientTemplateDao {

	public int selectListCount(HashMap<String, Object> param) throws Exception {
    	return (Integer)template.queryForObject("BapSchedule.selectListCount", param);
    }	

	public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapSchedule.selectList", param);
    }	

	public HashMap<String, Object> selectDetail(String bJobMsgScheId) throws Exception {
		HashMap<String, Object> param = new HashMap<String, Object>();
		param.put("bJobMsgScheId", bJobMsgScheId);
    	return (HashMap<String, Object>)template.queryForObject("BapSchedule.selectDetail", param);
    }	

    public String generatePK(HashMap<String, Object> paramMap ) {
    	try {
            return (String)this.template.queryForObject("BapSchedule.generatePK", paramMap);
		} catch (Exception e) { //취약점소스 수정 2020.08.24
			logger.error(" error", e); 
			//e.printStackTrace();
		}
		return null;
    }

    public void insert(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BapSchedule.insert", paramMap);
    }      

    public void update(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BapSchedule.update", paramMap);
    }

    public void delete(HashMap<String, Object> paramMap) throws Exception{
        this.template.delete("BapSchedule.delete", paramMap);
    }

	public List<Map<String, Object>> selectBjobMsgDstcd(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapSchedule.selectBjobMsgDstcd", param);
    }	

	public List<Map<String, Object>> selectOsidInstiDstcd(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapSchedule.selectOsidInstiDstcd", param);
    }	

	public List<Map<String, Object>> selectBjobPtrnDstcd(HashMap<String, Object> param) throws Exception {
    	return (List<Map<String, Object>>)template.queryForList("BapSchedule.selectBjobPtrnDstcd", param);
    }	
}