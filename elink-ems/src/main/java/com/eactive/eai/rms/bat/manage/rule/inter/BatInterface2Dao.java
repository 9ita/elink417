package com.eactive.eai.rms.bat.manage.rule.inter;

import com.eactive.eai.rms.bat.manage.rule.schedule.vo.SchedulerMonitorVO;
import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository("batInterface2Dao")
@SuppressWarnings({"deprecation","unchecked"})
public class BatInterface2Dao extends SqlMapClientTemplateDao {

   public int selectListCount(HashMap<String, Object> param) throws Exception {
       return (Integer)template.queryForObject("BatInterface2.selectListCount", param);
    }   
   
   public List<Map<String, Object>> selectList(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.selectList", param);
    }   

   public HashMap<String, Object> selectDetail(HashMap<String, Object> param) throws Exception {
       return (HashMap<String, Object>)template.queryForObject("BatInterface2.selectDetail", param);
    }

   public List<Map<String, Object>> dbAdapterList(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.dbAdapterList", param);
    }   

   public List<Map<String, Object>> fileAdapterList(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.fileAdapterList", param);
    }   

    public void insert(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert", paramMap);
    }      

    public void update(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BatInterface2.update", paramMap);
    }

   public void delete(HashMap<String, Object> paramMap) throws Exception {
      this.template.delete("BatInterface2.delete", paramMap);
   }
   
   public void deleteWholeInterface(String interfaceId) throws Exception {
       //TSEAIEA04 인터페이스   batIntfDao.deleteWholeInterface(intfName);
       //TSEAIEA03 DB아답터
       //TSEAIEA05 file아답터
       //TSEAIES07 스케쥴
       //TSEAIES09 스케쥴-인터페이스
      //2.1 인터페이스에 연결되어 있는 자료 삭제(TSEAIEA03)
      //2.2 인터페이스에 연결되어 있는 자료 삭제(TSEAIEA05)
      //2.3 인터페이스에 연결되어 있는 자료 삭제(TSEAIES07)
      //2.4 인터페이스에 연결되어 있는 자료 삭제(TSEAIES09)
      
      Map<String, Object> paramMap = new HashMap<String, Object>(); 
      paramMap.put("intfId", interfaceId);
      Object queryObject = template.queryForObject("BatInterface2.selectBatchType", paramMap);
      String batchType = null;
      if(queryObject != null) {
         batchType = (String) queryObject;
      }
      
      if (batchType == null) {
         // 존재하지 않는 인터페이스
      } else if (batchType.equalsIgnoreCase("DD") || batchType.equalsIgnoreCase("FF") || batchType.equalsIgnoreCase("DF") || batchType.equalsIgnoreCase("FD") || batchType.equalsIgnoreCase("DN")) {
         template.delete("BatInterface2.deleteLayoutES06ByIntfId", paramMap);
         template.delete("BatInterface2.deleteAdapter03ByIntfId", paramMap);
         template.delete("BatInterface2.deleteAdapter05ByIntfId", paramMap);
         template.delete("BatInterface2.deleteScheduleES07ByIntfId", paramMap); //ES09삭제하기 전에 ES07을 삭제해야됨
         template.delete("BatInterface2.deleteScheduleES09", paramMap);
         template.delete("BatInterface2.delete", paramMap);
      } else {
         throw new Exception("배치 인터페이스 ["+interfaceId+"] 의 BatchType을 알 수 없어 초기화에 실패했습니다.");
      }
      
   }

   public int adapterListCount(HashMap<String, Object> param) throws Exception {
       return (Integer)template.queryForObject("BatInterface2.adapterListCount", param);
    }   

   public List<Map<String, Object>> adapterList(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.adapterList", param);
    }   
   
    public void sndAdptDbUpdate(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BatInterface2.sndAdptDbUpdate", paramMap);
    }
    
    public void sndAdptFileUpdate(HashMap<String, Object> paramMap) throws Exception{
        this.template.update("BatInterface2.sndAdptFileUpdate", paramMap);
    }

    public void rcvAdptDbUpdate(HashMap<String, Object> paramMap) throws Exception{
       this.template.update("BatInterface2.rcvAdptDbUpdate", paramMap);
    }
    
    public void rcvAdptFileUpdate(HashMap<String, Object> paramMap) throws Exception{
       this.template.update("BatInterface2.rcvAdptFileUpdate", paramMap);
    }
   public HashMap<String, Object> adapterDetail(HashMap<String, Object> param) throws Exception {
       return (HashMap<String, Object>)template.queryForObject("BatInterface2.adapterDetail", param);
    }   
   public String selectScheduleId(HashMap<String, Object> param) throws Exception {
       return (String)template.queryForObject("BatInterface2.selectScheduleId", param);
    }

   public List<SchedulerMonitorVO> selectSchedulerMonitorVOList(Map<String, Object> paramMap) {
      return template.queryForList("BatInterface2.selectSchedulerMonitorVOList", paramMap);
   }

   public Integer selectSchedulerMonitorVOListCount(Map<String, Object> paramMap) {
      return (Integer) template.queryForObject("BatInterface2.selectSchedulerMonitorVOListCount", paramMap);
   }

   public List<Map<String, Object>> selectStepListByInterfaceName(HashMap<String, Object> paramMap) {
      return template.queryForList("BatInterface2.selectStepListByInterfaceName", paramMap);
   }
   
   /*
    * public void seqCreate(HashMap<String, Object> paramMap) throws Exception{
    * this.template.update("BatInterface2.seqCreate", paramMap); }
    */

   public String seqCountSelect(HashMap<String, Object> paramMap) {
      return (String)template.queryForObject("BatInterface2.seqCountSelect", paramMap);
   }
   
   public void seqInsert(HashMap<String, Object> paramMap) throws Exception{
      this.template.insert("BatInterface2.seqInsert", paramMap);
   }
   
   public void seqUpdate(HashMap<String, Object> paramMap) throws Exception{
      this.template.update("BatInterface2.seqUpdate", paramMap);
   }
   
   public String selectSeq(HashMap<String, Object> paramMap) {
      return (String)template.queryForObject("BatInterface2.selectSeq", paramMap);
   }
   
    public void insertEa03(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_ea03", paramMap);
    }      
    
    public void insertEa04(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_ea04", paramMap);
    }      
    
    public void insertEa05(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_ea05", paramMap);
    }      
    
    public void insertEs06(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_es06", paramMap);
    }      
    
    public void insertEs07(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_es07", paramMap);
    }      
    
    public void insertEs09(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.insert_es09", paramMap);
    }
    
    public void updateEa03(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.update_ea03", paramMap);
    }      
    
    public void updateEa04(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.update_ea04", paramMap);
    }      
    
    public void updateEa05(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.update_ea05", paramMap);
    }      
    
    public void updateEs07(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.update_es07", paramMap);
    }
    
    public void deleteEa03Detail(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_ea03_detail", paramMap);
    }
    
    public void deleteEa03(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_ea03", paramMap);
    }
    
    public void deleteEa04(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_ea04", paramMap);
    }      
    
    public void deleteEa05(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_ea05", paramMap);
    }      
    
    public void deleteEs06(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_es06", paramMap);
    }      
    
    public void deleteEs07(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_es07", paramMap);
    }      
    
    public void deleteEs09(HashMap<String, Object> paramMap) throws Exception{
        this.template.insert("BatInterface2.delete_es09", paramMap);
    }
    
   public HashMap<String, Object> selectDetailEa04(HashMap<String, Object> param) throws Exception {
       return (HashMap<String, Object>)template.queryForObject("BatInterface2.selectDetailEa04", param);
    }

   public List<Map<String, Object>> selectDetailEa03(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.selectDetailEa03", param);
    }
   
   public List<Map<String, Object>> selectDetailEa05(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.selectDetailEa05", param);
    }
    
   public List<Map<String, Object>> selectDetailEs06(HashMap<String, Object> param) throws Exception {
       return (List<Map<String, Object>>)template.queryForList("BatInterface2.selectDetailEs06", param);
    }
   
   public HashMap<String, Object> selectDetailEs07(HashMap<String, Object> param) throws Exception {
       return (HashMap<String, Object>)template.queryForObject("BatInterface2.selectDetailEs07", param);
    }
   
}
