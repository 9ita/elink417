package com.eactive.eai.rms.onl.loader.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.log4j.Logger;
// [수정 2025-12-27] jdom2 마이그레이션 - jdom2 라이브러리 사용
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.Command;
import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.interceptor.InterceptorSkipController;
import com.eactive.eai.rms.common.util.CommonConstants;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;
import com.eactive.eai.rms.onl.common.util.DateUtil;
import com.eactive.eai.rms.onl.common.util.FileUtils;
import com.eactive.eai.rms.onl.common.util.FileWriteUtil;
// [수정 2025-12-29] JPA 마이그레이션 - TransactionLoader2Service 사용
import com.eactive.eai.rms.onl.loader.service.TransactionLoader2Service;

@Controller
@RequestMapping("/loader2.do")
public class Loader2Controller implements InterceptorSkipController {

    private static final Log logger = LogFactory.getLog(Loader2Controller.class);
    private static final Logger SMS_LOGGER = Logger.getLogger("SMS_LOGGER");
    
    private static final String resultView ="common/loadResult";

   
    @Autowired 
    @Qualifier("monitoringContext")
    private MonitoringContext monitoringContext;

    // [수정 2025-12-29] JPA 마이그레이션 - TransactionLoader2Service 사용
    @Autowired
    @Qualifier("loader2Service")
    private TransactionLoader2Service loaderService;
    
 /*   @Autowired
    @Qualifier("eaiServerInfoService")
    private EaiServerInfoService eaiServerInfoService;
    */

    
    /** The agentUtil service. */
    @Autowired
    @Qualifier("onlAgentUtilService")
    public AgentUtilService onlAgentUtilService;    
    
    /** The agentUtil service. */
    @Autowired
    @Qualifier("bapAgentUtilService")
    public AgentUtilService bapAgentUtilService;
    
    
   /**
     * 형상관리에서 layout을 로딩한다.
     * *
     * @param request
     * @param response
     * @param schema
     * @return
     * @throws Exception
     */
    @RequestMapping( params ={"cmd=layout","control=upload"})
    public ModelAndView EIMSLoad(HttpServletRequest request, HttpServletResponse response ,String method,
    		String serviceType , String bzwkDstcd, String fileName, String actionType) throws Exception {
    	
    	logger.debug("LoaderLogging	layoutLoad upload2");
    	logger.info("[EIMSLoad] actionType: " + actionType);

    	// actionType 기본값 설정 (U: 업로드)
    	if (actionType == null || actionType.isEmpty()) {
    		actionType = "U";
    	}

    	long sTotalTime = System.currentTimeMillis();
    	
    	//logger.info("-----layout Upload Mem Start-----");
        String iomapPath = "";
        if("aio".equals(method)){
        	iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_AIO_PATH); //사용안함
        }else{
        	iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_PATH)+"layout/"; //배포 xml move 작업 디렉토리
        }
        
        String iomapDeployPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DEPLOY_PATH); //xml 파일 배포되는 디렉토리
        iomapDeployPath = iomapDeployPath.replace("${serviceType}", serviceType);
        
        String backupPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_AFTER_UPLOAD_PATH);     
        String[] temp = fileName.split("[.]");
        
    	logger.debug("EIMSLoad  iomapPath .........................."+iomapPath);
    	logger.debug("EIMSLoad  iomapDeployPath .........................."+iomapDeployPath);
        
//        if (!DataSourceTypeManager.isDynamic(serviceType)){
//        	HashMap<String,String> result = new HashMap<String,String>();
//	    	result.put("status", "error");
//	    	result.put("message", "정의 되지 않은 서비스 타입입니다. 받은 서비스 타입="+ serviceType);
//        	return new ModelAndView(resultView, "result", result);
//        }
    
        
        try{
        	//logger.debug("layoutLoad2  serviceType ...............................222222222222222"+serviceType);
        	request.getSession().setAttribute(CommonConstants.SERVICE_TYPE_KEY, serviceType);
        	
        	HashMap result = null;//온라인 메모리반영 결과
        	long sTimeForDb = System.currentTimeMillis();
        	long eTimeForDb = 0;
		    long dbTime = 0;
		    long sTimeForMem = 0;
		    
        	//전문 업로드 처리
	        if ("xml".equals(temp[1])){
	        	//logger.info("-----layout UpLoad Db Start-----");
	        	
	        	/**************************
	        	 * file move
	        	 
	        	String today =DateUtil.getDateTime("yyyyMMdd");
	        	String newFileName = fileName+"."+today+"."+System.currentTimeMillis();
	        	try{
	        		Boolean isMoved = FileUtils.moveFile(iomapDeployPath, iomapPath, fileName, newFileName);
	        		if(isMoved){
	        			logger.info(fileName + " is moved to " + iomapPath+newFileName);
	        		}else{
	        			logger.info(fileName + " is Not moved to " + iomapPath+newFileName);
	        		}
	        	}catch(Exception e){
	        		throw new Exception("배포File move 오류. 파일:"+iomapDeployPath+fileName);
	        	}
	        	*/
	        	
	        	/**********************************
	        	 * FILE READ
	        	 */
	        	BufferedReader br = null;
	        	StringBuffer sb = new StringBuffer();
	        	
	        	try {
	    	    	File srcFile = new File(iomapPath+fileName);
	    	    	
	    	    	if(!srcFile.exists() || !srcFile.isFile()){
	    	    		throw new Exception("변환할 File이 존재하지 않습니다. 파일:"+iomapPath+fileName);
	    	    	}
	    	    	
	    	    	//br = new BufferedReader(new FileReader(srcFile));
	    	    	br = new BufferedReader(new InputStreamReader(new FileInputStream(srcFile), "UTF-8"));	  
	    	    	String line = "";
	    	    	while ((line=br.readLine()) != null){
	    	    		sb.append(line.trim());	    		
	    	    	}	    	
	        	} finally {
	        		try {
	    				if(br != null)br.close();
	    			} catch (IOException e) {
	    				e.printStackTrace();
	    			}
	        	}
	        	
	        	//parsing할 xml string
	        	String readXml = sb.toString();
	        	//logger.debug("readXml ===UTF-8=================="+readXml);

	        	// [수정 2025-12-27] jdom2 마이그레이션 - SAXBuilder로 XML 파싱
	        	SAXBuilder builder = new SAXBuilder();
	        	Document doc = builder.build(new StringReader(readXml));

	        	// [수정 2025-12-27] jdom2 마이그레이션 - jdom2 XPath로 element 검색
	        	XPathFactory xpathFactory = XPathFactory.instance();
	        	XPathExpression<Element> expr = xpathFactory.compile("//interface", org.jdom2.filter.Filters.element());

	        	Element interfaceElement = expr.evaluateFirst(doc);

	        	HashMap<String,String>  interfaceMap = loaderService.getIterfaceType(interfaceElement);
	        	
	        	DataSourceType dt = DataSourceTypeManager.getDataSourceType(serviceType);
	            if(dt == null){
	            	HashMap<String,String> result2 = new HashMap<String,String>();
	    	    	result2.put("status", "error");
	    	    	result2.put("message", "정의 되지 않은 서비스 타입입니다. 받은 서비스 타입="+ serviceType);
	    	    	
	    	    	//SMS
	    	    	SMS_LOGGER.error("전문배포오류, 인터페이스ID : "+temp[0]);
	    	    	
	            	return new ModelAndView(resultView, "result", result2);
	            }
	        	//DataSourceContextHolder.setDataSourceType(dt);<-----필요한가??????	        	
	        	request.getSession().setAttribute(CommonConstants.SERVICE_TYPE_KEY, serviceType);
	        	
	        	//interface_type : 1-온라인대내, 2-온라인대외, 3-배치DB, 4-배치파일
	        	//온라인, 배치 분기
	        	if("2".equals(interfaceMap.get("interface_type"))){

	        		HashMap<String,Object> rsltMap = loaderService.insertEIMSLoad(method, serviceType, bzwkDstcd, fileName, interfaceElement, actionType);
	        		
	        		//loaderService exception 발생시 20210629
	        		if("error".equals(rsltMap.get("status")) ){
	        			throw new Exception((String)rsltMap.get("message"));
	        		}
	        		
	        		
	        		// [수정 2026-01-09] targetnames → targetnames (파일 기반에서 데이터 이름 기반으로 변경)
	        		String[] targetnames = (String[])rsltMap.get("targetnames");
		        	String stdMsgKey = (String)rsltMap.get("stdMsgKey");  //내부표준메시지 관리 key

			        eTimeForDb = System.currentTimeMillis();
			        dbTime = eTimeForDb-sTimeForDb;
		        	sTimeForMem = System.currentTimeMillis();

		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand") , targetnames[0] );
		        	logger.info("syncResult ReloadLayoutCommand1: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadLayoutCommand1: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand") , targetnames[1] );
		        	logger.info("syncResult ReloadLayoutCommand2: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadLayoutCommand2: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand") , targetnames[2] );
		        	logger.info("syncResult ReloadLayoutCommand3: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadLayoutCommand3: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand") , targetnames[3] );
		        	logger.info("syncResult ReloadLayoutCommand4: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadLayoutCommand4: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadTransformCommand") , targetnames[4] );
		        	logger.info("syncResult ReloadTransformCommand1: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadTransformCommand1: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.transfor mer.ReloadTransformCommand") , targetnames[5] );
		        	logger.info("syncResult ReloadTransformCommand2: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadTransformCommand2: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	//인터페이스 배포
		        	result = syncResult(new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand") , targetnames[6] );//interface에 transform정보 반영
		        	logger.info("syncResult ReloadEAIMessageCommand: "+result.toString());
		        	if (((String)result.get("status")).equals("error")){
		        		logger.error("[RELOAD ERROR] syncResult ReloadEAIMessageCommand: "+result.toString());
		        		//throw new Exception((String)result.get("message"));//
		        	}
		        	
		        	//타발인 경우 내부표준메시지 동기화
		        	if (stdMsgKey != null){
			        	result = syncResult(new CommonCommand("com.eactive.eai.agent.stdmessage.ReloadSTDMessageCommand") ,  stdMsgKey);//
			        	logger.info("syncResult ReloadSTDMessageCommand: "+result.toString());
			        	if (((String)result.get("status")).equals("error")){
			        		logger.error("[RELOAD ERROR] syncResult ReloadSTDMessageCommand: "+result.toString());
			        		//throw new Exception((String)result.get("message"));//
			        	}
		        	}
		        	
	        	}  else {
	        		throw new Exception("[_interface_type error]. The interface_type should be 2 or 4, but "+interfaceMap.get("interface_sys_cd"));
	        	}
	        	
	        	//동기화 오류 제외 처리. 20210603
    			//if("D".equals(System.getProperty("eai.systemmode")))result.put("status","success");
    			result.put("status","success");
    			
	        	if (((String)result.get("status")).equals("error")){
	        		throw new Exception((String)result.get("message"));//
	        	}
	        	
	       	} else {
	       		throw new Exception("정의되지 않은 파일 확장자 오류");//
	       	}
        	
        	/**
        	 * to-do : R2가 있는지 판단여부..가 필요함.
        	if(targetnames[7] != null && !"".equals(targetnames[7])){
	        	result = syncResult(new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand") , targetnames[7] ); //기관 async일경우..
	        	logger.info("syncResult ReloadLayoutCommand: "+result.toString());
	        	if (((String)result.get("status")).equals("error")){
	        		throw new Exception((String)result.get("message"));//
	        	}
        	}
        	*/
        	
        	long eTimeForMem = System.currentTimeMillis();
        	long memTime = eTimeForMem-sTimeForMem;
        	//logger.info("2:Memory Processed Time : " + (eTimeForMem-sTimeForMem));
	        
	        long eTotalTime = System.currentTimeMillis();
	        long totTime = eTotalTime-sTotalTime;
        	//logger.info("           FILENAME                DB                TOTAL" );
        	logger.info("EIMS Loading success for file, "+fileName+"          "+dbTime+"         "+totTime);

        	/******************************************
        	 * FILE BACK UP MOVE
        	 */
        	if (!((String)result.get("status")).equals("error")){
	        	//String today =DateUtil.getDateTime("yyyyMMdd");
	        	//String newFileName = fileName+"."+today+"."+System.currentTimeMillis();
	        	String newFileName = fileName;
	        	try {
	        		Boolean isMoved = FileUtils.moveFile(iomapPath, backupPath, fileName, newFileName);
	        		if(isMoved){
	        			logger.info(fileName + " is moved to " + backupPath+newFileName);
	        		}else{
	        			logger.info(fileName + " is NOT moved to " + backupPath+newFileName);
	        		}
	        	} catch(Exception e){
	        		logger.info("Failed to move File");
	        	}
        	}

	        return new ModelAndView(resultView, "result", result.toString());
	        
	    }catch(Exception e){
	    	
	    	logger.error("EIMS Load Exception " +e.getMessage(),e);
	    	HashMap<String,String> result = new HashMap<String,String>();
	    	//_NO FEP INTERFACE ERROR_
	    	if(e.getMessage().indexOf("[_interface_type error]")>-1 
	    			|| e.getMessage().indexOf("[_no_mfep_ interface error_]")>-1){
	    		result.put("status", "success");
		    	result.put("message", e.getMessage());
	    	} else {
	    		result.put("status", "error");
		    	result.put("message", e.getMessage());
	    	}
	    	
	    	//SMS 20200306
	    	SMS_LOGGER.error("전문배포오류, 인터페이스ID : "+temp[0]);
	    	
	    	return new ModelAndView(resultView, "result", result);
	    }  
    }
    
        
    private HashMap syncResult(Command command ,String fileName ) throws Exception {
        //layout 동기화 service 에는 transaction 때문에 문제의 소지가 있음
        HashMap receive =new HashMap(); 
		String[] name = fileName.split("\\.");
		if (name.length > 0 &&  name[0] != null){
			command.setArgs(name[0]);
			receive = onlAgentUtilService.broadcast(command);
		}

        String status = "success";
        for (Object o : receive.keySet()){
        	String key = (String)o;
        	if (receive.get(key) == null || !"success".equals(receive.get(key)) ){
    			status = "error";
    			break;
        	}
        }
        HashMap result = new HashMap();
        result.put("status", status);
        result.put("message", receive.toString());
        
        if (logger.isInfoEnabled()){
        	logger.info(this.getClass().toString()+"] command = "+command.getClass().toString()+ " fileName="+fileName + " status = " + status + " message = " + receive.toString());
        }
    	
    	return result;
    }    
    
 
    /**
     * 
     * adapterType = "RST"
     * @param request
     * @param response
     * @param serviceType
     * @param adapterType
     * @param searchAdapterGroup
     * @return
     * @throws Exception
     */
    @RequestMapping(params ={"cmd=admin","control=stop"})
	private ModelAndView stopAllInAdaptor(HttpServletRequest request, HttpServletResponse response, String control,
			String serviceType, String adapterType, String searchAdapterGroup, String instName
			) throws Exception {

		if (logger.isDebugEnabled())logger.debug("stopAllInAdaptor()");
		Map<String,Object> rsltMap = new HashMap<String,Object>();
		rsltMap.put("message", "");
		Map resultMap = null; 
		
		adapterType = "WBT";
	//	resultMap = loaderService.stopAllInAdaptor(serviceType, adapterType, searchAdapterGroup, instName, control.toUpperCase() );
		if (resultMap != null){
			rsltMap.put("rslt"  , (String)resultMap.get("rslt")); 
			rsltMap.put("message"  , (String)rsltMap.get("message") + (String)resultMap.get("message")); 
		}
		
		adapterType = "NET";
	//	resultMap = loaderService.stopAllInAdaptor(serviceType, adapterType, searchAdapterGroup, instName, control );
		if (resultMap != null){
			rsltMap.put("rslt"  , (String)resultMap.get("rslt")); 
			rsltMap.put("message"  , (String)rsltMap.get("message") + (String)resultMap.get("message")); 
		}
		
		ModelAndView modelAndView = new ModelAndView("jsonView",rsltMap);
		return modelAndView;

	}

    /**
     * [추가 2026-01-14] 인터페이스 관련 데이터 삭제
     * [수정 2026-01-15] fileName → interfaceId로 변경, bzwkDstcd 파라미터 추가
     * cmd=layout, control=delete
     *
     * @param request
     * @param response
     * @param serviceType 서비스 타입 (예: FEP)
     * @param bzwkDstcd 업무구분코드 (예: CBS)
     * @param interfaceId 인터페이스 ID (예: CBSOR0000005)
     * @return 삭제 결과
     * @throws Exception
     */
    @RequestMapping(params = {"cmd=layout", "control=delete"})
    public ModelAndView EIMSDelete(HttpServletRequest request, HttpServletResponse response,
    		String serviceType, String bzwkDstcd, String interfaceId, String actionType) throws Exception {

    	logger.info("[EIMSDelete] 삭제 요청 - serviceType: " + serviceType + ", bzwkDstcd: " + bzwkDstcd + ", interfaceId: " + interfaceId + ", actionType: " + actionType);

    	// actionType 기본값 설정 (D: 삭제)
    	if (actionType == null || actionType.isEmpty()) {
    		actionType = "D";
    	}

    	HashMap<String, Object> result = new HashMap<>();

    	try {
    		// 필수 파라미터 검증
    		if (interfaceId == null || interfaceId.isEmpty()) {
    			result.put("status", "error");
    			result.put("message", "interfaceId 파라미터가 필요합니다.");
    			return new ModelAndView(resultView, "result", result);
    		}

    		// [수정 2026-01-27] 파일명에서 interfaceId 추출 (확장자 제거)
    		if (interfaceId.contains(".")) {
    			interfaceId = interfaceId.split("\\.")[0];
    			logger.info("[EIMSDelete] 확장자 제거 - interfaceId: " + interfaceId);
    		}

    		if (serviceType == null || serviceType.isEmpty()) {
    			serviceType = "FEP"; // 기본값
    		}

    		if (bzwkDstcd == null || bzwkDstcd.isEmpty()) {
    			bzwkDstcd = ""; // 기본값 빈 문자열
    		}

    		logger.info("[EIMSDelete] 삭제 대상 - interfaceId: " + interfaceId + ", bzwkDstcd: " + bzwkDstcd);

    		// 삭제 서비스 호출
    		result = loaderService.deleteEIMSData(interfaceId, serviceType, bzwkDstcd, actionType);

    		logger.info("[EIMSDelete] 삭제 완료 - " + result.get("message"));

    		// 메모리 동기화 (ALL로 전체 재로딩)
    		HashMap syncResult;

    		// Layout 메모리 동기화
    		syncResult = onlAgentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand", "ALL"));
    		logger.info("[EIMSDelete] ReloadLayoutCommand ALL: " + syncResult.toString());

    		// Transform 메모리 동기화
    		syncResult = onlAgentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.transformer.ReloadTransformCommand", "ALL"));
    		logger.info("[EIMSDelete] ReloadTransformCommand ALL: " + syncResult.toString());

    		// EAIMessage 메모리 동기화
    		syncResult = onlAgentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand", "ALL"));
    		logger.info("[EIMSDelete] ReloadEAIMessageCommand ALL: " + syncResult.toString());

    		// STDMessage (내부표준메시지) 메모리 동기화
    		syncResult = onlAgentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.stdmessage.ReloadSTDMessageCommand", "ALL"));
    		logger.info("[EIMSDelete] ReloadSTDMessageCommand ALL: " + syncResult.toString());

    	} catch (Exception e) {
    		logger.error("[EIMSDelete] 삭제 중 오류 발생", e);
    		result.put("status", "error");
    		result.put("message", e.getMessage());
    	}

    	return new ModelAndView(resultView, "result", result);
    }



}
