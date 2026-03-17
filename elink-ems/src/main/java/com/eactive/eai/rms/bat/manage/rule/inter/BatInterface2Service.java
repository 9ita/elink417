package com.eactive.eai.rms.bat.manage.rule.inter;

import com.eactive.eai.rms.bat.common.base.BatBaseService;
import com.eactive.eai.rms.bat.loader.intf.InterfaceDeployService;
import com.eactive.eai.rms.bat.loader.intf.deploy.InterfaceDeploy;
import com.eactive.eai.rms.bat.manage.rule.adapter.BatAdapterDao;
import com.eactive.eai.rms.common.util.SqlUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

@Service("batInterface2Service")
public class BatInterface2Service extends BatBaseService {

   @Autowired
   @Qualifier("batInterface2Dao")
   private BatInterface2Dao dao;

   @Autowired
   @Qualifier("batAdapterDao")
   private BatAdapterDao adaptdao;

   @Autowired
   @Qualifier("BatInterfaceDeployService")
   private InterfaceDeployService interfaceDeployService;

   private final ObjectMapper objectMapper = new ObjectMapper();
   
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

   public HashMap<String, Object> selectDetail(String intfId) throws Exception {

      HashMap<String, Object> paramMap = new HashMap<String, Object>();
      paramMap.put("intfId", intfId);
      //paramMap.put("sndRcvKindO", "2");
      
      /*
       * tseaiea04 : 인터페이스 마스터 테이블 인터페이스 기본 정보가 저장된다 batchtype 에 따라서 각각 다른 테이블에 데이터 저장이 필요하다 
       * tseaiea03 : 인터페이스 상세 DB 정보 테이블 어뎁터id + 순서를 키로 query 데이터 저장, 화면에서 입력 시 name, desc 는 저장이 불가능함 
       * tseaiea05 : 인터페이스 상세 file 정보 테이블 어뎁터id + 순서를 키로 query 데이터 저장, 화면에서 입력 시 name, desc 는 저장이 불가능함 
       * tseaies06 : 인터페이스 상세 file layout 정보 테이블 어뎁터id + 순서 + 레이아웃seq 를 키로 데이터 저장
       */
      
      HashMap<String, Object>   detail       = new HashMap<String, Object>();
      List<Map<String, Object>> dbList       = new ArrayList<Map<String, Object>>();
      List<Map<String, Object>> fileList       = new ArrayList<Map<String, Object>>();
      List<Map<String, Object>> fileInfoList    = new ArrayList<Map<String, Object>>();
      HashMap<String, Object>   scheduleInfo    = new HashMap<String, Object>();
      
      HashMap<String, Object> map = new HashMap<String, Object>();

      detail = dao.selectDetailEa04(paramMap);
      
      String strBatchType    = detail.get("batchtype").toString();
      String strEventCallVal    = detail.get("eventcallval").toString();
      
      if( !"FF".equals(strBatchType) ) {
         // file2file 이 아닐경우 db는 반드시 존재함
         dbList = dao.selectDetailEa03(paramMap);
         map.put("dbList" , dbList);
      }

      if (!("DD".equals(strBatchType) || "DN".equals(strBatchType))) {
         // db2db 가 아닐경우 file은 반드시 존재함
         fileList = dao.selectDetailEa05(paramMap);
         map.put("fileList" , fileList);
      }

      if ("FD".equals(strBatchType) || "DF".equals(strBatchType) || "DD".equals(strBatchType) || "DN".equals(strBatchType)) {
         // file2db, db2file 일 경우 flie layout 이 반드시 존재함
         fileInfoList = dao.selectDetailEs06(paramMap);
         map.put("fileInfoList", fileInfoList);
      }
      
      if( "0".equals(strEventCallVal) ){
         // eventCallVal 이 0일경우 스케쥴이 있음
         scheduleInfo = dao.selectDetailEs07(paramMap);
         
         map.put("scheduleInfo", scheduleInfo);
      }

      map.put("detail", detail);

      return map;

   }   

   public void insert(HashMap<String, Object> paramMap) throws Exception {

      String infId = "";
      String srcBzSystem = paramMap.get("srcBzSystemCd").toString();
      String tgtBzSystem = paramMap.get("tgtBzSystemCd").toString(); 
      
      infId = makeInfId( srcBzSystem, tgtBzSystem);
      
      paramMap.put("intfid", infId);
      
      // 배치 타입이 schedule 일 경우 신규 schedule 생성
      if( "0".equals(paramMap.get("eventCallVal").toString()) ) {
         // es07, es09 insert
         String scheInfId = "SCHE_" + infId;
         
         paramMap.put("bjobmsgscheid"   , scheInfId);
         paramMap.put("schekind"         , "D"); // D:daily C:cronJob 화면에서는 C type 입력 불가
         paramMap.put("thismsguseyn"      , "1"); // 등록시는 무조건 사용으로
         paramMap.put("thismsgschedesc"   , infId + " 의 스케쥴");
         paramMap.put("cronexp"         , ""); // cronJob 값 화면에서 입력시는 사용하지 않음
         
         dao.insertEs07(paramMap);
         dao.insertEs09(paramMap);
         
      }
      
      // 케이스별 분기 필요
      String chkCase = paramMap.get("batchtype").toString();
      if( "FF".equals(chkCase) ) {
         // file2file
         // ea04, ea05 insert
         //paramMap.put("intfname"         , "File2File " + infId);
         //paramMap.put("intfdesc"         , "File2File " + infId + " Desc");
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("sndadptrcdseq"   , "1");
         paramMap.put("delyn"         , "1");
         paramMap.put("level4"         , "0"); // 송신 update 여부 source가 db인 경우만 사용
         
         dao.insertEa04(paramMap);
         
         // ea05 에는 2 row 생성
         // source
         paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq", "1");
         paramMap.put("ftpname", "File2File " + infId + " Source");
         paramMap.put("ftpnamedesc", "File2File " + infId + " Source Desc");
         paramMap.put("nextoption", "2"); // FIXME nextoption not uses in source step
         paramMap.put("ftparchivedir", paramMap.get("srcF2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("srcF2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("srcF2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern", paramMap.get("srcF2fFileNm").toString());
         paramMap.put("checkname", "chk");
         paramMap.put("layoutkey", "0");
         paramMap.put("delyn", "1");
         paramMap.put("checkyn", paramMap.get("checkYn"));
         
         dao.insertEa05(paramMap);
         
         // target
         paramMap.put("adptrcd", paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq", "2");
         paramMap.put("ftpname", "File2File " + infId + " Target");
         paramMap.put("ftpnamedesc", "File2File " + infId + " Target Desc");
         paramMap.put("nextoption", paramMap.get("nextOption"));
         paramMap.put("ftparchivedir", paramMap.get("tgtF2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("tgtF2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("tgtF2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern", paramMap.get("tgtF2fFileNm").toString());
         
         dao.insertEa05(paramMap);

      } else if ("DD".equals(chkCase)) {
         // db2db
         // ea03, ea04 insert
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();
         
         //paramMap.put("intfname"         , "Db2Db " + infId);
         //paramMap.put("intfdesc"         , "Db2Db " + infId + " Desc");
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("sndadptrcdseq"   , "1");
         paramMap.put("delyn"         , "1");
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            paramMap.put("level4"      , "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4"      , "0"); // 송신 update 여부 source가 db인 경우만 사용
         }
         
         dao.insertEa04(paramMap);
         
         // ea03 에는 2 row 생성
         // source
         paramMap.put("adptrcd"         , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"      , "1");
         paramMap.put("sqlname"         , "Db2Db " + infId + " Source");
         paramMap.put("sqlnamedesc"      , "Db2Db " + infId + " Source Desc");
         paramMap.put("dbsql"         , paramMap.get("srcD2dDbExtractQuery").toString());
         paramMap.put("txcommitunitcnt"   , "1000");
         paramMap.put("selectunitcnt"   , "1000");
         paramMap.put("delyn"         , "1");
         
         dao.insertEa03(paramMap);
         
         // target
         paramMap.put("adptrcd"         , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"      , "2");
         paramMap.put("sqlname"         , "Db2Db " + infId + " Target");
         paramMap.put("sqlnamedesc"      , "Db2Db " + infId + " Target Desc");
         paramMap.put("dbsql"         , paramMap.get("tgtD2dDbLoadQuery").toString());
         paramMap.put("txcommitunitcnt"   , "1000");
         paramMap.put("selectunitcnt"   , "1000");
         paramMap.put("delyn"         , "1");
         
         dao.insertEa03(paramMap);

         // 파일 layout이 있을 경우 es06 테이블에 insert
         ObjectMapper jacksonMapper = new ObjectMapper();
         TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>() {
         };
         ArrayList<Map<String, String>> fileInfo_source = jacksonMapper.readValue(paramMap.get("gridD2d_source").toString(), typeReference);
         ArrayList<Map<String, String>> fileInfo_target = jacksonMapper.readValue(paramMap.get("gridD2d_target").toString(), typeReference);

         int rowVal = 1;

         for (Map<String, String> tmpObj : fileInfo_source) {
            paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
            paramMap.put("intfidseq", "1");
            paramMap.put("layoutseq", String.valueOf(rowVal));
            paramMap.put("orderseq", String.valueOf(rowVal));
            paramMap.put("colsize", tmpObj.get("colsize"));
            paramMap.put("coldesc", tmpObj.get("coldesc"));
            paramMap.put("coltype", tmpObj.get("coltype"));
            paramMap.put("coldesceng", tmpObj.get("coldesceng"));

            dao.insertEs06(paramMap);

            rowVal += 1;
         }

         for (Map<String, String> tmpObj : fileInfo_target) {
            paramMap.put("adptrcd", paramMap.get("tgtAdapter").toString());
            paramMap.put("intfidseq", "2");
            paramMap.put("layoutseq", String.valueOf(rowVal));
            paramMap.put("orderseq", String.valueOf(rowVal));
            paramMap.put("colsize", tmpObj.get("colsize"));
            paramMap.put("coldesc", tmpObj.get("coldesc"));
            paramMap.put("coltype", tmpObj.get("coltype"));
            paramMap.put("coldesceng", tmpObj.get("coldesceng"));

            dao.insertEs06(paramMap);

            rowVal += 1;
         }

         if ("Y".equals(strTrnsRsltRflctYn)) {
            // 결과반영여부가 "Y" 일 경우 3 번째 row insert
            paramMap.put("adptrcd", paramMap.get("rstAdapter").toString());
            paramMap.put("intfidseq", "3");
            paramMap.put("sqlname", "Db2Db " + infId + " Result Check");
            paramMap.put("sqlnamedesc", "Db2Db " + infId + " Result Check Desc");
            paramMap.put("dbsql", paramMap.get("srcD2dDbRsltRflctQuery").toString());
            paramMap.put("txcommitunitcnt", "1000");
            paramMap.put("selectunitcnt", "1000");
            paramMap.put("delyn", "1");

            dao.insertEa03(paramMap);
         }

      } else if ("DN".equals(chkCase)) {

         // db2db
         // ea03, ea04 insert
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();

         //paramMap.put("intfname"         , "Db2Db " + infId);
         //paramMap.put("intfdesc"         , "Db2Db " + infId + " Desc");
         paramMap.put("sndadptrcd", paramMap.get("srcAdapter").toString());
         paramMap.put("sndadptrcdseq", "1");
         paramMap.put("delyn", "1");
         if ("Y".equals(strTrnsRsltRflctYn)) {
            paramMap.put("level4", "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4", "0"); // 송신 update 여부 source가 db인 경우만 사용
         }

         dao.insertEa04(paramMap);

         // ea03 에는 2 row 생성
         // source
         paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq", "1");
         paramMap.put("sqlname", "Db2Db " + infId + " Source");
         paramMap.put("sqlnamedesc", "Db2Db " + infId + " Source Desc");
         paramMap.put("dbsql", paramMap.get("srcD2dDbExtractQuery").toString());
         paramMap.put("txcommitunitcnt", "1000");
         paramMap.put("selectunitcnt", "1000");
         paramMap.put("delyn", "1");

         dao.insertEa03(paramMap);

         // target
         paramMap.put("adptrcd", paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq", "2");
         paramMap.put("sqlname", "Db2Db " + infId + " Target");
         paramMap.put("sqlnamedesc", "Db2Db " + infId + " Target Desc");
         paramMap.put("dbsql", paramMap.get("tgtD2dDbLoadQuery").toString());
         paramMap.put("txcommitunitcnt", "1000");
         paramMap.put("selectunitcnt", "1000");
         paramMap.put("delyn", "1");

         dao.insertEa03(paramMap);

         if( "Y".equals(strTrnsRsltRflctYn) ) {
            // 결과반영여부가 "Y" 일 경우 3 번째 row insert
            paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
            paramMap.put("intfidseq"      , "3");
            paramMap.put("sqlname"         , "Db2Db " + infId + " Result Check");
            paramMap.put("sqlnamedesc"      , "Db2Db " + infId + " Result Check Desc");
            paramMap.put("dbsql"         , paramMap.get("srcD2dDbRsltRflctQuery").toString());
            paramMap.put("txcommitunitcnt"   , "1000");
            paramMap.put("selectunitcnt"   , "1000");
            paramMap.put("delyn"         , "1");
            
            dao.insertEa03(paramMap);
         }
         
      } else if( "FD".equals(chkCase) ) {
         // file2db
         // ea04, ea05 insert
         //paramMap.put("intfname"         , "file2db " + infId);
         //paramMap.put("intfdesc"         , "file2db " + infId + " Desc");
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("sndadptrcdseq"   , "1");
         paramMap.put("delyn"         , "1");
         paramMap.put("level4"         , "0"); // 송신 update 여부 source가 db인 경우만 사용
         
         dao.insertEa04(paramMap);
         
         // ea05 에는 1 row 생성
         // source
         paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq", "1");
         paramMap.put("ftpname", "file2db " + infId + " Source");
         paramMap.put("ftpnamedesc", "file2db " + infId + " Source Desc");
         paramMap.put("nextoption", "2"); // FIXME nextoption not uses in source step
         paramMap.put("ftparchivedir", paramMap.get("srcF2dFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("srcF2dChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("srcF2dBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern", paramMap.get("srcF2dFileNm").toString());
         paramMap.put("checkname", "chk");
         paramMap.put("layoutkey", "1");
         paramMap.put("delyn", "1");
         paramMap.put("checkyn", paramMap.get("checkYn"));
         paramMap.put("file_enc", paramMap.get("srcF2dFileEnc").toString());
         
         
         dao.insertEa05(paramMap);
         
         // 파일 layout이 있을 경우 es06 테이블에 insert
          ObjectMapper jacksonMapper = new ObjectMapper();
          TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>(){};
          ArrayList<Map<String, String>> fileInfo = jacksonMapper.readValue(paramMap.get("gridF2d").toString(), typeReference);
          
          int rowVal = 1;
          
          for(Map<String, String> tmpObj : fileInfo) {
             paramMap.put("adptrcd"      , paramMap.get("tgtAdapter").toString());
             paramMap.put("intfidseq"   , "2");
             paramMap.put("layoutseq"   , String.valueOf(rowVal));
             paramMap.put("orderseq"      , String.valueOf(rowVal));
             paramMap.put("colsize"      , tmpObj.get("colsize"));
             paramMap.put("coldesc"      , tmpObj.get("coldesc"));
             paramMap.put("coltype"      , tmpObj.get("coltype"));
             paramMap.put("coldesceng"   , tmpObj.get("coldesceng"));
             
             dao.insertEs06(paramMap);
             
             rowVal += 1;
          }
         
         // target
         paramMap.put("adptrcd"         , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"      , "2");
         paramMap.put("sqlname"         , "file2db " + infId + " Target");
         paramMap.put("sqlnamedesc"      , "file2db " + infId + " Target Desc");
         paramMap.put("dbsql"         , paramMap.get("tgtF2dDbLoadQuery").toString());
         paramMap.put("txcommitunitcnt"   , "1000");
         paramMap.put("selectunitcnt"   , "1000");
         paramMap.put("delyn"         , "1");
         
         dao.insertEa03(paramMap);
         
      } else if( "DF".equals(chkCase) ) {
         // db2file
         // ea03, ea04 insert
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();
         
         //paramMap.put("intfname"         , "db2file " + infId);
         //paramMap.put("intfdesc"         , "db2file " + infId + " Desc");
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("sndadptrcdseq"   , "1");
         paramMap.put("delyn"         , "1");
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            paramMap.put("level4"      , "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4"      , "0"); // 송신 update 여부 source가 db인 경우만 사용
         }
         
         dao.insertEa04(paramMap);
         
         // source
         paramMap.put("adptrcd"         , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"      , "1");
         paramMap.put("sqlname"         , "db2file " + infId + " Source");
         paramMap.put("sqlnamedesc"      , "db2file " + infId + " Source Desc");
         paramMap.put("dbsql"         , paramMap.get("srcD2fDbExt   ractQuery").toString());
         paramMap.put("txcommitunitcnt"   , "1000");
         paramMap.put("selectunitcnt"   , "1000");
         paramMap.put("delyn"         , "1");
         
         dao.insertEa03(paramMap);
         
         // target
         paramMap.put("adptrcd"            , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"         , "2");
         paramMap.put("ftpname"            , "db2file " + infId + " Target");
         paramMap.put("ftpnamedesc"         , "db2file " + infId + " Target Desc");
         paramMap.put("nextoption", paramMap.get("nextOption"));
         paramMap.put("ftparchivedir"      , paramMap.get("tgtD2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("tgtD2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("tgtD2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern"   , "*.*");
         paramMap.put("layoutkey"         , "1");
         paramMap.put("file_enc"            , paramMap.get("tgtD2fFileEnc").toString());
         
         dao.insertEa05(paramMap);
         
         // 파일 layout이 있을 경우 es06 테이블에 insert
          ObjectMapper jacksonMapper = new ObjectMapper();
          TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>(){};
          ArrayList<Map<String, String>> fileInfo = jacksonMapper.readValue(paramMap.get("gridF2d").toString(), typeReference);
          
          int rowVal = 1;
          
          for(Map<String, String> tmpObj : fileInfo) {
             paramMap.put("adptrcd"      , paramMap.get("srcAdapter").toString());
             paramMap.put("intfidseq"   , "1");
             paramMap.put("layoutseq"   , String.valueOf(rowVal));
             paramMap.put("orderseq"      , String.valueOf(rowVal));
             paramMap.put("colsize"      , tmpObj.get("colsize"));
             paramMap.put("coldesc"      , tmpObj.get("coldesc"));
             paramMap.put("coltype"      , tmpObj.get("coltype"));
             paramMap.put("coldesceng"   , tmpObj.get("coldesceng"));
             
             dao.insertEs06(paramMap);
             
             rowVal += 1;
          }
         
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            // 결과반영여부가 "Y" 일 경우 3 번째 row insert
            paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
            paramMap.put("intfidseq"      , "3");
            paramMap.put("sqlname"         , "db2file " + infId + " Result Check");
            paramMap.put("sqlnamedesc"      , "db2file " + infId + " Result Check Desc");
            paramMap.put("dbsql"         , paramMap.get("srcD2fDbRsltRflctQuery").toString());
            paramMap.put("txcommitunitcnt"   , "1000");
            paramMap.put("selectunitcnt"   , "1000");
            paramMap.put("delyn"         , "1");
            
            dao.insertEa03(paramMap);
         }
         
      }
   }
   
   public String makeInfId(String srcBzSystem, String tgtBzSystem) throws Exception {
      String creInfId = "";
      HashMap<String, Object> paramMap = new HashMap<String, Object>();
      
      // srcBzSystem + tgtBzSystem + tseaieq01 채번값으로 인터페이스 id 생성
      paramMap.put("srcTgtCode", (Object)srcBzSystem + tgtBzSystem);
      
      String seqCount = dao.seqCountSelect(paramMap);
      
      if( "0".equals(seqCount) ) {
         dao.seqInsert(paramMap);
      } else {
         dao.seqUpdate(paramMap);
      }
      
      creInfId = srcBzSystem + "_" +  tgtBzSystem + "_" + dao.selectSeq(paramMap);
      
      return creInfId;
   }

   public void update(HashMap<String, Object> paramMap) throws Exception {

      String infId = paramMap.get("intfId").toString();
      paramMap.put("intfid", infId);
      
      // level4 값이 1 일경우 기존에 존재하고 있기 때문에 level4 값이 변경되면 추가 처리 필요
      HashMap<String, Object>   detail       = new HashMap<String, Object>();
      detail = dao.selectDetailEa04(paramMap);
      String beforeLevel4 = detail.get("level4").toString();
      String beforeEventCallVal = detail.get("eventcallval").toString();
      
      // 배치 타입이 schedule 일 경우 신규 schedule 생성
      if( "0".equals(paramMap.get("eventCallVal").toString()) ) {
         if( "0".equals(beforeEventCallVal) ) {
            String scheInfId = "SCHE_" + infId;
            paramMap.put("bjobmsgscheid"   , scheInfId);
            dao.updateEs07(paramMap);            
         } else {
            // 신규 등록
            String scheInfId = "SCHE_" + infId;
            
            paramMap.put("bjobmsgscheid"   , scheInfId);
            paramMap.put("schekind"         , "D"); // D:daily C:cronJob 화면에서는 C type 입력 불가
            paramMap.put("thismsguseyn"      , "1"); // 등록시는 무조건 사용으로
            paramMap.put("thismsgschedesc"   , infId + " 의 스케쥴");
            paramMap.put("cronexp"         , ""); // cronJob 값 화면에서 입력시는 사용하지 않음
            
            dao.insertEs07(paramMap);
            dao.insertEs09(paramMap);
         }
      }
      
      // 케이스별 분기 필요
      String chkCase = paramMap.get("batchtype").toString();
      
      if( "FF".equals(chkCase) ) {
         // file2file
         // ea04, ea05 insert
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("level4"         , "0"); // 송신 update 여부 source가 db인 경우만 사용
         
         dao.updateEa04(paramMap);
         
         // ea05 에는 2 row 수정
         // source
         paramMap.put("adptrcd"            , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"         , "1");
         paramMap.put("ftparchivedir"      , paramMap.get("srcF2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("srcF2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("srcF2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern"   , paramMap.get("srcF2fFileNm").toString());
         
         dao.updateEa05(paramMap);
         
         // target
         paramMap.put("adptrcd"            , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"         , "2");
         paramMap.put("ftparchivedir"      , paramMap.get("tgtF2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("tgtF2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("tgtF2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern", paramMap.get("tgtF2fFileNm").toString());
         
         dao.updateEa05(paramMap);         
         
      } else if( "DD".equals(chkCase) ) {
         // db2db
         // ea03, ea04 update
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();
         
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            paramMap.put("level4"      , "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4"      , "0"); // 송신 update 여부 source가 db인 경우만 사용
         }
         
         dao.updateEa04(paramMap);
         
         // ea03 에는 2 row 수정
         // source
         paramMap.put("adptrcd"         , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"      , "1");
         paramMap.put("dbsql"         , paramMap.get("srcD2dDbExtractQuery").toString());
         
         dao.updateEa03(paramMap);
         
         // target
         paramMap.put("adptrcd"         , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"      , "2");
         paramMap.put("dbsql"         , paramMap.get("tgtD2dDbLoadQuery").toString());
         
         dao.updateEa03(paramMap);

         // 파일 layout이 있을 경우 es06 테이블에 delete and insert
         dao.deleteEs06(paramMap);

         ObjectMapper jacksonMapper = new ObjectMapper();
         TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>() {
         };
         ArrayList<Map<String, String>> fileInfo_source = jacksonMapper.readValue(paramMap.get("gridD2d_source").toString(), typeReference);
         ArrayList<Map<String, String>> fileInfo_target = jacksonMapper.readValue(paramMap.get("gridD2d_target").toString(), typeReference);

         int rowVal = 1;

         for (Map<String, String> tmpObj : fileInfo_source) {
            paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
            paramMap.put("intfidseq", "1");
            paramMap.put("layoutseq", String.valueOf(rowVal));
            paramMap.put("orderseq", String.valueOf(rowVal));
            paramMap.put("colsize", tmpObj.get("colsize"));
            paramMap.put("coldesc", tmpObj.get("coldesc"));
            paramMap.put("coltype", tmpObj.get("coltype"));
            paramMap.put("coldesceng", tmpObj.get("coldesceng"));

            dao.insertEs06(paramMap);

            rowVal += 1;
         }

         for (Map<String, String> tmpObj : fileInfo_target) {
            paramMap.put("adptrcd", paramMap.get("tgtAdapter").toString());
            paramMap.put("intfidseq", "2");
            paramMap.put("layoutseq", String.valueOf(rowVal));
            paramMap.put("orderseq", String.valueOf(rowVal));
            paramMap.put("colsize", tmpObj.get("colsize"));
            paramMap.put("coldesc", tmpObj.get("coldesc"));
            paramMap.put("coltype", tmpObj.get("coltype"));
            paramMap.put("coldesceng", tmpObj.get("coldesceng"));

            dao.insertEs06(paramMap);

            rowVal += 1;
         }

         if ("Y".equals(strTrnsRsltRflctYn)) {
            if ("1".equals(beforeLevel4)) {
               // 기존에 존재함
               // update 처리
               paramMap.put("adptrcd", paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq", "3");
               paramMap.put("dbsql", paramMap.get("srcD2dDbRsltRflctQuery").toString());

               dao.updateEa03(paramMap);
            } else {
               // 기존에 존재하지 않음
               // insert 처리
               paramMap.put("adptrcd", paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq", "3");
               paramMap.put("sqlname", "Db2Db " + infId + " Result Check");
               paramMap.put("sqlnamedesc", "Db2Db " + infId + " Result Check Desc");
               paramMap.put("dbsql", paramMap.get("srcD2dDbRsltRflctQuery").toString());
               paramMap.put("txcommitunitcnt", "1000");
               paramMap.put("selectunitcnt", "1000");
               paramMap.put("delyn", "1");

               dao.insertEa03(paramMap);
            }
         } else {
            if ("1".equals(beforeLevel4)) {
               // 현재는 삭제 되었으나 기존에 존재함
               // delete 처리
               paramMap.put("adptrcd", paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq", "3");

               dao.deleteEa03Detail(paramMap);
            }
         }

      } else if ("DN".equals(chkCase)) {

         // db2db
         // ea03, ea04 update
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();

         paramMap.put("sndadptrcd", paramMap.get("srcAdapter").toString());
         if ("Y".equals(strTrnsRsltRflctYn)) {
            paramMap.put("level4", "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4", "0"); // 송신 update 여부 source가 db인 경우만 사용
         }

         dao.updateEa04(paramMap);

         // ea03 에는 2 row 수정
         // source
         paramMap.put("adptrcd", paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq", "1");
         paramMap.put("dbsql", paramMap.get("srcD2dDbExtractQuery").toString());

         dao.updateEa03(paramMap);

         // target
         paramMap.put("adptrcd", paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq", "2");
         paramMap.put("dbsql", paramMap.get("tgtD2dDbLoadQuery").toString());

         dao.updateEa03(paramMap);
         
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            if( "1".equals(beforeLevel4) ) {
               // 기존에 존재함
               // update 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               paramMap.put("dbsql"         , paramMap.get("srcD2dDbRsltRflctQuery").toString());
               
               dao.updateEa03(paramMap);
            } else {
               // 기존에 존재하지 않음
               // insert 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               paramMap.put("sqlname"         , "Db2Db " + infId + " Result Check");
               paramMap.put("sqlnamedesc"      , "Db2Db " + infId + " Result Check Desc");
               paramMap.put("dbsql"         , paramMap.get("srcD2dDbRsltRflctQuery").toString());
               paramMap.put("txcommitunitcnt"   , "1000");
               paramMap.put("selectunitcnt"   , "1000");
               paramMap.put("delyn"         , "1");
               
               dao.insertEa03(paramMap);
            }
         } else {
            if( "1".equals(beforeLevel4) ) {
               // 현재는 삭제 되었으나 기존에 존재함
               // delete 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               
               dao.deleteEa03Detail(paramMap);
            }
         }
         
      } else if( "FD".equals(chkCase) ) {
         // file2db
         // ea04, ea05 update
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         paramMap.put("level4"         , "0"); // 송신 update 여부 source가 db인 경우만 사용
         
         dao.updateEa04(paramMap);
         
         // ea05 에는 1 row 수정
         // source
         paramMap.put("adptrcd"            , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"         , "1");
         paramMap.put("ftparchivedir"      , paramMap.get("srcF2dFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("srcF2dChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("srcF2dBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern"   , paramMap.get("srcF2dFileNm").toString());
         paramMap.put("file_enc"            , paramMap.get("srcF2dFileEnc").toString());
         
         dao.updateEa05(paramMap);
         
         // 파일 layout이 있을 경우 es06 테이블에 delete and insert
         dao.deleteEs06(paramMap);
         
          ObjectMapper jacksonMapper = new ObjectMapper();
          TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>(){};
          ArrayList<Map<String, String>> fileInfo = jacksonMapper.readValue(paramMap.get("gridF2d").toString(), typeReference);
          
          int rowVal = 1;
          
          for(Map<String, String> tmpObj : fileInfo) {
             paramMap.put("adptrcd"      , paramMap.get("tgtAdapter").toString());
             paramMap.put("intfidseq"   , "2");
             paramMap.put("layoutseq"   , String.valueOf(rowVal));
             paramMap.put("orderseq"      , String.valueOf(rowVal));
             paramMap.put("colsize"      , tmpObj.get("colsize"));
             paramMap.put("coldesc"      , tmpObj.get("coldesc"));
             paramMap.put("coltype"      , tmpObj.get("coltype"));
             paramMap.put("coldesceng"   , tmpObj.get("coldesceng"));
             
             dao.insertEs06(paramMap);
             
             rowVal += 1;
          }
         
         // target
         paramMap.put("adptrcd"         , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"      , "2");
         paramMap.put("dbsql"         , paramMap.get("tgtF2dDbLoadQuery").toString());
         
         dao.updateEa03(paramMap);
         
      } else if( "DF".equals(chkCase) ) {
         // db2file
         // ea03, ea04 update
         String strTrnsRsltRflctYn = paramMap.get("trnsRsltRflctYn").toString();
         
         paramMap.put("sndadptrcd"      , paramMap.get("srcAdapter").toString());
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            paramMap.put("level4"      , "1"); // 송신 update 여부 source가 db인 경우만 사용
         } else {
            paramMap.put("level4"      , "0"); // 송신 update 여부 source가 db인 경우만 사용
         }
         
         dao.updateEa04(paramMap);
         
         // ea03 에는 2 row 수정
         // source
         paramMap.put("adptrcd"         , paramMap.get("srcAdapter").toString());
         paramMap.put("intfidseq"      , "1");
         paramMap.put("dbsql"         , paramMap.get("srcD2fDbExtractQuery").toString());
         
         dao.updateEa03(paramMap);
         
         // target
         paramMap.put("adptrcd"            , paramMap.get("tgtAdapter").toString());
         paramMap.put("intfidseq"         , "2");
         paramMap.put("ftparchivedir"      , paramMap.get("tgtD2fFilePath").toString());
         paramMap.put("ftpcheckdir", paramMap.get("tgtD2fChkFilePath").toString());
         paramMap.put("ftpbackupdir", paramMap.get("tgtD2fBackupFilePath").toString());
         paramMap.put("ftpstorefilepattern", paramMap.get("tgtF2fFileNm").toString());
         paramMap.put("file_enc"            , paramMap.get("tgtD2fFileEnc").toString());
         
         dao.updateEa05(paramMap);   
         
         // 파일 layout이 있을 경우 es06 테이블에 delete -> insert
         dao.deleteEs06(paramMap);
         
          ObjectMapper jacksonMapper = new ObjectMapper();
          TypeReference<ArrayList<Map<String, String>>> typeReference = new TypeReference<ArrayList<Map<String, String>>>(){};
          ArrayList<Map<String, String>> fileInfo = jacksonMapper.readValue(paramMap.get("gridF2d").toString(), typeReference);
          
          int rowVal = 1;
          
          for(Map<String, String> tmpObj : fileInfo) {
             paramMap.put("adptrcd"      , paramMap.get("srcAdapter").toString());
             paramMap.put("intfidseq"   , "1");
             paramMap.put("layoutseq"   , String.valueOf(rowVal));
             paramMap.put("orderseq"      , String.valueOf(rowVal));
             paramMap.put("colsize"      , tmpObj.get("colsize"));
             paramMap.put("coldesc"      , tmpObj.get("coldesc"));
             paramMap.put("coltype"      , tmpObj.get("coltype"));
             paramMap.put("coldesceng"   , tmpObj.get("coldesceng"));
             
             dao.insertEs06(paramMap);
             
             rowVal += 1;
          }
         
         if( "Y".equals(strTrnsRsltRflctYn) ) {
            if( "1".equals(beforeLevel4) ) {
               // 기존에 존재함
               // update 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               paramMap.put("dbsql"         , paramMap.get("srcD2fDbRsltRflctQuery").toString());
               
               dao.updateEa03(paramMap);
            } else {
               // 기존에 존재하지 않음
               // insert 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               paramMap.put("sqlname"         , "db2file " + infId + " Result Check");
               paramMap.put("sqlnamedesc"      , "db2file " + infId + " Result Check Desc");
               paramMap.put("dbsql"         , paramMap.get("srcD2fDbRsltRflctQuery").toString());
               paramMap.put("txcommitunitcnt"   , "1000");
               paramMap.put("selectunitcnt"   , "1000");
               paramMap.put("delyn"         , "1");
               
               dao.insertEa03(paramMap);               
            }
         } else {
            if( "1".equals(beforeLevel4) ) {
               // 현재는 삭제 되었으나 기존에 존재함
               // delete 처리
               paramMap.put("adptrcd"         , paramMap.get("rstAdapter").toString());
               paramMap.put("intfidseq"      , "3");
               
               dao.deleteEa03Detail(paramMap);
            }
         }
      }
   }   

   public void updateSndAdpt(HashMap<String, Object> paramMap) throws Exception {
      
      if (paramMap.get("batchType").toString().startsWith("D")) {
         dao.sndAdptDbUpdate(paramMap);
      } else {
         dao.sndAdptFileUpdate(paramMap);
      }      
   }      
   
   public void updateRcvAdpt(HashMap<String, Object> paramMap) throws Exception {
      
      if (paramMap.get("batchType") != null && paramMap.get("batchType").toString().endsWith("D")) {
         dao.rcvAdptDbUpdate(paramMap);
      } else {
         if (paramMap.get("adptrKind") != null && paramMap.get("adptrKind").toString().equals("1")) {
            dao.rcvAdptDbUpdate(paramMap);  // DF 수신 후 송신DB 업데이트 쿼리 등록
         } else {
            dao.rcvAdptFileUpdate(paramMap);
         }
      }      
   }   

   public void delete(HashMap<String, Object> paramMap) throws Exception {
      dao.deleteWholeInterface((String)paramMap.get("intfId"));
   }

   public HashMap<String, Object> adapterList(int startNum,int endNum, HashMap<String,Object> paramap) throws Exception {
       
      // 전체 목록수 얻기
      int totalCount = dao.adapterListCount(paramap);

      paramap.put("startNum" , startNum);// 시작 record
      paramap.put("endNum"   , endNum);// 끝 record

      List<Map<String, Object>> list = dao.adapterList(paramap);

      HashMap<String, Object> map = new HashMap<String, Object>();

      map.put("totalCount", totalCount);

      map.put("list", list);

      return map;

   }
   
   @SuppressWarnings("unchecked")
   public HashMap<String,String> mkInserSqlForIntf(HashMap<String, Object> paramMap) throws Exception {
      
      StringBuffer intfInserSql = new StringBuffer();

      List<String> intfIdList = new ArrayList<String>(); 
      if (paramMap.get("intfIdList") != null) {
         intfIdList = Arrays.asList(paramMap.get("intfIdList").toString().split(","));
      }
      for (String intfId : intfIdList) {
         HashMap<String, Object> intfInfo = (HashMap<String, Object>)selectDetail(intfId).get("detail");

         // ADAPTER GROUP
         String[] columnList = {"INTFID","INTFNAME","INTFDESC","WORKGRPCD","SNDADPTRCD","SNDADPTRCDSEQ","BATCHTYPE","REGDATE","REGUSERID",
                           "MODDATE","MODUSERID","INTFSTARTDATE","INTFENDDATE","DELYN","EVENTCALLVAL","POSTJOBHOSTNAME","POSTJOBPORTNONAME",
                           "POSTJOBUID","POSTJOBUSERPWDNAME","POSTJOBCMD","LEVEL4"};
         List<String> columnArr = Arrays.asList(columnList);
         intfInserSql.append("INSERT INTO EAIPKG.TSEAIEA04 (");
         
         // 필드명 입력
         for (String column : columnArr) {
            intfInserSql.append((column.equals(columnArr.get(columnArr.size()-1))) ? column : column+",");
         }
         intfInserSql.append(") VALUES (");
         // 필드값 입력
         for (String column : columnArr) {
            if (column.equals(columnArr.get(columnArr.size()-1))) {
               intfInserSql.append("'"+(intfInfo.containsKey(column) ? intfInfo.get(column) : "")+"');\n");
            } else {
               intfInserSql.append("'"+(intfInfo.containsKey(column) ? intfInfo.get(column) : "")+"',");
            }
         }
      }
      
      HashMap<String,String> retMap = new HashMap<String,String>(); 
      if (paramMap.get("fileName") != null) {
         OutputStream output = null;
         try {
            String sqlDownloadPath = getProperties("SQL_DOWNLOAD", "DOWNLOAD_PATH");
            String sqlDownloadFile = sqlDownloadPath + paramMap.get("fileName").toString();          
            output = new FileOutputStream(sqlDownloadFile);
            if (sqlDownloadPath != null) {
               byte[] bt = intfInserSql.toString().getBytes();
               output.write(bt);
               output.close();
            }
            retMap.put("path", sqlDownloadPath);
         } catch (Exception e) {
            logger.error( e.getMessage(), e);
         } finally {
            if(output != null) try { output.close(); } catch(Exception ee) {logger.error( ee.getMessage(), ee);}
         }
      } else if (paramMap.get("svrType") != null) {
         retMap = SqlUtil.executeSql(intfInserSql.toString(), "ISG_"+paramMap.get("svrType").toString().toUpperCase());
      }
      
      return retMap;
   }
   
   private String getProperties(String propGroup, String propName) throws Exception {
      HashMap<String,Object> params = new HashMap<String,Object>();
      params.put("prptyGroupName", propGroup);
      params.put("prptyName", propName);
      
      HashMap<String, Object> props = adaptdao.getProperties(params);
      
      return props.get("PRPTYDETAIL").toString();
   }

   public List<Map<String, Object>> selectAllSourceAdapters() {
      return adaptdao.selectAllSourceAdapters();
   }

   public List<Map<String, Object>> selectAllTargetAdapters() {
      return adaptdao.selectAllTargetAdapters();
   }

   public HashMap<String, Object> selectListBatch(int startNum,int endNum, HashMap<String,Object> paramap) throws Exception {
       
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

   public InterfaceDeploy insertInterfaceFromJson(MultipartFile file) throws Exception {

      if (file.isEmpty()) {
         throw new IOException("File is empty");
      }

      try (InputStream inputStream = file.getInputStream()) {
         InterfaceDeploy deploy = objectMapper.readValue(inputStream, InterfaceDeploy.class);
         interfaceDeployService.saveDeploy(deploy);

         return deploy;
      }

   }
   
}
