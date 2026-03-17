package com.eactive.eai.rms.onl.loader.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.filter.Filters;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.eactive.eai.transformer.layout.ItemDataType;
import com.eactive.eai.transformer.layout.ItemNodeType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.common.b2bextractor.loader.B2BExtractLoader;
import com.eactive.eai.common.bizkey.loader.BizKeyLoader;
import com.eactive.eai.common.message.loader.CondPerRtgInfoLoader;
import com.eactive.eai.common.message.loader.EAIMessageLoader;
import com.eactive.eai.common.message.loader.EAIReferenceMessageLoader;
import com.eactive.eai.common.message.loader.ServiceMessageLoader;
import com.eactive.eai.common.stdmessage.loader.StandardMessageInfoLoader;
import com.eactive.eai.common.submessage.loader.SubMessageInfoLoader;
import com.eactive.eai.common.util.StringUtil;
import com.eactive.eai.data.entity.onl.adapter.Adapter;
import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.entity.onl.adapter.AdapterProp;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtract;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtractId;
import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntity;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntityId;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessage;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessageId;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItemId;
import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItem;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItemId;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntityId;
import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.data.entity.man.monitoringCode.service.MonitoringCodeService;
// [추가 2026-01-16] MMILog JPA Entity import (TSEAIRM26 배포이력)
import com.eactive.eai.rms.data.entity.man.mmilog.MMILog;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogId;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogRepository;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupEMSRepository;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupService;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterPropService;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;
import com.eactive.eai.rms.onl.common.exception.BizException;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;
import com.eactive.eai.rms.onl.common.util.DateUtil;
import com.eactive.eai.rms.onl.common.util.FileWriteUtil;
import com.eactive.eai.rms.onl.loader.dao.LoaderDao;
import com.eactive.eai.rms.onl.loader.dto.InterfaceDataDto;
import com.eactive.eai.rms.onl.loader.dto.LayoutDataDto;
import com.eactive.eai.rms.onl.loader.dto.ParsedDataDto;
import com.eactive.eai.rms.onl.loader.dto.TransformDataDto;
import com.eactive.eai.transformer.layout.loader.LayoutItemLoader;
import com.eactive.eai.transformer.layout.loader.LayoutLoader;
import com.eactive.eai.transformer.transform.loader.TransformLoader;
import com.eactive.eai.rms.onl.loader.converter.EntityConverter;
import com.eactive.eai.rms.onl.loader.history.DeployHistoryManager;
import com.eactive.eai.rms.onl.loader.adapter.AdapterResolver;
import com.eactive.eai.rms.onl.loader.parser.ParsingContext;

@Service("loader2Service")
public class TransactionLoader2ServiceImpl extends BaseService implements TransactionLoader2Service {

	/** The monitoring context. */
	@Autowired
	@Qualifier("monitoringContext")
	private transient MonitoringContext monitoringContext;

	@Autowired
	@Qualifier("loaderDao")
	private LoaderDao dao;

	@Autowired
	private LayoutLoader layoutLoader;

	@Autowired
	private LayoutItemLoader layoutItemLoader;

	@Autowired
	private TransformLoader transformLoader;

	@Autowired
	private EAIMessageLoader eaiMessageLoader;

	@Autowired
	private AdapterGroupEMSRepository adapterGroupEMSRepository;

	@Autowired
	private ServiceMessageLoader serviceMessageLoader;

	@Autowired
	private EAIReferenceMessageLoader eaiReferenceMessageLoader;

	@Autowired
	private CondPerRtgInfoLoader condPerRtgInfoLoader;

	@Autowired
	private BizKeyLoader bizKeyLoader;

	@Autowired
	private StandardMessageInfoLoader standardMessageInfoLoader;

	@Autowired
	private SubMessageInfoLoader subMessageInfoLoader;

	@Autowired
	private B2BExtractLoader b2bExtractLoader;

	@Autowired
	private AdapterGroupService adapterGroupService;

	@Autowired
	private MonitoringCodeService monitoringCodeService;

	@Autowired
	private AdapterPropService adapterPropService;

	@Autowired
	private UnifBwkTpService unifBwkTpService;

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private MMILogRepository mmiLogRepository;

	@Autowired
	@Qualifier("onlAgentUtilService")
	public AgentUtilService agentUtilService;

	@Autowired
	private EntityConverter entityConverter;

	@Autowired
	private DeployHistoryManager deployHistoryManager;

	@Autowired
	private AdapterResolver adapterResolver;

	@Autowired
	private com.eactive.eai.common.property.loader.PropGroupLoader propGroupLoader;

	public TransactionLoader2ServiceImpl() {
		super();
	}
	private static final Logger logger = Logger.getLogger(TransactionLoader2ServiceImpl.class);
	private static final Logger SMS_LOGGER = Logger.getLogger("SMS_LOGGER");
	
	/** EIMS에 영문 필드 중복 표기 방식: 필드명 뒤에 _DUP[0-9] */
	public static String EIMS_DUP_PATTERN = "\\_DUP[0-9]$";
	
    private final String _EXCLUDE = "_MAPPING_EXCLUDE";  //매핑제외항목
    private final String _HEADERYN = "_HEADERYN"; //EIMS 헤더여부 Y/N
    private final String _ITEM_TYPE = "_ITEM_TYPE"; //EIMS item type, F-field,G-grid,C-column
	private final String _ENCY_FMCD = "_ENCY_FMCD";
	
	/** EIMS Data type. N:Number, D:Decimal  */
    private final String _DATA_TYPE = "_DATA_TYPE";
    private final String _ITEM_LEN = "_ITEM_LEN"; //EIMS item length
    
    private ParsingContext parsingContext = null;
	/**
	 * layout loading
	 */
	public void insertLayoutLoading(LayoutDataDto layoutData) throws Exception {
		if(layoutData == null) return;

		// TSEAITR07 - Layout 정보
		List<HashMap<String, String>> layoutList = layoutData.getLayoutList();
		if(layoutList != null && !layoutList.isEmpty()){
			// VERSION 정보 없을 경우 "00000" 로 셋팅
			for (HashMap<String, String> hm : layoutList) {
				if (hm != null && !hm.containsKey("VERINFO")){
					hm.put("VERINFO", "00000");
				}
			}

			List<LayoutEntity> layoutEntities = entityConverter.convertToLayoutEntities(new ArrayList(layoutList));
			layoutLoader.saveAll(layoutEntities);
		}

		// TSEAITR08 - Layout Item 정보
		List<HashMap<String, String>> layoutItemList = layoutData.getLayoutItemList();
		if(layoutItemList != null && !layoutItemList.isEmpty()){
			List<LayoutItemEntity> layoutItemEntities = entityConverter.convertToLayoutItemEntities(new ArrayList(layoutItemList));
			layoutItemLoader.saveAll(layoutItemEntities);
		}
	}

	// [삭제 2026-01-24] EntityConverter로 이동: convertToLayoutEntities, convertToLayoutItemEntities, toInteger

    public String getIterfaceType(String srcPath,String srcFileName) throws Exception{
    	
    	BufferedReader br = null;
    	StringBuffer sb = new StringBuffer();
    	
    	try {
	    	File srcFile = new File(srcPath+srcFileName);
	    	
	    	if(!srcFile.exists() || !srcFile.isFile()){
	    		throw new Exception("변환할 File이 존재하지 않습니다. 파일:"+srcPath+srcFileName);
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
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
    	}
    	
    	String interface_type = "";
    	//parsing할 xml string
    	String readXml = sb.toString();
    	//logger.debug("readXml ===UTF-8=================="+readXml);

    	// [수정 2025-12-27] jdom2 마이그레이션 - SAXBuilder 사용
    	SAXBuilder builder = new SAXBuilder();
    	Document doc = builder.build(new StringReader(readXml));

    	XPathFactory xpathFactory = XPathFactory.instance();
    	XPathExpression<Element> expr = xpathFactory.compile("//interface", Filters.element());

    	Element interfaceElement = expr.evaluateFirst(doc);
    	if(interfaceElement != null) {
    		List<Element> children = interfaceElement.getChildren();
    		for (Element childElement : children){
	    	if("attribute".equals(childElement.getName())){
				interface_type = childElement.getAttributeValue("interface_type");
	    	}
    		}
    	}
    	logger.debug("getIterfaceType() element--->"+interfaceElement);
    	logger.debug("getIterfaceType() interface_type--->"+interface_type);
    	return interface_type;
    }

    /**
     * [추가 2025-12-27] jdom2 마이그레이션 - Element 객체에서 interface 타입 추출
     * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
     */
    public HashMap<String,String> getIterfaceType(Element element) throws Exception {
    	HashMap<String,String> interfaceMap = new HashMap<String,String>();
    	String interface_type = "";
    	String interface_id = "";

    	if(element != null) {
    		List<Element> children = element.getChildren();
    		for (Element childElement : children){
    			if("attribute".equals(childElement.getName())){
    				if(childElement.getAttributeValue("interface_type") != null) {
    					interface_type = childElement.getAttributeValue("interface_type");
    				}
    				if(childElement.getAttributeValue("id") != null) {
    					interface_id = childElement.getAttributeValue("id");
    				}
    			}
    		}
    	}
    	interfaceMap.put("interface_type", interface_type);
    	interfaceMap.put("interface_id", interface_id);

    	logger.debug("getIterfaceType(Element) interface_type--->"+interface_type);
    	logger.debug("getIterfaceType(Element) interface_id--->"+interface_id);

    	return interfaceMap;
    }

    // [추가 2026-01-04] EntityManager flush() 사용을 위해 @Transactional 추가
    // [수정 2026-01-15] actionType 파라미터 추가 (U: 업로드, D: 삭제)
    @Transactional
    public HashMap<String,Object> insertEIMSLoad(String method, String serviceType , String bzwkDstcd, String fileName, Element element, String actionType) throws Exception {
    	logger.debug("LoaderLogging	layoutLoad upload2");

    	// [추가 2026-01-12] 영속성 컨텍스트 초기화 - 이전 트랜잭션의 orphan 엔티티 문제 방지
    	entityManager.clear();

    	long sTotalTime = System.currentTimeMillis();
    	HashMap<String,Object> rsltMap = new HashMap<String,Object>();

    	//logger.info("-----layout Upload Mem Start-----");
        String iomapPath = "";
        if("aio".equals(method)){
        	iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_AIO_PATH);
        }else{
        	iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_PATH);
        }
        
        String savePath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_AFTER_UPLOAD_PATH);
        // [수정 2025-12-27] DTO 기반으로 변경 - 파일 경로 변수들 제거 (더 이상 파일 읽기/쓰기 안함)
        String subPath = FileWriteUtil.LAYOUT + File.separator;

    	logger.debug("layoutLoad2  iomapPath .........................."+iomapPath);
    	logger.debug("layoutLoad2  subPath .............................."+subPath);

        
        try{
        	//logger.debug("layoutLoad2  serviceType ...............................222222222222222"+serviceType);

        	long sTimeForDb = System.currentTimeMillis();
        	long eTimeForDb = 0;
		    long dbTime = 0;
		    long sTimeForMem = 0;
		    
		    // [수정 2025-12-27] DTO 기반으로 변경 - 파일 생성 없이 직접 DTO로 처리
        	String targetPath = iomapPath + subPath;

        	ParsedDataDto parsedData = parseEaiXmlToDto(targetPath, element);

        	// Layout 데이터 로딩 (4개: AS, KS, KR, AR)
        	List<LayoutDataDto> layoutDataList = parsedData.getLayoutDataList();
        	List<TransformDataDto> transformDataList = parsedData.getTransformDataList();
        	InterfaceDataDto interfaceData = parsedData.getInterfaceData();

        	// [수정 2026-01-09] targetfilenames → targetnames (파일 기반에서 데이터 이름 기반으로 변경)
        	// targetnames 배열 생성 (Layout 4개 + Transform 2개 + Interface 1개 = 7개)
        	String[] targetnames = new String[7];
        	int idx = 0;

        	// [DEBUG 2026-01-09] Layout 데이터 확인
        	logger.info("[DEBUG] layoutDataList 크기: " + layoutDataList.size());
        	for(int i=0; i<layoutDataList.size(); i++) {
        		LayoutDataDto ld = layoutDataList.get(i);
        		logger.info("[DEBUG] Layout[" + i + "] name=" + ld.getLayoutName() + ", layoutList size=" + (ld.getLayoutList() != null ? ld.getLayoutList().size() : "null") + ", layoutItemList size=" + (ld.getLayoutItemList() != null ? ld.getLayoutItemList().size() : "null"));
        	}

        	// [수정 2026-01-12] 기존 데이터 삭제를 모든 INSERT 전에 수행
        	// - 동일 트랜잭션 내에서 INSERT 후 DELETE 시 DB 락 경합 발생
        	// - 따라서 삭제를 먼저 수행하여 락 문제 해결

        	// 1. 기존 Layout 데이터 삭제
        	for(LayoutDataDto layoutData : layoutDataList) {
        		String layoutName = layoutData.getLayoutName();
        		if (layoutName != null && !layoutName.isEmpty()) {
        			deleteExistingLayoutData(layoutName);
        		}
        	}

        	// 2. 기존 Transform 데이터 삭제
        	for(TransformDataDto transformData : transformDataList) {
        		String transformName = transformData.getTransformName();
        		if (transformName != null && !transformName.isEmpty()) {
        			deleteExistingTransformData(transformName);
        		}
        	}

        	// 3. 기존 Interface 데이터 삭제
        	if(interfaceData != null) {
        		List<HashMap<String, String>> eaiMessageData = interfaceData.getTableData("TSEAIHE01");
        		if (eaiMessageData != null && !eaiMessageData.isEmpty()) {
        			for (HashMap<String, String> hm : eaiMessageData) {
        				String eaisvcname = (String) hm.get("EAISVCNAME");
        				if (eaisvcname != null && !eaisvcname.isEmpty()) {
        					deleteExistingInterfaceData(eaisvcname);
        				}
        			}
        		}
        	}

        	// Layout 이름 추가 (0-3)
        	for(LayoutDataDto layoutData : layoutDataList) {
        		insertLayoutLoading(layoutData);
        		if(idx < 4) {
        			targetnames[idx++] = layoutData.getLayoutName();
        		}
        	}

        	// Transform 데이터 로딩 및 이름 추가 (4-5)
        	for(TransformDataDto transformData : transformDataList) {
        		insertTransformLoading(transformData);
        		if(idx < 6) {
        			targetnames[idx++] = transformData.getTransformName();
        		}
        	}

        	// Interface 데이터 로딩 및 이름 추가 (6)
        	if(interfaceData != null) {
        		insertInterfaceLoading(interfaceData);
        		// [추가 2026-01-04] parseEaiXmlToDto에서 DB 조회가 필요하므로 먼저 flush
        		entityManager.flush();
        		if(idx < 7) {
        			targetnames[idx++] = interfaceData.getInterfaceId();
        		}
        	}

        	// [수정 2026-01-09] targetfilenames → targetnames (파일 기반에서 데이터 이름 기반으로 변경)
        	logger.info("[DEBUG] targetnames 배열 크기: " + targetnames.length + ", 내용: " + java.util.Arrays.toString(targetnames));
        	rsltMap.put("targetnames", targetnames);

        	// stdMsgKey 설정 (기존 rsltMap 호환성 유지)
        	if(parsedData.getStdMsgKey() != null) {
        		rsltMap.put("stdMsgKey", parsedData.getStdMsgKey());
        	}
	        eTimeForDb = System.currentTimeMillis();
	        dbTime = eTimeForDb-sTimeForDb;      
        	sTimeForMem = System.currentTimeMillis();	        	

        	
        	/****************************************
        	 * to-do : R2가 있는지 판단여부..가 필요함.
        	if(targetfilenames[7] != null && !"".equals(targetfilenames[7])){
	        	result = syncResult(new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand") , targetfilenames[7] ); //기관 async일경우..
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

	        // [2026-01-15] Increment HE01 VERINFO and insert upload history
	        // [수정 2026-01-16] incrementVerinfo에서 반환된 버전을 insertDeployHistory에 전달
	        // [수정 2026-01-16] HE01의 AUTHOR→DEPLOYID, EAISVCNAME→INTERFACEID로 저장
	        // [수정 2026-01-20] 이전 배포 내용과 동일하면 버전 증가 및 이력 저장 생략
	        String uploadInterfaceId = interfaceData != null ? interfaceData.getInterfaceId() : fileName.replace(".xml", "");
	        try {
	        	// Convert XML element to string for history
	        	String xmlContent = null;
	        	try {
	        		XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
	        		xmlContent = xmlOutputter.outputString(element);
	        	} catch (Exception xmlEx) {
	        		logger.warn("[insertEIMSLoad] XML conversion failed", xmlEx);
	        	}

	        	// [수정 2026-01-16] HE01 데이터에서 AUTHOR, EAISVCNAME 추출
	        	String author = null;
	        	String eaiSvcName = null;
	        	if (interfaceData != null) {
	        		List<HashMap<String, String>> he01List = interfaceData.getTableData("TSEAIHE01");
	        		if (he01List != null && !he01List.isEmpty()) {
	        			HashMap<String, String> he01Data = he01List.get(0);
	        			author = he01Data.get("AUTHOR");
	        			eaiSvcName = he01Data.get("EAISVCNAME");
	        		}
	        	}

	        	// 이전 배포 내용과 비교하여 동일하면 버전/이력 업데이트 생략
	        	String actualEaiSvcName = (eaiSvcName != null && !eaiSvcName.isEmpty()) ? eaiSvcName : uploadInterfaceId;
	        	if (deployHistoryManager.isSameAsLastDeployContent(actualEaiSvcName, xmlContent)) {
	        		// 동일 내용 - 버전/이력 업데이트 생략 (로그는 isSameAsLastDeployContent에서 출력)
	        	} else {
	        		// Increment HE01 VERINFO by 1 and get new version
	        		String newVerinfo = deployHistoryManager.incrementVerinfo(uploadInterfaceId);

	        		// Insert upload history (TSEAIRM26) with new version
	        		deployHistoryManager.insertDeployHistory(uploadInterfaceId, actionType, serviceType, xmlContent, newVerinfo, author, eaiSvcName, "SUCCESS", null);
	        	}
	        } catch (Exception historyEx) {
	        	logger.error("[insertEIMSLoad] History save failed", historyEx);
	        }

	        rsltMap.put("status", "success");
	        rsltMap.put("message", "EIMS Loading 성공: " + fileName);
	        return rsltMap;
	    }catch(Exception e){

	    	logger.error("EIMS Load Exception " +e.getMessage(),e);
	    	HashMap<String,Object> result = new HashMap<String,Object>();

	    	String errorMsg = e.getMessage() != null ? e.getMessage() : e.toString();
	    	//_NO FEP INTERFACE ERROR_
	    	if(errorMsg.indexOf("[_interface_type error]")>-1
	    			|| errorMsg.indexOf("[_no_fep_interface error_]")>-1){
	    		result.put("status", "success");
		    	result.put("message", errorMsg);
	    	} else {
	    		result.put("status", "error");
		    	result.put("message", errorMsg);

		    	// [2026-01-15] Insert upload failure history [수정 2026-01-24] DeployHistoryManager 사용
		    	// [수정 2026-01-16] 실패 시 verinfo, author, eaiSvcName은 null (기본값 사용)
		    	try {
		    		String failInterfaceId = fileName.replace(".xml", "");
		    		deployHistoryManager.insertDeployHistory(failInterfaceId, actionType, serviceType, null, null, null, null, "ERROR", errorMsg);
		    	} catch (Exception historyEx) {
		    		logger.error("[insertEIMSLoad] Failure history save failed", historyEx);
		    	}
	    	}

	    	//SMS 20200306
	    	//SMS_LOGGER.error("전문배포오류, 인터페이스ID : "+temp[0]);

	    	return result;
	    }  
	    
    }

	/**
	 * transform loading
	 * [수정 2025-12-27] JPA 마이그레이션 - JPA Loader 사용
	 */
	public void insertTransformLoading(TransformDataDto transformData) throws Exception {
		if(transformData == null) return;

		// TSEAITR01, TSEAITR02, TSEAITR03 데이터
		List<HashMap<String, String>> transformList = transformData.getTransformList();
		List<HashMap<String, String>> transformTypeList = transformData.getTransformTypeList();
		List<HashMap<String, String>> transformItemList = transformData.getTransformItemList();

		if(transformList != null && !transformList.isEmpty()) {
			// VERSION 정보 없을 경우 "00000" 로 셋팅
			for (HashMap<String, String> hm : transformList) {
				if (hm != null && !hm.containsKey("VERINFO")){
					hm.put("VERINFO", "00000");
				}
			}

			// JPA Entity로 변환하여 저장 (TransformEntity가 자식 Entity들을 함께 관리) [수정 2026-01-24] EntityConverter 사용
			List<TransformEntity> transformEntities = entityConverter.convertToTransformEntities(
				new ArrayList(transformList),
				transformTypeList == null ? null : new ArrayList(transformTypeList),
				transformItemList == null ? null : new ArrayList(transformItemList)
			);
			transformLoader.saveAll(transformEntities);
		}
	}

	// [삭제 2026-01-24] EntityConverter로 이동: convertToTransformEntities

	/**
	 * [추가 2026-01-12] 기존 Layout 데이터 삭제 - 중복 키 에러 방지
	 * LOUTNAME을 기준으로 관련된 테이블 데이터 삭제
	 */
	private void deleteExistingLayoutData(String loutname) {
		try {
			logger.info("기존 Layout 데이터 삭제 시작: " + loutname);

			// Native Query로 역순 삭제 (자식 → 부모 순서)
			// 1. TSEAITR08 (LayoutItem) - Layout의 자식
			int deletedTR08 = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR08 WHERE LOUTNAME = :loutname")
				.setParameter("loutname", loutname)
				.executeUpdate();

			// 2. TSEAITR07 (Layout) - 부모 엔티티
			int deletedTR07 = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR07 WHERE LOUTNAME = :loutname")
				.setParameter("loutname", loutname)
				.executeUpdate();

			logger.info("기존 Layout 데이터 삭제 완료: " + loutname +
				" (TR07=" + deletedTR07 + ", TR08=" + deletedTR08 + ")");

		} catch (Exception e) {
			logger.warn("기존 Layout 데이터 삭제 중 에러 (계속 진행): " + e.getMessage());
		}
	}

	/**
	 * [추가 2026-01-12] 기존 Transform 데이터 삭제 - 중복 키 에러 방지
	 * CNVSNNAME을 기준으로 관련된 테이블 데이터 삭제
	 */
	private void deleteExistingTransformData(String cnvsnname) {
		try {
			logger.info("기존 Transform 데이터 삭제 시작: " + cnvsnname);

			// Native Query로 역순 삭제 (자식 → 부모 순서)
			// 1. TSEAITR03 (TransformItem) - Transform의 자식
			int deletedTR03 = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR03 WHERE CNVSNNAME = :cnvsnname")
				.setParameter("cnvsnname", cnvsnname)
				.executeUpdate();

			// 2. TSEAITR02 (TransformLayout) - Transform의 자식 [추가 2026-01-12]
			int deletedTR02 = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR02 WHERE CNVSNNAME = :cnvsnname")
				.setParameter("cnvsnname", cnvsnname)
				.executeUpdate();

			// 3. TSEAITR01 (Transform) - 부모 엔티티
			int deletedTR01 = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR01 WHERE CNVSNNAME = :cnvsnname")
				.setParameter("cnvsnname", cnvsnname)
				.executeUpdate();

			logger.info("기존 Transform 데이터 삭제 완료: " + cnvsnname +
				" (TR01=" + deletedTR01 + ", TR02=" + deletedTR02 + ", TR03=" + deletedTR03 + ")");

		} catch (Exception e) {
			logger.warn("기존 Transform 데이터 삭제 중 에러 (계속 진행): " + e.getMessage());
		}
	}

	/**
	 * [추가 2026-01-09] 기존 인터페이스 데이터 삭제 - 중복 키 에러 방지
	 * EAISVCNAME을 기준으로 관련된 모든 테이블 데이터 삭제
	 * [수정 2026-01-12] Native Query로 역순 삭제 - cascade 로딩으로 인한 무한 로딩 문제 해결
	 *   - 기존: eaiMessageLoader.dById() 사용 시 cascade로 모든 연관 엔티티 로딩 → 무한 로딩
	 *   - 변경: Native Query로 자식 테이블부터 역순 삭제 → 빠른 삭제
	 */
	private void deleteExistingInterfaceData(String eaisvcname) {
		try {
			logger.info("기존 인터페이스 데이터 삭제 시작: " + eaisvcname);

			// [수정 2026-01-12] Native Query 실행 전 영속성 컨텍스트 초기화
			// - 영속성 컨텍스트에 로드된 엔티티가 있으면 cascade="all-delete-orphan" 에러 발생
			// - flush() 없이 clear()만 호출 - flush 시 cascade 에러 발생 가능
			// - Layout/Transform은 이미 saveAll 시점에 DB에 반영됨
			entityManager.clear();  // 영속성 컨텍스트 초기화 (flush 없이)

			// [수정 2026-01-12] Native Query로 역순 삭제 (자식 → 부모 순서)
			// FK 제약조건을 위반하지 않도록 자식 테이블부터 삭제

			// [추가 2026-01-13] TSEAIHS05 (StandardMessageItem) - StandardMessageInfo의 자식
			// TSEAIHS05에는 EAISVCNAME 컬럼이 없으므로 TSEAIHS04의 BZWKSVCKEYNAME을 통해 삭제
			int deletedHS05 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHS05 WHERE BZWKSVCKEYNAME IN (SELECT BZWKSVCKEYNAME FROM TSEAIHS04 WHERE EAISVCNAME = :eaisvcname)")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			// [추가 2026-01-13] TSEAIHS04 (StandardMessageInfo) - 독립 엔티티
			int deletedHS04 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHS04 WHERE EAISVCNAME = :eaisvcname")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			// 1. TSEAIFR01 (CondPerRtgInfo) - ServiceMessage의 자식
			int deletedFR01 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIFR01 WHERE EAISVCNAME = :eaisvcname")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			// 2. TSEAIMS02 (EAIReferenceMessage) - ServiceMessage의 자식
			int deletedMS02 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIMS02 WHERE EAISVCNAME = :eaisvcname")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			// 3. TSEAIHE02 (ServiceMessage) - EAIMessage의 자식
			int deletedHE02 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHE02 WHERE EAISVCNAME = :eaisvcname")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			// 4. TSEAIHE01 (EAIMessage) - 부모 엔티티
			int deletedHE01 = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHE01 WHERE EAISVCNAME = :eaisvcname")
				.setParameter("eaisvcname", eaisvcname)
				.executeUpdate();

			logger.info("기존 인터페이스 데이터 삭제 완료: " + eaisvcname +
				" (HE01=" + deletedHE01 + ", HE02=" + deletedHE02 +
				", MS02=" + deletedMS02 + ", FR01=" + deletedFR01 +
				", HS04=" + deletedHS04 + ", HS05=" + deletedHS05 + ")");

		} catch (Exception e) {
			logger.warn("기존 데이터 삭제 중 에러 (계속 진행): " + e.getMessage());
			// 삭제 실패해도 계속 진행 (데이터가 없을 수도 있음)
		}
	}

	/**
	 * interface loading
	 * [수정 2026-01-01] JPA 마이그레이션 - DataSourceType 파라미터 제거
	 * [수정 2026-01-04] 트랜잭션 단위 변경 - 모든 테이블을 Map에 저장 후 순서대로 처리하여 에러 시 전체 롤백 보장
	 * [수정 2026-01-04] 영속성 컨텍스트 초기화 추가 - 기존 엔티티와 충돌 방지
	 * [수정 2026-01-05] JPA 구조 개선 - 테이블명 배열 및 switch-case 제거, Entity 기반 직접 처리로 변경
	 * [수정 2026-01-09] 기존 데이터 삭제 로직 추가 - 중복 키 에러 방지
	 */
	public void insertInterfaceLoading(InterfaceDataDto interfaceData) throws Exception {
		if(interfaceData == null) return;

		try {
			// [수정 2026-01-04] 영속성 컨텍스트에 저장된 엔티티를 참조하기 위한 Map
			Map<String, EAIMessageEntity> eaiMessageMap = new HashMap<>();
			Map<String, ServiceMessageEntity> serviceMessageMap = new HashMap<>();

			// [수정 2026-01-12] 기존 데이터 삭제 로직을 insertEIMSLoad로 이동
			// - Layout/Transform 저장 전에 삭제해야 DB 락 경합 방지
			List<HashMap<String, String>> eaiMessageData = interfaceData.getTableData("TSEAIHE01");

			// [수정 2026-01-05] JPA Entity 기반 처리 - 연관관계 순서에 맞춰 저장

			// 1. TSEAIHE01 - EAIMessageEntity (부모 엔티티, 먼저 저장 필요)
			if (eaiMessageData != null && !eaiMessageData.isEmpty()) {
				// VERSION 정보 없을 경우 "00000" 로 셋팅
				for (HashMap<String, String> hm : eaiMessageData) {
					if (hm != null && !hm.containsKey("VERINFO")) {
						hm.put("VERINFO", "00000");
					}
				}

				// [수정 2026-01-24] EntityConverter 사용
				List<EAIMessageEntity> eaiMessages = entityConverter.convertToEAIMessageEntities(new ArrayList(eaiMessageData));
				eaiMessageLoader.saveAll(eaiMessages);
				// Map에 저장하여 나중에 참조 가능하게 함
				for (EAIMessageEntity entity : eaiMessages) {
					eaiMessageMap.put(entity.getEaisvcname(), entity);
				}
			}

			// 2. TSEAIHE02 - ServiceMessageEntity (EAIMessageEntity 참조) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> serviceMessageData = interfaceData.getTableData("TSEAIHE02");
			if (serviceMessageData != null && !serviceMessageData.isEmpty()) {
				List<ServiceMessageEntity> serviceMessages = entityConverter.convertToServiceMessageEntitiesWithMap(new ArrayList(serviceMessageData), eaiMessageMap);
				serviceMessageLoader.saveAll(serviceMessages);
				// Map에 저장하여 나중에 참조 가능하게 함
				for (ServiceMessageEntity entity : serviceMessages) {
					String key = entity.getId().getEaisvcname() + "_" + entity.getId().getSvcprcssno();
					serviceMessageMap.put(key, entity);
				}
			}

			// 3. TSEAIMS02 - EAIReferenceMessage (ServiceMessageEntity 참조) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> referenceMessageData = interfaceData.getTableData("TSEAIMS02");
			if (referenceMessageData != null && !referenceMessageData.isEmpty()) {
				eaiReferenceMessageLoader.saveAll(entityConverter.convertToEAIReferenceMessageEntitiesWithMap(new ArrayList(referenceMessageData), serviceMessageMap));
			}

			// 4. TSEAIFR01 - CondPerRtgInfoEntity (ServiceMessageEntity 참조) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> condPerRtgInfoData = interfaceData.getTableData("TSEAIFR01");
			if (condPerRtgInfoData != null && !condPerRtgInfoData.isEmpty()) {
				condPerRtgInfoLoader.saveAll(entityConverter.convertToCondPerRtgInfoEntitiesWithMap(new ArrayList(condPerRtgInfoData), serviceMessageMap));
			}

			// 5. TSEAIFR03 - BizKey (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> bizKeyData = interfaceData.getTableData("TSEAIFR03");
			if (bizKeyData != null && !bizKeyData.isEmpty()) {
				bizKeyLoader.saveAll(entityConverter.convertToBizKeyEntities(new ArrayList(bizKeyData)));
			}

			// 6. TSEAIHS04 - StandardMessageInfo (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> standardMessageInfoData = interfaceData.getTableData("TSEAIHS04");
			if (standardMessageInfoData != null && !standardMessageInfoData.isEmpty()) {
				standardMessageInfoLoader.saveAll(entityConverter.convertToStandardMessageInfoEntities(new ArrayList(standardMessageInfoData)));
			}

			// 7. TSEAIHS05 - StandardMessageItem (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> standardMessageItemData = interfaceData.getTableData("TSEAIHS05");
			if (standardMessageItemData != null && !standardMessageItemData.isEmpty()) {
				standardMessageInfoLoader.saveAll(entityConverter.convertToStandardMessageItemEntities(new ArrayList(standardMessageItemData)));
			}

			// 8. TSEAIFR06 - B2BExtract (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> b2bExtractData = interfaceData.getTableData("TSEAIFR06");
			if (b2bExtractData != null && !b2bExtractData.isEmpty()) {
				b2bExtractLoader.saveAll(entityConverter.convertToB2BExtractEntities(new ArrayList(b2bExtractData)));
			}

			// 9. TSEAIHS14 - SubMessageInfo (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> subMessageInfoData = interfaceData.getTableData("TSEAIHS14");
			if (subMessageInfoData != null && !subMessageInfoData.isEmpty()) {
				subMessageInfoLoader.saveAll(entityConverter.convertToSubMessageInfoEntities(new ArrayList(subMessageInfoData)));
			}

			// 10. TSEAIHS15 - SubMessageItem (독립 엔티티) [수정 2026-01-24] EntityConverter 사용
			List<HashMap<String, String>> subMessageItemData = interfaceData.getTableData("TSEAIHS15");
			if (subMessageItemData != null && !subMessageItemData.isEmpty()) {
				subMessageInfoLoader.saveAll(entityConverter.convertToSubMessageItemEntities(new ArrayList(subMessageItemData)));
			}

			// [수정 2026-01-04] 모든 테이블 저장 완료 후 마지막에 한 번만 flush
			// 에러 발생 시 모든 테이블이 함께 롤백됨
			entityManager.flush();

		} catch(DuplicateKeyException ex){ //Catch SQL Exception
			throw new Exception("중복 키 에러 발생 (전체 롤백): " + ex.getMessage());
		} catch(DataAccessException ex){ //Catch SQL Exception
			throw new Exception("데이터 저장 에러 발생 (전체 롤백): " + ex.getMessage(), ex);
		} catch(Exception ex) {
			throw new Exception("인터페이스 로딩 에러 발생 (전체 롤백): " + ex.getMessage(), ex);
		}
	}

	// [삭제 2026-01-24] EntityConverter로 이동된 private convert* 메서드들 제거
	// - convertToEAIMessageEntities, convertToServiceMessageEntitiesWithMap
	// - convertToEAIReferenceMessageEntitiesWithMap, convertToCondPerRtgInfoEntitiesWithMap
	// - convertToBizKeyEntities, convertToStandardMessageInfoEntities
	// - convertToStandardMessageItemEntities, convertToB2BExtractEntities
	// - convertToSubMessageInfoEntities, convertToSubMessageItemEntities

	    public ParsedDataDto parseEaiXmlToDto(String targetPath, Element element) throws Exception {

	    	ParsedDataDto parsedData = new ParsedDataDto();

	    	boolean isStandardYn = false;  //표준전문 여부

	    	// [수정 2025-12-27] jdom2 마이그레이션 - Element.getAttributeValue 사용
	    	String interfaceId = element.getAttributeValue("id");
	    	String interfaceName = element.getAttributeValue("name");

	    	// Layout names
	    	String loutNameAS = "";
	    	String loutNameAR = "";
	    	String loutNameKS = "";
	    	String loutNameKR = "";
	    	String loutNameTR01S = "";
	    	String loutNameTR01R = "";
	    	String interfaceS = "";
	    	String interfaceR = "";

	    	String tb_ob_dscd = "";//당타발 구분

	    	//json/flat 구분
	    	// [수정 2026-01-20] UJSON → JSON 통합 (to-be에서는 UJSON 타입 없음)
	    	String dataTypeSrc = "BYTES";
	    	String dataTypeTgt = "JSON";
	    	String srcDatType = "";
	    	String tgtDatType = "";

	    	String charEncodingSrc ="";
	    	String charEncodingTgt ="";

	    	String source_sys_cd    = "";
			String target_sys_cd     = "";
			String user_id = "";
			String src_trn_user_id = "";  // [추가 2026-01-13] HE01 AUTHOR용 src_trn_user_id
			String mappedBzwkCd = "";

			String frot_bzwr_cd_sub = "";

	    	HashMap<String,Vector<String>> mappingOptionItemReq = new HashMap<String,Vector<String>>();
	    	mappingOptionItemReq.put(_EXCLUDE , new Vector<String>());
	    	HashMap<String,Vector<String>> mappingOptionItemRes = new HashMap<String,Vector<String>>();
	    	mappingOptionItemRes.put(_EXCLUDE , new Vector<String>());

	    	HashMap<String,HashMap<String,String>> itemAttrSourceInput 		= new HashMap<String,HashMap<String,String>>();
	    	HashMap<String,HashMap<String,String>> itemAttrSourceOutput 	= new HashMap<String,HashMap<String,String>>();
	    	HashMap<String,HashMap<String,String>> itemAttrTargetInput 		= new HashMap<String,HashMap<String,String>>();
	    	HashMap<String,HashMap<String,String>> itemAttrTargetOutput 	= new HashMap<String,HashMap<String,String>>();

	    	// DTO for Layouts
	    	LayoutDataDto layoutAS = new LayoutDataDto();
	    	LayoutDataDto layoutKS = new LayoutDataDto();
	    	LayoutDataDto layoutKR = new LayoutDataDto();
	    	LayoutDataDto layoutAR = new LayoutDataDto();

	    	// DTO for Transforms
	    	TransformDataDto transformS = new TransformDataDto();
	    	TransformDataDto transformR = new TransformDataDto();

	    	// DTO for Interface
	    	InterfaceDataDto interfaceData = new InterfaceDataDto();
	    	interfaceData.setInterfaceId(interfaceId);
	    	interfaceData.setInterfaceName(interfaceName);

	    	List<Element> nodeList = element.getChildren();

	    	// [수정 2026-01-24] eimsGlobalVariableMap → ParsingContext로 대체
	    	parsingContext = new ParsingContext();

	    	// Parse common section
	    	for (int i=0;i<nodeList.size();i++){
	    		Element childNode = nodeList.get(i);

				if("common".equals(childNode.getName())){

	    			List<Element> commonNodeList = childNode.getChildren();

	    			for (int m=0;m<commonNodeList.size();m++){
	    				Element itemNode = commonNodeList.get(m);
	    				if("source_sys_cd".equals(itemNode.getName())){
	    					source_sys_cd = itemNode.getText();
	    				} else if("target_sys_cd".equals(itemNode.getName())){
	    					target_sys_cd = itemNode.getText();
	    				} else if("src_trn_cd".equals(itemNode.getName())){
	    					parsingContext.setSrcTrnCd(itemNode.getText() == null ? "" : itemNode.getText());
	    				} else if("user_id".equals(itemNode.getName())){
	    					user_id = itemNode.getText();
						} else if("src_trn_user_id".equals(itemNode.getName())){  // [추가 2026-01-13] HE01 AUTHOR용
							src_trn_user_id = itemNode.getText();
						}  else if("inp_srvc_tlm_id".equals(itemNode.getName())){
							parsingContext.setInpSrvcTlmId(itemNode.getText() == null ? "" : itemNode.getText());
						}
	    			}

	    			if(user_id == null || "".equals(user_id.trim()))user_id = "eims";
	    			if(src_trn_user_id == null || "".equals(src_trn_user_id.trim()))src_trn_user_id = user_id;  // [추가 2026-01-13] src_trn_user_id 기본값

	    		} else if("attribute".equals(childNode.getName())){
	    			String interface_type = childNode.getAttributeValue("interface_type");

	    			List<Element> attributeNodeList = childNode.getChildren();

	    			String inter_type = "";
	    			String frot_ists_cd = "";
	    			String frot_bzwr_cd = "";
	    			String trn_type = "";
	    			String recp_svr_dis_id = "";
	    			String tgt_api_url_adr = "";
	    			String src_api_url_adr = "";
	    			String http_req_mtd_dscd = "";
	    			String restOption = "";

	    			for (int m=0;m<attributeNodeList.size();m++){
	    				Element itemNode = attributeNodeList.get(m);

	    				if("tb_ob_dscd".equals(itemNode.getName())){
	    					tb_ob_dscd = itemNode.getText();
	    					parsingContext.setTbObDscd(tb_ob_dscd);
	    				}else if("frot_bzwr_cd".equals(itemNode.getName())){
	    					frot_bzwr_cd = itemNode.getText();
	    					parsingContext.setFrotBzwrCd(itemNode.getText() == null ? "" : itemNode.getText());
	    				}else if("trn_type".equals(itemNode.getName())){
	    					trn_type = itemNode.getText();
	    				} else if("tgt_api_url_adr".equals(itemNode.getName())){
	    					tgt_api_url_adr = itemNode.getText();
	    				} else if("src_api_url_adr".equals(itemNode.getName())){
	    					src_api_url_adr = itemNode.getText(); 
	    				} else if("src_http_req_mtd_dscd".equals(itemNode.getName())){
	    					http_req_mtd_dscd = itemNode.getText();
	    				} else if("frot_ists_cd".equals(itemNode.getName())){
	    					frot_ists_cd = itemNode.getText();
	    					parsingContext.setFrotIstsCd(itemNode.getText() == null ? "" : itemNode.getText());
	    				} else if("src_dat_type".equals(itemNode.getName())){
	    					srcDatType = itemNode.getText();
	    				} else if("tgt_dat_type".equals(itemNode.getName())){
	    					tgtDatType = itemNode.getText();
	    				} else if("sm_chr_gth".equals(itemNode.getName())){
	    					charEncodingSrc = itemNode.getText();
	    				} else if("recp_chr_gth".equals(itemNode.getName())){
	    					charEncodingTgt = itemNode.getText();
	    			    } else if("md_kdcd".equals(itemNode.getName())){
							parsingContext.setMdKdcd(itemNode.getText() == null ? "" : itemNode.getText());
						} else if("frot_trn_dscd".equals(itemNode.getName())){
							parsingContext.setFrotTrnDscd(itemNode.getText() == null ? "" : itemNode.getText());
						} else if("ftlm_bycl_cd".equals(itemNode.getName())){
							parsingContext.setFtlmByclCd(itemNode.getText() == null ? "" : itemNode.getText());
						} else if ("recp_svr_dis_id".equals(itemNode.getName())) {
							recp_svr_dis_id = itemNode.getText();
							parsingContext.setRecpSvrDisId(itemNode.getText() == null ? "" : itemNode.getText());
						}
	    			}

	    			initSecurityINB();

	    			//표준전문여부 설정
	    			if( ("F".equals(srcDatType) && "1".equals(tb_ob_dscd))
	    					|| ("F".equals(tgtDatType) && "2".equals(tb_ob_dscd)) )
	    			{
	    				isStandardYn = true;
	    			} else isStandardYn = false;

	    			isStandardYn = true; //강제로 표준설정.. OFEP는 표준만 존재

	    			// [수정 2026-01-20] UJSON → JSON 통합
	    			if ("J".equals(srcDatType)){
	    				dataTypeSrc = "JSON";
	    			} else if ("F".equals(srcDatType)) {
	    				dataTypeSrc = "BYTES";
	    			} else if ("X".equals(srcDatType))dataTypeSrc = "XML";

	    			if ("J".equals(tgtDatType)){
	    				dataTypeTgt = "JSON";
	    			} else if ("F".equals(tgtDatType)) {
	    				dataTypeTgt = "BYTES";
	    			} else if ("X".equals(tgtDatType))dataTypeTgt = "XML";

	    			//인터페이스 유형 : interface_type 1:온라인대내/2:온라인대외/3:배치DB/4:배치파일
	    			//당타발구분 : tb_ob_dscd 1: 당발 /2:타발
	    			if (interface_type.equals("2")){
	    				if ("1".equals(tb_ob_dscd) ){
	    					inter_type = "S1"; //default값 설정
	    				} else if ("2".equals(tb_ob_dscd) )
	    			    {
	    			    	inter_type = "S2"; //default값 설정
	    				}
	    			} else {
	    				throw new Exception("[_interface_type error]. The interface_type should be 2, but "+interface_type);
	    			}

	    			//Layout name
	    			loutNameAS = frot_bzwr_cd+"_"+interfaceId+"_"+source_sys_cd+"S";
	    			loutNameAR = frot_bzwr_cd+"_"+interfaceId+"_"+source_sys_cd+"R";
	    			loutNameKS = frot_bzwr_cd+"_"+interfaceId+"_"+target_sys_cd+"S";
	    			loutNameKR = frot_bzwr_cd+"_"+interfaceId+"_"+target_sys_cd+"R";

	    			//Transform name
	    			if(isStandardYn){
	    				loutNameTR01S = "TRANSFORM_"+frot_bzwr_cd+"_"+interfaceId+inter_type+"_REQ";
	    				loutNameTR01R = "TRANSFORM_"+frot_bzwr_cd+"_"+interfaceId+inter_type+"_RES";
	    			}

	    			//Interface name
	    			interfaceS = interfaceId+inter_type;
	    			interfaceR = interfaceId+inter_type;

	    			//어댑터 처리 로직 (기존과 동일) [수정 2026-01-24] AdapterResolver 사용
	    			List<Map<String, String>> adapterList  = adapterResolver.adapterSelectList();
	    	        if( adapterList == null || adapterList.size() <= 0 ) {
	    				throw new BizException("어덥터리스트가 없습니다.");
	    			}

	    	        // [수정 2026-01-08] 어댑터를 객체로 저장하도록 변경
	    	        AdapterGroup ADPTRGROUP_100 = null;
	    	        AdapterGroup ADPTRGROUP_200 = null;
	    	        AdapterGroup ADPTRGROUP_300 = null;

	    	        String EAIBZWKDSTCD_1 = "";

	    	        //업무구분 정보 조회 [수정 2026-01-24] AdapterResolver 사용
	    	        List<Map<String, String>> bzwrList = adapterResolver.bzwrList();

	    	        if( bzwrList == null || bzwrList.size() <= 0 ) {
	    				throw new BizException("업무구분 정보가 없습니다.");
	    			}

	    	        for (int m = 0; m < bzwrList.size() ; m++)
	    			{
	    	        	Map bzwrMap = (Map) bzwrList.get(m);
	    	        	String eaibzwkdstcd = (String)bzwrMap.get("EAIBZWKDSTCD");
	    	        	if (frot_bzwr_cd != null && frot_bzwr_cd.equals(eaibzwkdstcd)) {
	    	        		mappedBzwkCd = eaibzwkdstcd;
	    	        		break;
	    	        	}
	    			}

	    	        logger.debug("mappedBzwkCd ###################:"+mappedBzwkCd);
	    	        if (mappedBzwkCd == null || "".equals(mappedBzwkCd)){
	    	        	throw new Exception("매핑된 biz code가 없습니다. 공통코드(BZWR_CD)에 업무코드등록 필요.");
	    	        }

	    	        frot_bzwr_cd_sub = mappedBzwkCd;

	    	        logger.debug("source_sys_cd ###################:"+source_sys_cd);
					logger.debug("target_sys_cd ###################:"+target_sys_cd);
					logger.debug("frot_bzwr_cd ###################:"+frot_bzwr_cd);
					logger.debug("trn_type ###################:"+trn_type);

		        	// [수정 2026-01-07] TO-BE 어댑터 명명 규칙 - List 반환 및 선택 로직 변경 [수정 2026-01-24] AdapterResolver 사용
				logger.info("========== 어댑터 명명 규칙 사용 (List 기반) ==========");
					// frot_ists_cd를 sourceSysCd로, target_sys_cd를 targetSysCd로 전달
					Map<String, List<AdapterGroup>> tobeAdapters = adapterResolver.findAdaptersToBeNaming(tb_ob_dscd, frot_ists_cd, source_sys_cd, target_sys_cd, frot_bzwr_cd);

					// INBOUND 어댑터 선택 로직
					List<AdapterGroup> inboundList = tobeAdapters.get("INBOUND");
					// [수정 2026-01-21] INBOUND 어댑터 선택 로직 개선
					boolean inboundFound = false;
					if (inboundList != null && !inboundList.isEmpty()) {
						if (inboundList.size() == 1) {
							// CASE 1: 리스트 사이즈가 1개인 경우 해당 어댑터 사용
							ADPTRGROUP_100 = inboundList.get(0);
							inboundFound = true;
							logger.info("[INBOUND] 단일 어댑터 선택: " + ADPTRGROUP_100.getAdptrbzwkgroupname());
						} else if (inboundList.size() > 1) {
							// CASE 2: 1개 이상인 경우 frot_bzwr_cd와 EAIBZWKDSTCD 매칭
							AdapterGroup selectedAdapter = null;
							for (AdapterGroup ag : inboundList) {
								if (frot_bzwr_cd.equals(ag.getEaibzwkdstcd())) {
									selectedAdapter = ag;
									break;
								}
							}
							if (selectedAdapter != null) {
								ADPTRGROUP_100 = selectedAdapter;
								inboundFound = true;
								logger.info("[INBOUND] 업무코드 매칭 어댑터 선택: " + ADPTRGROUP_100.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ADPTRGROUP_100.getEaibzwkdstcd());
							}
						}
					}

					// CASE 3: 어댑터 미발견 시 - 당발만 STANDARD_ADAPTER 생성
					if (!inboundFound) {
						if ("1".equals(tb_ob_dscd)) {
							// [수정 2026-01-25] JPA Entity로 직접 조회 (같은 FEP 스키마 사용)
							com.eactive.eai.data.entity.onl.property.PropGroup propGroup = propGroupLoader.getById("STANDARD_ADAPTER");
							if (propGroup == null || propGroup.getProps() == null) {
								throw new BizException("[INBOUND] STANDARD_ADAPTER 프로퍼티가 DB에 없습니다.");
							}
							String adapterName = propGroup.getProps().stream()
									.filter(p -> "standard.inbound.adapter".equals(p.getId().getPrptyname()))
									.map(p -> p.getPrpty2val())
									.findFirst()
									.orElse(null);
							if (adapterName == null || adapterName.isEmpty()) {
								throw new BizException("[INBOUND] standard.inbound.adapter 프로퍼티 값이 없습니다.");
							}
							ADPTRGROUP_100 = new AdapterGroup();
							ADPTRGROUP_100.setAdptrbzwkgroupname(adapterName);
							logger.warn("[INBOUND] 어댑터 없음, STANDARD_ADAPTER 설정: " + ADPTRGROUP_100.getAdptrbzwkgroupname());
						} else {
							// [추가 2026-01-21] 타발 INBOUND 어댑터 미발견 시 에러
							throw new BizException("[타발 INBOUND] 어댑터를 찾을 수 없습니다. frot_ists_cd=" + frot_ists_cd + ", frot_bzwr_cd=" + frot_bzwr_cd);
						}
					}

					// OUTBOUND 어댑터 선택 로직
					List<AdapterGroup> outboundList = tobeAdapters.get("OUTBOUND");
					if (outboundList != null && !outboundList.isEmpty()) {
						if (outboundList.size() == 1) {
							// CASE 1: 리스트 사이즈가 1개인 경우 해당 어댑터 사용
							ADPTRGROUP_200 = outboundList.get(0);
							logger.info("[OUTBOUND] 단일 어댑터 선택: " + ADPTRGROUP_200.getAdptrbzwkgroupname());
						} else {
							// CASE 2: 어댑터 미존재 시 - 당발 OUTBOUND, 타발 INBOUND는 에러
							if ("1".equals(tb_ob_dscd)) {
								// 당발 OUTBOUND: 어댑터 미존재시 에러
								throw new BizException("[당발 OUTBOUND] 어댑터를 찾을 수 없습니다. frot_ists_cd=" + frot_ists_cd + ", frot_bzwr_cd=" + frot_bzwr_cd);
							} else {
								// 타발 OUTBOUND: 1개 이상인 경우 frot_bzwr_cd와 EAIBZWKDSTCD 매칭
								AdapterGroup selectedAdapter = null;
								for (AdapterGroup ag : outboundList) {
									if (frot_bzwr_cd.equals(ag.getEaibzwkdstcd())) {
										selectedAdapter = ag;
										break;
									}
								}
								if (selectedAdapter != null) {
									ADPTRGROUP_200 = selectedAdapter;
									logger.info("[OUTBOUND] 업무코드 매칭 어댑터 선택: " + ADPTRGROUP_200.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ADPTRGROUP_200.getEaibzwkdstcd());
								} else {
									// [추가 2026-01-21] 타발 OUTBOUND 업무코드 매칭 실패 시 에러
									throw new BizException("[타발 OUTBOUND] 업무코드 매칭 어댑터를 찾을 수 없습니다. frot_bzwr_cd=" + frot_bzwr_cd + ", target_sys_cd=" + target_sys_cd);
								}
							}
						}
					} else {
						// OUTBOUND 어댑터 없음
						if ("1".equals(tb_ob_dscd)) {
							// 당발 OUTBOUND: 어댑터 미존재시 에러
							throw new BizException("[당발 OUTBOUND] 어댑터를 찾을 수 없습니다. frot_ists_cd=" + frot_ists_cd + ", frot_bzwr_cd=" + frot_bzwr_cd);
						} else if ("2".equals(tb_ob_dscd)) {
							// 타발 INBOUND: 어댑터 미존재시 에러
							throw new BizException("[타발 INBOUND] 어댑터를 찾을 수 없습니다. frot_ists_cd=" + frot_ists_cd + ", frot_bzwr_cd=" + frot_bzwr_cd);
						}
					}

					logger.info("INBOUND 어댑터: " + (ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "null"));
					logger.info("OUTBOUND 어댑터: " + (ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "null"));

					// [추가] trn_type = 2인 경우 ADPTRGROUP_300 찾기
					if ("2".equals(trn_type)) {
						logger.info("========== trn_type=2: ADPTRGROUP_300 찾기 시작 ==========");

						// [수정 2026-01-12] IN_source_sys_cd_%_C 패턴으로 LIKE 검색 (target_sys_cd → source_sys_cd)
						String adapterPattern = "IN_" + source_sys_cd + "_%_C";
						logger.info("[trn_type=2] 어댑터 검색 패턴: " + adapterPattern);

						// [수정 2026-01-12] findInternalOutboundAdapter 메서드에 source_sys_cd 전달
						List<AdapterGroup> adapter300List = adapterGroupEMSRepository.findInternalOutboundAdapter(source_sys_cd);

						if (adapter300List != null && !adapter300List.isEmpty()) {
							if (adapter300List.size() == 1) {
								// CASE 1: 리스트 사이즈가 1개인 경우 해당 어댑터 사용
								ADPTRGROUP_300 = adapter300List.get(0);
								logger.info("[ADPTRGROUP_300] 단일 어댑터 선택: " + ADPTRGROUP_300.getAdptrbzwkgroupname());
							} else {
								// 여러 개인 경우 첫 번째 사용
								ADPTRGROUP_300 = adapter300List.get(0);
								logger.warn("[ADPTRGROUP_300] 여러 어댑터 존재, 첫 번째 사용: " + ADPTRGROUP_300.getAdptrbzwkgroupname());
							}
						} else {
							// CASE 2: 어댑터 미존재시 에러
							throw new BizException("[trn_type=2] ADPTRGROUP_300 어댑터를 찾을 수 없습니다. source_sys_cd=" + source_sys_cd + ", 패턴=" + adapterPattern);
						}

						logger.info("ADPTRGROUP_300 어댑터: " + ADPTRGROUP_300.getAdptrbzwkgroupname());
					}

					EAIBZWKDSTCD_1 = mappedBzwkCd;

				// AS-IS 어댑터 루프 제거됨 (TO-BE 방식으로 완전 전환)

	    	        logger.error("[INFO] 배포정보 : 인터페이스 [" + interfaceId + "], 서버구분ID [" + recp_svr_dis_id + "], 업무구분 [" + mappedBzwkCd + "], 기동어댑터 [" + (ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "null") + "], 수동어댑터 [" + (ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "null") + "], 300어댑터 [" + (ADPTRGROUP_300 != null ? ADPTRGROUP_300.getAdptrbzwkgroupname() : "null") + "]");

	    	        logger.debug("ADPTRGROUP_100 ###################:"+(ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "null"));
	    	        logger.debug("ADPTRGROUP_200 ###################:"+(ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "null"));
	    	        logger.debug("ADPTRGROUP_300 ###################:"+(ADPTRGROUP_300 != null ? ADPTRGROUP_300.getAdptrbzwkgroupname() : "null"));

	    	        // [수정 2026-01-24] AdapterResolver 사용
	    	        String adptrbzwkgroupname = "";
	    	        adptrbzwkgroupname = ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "";
	    	        List<Map<String, String>> AdapterPropList  = adapterResolver.selectListByAdapterGroupName(adptrbzwkgroupname);

	    	        String PRPTYNAME = null;
	    	        String PRPTY2VAL = null;
	    	        int iPRPTY2VAL_1 = 30;

	    	        if( AdapterPropList == null || AdapterPropList.size() <= 0 ) {
	    				throw new BizException("Adapterprop 값이 없습니다. ");
	    			}

	    	        for ( Map<String, String> adapterProp1 : AdapterPropList){
	    	        	PRPTYNAME = adapterProp1.get("PRPTYNAME").trim();
	    	        	PRPTY2VAL = adapterProp1.get("PRPTY2VAL");
	    	        	if(PRPTY2VAL != null)PRPTY2VAL=PRPTY2VAL.trim();

	    	        	if ("HTTP_TIME_OUT".equals(PRPTYNAME) ){
	    	        		iPRPTY2VAL_1 = Integer.parseInt(PRPTY2VAL)/1000;
	    	        		break;
	    	        	} else if ("timeout".equals(PRPTYNAME)  ){
	    	        		iPRPTY2VAL_1 = Integer.parseInt(PRPTY2VAL);
	    	        		break;
	    	        	}
	    			}

	    	        // [수정 2026-01-24] AdapterResolver 사용
	    	        List<Map<String, Object>> interfaceAdapList  = adapterResolver.interfaceAdapterList( interfaceS );

	    	        Map<String,Object> interfaceInfo_2 = null;
	    	        Map<String,Object> interfaceInfo_3 = null;

	    	        if( interfaceAdapList == null || interfaceAdapList.size() <= 0 ) {
	    	        	logger.debug("#######TSEAIHE02 InterfaceAdapList Table Not List##########");
	    			}else{
	    				for (int o = 0; o < interfaceAdapList.size() ; o++)
	    	    		{
	    	    	        	if(ADPTRGROUP_200 != null && ADPTRGROUP_200.getAdptrbzwkgroupname().equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        		interfaceInfo_2 = interfaceAdapList.get(o);
		    	        		} else if (ADPTRGROUP_300 != null && ADPTRGROUP_300.getAdptrbzwkgroupname().equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        		interfaceInfo_3 = interfaceAdapList.get(o);
		    	        		}
	    	    		}
	    			}

	    	        int iPRPTY2VAL = 0;
	    	        String PRPTY2VAL_2 = "";

	    	        if(interfaceInfo_2 != null && interfaceInfo_2.get("TOUTVAL") != null
	    	        		&& ((BigDecimal)interfaceInfo_2.get("TOUTVAL")).intValue() > 0 ){
	    	        	PRPTY2VAL_2 = String.valueOf(((BigDecimal)interfaceInfo_2.get("TOUTVAL")).intValue());
	    	        } else {
	    	        	iPRPTY2VAL = iPRPTY2VAL_1;
	    	        	PRPTY2VAL_2 = String.valueOf(iPRPTY2VAL);
	    	        }

	    	        /**
	    	         * HTTP Method
	    	         */
	    	        String httpMethod = "";
	    	        if(http_req_mtd_dscd != null) {
		    			if( "1".equals(http_req_mtd_dscd.trim()))httpMethod="post" ;
		    			else if( "2".equals(http_req_mtd_dscd.trim()))httpMethod="get" ;
		    			else httpMethod="post";
		    		}

	    	        /**
	    	         * REST OPTION
	    	         * [수정 2026-01-27] 당발: src_api_url_adr, 타발: tgt_api_url_adr
	    	         */
            		String contentType = "";
            		String type = "simpleRequest";
            		String extraPathUrl = "1".equals(tb_ob_dscd) ? src_api_url_adr.trim() : tgt_api_url_adr.trim();
            		String tempUrl = extraPathUrl;

                    if (extraPathUrl != null && !"".equals(extraPathUrl)) {
                    	int varCount = tempUrl.length() - tempUrl.replace("{", "").length();

                    	if (varCount > 0) {
                    		type = "variableUrlRequest";
                    	}

                    if ("variableUrlRequest".equals(type)) {
                    	if (tempUrl.indexOf("{") == 0) {
                    		tempUrl = "/" + tempUrl;
                    	}

                    	String[] temp = tempUrl.split("\\{|\\}");
                    	String[] varList = new String[varCount];

                    	for (int idx=0; idx<varCount; idx++) {
                    		varList[idx] = temp[2*idx+1];
                    	}

                    	StringBuilder variableKey = new StringBuilder("");
                    	for (int num = 0; num < varCount; num++) {
                    		if (num != 0) variableKey.append(",");

                    		variableKey.append("\"");
                    		variableKey.append(varList[num]);
                    		variableKey.append("\"");
                    	}
                    	restOption = "{\"type\":\"" + type + "\",\"uriVariables\":[" + variableKey + "],\"method\":\"" + httpMethod + "\",\"extraPath\":\"" + extraPathUrl + "\"}";

                    } else if (extraPathUrl.startsWith("[form]")) {
                    	contentType="\"contentType\":\"application/x-www-form-urlencoded\"";
                    	extraPathUrl = extraPathUrl.replace("[form]", "").replace("[json]", "");
                        restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+extraPathUrl+"\",\"method\":\""+httpMethod+"\","+contentType+"}";

                    } else if (extraPathUrl.startsWith("[filter")) {
                    	Pattern pattern = Pattern.compile("\\[filter:([^\\]]+)\\](.*)");
                        Matcher matcher = pattern.matcher(extraPathUrl);

                        if (matcher.find()) {
                            String filter = matcher.group(1);
                            String apiPath = matcher.group(2);

                            extraPathUrl = apiPath;
                        	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+extraPathUrl+"\",\"method\":\""+httpMethod+"\",\"filter\":\""+filter+"\"}";
                        }
                    } else {
                    	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+extraPathUrl+"\",\"method\":\""+httpMethod+"\"}";
                    }

                } else {
                	restOption = "{\"type\":\"" + type + "\",\"extraPath\":\"" + extraPathUrl + "\",\"method\":\"" + httpMethod + "\"}";
                }

                logger.info("#### [restOpetion Info] "+ restOption);

	    	        String flowRouter = "BASEFC";

	    	        // TSEAIHE01 데이터 생성
	    	        if("1".equals(trn_type) ){
					HashMap<String, String> he01 = InterfaceDataDto.buildTSEAIHE01()
						.eaisvcname(interfaceS)
						.eaibzwkdstcd(EAIBZWKDSTCD_1)
						.svchmseonot("0")
						.svcmotivusedstcd(ADPTRGROUP_100 != null && "1".equals(ADPTRGROUP_100.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
						.svcprcesdsticname("SINGLE")
						.flowctrlroutname(interfaceInfo_2 != null && interfaceInfo_2.get("FLOWCTRLROUTNAME") != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC")  // [수정 2026-01-23] null 체크 추가
						.intgradsticname("ONLINE")
						.svcbfclmnlogyn("1")
						.gstatsysadptrbzwkgroupname(ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "")
						.sevrloglvelno("2")
						.svcloglvelno("3")
						.eaisvcdesc(interfaceName)
						.simyn("N")
						.createby(user_id)
						.updateby(user_id)
						.createon(DateUtil.getDateTime())
						.updateon(DateUtil.getDateTime())
						.author(src_trn_user_id)  // [수정 2026-01-13] AUTHOR = src_trn_user_id
						.dmnderrchngidname(tb_ob_dscd)  // [추가 2026-01-11] DMNDERRCHNGIDNAME = tb_ob_dscd
						.eaisevrdstcd("F")  // [추가 2026-01-11] EAISEVRDSTCD = F 고정
						.trantype("R")  // [추가 2026-01-11] TRANTYPE = R 고정
						.useyn("1")  // [추가 2026-01-11] USEYN = 1 고정
						.internalexternaldvcd(tb_ob_dscd)  // [추가 2026-01-23] INTERNALEXTERNALDVCD = tb_ob_dscd
						.withDefaults()
						.build();
					interfaceData.addTableData("TSEAIHE01", he01);

					// TSEAIHE02 데이터 생성
					// [수정 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 세팅
					String outbndroutname_200 = adapterResolver.extractAdapterCode(ADPTRGROUP_200);
					String restoption_200 = getRestOptionIfRestout(outbndroutname_200, restOption, interfaceInfo_2);

					HashMap<String, String> he02 = InterfaceDataDto.buildTSEAIHE02()
						.eaisvcname(interfaceS)
						.svcprcssno("1")
						.psvintfacdsticname(ADPTRGROUP_200 != null && "1".equals(ADPTRGROUP_200.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
						.psvsysbzwkdstcd(EAIBZWKDSTCD_1)
						.psvsysidname("EAIDOM")
						.psvsysadptrbzwkgroupname(ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "")
						.chngeonot(loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0")
						.chngmsgidname(loutNameTR01S)
						.bascrspnschngeonot(loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0")
						.bascrspnschngmsgidname(loutNameTR01R)
						.nextsvcprcssno("1")
						.outbndroutname(outbndroutname_200)
						.toutval(PRPTY2VAL_2)
						.hdrctrldstcd("01")
						.restoption(restoption_200)
						.withDefaults()
						.build();
					interfaceData.addTableData("TSEAIHE02", he02);

					}else if("2".equals(trn_type) ){
						HashMap<String, String> he01 = InterfaceDataDto.buildTSEAIHE01()
							.eaisvcname(interfaceS)
							.eaibzwkdstcd(EAIBZWKDSTCD_1)
							.svchmseonot("0")
							.svcmotivusedstcd(ADPTRGROUP_100 != null && "1".equals(ADPTRGROUP_100.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
							.svcprcesdsticname("SINGLE")
							.flowctrlroutname(interfaceInfo_2 != null && interfaceInfo_2.get("FLOWCTRLROUTNAME") != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC")  // [수정 2026-01-23] null 체크 추가
							.intgradsticname("ONLINE")
							.svcbfclmnlogyn("1")
							.gstatsysadptrbzwkgroupname(ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "")
							.sevrloglvelno("0")
							.svcloglvelno("3")
							.eaisvcdesc(interfaceName)
							.simyn("N")
							.createby(user_id)
							.updateby(user_id)
							.createon(DateUtil.getDateTime())
							.updateon(DateUtil.getDateTime())
							.author(src_trn_user_id)  // [추가 2026-01-13] AUTHOR = src_trn_user_id
							.dmnderrchngidname(tb_ob_dscd)  // [추가 2026-01-13] DMNDERRCHNGIDNAME = tb_ob_dscd
							.eaisevrdstcd("F")  // [추가 2026-01-13] EAISEVRDSTCD = F 고정
							.trantype("R")  // [추가 2026-01-13] TRANTYPE = R 고정
							.useyn("1")  // [추가 2026-01-13] USEYN = 1 고정
							.internalexternaldvcd(tb_ob_dscd)  // [추가 2026-01-23] INTERNALEXTERNALDVCD = tb_ob_dscd
							.withDefaults()
							.build();
						interfaceData.addTableData("TSEAIHE01", he01);

						// TSEAIHE02 1LINE
						// [수정 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 세팅
						String outbndroutname_200_1 = adapterResolver.extractAdapterCode(ADPTRGROUP_200);
						String restoption_200_1 = getRestOptionIfRestout(outbndroutname_200_1, restOption, interfaceInfo_2);

						HashMap<String, String> he02_1 = InterfaceDataDto.buildTSEAIHE02()
							.eaisvcname(interfaceS)
							.svcprcssno("1")
							.psvintfacdsticname(ADPTRGROUP_200 != null && "1".equals(ADPTRGROUP_200.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
							.psvsysbzwkdstcd(EAIBZWKDSTCD_1)
							.psvsysidname("EAIDOM")
							.psvsysadptrbzwkgroupname(ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "")
							.chngeonot(loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0")
							.chngmsgidname(loutNameTR01S)
							.bascrspnschngeonot(loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0")
							.bascrspnschngmsgidname(loutNameTR01R)
							.nextsvcprcssno("1")
							.outbndroutname(outbndroutname_200_1)
							.toutval(PRPTY2VAL_2)
							.hdrctrldstcd("01")
							.restoption(restoption_200_1)
							.withDefaults()
							.build();
						interfaceData.addTableData("TSEAIHE02", he02_1);

						// TSEAIHE02 2LINE
						// [수정 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 세팅
						String outbndroutname_300 = adapterResolver.extractAdapterCode(ADPTRGROUP_300);
						String restoption_300 = getRestOptionIfRestout(outbndroutname_300, restOption, interfaceInfo_3);

						HashMap<String, String> he02_2 = InterfaceDataDto.buildTSEAIHE02()
							.eaisvcname(interfaceS)
							.svcprcssno("2")
							.psvintfacdsticname(ADPTRGROUP_300 != null && "1".equals(ADPTRGROUP_300.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
							.psvsysbzwkdstcd(EAIBZWKDSTCD_1)
							.psvsysidname("EAIDOM")
							.psvsysadptrbzwkgroupname(ADPTRGROUP_300 != null ? ADPTRGROUP_300.getAdptrbzwkgroupname() : "")
							.chngeonot("0")
							.chngmsgidname("")
							.bascrspnschngeonot("0")
							.bascrspnschngmsgidname("")
							.nextsvcprcssno("")
							.outbndroutname(outbndroutname_300)
							.toutval(PRPTY2VAL_2)
							.hdrctrldstcd("01")
							.restoption(restoption_300)
							.withDefaults()
							.build();
						interfaceData.addTableData("TSEAIHE02", he02_2);

					}else if("3".equals(trn_type) ){
						HashMap<String, String> he01 = InterfaceDataDto.buildTSEAIHE01()
							.eaisvcname(interfaceS)
							.eaibzwkdstcd(EAIBZWKDSTCD_1)
							.svchmseonot("0")
							.svcmotivusedstcd(ADPTRGROUP_100 != null && "1".equals(ADPTRGROUP_100.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
							.svcprcesdsticname("SINGLE")
							.flowctrlroutname(interfaceInfo_2 != null && interfaceInfo_2.get("FLOWCTRLROUTNAME") != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC")  // [수정 2026-01-23] null 체크 추가
							.intgradsticname("ONLINE")
							.svcbfclmnlogyn("1")
							.gstatsysadptrbzwkgroupname(ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "")
							.sevrloglvelno("0")
							.svcloglvelno("3")
							.eaisvcdesc(interfaceName)
							.simyn("N")
							.createby(user_id)
							.updateby(user_id)
							.createon(DateUtil.getDateTime())
							.updateon(DateUtil.getDateTime())
							.author(src_trn_user_id)  // [추가 2026-01-13] AUTHOR = src_trn_user_id
							.dmnderrchngidname(tb_ob_dscd)  // [추가 2026-01-13] DMNDERRCHNGIDNAME = tb_ob_dscd
							.eaisevrdstcd("F")  // [추가 2026-01-13] EAISEVRDSTCD = F 고정
							.trantype("R")  // [추가 2026-01-13] TRANTYPE = R 고정
							.useyn("1")  // [추가 2026-01-13] USEYN = 1 고정
							.internalexternaldvcd(tb_ob_dscd)  // [추가 2026-01-23] INTERNALEXTERNALDVCD = tb_ob_dscd
							.withDefaults()
							.build();
						interfaceData.addTableData("TSEAIHE01", he01);

						// TSEAIHE02 1LINE
						// [수정 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 세팅
						String outbndroutname_300_3 = adapterResolver.extractAdapterCode(ADPTRGROUP_300);
						String restoption_300_3 = getRestOptionIfRestout(outbndroutname_300_3, restOption, interfaceInfo_2);

						HashMap<String, String> he02 = InterfaceDataDto.buildTSEAIHE02()
							.eaisvcname(interfaceS)
							.svcprcssno("1")
							.psvintfacdsticname(ADPTRGROUP_200 != null && "1".equals(ADPTRGROUP_200.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
							.psvsysbzwkdstcd(EAIBZWKDSTCD_1)
							.psvsysidname("EAIDOM")
							.psvsysadptrbzwkgroupname(ADPTRGROUP_200 != null ? ADPTRGROUP_200.getAdptrbzwkgroupname() : "")
							.chngeonot(loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0")
							.chngmsgidname(loutNameTR01S)
							.bascrspnschngeonot(loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0")
							.bascrspnschngmsgidname(loutNameTR01R)
							.nextsvcprcssno("1")
							.outbndroutname(outbndroutname_300_3)
							.toutval(PRPTY2VAL_2)
							.hdrctrldstcd("01")
							.restoption(restoption_300_3)
							.withDefaults()
							.build();
						interfaceData.addTableData("TSEAIHE02", he02);
					}

	    	      // 비표준 전문 테이블
	    	        if (!isStandardYn || (isStandardYn && "2".equals(tb_ob_dscd)) ){
	    	    		String BZWKSVCKEYNAME = null;
	        	        // [수정 2026-01-08] 타발의 경우 TO-BE 업무서비스키 조합 로직
	        	        
	        	        	// 타발: frot_bzwr_cd + ":" + http_req_mtd_dscd + API_PATH + api_url_adr
	        	        	String apiPath = "";
	        	        	String adapterUrl = "";

	        	        	// [수정 2026-01-15] 타발은 INBOUND(ADPTRGROUP_100) 기준
	        	        	// ADPTRGROUP_100에서 API_PATH, URL 프라퍼티 조회
	        	        	// selectListByAdapterGroupName: 어댑터그룹명 -> 어댑터 -> 프라퍼티그룹 -> 프라퍼티 조회 [수정 2026-01-24] AdapterResolver 사용
	        	        	if (ADPTRGROUP_100 != null && ADPTRGROUP_100.getAdptrbzwkgroupname() != null && !"".equals(ADPTRGROUP_100.getAdptrbzwkgroupname())) {
	        	        		try {
	        	        			List<Map<String, String>> propList = adapterResolver.selectListByAdapterGroupName(ADPTRGROUP_100.getAdptrbzwkgroupname());
	        	        			logger.info("[타발 프라퍼티 조회] 어댑터그룹: " + ADPTRGROUP_100.getAdptrbzwkgroupname() + ", 조회결과 수: " + propList.size());
	        	        			for (Map<String, String> prop : propList) {
	        	        				logger.info("[타발 프라퍼티] PRPTYNAME=" + prop.get("PRPTYNAME") + ", PRPTY2VAL=" + prop.get("PRPTY2VAL"));
	        	        				if ("API_PATH".equals(prop.get("PRPTYNAME"))) {
	        	        					apiPath = prop.get("PRPTY2VAL");
	        	        					if (apiPath == null) apiPath = "";
	        	        				} 
	        	        			}
	        	        		} catch (Exception e) {
	        	        			logger.warn("API_PATH 조회 실패: " + ADPTRGROUP_100.getAdptrbzwkgroupname(), e);
	        	        			apiPath = "";
	        	        			adapterUrl = "";
	        	        		}
	        	        	}

	        	        	// [수정 2026-01-15] RST 어댑터인 경우 URL + API_PATH + api_url_adr 조합
	        	        	// URL 경로 조합 시 / 중복 또는 누락 방지
	        	        	String fullApiPath = "";
	        	        	

	        	        	if (ADPTRGROUP_100 != null && "RST".equals(ADPTRGROUP_100.getAdptrcd())) {
	        	        		// RST 어댑터: URL + API_PATH + api_url_adr
	        	        		fullApiPath = joinUrlPaths(adapterUrl, apiPath, src_api_url_adr);
	        	        	} else {
	        	        		// 기타 어댑터: API_PATH + api_url_adr (기존 로직)
	        	        		fullApiPath = joinUrlPaths(apiPath, src_api_url_adr);
	        	        	}

	        	        	// 업무서비스키 조합 [수정 2026-01-13] http_req_mtd_dscd 숫자→메소드명 변환 [수정 2026-01-24] AdapterResolver 사용
	        	        	String httpMethodName = adapterResolver.convertHttpMethodCode(http_req_mtd_dscd);
	        	        	BZWKSVCKEYNAME = frot_bzwr_cd + ":" + httpMethodName + fullApiPath;
	        	        	logger.info("[타발 BZWKSVCKEYNAME] " + BZWKSVCKEYNAME + " (frot_bzwr_cd:" + frot_bzwr_cd + ", http_req_mtd_dscd:" + http_req_mtd_dscd + " -> " + httpMethodName + ", ADPTRCD:" + (ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrcd() : "null") + ", URL:" + adapterUrl + ", API_PATH:" + apiPath + ", src_api_url_adr:" + src_api_url_adr + ")");

	        	        

	        	        if (parsingContext.getTbObDscd().equals("2") && !parsingContext.getFrotIstsCd().equals("WING")) {
	        	        	parsedData.setStdMsgKey(BZWKSVCKEYNAME);
	        	        }

	    	        	// TSEAIHS04
	    	        	// [수정 2026-01-23] EAIDIRECTION, EAISENDRECV, EAITRANNAME 컬럼 추가
	    	        	HashMap<String, String> hs04 = new HashMap<>();
	    	        	hs04.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        	hs04.put("EAISVCNAME", interfaceId+inter_type);
	    	        	hs04.put("EAIDIRECTION", parsingContext.getTbObDscd());
	    	        	hs04.put("EAISENDRECV", "S");
	    	        	hs04.put("EAITRANNAME", interfaceId);
	    	        	interfaceData.addTableData("TSEAIHS04", hs04);

	    	        	// TSEAIHS05
	    	        	// [수정 2026-01-23] HS03 테이블 COLUMNNAME 기준으로 변경
	    	        	String[] hs05Columns = {
	    	        		"STD_Message.TH_HEDR.SRVC_ID",
	    	        		"STD_Message.SH_HEDR.MD_KDCD",
	    	        		"STD_Message.TH_HEDR.TRN_CD",
	    	        		"STD_Message.ETI.FROT_ISCD",
	    	        		"STD_Message.ETI.FROT_BZCD"
	    	        	};
	    	        	String[] hs05Values = {
	    	        		parsingContext.getInpSrvcTlmId(),
	    	        		parsingContext.getMdKdcd(),
	    	        		parsingContext.getSrcTrnCd(),
	    	        		frot_bzwr_cd,
	    	        		parsingContext.getFrotIstsCd()
	    	        	};

	    	        	for (int idx = 0; idx < hs05Columns.length; idx++) {
	    	        		HashMap<String, String> hs05 = new HashMap<>();
	    	        		hs05.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        		hs05.put("COLUMNNAME", hs05Columns[idx]);
	    	        		hs05.put("COLUMNVALUE", hs05Values[idx] != null ? hs05Values[idx] : "");
	    	        		interfaceData.addTableData("TSEAIHS05", hs05);
	    	        	}
	    	        }

	    		} else if("message".equals(childNode.getName())){

	    			// [수정 2026-01-14] msgItemTransDto 호출 전에 layoutType 설정 (LOUTITEMPTRNIDNAME 결정에 필요)
	    			layoutAS.setLayoutType(dataTypeSrc);
	    			layoutKS.setLayoutType(dataTypeTgt);
	    			layoutKR.setLayoutType(dataTypeTgt);
	    			layoutAR.setLayoutType(dataTypeSrc);

	    			List<Element> messageNodeList = childNode.getChildren();
	    			for (int j=0;j<messageNodeList.size();j++){
	    				Element messageNode = messageNodeList.get(j);

	    				if("source_input".equals(messageNode.getName())){
	    					List<Element> sourceInputNodeList = messageNode.getChildren();
	    					msgItemTransDto(messageNode.getName(), sourceInputNodeList, layoutAS, frot_bzwr_cd_sub, loutNameAS, mappingOptionItemReq, itemAttrSourceInput);
	    				} else if("target_input".equals(messageNode.getName())){
	    					List<Element> targetinputNodeList = messageNode.getChildren();
	    					msgItemTransDto(messageNode.getName(), targetinputNodeList, layoutKS, frot_bzwr_cd_sub, loutNameKS, null, itemAttrTargetInput);
	    				} else if("target_output".equals(messageNode.getName())){
	    					List<Element> targetOutputNodeList = messageNode.getChildren();
	    					msgItemTransDto(messageNode.getName(), targetOutputNodeList, layoutKR, frot_bzwr_cd_sub, loutNameKR, null, itemAttrTargetOutput);
	    				} else if("source_output".equals(messageNode.getName())){
	    					List<Element> sourceoutputNodeList = messageNode.getChildren();
	    					msgItemTransDto(messageNode.getName(), sourceoutputNodeList, layoutAR, frot_bzwr_cd_sub, loutNameAR, mappingOptionItemRes, itemAttrSourceOutput);
	    				}
	    			}

	    		} else if("mapping".equals(childNode.getName())){
	    			List<Element> mappingNodeList = childNode.getChildren();

					for (int j=0;j<mappingNodeList.size();j++){
	    				Element mappingNode = mappingNodeList.get(j);

	    				if("input_mapping".equals(mappingNode.getName())){
	    					List<Element> inputmappingNodeList = mappingNode.getChildren();
	    					if (inputmappingNodeList == null || inputmappingNodeList.size() < 1)throw new Exception("No Input Mapping Error");
	    					mappingItemTransDto(mappingNode.getName(), inputmappingNodeList, transformS, loutNameTR01S, loutNameKS, loutNameAS
	    							, mappingOptionItemReq, itemAttrSourceInput, itemAttrTargetInput, tb_ob_dscd);
	    				} else if("output_mapping".equals(mappingNode.getName())){
	    					List<Element> outputmappingNodeList = mappingNode.getChildren();
	    					if (outputmappingNodeList == null || outputmappingNodeList.size() < 1)throw new Exception("No Output Mapping Error");
	    					mappingItemTransDto(mappingNode.getName(), outputmappingNodeList, transformR, loutNameTR01R, loutNameAR, loutNameKR
	    							, mappingOptionItemRes, itemAttrTargetOutput, itemAttrSourceOutput, tb_ob_dscd);
	    				}
	    			}
	    		}
	    	}

	    	// Layout 정보 설정 및 추가
	    	layoutAS.setLayoutName(loutNameAS);
	    	layoutAS.setLayoutType(dataTypeSrc);
	    	layoutAS.setInterfaceIdSub(frot_bzwr_cd_sub);
	    	layoutAS.setUserId(user_id);
	    	HashMap<String, String> layoutASData = new HashMap<>();
	    	layoutASData.put("LOUTNAME", loutNameAS);
	    	layoutASData.put("LOUTPTRNNAME", dataTypeSrc);
	    	layoutASData.put("LOUTDESC", loutNameAS);
	    	layoutASData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	layoutASData.put("EAIBZWKDSTCD", frot_bzwr_cd_sub);
	    	layoutASData.put("UAPPLNAME", "");
	    	layoutASData.put("SYSINTFACNAME", "");
	    	layoutASData.put("CREATEBY", user_id);
	    	layoutASData.put("UPDATEBY", user_id);
	    	layoutASData.put("AUTHOR", user_id);
	    	layoutASData.put("EAISEVRDSTCD", "F"); 
	    	layoutASData.put("USEYN", "1");  
	    	layoutAS.addLayoutData(layoutASData);
	    	parsedData.addLayoutData(layoutAS);

	    	layoutKS.setLayoutName(loutNameKS);
	    	layoutKS.setLayoutType(dataTypeTgt);
	    	layoutKS.setInterfaceIdSub(frot_bzwr_cd_sub);
	    	layoutKS.setUserId(user_id);
	    	HashMap<String, String> layoutKSData = new HashMap<>();
	    	layoutKSData.put("LOUTNAME", loutNameKS);
	    	layoutKSData.put("LOUTPTRNNAME", dataTypeTgt);
	    	layoutKSData.put("LOUTDESC", loutNameKS);
	    	layoutKSData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	layoutKSData.put("EAIBZWKDSTCD", frot_bzwr_cd_sub);
	    	layoutKSData.put("UAPPLNAME", "");
	    	layoutKSData.put("SYSINTFACNAME", "");
	    	layoutKSData.put("CREATEBY", user_id);
	    	layoutKSData.put("UPDATEBY", user_id);
	    	layoutKSData.put("AUTHOR", user_id);
	    	layoutKSData.put("EAISEVRDSTCD", "F");  
	    	layoutKSData.put("USEYN", "1");  
	    	layoutKS.addLayoutData(layoutKSData);
	    	parsedData.addLayoutData(layoutKS);

	    	layoutKR.setLayoutName(loutNameKR);
	    	layoutKR.setLayoutType(dataTypeTgt);
	    	layoutKR.setInterfaceIdSub(frot_bzwr_cd_sub);
	    	layoutKR.setUserId(user_id);
	    	HashMap<String, String> layoutKRData = new HashMap<>();
	    	layoutKRData.put("LOUTNAME", loutNameKR);
	    	layoutKRData.put("LOUTPTRNNAME", dataTypeTgt);
	    	layoutKRData.put("LOUTDESC", loutNameKR);
	    	layoutKRData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	layoutKRData.put("EAIBZWKDSTCD", frot_bzwr_cd_sub);
	    	layoutKRData.put("UAPPLNAME", "");
	    	layoutKRData.put("SYSINTFACNAME", "");
	    	layoutKRData.put("CREATEBY", user_id);
	    	layoutKRData.put("UPDATEBY", user_id);
	    	layoutKRData.put("AUTHOR", user_id);
	    	layoutKRData.put("EAISEVRDSTCD", "F"); 
	    	layoutKRData.put("USEYN", "1");  
	    	layoutKR.addLayoutData(layoutKRData);
	    	parsedData.addLayoutData(layoutKR);

	    	layoutAR.setLayoutName(loutNameAR);
	    	layoutAR.setLayoutType(dataTypeSrc);
	    	layoutAR.setInterfaceIdSub(frot_bzwr_cd_sub);
	    	layoutAR.setUserId(user_id);
	    	HashMap<String, String> layoutARData = new HashMap<>();
	    	layoutARData.put("LOUTNAME", loutNameAR);
	    	layoutARData.put("LOUTPTRNNAME", dataTypeSrc);
	    	layoutARData.put("LOUTDESC", loutNameAR);
	    	layoutARData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	layoutARData.put("EAIBZWKDSTCD", frot_bzwr_cd_sub);
	    	layoutARData.put("UAPPLNAME", "");
	    	layoutARData.put("SYSINTFACNAME", "");
	    	layoutARData.put("CREATEBY", user_id);
	    	layoutARData.put("UPDATEBY", user_id);
	    	layoutARData.put("AUTHOR", user_id);
	    	layoutARData.put("EAISEVRDSTCD", "F");  
	    	layoutARData.put("USEYN", "1");  
	    	layoutAR.addLayoutData(layoutARData);
	    	parsedData.addLayoutData(layoutAR);

	    	// Transform 정보 설정 및 추가
	    	transformS.setTransformName(loutNameTR01S);
	    	transformS.setUserId(user_id);
	    	HashMap<String, String> transformSData = new HashMap<>();
	    	transformSData.put("CNVSNNAME", loutNameTR01S);
	    	transformSData.put("CNVSNDESC", interfaceName);
	    	transformSData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	transformSData.put("CREATEBY", user_id);
	    	transformSData.put("UPDATEBY", user_id);
	    	transformSData.put("AUTHOR", user_id);
	    	transformSData.put("USEYN", "Y");
	    	transformS.addTransformData(transformSData);

	    	HashMap<String, String> transformSType1 = new HashMap<>();
	    	transformSType1.put("CNVSNNAME", loutNameTR01S);
	    	transformSType1.put("LOUTNAME", loutNameAS);
	    	transformSType1.put("SOURCRSULTDSTCD", "SRC_LAYOUT");
	    	transformS.addTransformTypeData(transformSType1);

	    	HashMap<String, String> transformSType2 = new HashMap<>();
	    	transformSType2.put("CNVSNNAME", loutNameTR01S);
	    	transformSType2.put("LOUTNAME", loutNameKS);
	    	transformSType2.put("SOURCRSULTDSTCD", "TGT_LAYOUT");
	    	transformS.addTransformTypeData(transformSType2);

	    	parsedData.addTransformData(transformS);

	    	transformR.setTransformName(loutNameTR01R);
	    	transformR.setUserId(user_id);
	    	HashMap<String, String> transformRData = new HashMap<>();
	    	transformRData.put("CNVSNNAME", loutNameTR01R);
	    	transformRData.put("CNVSNDESC", interfaceName);
	    	transformRData.put("LASTAMNDHMS", DateUtil.getDateTimeMilliSecound());
	    	transformRData.put("CREATEBY", user_id);
	    	transformRData.put("UPDATEBY", user_id);
	    	transformRData.put("AUTHOR", user_id);
	    	transformRData.put("USEYN", "Y");
	    	transformR.addTransformData(transformRData);

	    	HashMap<String, String> transformRType1 = new HashMap<>();
	    	transformRType1.put("CNVSNNAME", loutNameTR01R);
	    	transformRType1.put("LOUTNAME", loutNameAR);
	    	transformRType1.put("SOURCRSULTDSTCD", "TGT_LAYOUT");
	    	transformR.addTransformTypeData(transformRType1);

	    	HashMap<String, String> transformRType2 = new HashMap<>();
	    	transformRType2.put("CNVSNNAME", loutNameTR01R);
	    	transformRType2.put("LOUTNAME", loutNameKR);
	    	transformRType2.put("SOURCRSULTDSTCD", "SRC_LAYOUT");
	    	transformR.addTransformTypeData(transformRType2);

	    	parsedData.addTransformData(transformR);

	    	// Interface 정보 설정
	    	interfaceData.setUserId(user_id);
	    	parsedData.setInterfaceData(interfaceData);

	    	if(logger.isDebugEnabled()){
	    		logger.debug("####parsedData created successfully");
	    	}

	    	return parsedData;
	    }

	    /**
	     * msgItemTrans를 DTO 기반으로 변환한 메서드
	     */
	    private void msgItemTransDto(String messageNodeName, List<Element> elementList, LayoutDataDto layoutDto, String eaiBizWkDstCd, String loutName
	    		, HashMap<String, Vector<String>> mappingOptionItem
	    		, HashMap<String,HashMap<String,String>> itemAttr) throws Exception {

	    	// [테스트 2026-01-10] 로그 레벨 확인용 무조건 실행 로그
	    	logger.info("[TEST] msgItemTransDto 시작 - loutName=" + loutName + ", messageNodeName=" + messageNodeName);

	    	// Root 레이아웃 아이템 추가
	    	HashMap<String, String> rootItem = new HashMap<>();
	    	rootItem.put("LOUTNAME", loutName);
	    	rootItem.put("LOUTITEMNAME", loutName);
	    	rootItem.put("LOUTITEMSERNO", "0");
	    	rootItem.put("LOUTITEMIDNAME", "1000");
	    	rootItem.put("PARNTLOUTITEMIDNAME", "0");
	    	rootItem.put("LOUTITEMDESC", loutName);
	    	rootItem.put("LOUTITEMNODEPTRNIDNAME", String.valueOf(ItemNodeType.MESSAGE.getNumber()));
	    	rootItem.put("LOUTITEMPTRNIDNAME", String.valueOf(ItemDataType.UNKNOWN.getNumber()));
	    	rootItem.put("LOUTITEMPATHNAME", "");
	    	rootItem.put("LOUTITEMLENCNT", "0");
	    	rootItem.put("LOUTITEMREFINFO", "");
	    	rootItem.put("LOUTITEMREFINFO2", "");
	    	rootItem.put("LOUTITEMOCCURPTRNDSTCD", "");
	    	rootItem.put("LOUTITEMMAXOCCURNOITM", "0");
	    	rootItem.put("LOUTITEMMINOCCURNOITM", "0");
	    	rootItem.put("LOUTITEMBASCVAL", "");
	    	rootItem.put("LOUTITEMMSKYN", "");
	    	rootItem.put("LOUTDPTCNT", "1"); 
	    	rootItem.put("DECPTLENCNT", "0");
	    	rootItem.put("LOUTITEMREFPTRNIDNAME", ""); 
	    	rootItem.put("LOUTITEMMASKLENGTH", "");
	    	layoutDto.addLayoutItemData(rootItem);

	    	// 기존 msgItemTrans 로직을 DTO 기반으로 변환
	    	int LOUTITEMIDNAME_INIT = 1000;
			int headerFldCnt = 0;
			int loutItemSerNo = 0;
			int depth = 1;
			int prvDepth = 0;
			int lyoutDptCnt = 2;
			boolean isSkipFld = false;
			int [] parntLoutItemIDName = new int[11];
			parntLoutItemIDName[1] = 0;
			parntLoutItemIDName[2] = 1000;

			HashMap <String,Object>targetinputMsgMap = new HashMap<String,Object>();

			for (int k=0;k<elementList.size();k++){
				Element msgNode = elementList.get(k);
				List<Element> msgNodeList = msgNode.getChildren();

				isSkipFld = false;

				String LOUTITEMNAME = "";
				String LOUTITEMDESC = "";
				String LOUTITEMLENCNT = "";
				String fldType = "";
				String LYOUTITEMREFPTRNIDNAME = "";
				String grid_cnt_ref_seq = "";
				String ency_fmcd = "";
				String itm_msk_fncn_kdcd = "";
				String itm_dr_yn = "";
				String DECPTLENCNT = "";

		    	for (int l=0;l<msgNodeList.size();l++){
					 Element itemNode = msgNodeList.get(l);

				     if("eng_nm".equals(itemNode.getName())){
				    	 LOUTITEMNAME = itemNode.getText();
				    	 LOUTITEMNAME = LOUTITEMNAME.replaceFirst(EIMS_DUP_PATTERN, "");
				    	 targetinputMsgMap.put(msgNode.getAttributeValue("seq"), LOUTITEMNAME);
				    	 itemAttr.put(LOUTITEMNAME, new HashMap<String,String>());

				    	 if ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName)) {
				    		 if( (LOUTITEMNAME.matches("GRID_.*CNT") && "KRR,KRC".indexOf(eaiBizWkDstCd) > -1 )
				    				 || LOUTITEMNAME.startsWith("X_") ){
				    			 isSkipFld = true;
				    			 break;
					    	 }
				    	 }

				    	 if(!isSkipFld)loutItemSerNo++;

				     } else if("kor_nm".equals(itemNode.getName())){
				    	 LOUTITEMDESC = itemNode.getText();
				     } else if("itm_tlm_len".equals(itemNode.getName())){
				    	 LOUTITEMLENCNT = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ITEM_LEN, LOUTITEMLENCNT);
				     } else if("fld_type".equals(itemNode.getName())){
				    	 fldType = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ITEM_TYPE, fldType);
				     } else if("data_type".equals(itemNode.getName())){
				    	 LYOUTITEMREFPTRNIDNAME = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._DATA_TYPE, LYOUTITEMREFPTRNIDNAME);
				     } else if("grid_cnt_ref_seq".equals(itemNode.getName())){
				    	 grid_cnt_ref_seq = itemNode.getText();
				     } else if("ency_fmcd".equals(itemNode.getName())){
				    	 ency_fmcd = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ENCY_FMCD, ency_fmcd);
				     } else if("itm_msk_fncn_kdcd".equals(itemNode.getName())){
				    	 itm_msk_fncn_kdcd = itemNode.getText();
				     } else if("itm_dr_yn".equals(itemNode.getName())){
				    	 itm_dr_yn = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._HEADERYN, itm_dr_yn);

				    	 if("Y".equals(itm_dr_yn)
				    			 && ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))){
				    		headerFldCnt++;
				    	 }

				     } else if("depth".equals(itemNode.getName())){
				    	 prvDepth = depth;
				    	 depth = Integer.parseInt(itemNode.getText());
				     } else if("point_length".equals(itemNode.getName())){
				    	 DECPTLENCNT = itemNode.getText();
				     }
				}

		    	if(isSkipFld)continue;

		    	// Header 처리 (KRX용)
		    	if(headerFldCnt == 1 && "Y".equals(itm_dr_yn)
		    			&& ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))
		    			&& "KRR,KRC".indexOf(eaiBizWkDstCd) > -1
		    			){
		    		HashMap<String, String> headerItem = new HashMap<>();
		    		headerItem.put("LOUTNAME", loutName);
		    		headerItem.put("LOUTITEMNAME", "header");
		    		headerItem.put("LOUTITEMSERNO", String.valueOf(loutItemSerNo));
		    		headerItem.put("LOUTITEMIDNAME", String.valueOf(LOUTITEMIDNAME_INIT+loutItemSerNo));
		    		headerItem.put("PARNTLOUTITEMIDNAME", String.valueOf(parntLoutItemIDName[depth+1]));
		    		headerItem.put("LOUTITEMDESC", "Header block");
		    		headerItem.put("LOUTITEMNODEPTRNIDNAME", String.valueOf(ItemNodeType.GROUP.getNumber()));
		    		headerItem.put("LOUTITEMPTRNIDNAME", String.valueOf(ItemDataType.UNKNOWN.getNumber()));
		    		headerItem.put("LOUTITEMPATHNAME", "");
		    		headerItem.put("LOUTITEMLENCNT", "0");
		    		headerItem.put("LOUTITEMREFINFO", "");
		    		headerItem.put("LOUTITEMREFINFO2", "");
		    		headerItem.put("LOUTITEMOCCURPTRNDSTCD", "");
		    		headerItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    		headerItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		headerItem.put("LOUTITEMBASCVAL", "");
		    		headerItem.put("LOUTITEMMSKYN", "");
		    		headerItem.put("LOUTDPTCNT", "2"); 
		    		headerItem.put("DECPTLENCNT", "0");
		    		headerItem.put("LOUTITEMREFPTRNIDNAME", ""); 
		    		headerItem.put("LOUTITEMMASKLENGTH", "");
		    		layoutDto.addLayoutItemData(headerItem);

					loutItemSerNo++;
					prvDepth--;
		    	}

		    	// [수정 2026-01-10] Depth 처리 개선 - 디버깅 로그 추가
		    	if("Y".equals(itm_dr_yn)
		    			&& ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))
		    			) lyoutDptCnt = depth + 2;
		    	else lyoutDptCnt = depth + 1;

		    	// [수정 2026-01-10] GRID/GROUP 중첩 구조 처리 개선
		    	if(depth == prvDepth+1){
		    		parntLoutItemIDName[lyoutDptCnt] = LOUTITEMIDNAME_INIT + loutItemSerNo - 1;
		    		logger.info("[Depth 처리] LOUTITEMNAME=" + LOUTITEMNAME + ", depth=" + depth + ", prvDepth=" + prvDepth +
		    				", lyoutDptCnt=" + lyoutDptCnt + ", parntLoutItemIDName[" + lyoutDptCnt + "]=" + parntLoutItemIDName[lyoutDptCnt] +
		    				", fldType=" + fldType);
		    	}

		    	// 아이템 생성
		    	HashMap<String, String> layoutItem = new HashMap<>();
		    	layoutItem.put("LOUTNAME", loutName);
		    	layoutItem.put("LOUTITEMNAME", LOUTITEMNAME);
		    	layoutItem.put("LOUTITEMSERNO", String.valueOf(loutItemSerNo));
		    	layoutItem.put("LOUTITEMIDNAME", String.valueOf(LOUTITEMIDNAME_INIT+loutItemSerNo));
		    	layoutItem.put("PARNTLOUTITEMIDNAME", String.valueOf(parntLoutItemIDName[lyoutDptCnt]));
		    	layoutItem.put("LOUTITEMDESC", LOUTITEMDESC);

		    	if (fldType.equals("G") || fldType.equals("R")){
		    		layoutItem.put("LOUTITEMNODEPTRNIDNAME", String.valueOf(ItemNodeType.GROUP.getNumber()));
		    		layoutItem.put("LOUTITEMPTRNIDNAME", String.valueOf(ItemDataType.UNKNOWN.getNumber()));
		    		layoutItem.put("LOUTITEMLENCNT", "0");

		    		String LOUTITEMREFINFO2 = "";
		    		// [수정 2026-01-10] GRID 처리 개선 - grid_cnt_ref_seq 변환 로직 강화
		    		if (fldType.equals("G")) {
		    			logger.info("[GRID 처리] LOUTITEMNAME=" + LOUTITEMNAME + ", grid_cnt_ref_seq=" + grid_cnt_ref_seq);

		    			// grid_cnt_ref_seq가 비어있지 않은 경우 참조 필드명 찾기
			    		if(StringUtils.isNotBlank(grid_cnt_ref_seq) && targetinputMsgMap.get(grid_cnt_ref_seq)!=null){
			    			LOUTITEMREFINFO2 = (String) targetinputMsgMap.get(grid_cnt_ref_seq);
			    			logger.info("[GRID 처리] LOUTITEMREFINFO2 설정 완료 (seq 기반): " + LOUTITEMREFINFO2);
			    		} else {
			    			// grid_cnt_ref_seq가 비어있는 경우 경고 로그
			    			logger.warn("[GRID 처리] grid_cnt_ref_seq가 비어있거나 매핑되지 않음. LOUTITEMNAME=" + LOUTITEMNAME + ", grid_cnt_ref_seq=" + grid_cnt_ref_seq);
			    			// LOUTITEMREFINFO2를 빈 문자열로 유지
			    		}

			    		layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "*");
			    		layoutItem.put("LOUTITEMMAXOCCURNOITM", "-1");
			    		layoutItem.put("LOUTITEMMINOCCURNOITM", "0");

		    		// [수정 2026-01-10] GROUP 처리 개선
		    		// [수정 2026-01-17] GROUP인 경우 LOUTITEMOCCURPTRNDSTCD를 빈값으로 설정
		    		} else {
		    			logger.info("[GROUP 처리] LOUTITEMNAME=" + LOUTITEMNAME + ", depth=" + depth);
		    			layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "");
		    			layoutItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    			layoutItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		}
		    		layoutItem.put("LOUTITEMREFINFO2", LOUTITEMREFINFO2);

		    		// [수정 2026-01-12] GRID 건수 참조 필드 제외 로직 주석 처리
		    		// XML 매핑에 명시된 필드(source_eng_nm → target_eng_nm)는 매핑되어야 하므로 제외 목록에 추가하지 않음
		    		// 롤백 필요 시 아래 주석 해제
//		    		if(mappingOptionItem!=null){
//		    			if("source_input".equals(messageNodeName) || "source_output".equals(messageNodeName))
//		    				mappingOptionItem.get(_EXCLUDE).add(LOUTITEMREFINFO2);
//		    		}

		    	} else {
		    		layoutItem.put("LOUTITEMNODEPTRNIDNAME", String.valueOf(ItemNodeType.FIELD.getNumber()));
		    		// [수정 2026-01-13] LOUTPTRNNAME에 따라 LOUTITEMPTRNIDNAME 설정
		    		// BYTES: BYTEARRAY 고정, JSON/XML: 데이터타입에 맞게 설정
		    		String layoutType = layoutDto.getLayoutType();
		    		if ("BYTES".equals(layoutType)) {
		    			layoutItem.put("LOUTITEMPTRNIDNAME", String.valueOf(ItemDataType.BYTEARRAY.getNumber()));
		    		} else {
		    			// JSON, XML인 경우 데이터타입(LYOUTITEMREFPTRNIDNAME)에 따라 설정
		    			String ptrnCode = convertDataTypeToCode(LYOUTITEMREFPTRNIDNAME);
		    			layoutItem.put("LOUTITEMPTRNIDNAME", ptrnCode);
		    		}
		    		layoutItem.put("LOUTITEMLENCNT", "".equals(LOUTITEMLENCNT) ? "0" : LOUTITEMLENCNT);
		    		layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "");
		    		layoutItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    		layoutItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		layoutItem.put("LOUTITEMREFINFO2", "");
		    	}

		    	layoutItem.put("LOUTITEMPATHNAME", "");
		    	layoutItem.put("LOUTITEMREFINFO", "");

		    	String LOUTITEMBASCVAL = "";
		    	// [수정 2026-01-17] BYTES 타입인 경우 데이터타입을 ByteArray로 고정
		    	// [수정 2026-01-20] BYTES 타입이어도 LOUTITEMREFPTRNIDNAME은 XML data_type에 따라 설정 (String, Integer 등)
		    	String layoutTypeForDataType = layoutDto.getLayoutType();
		    	if (!fldType.equals("G") && !fldType.equals("R")){
		    		// FIELD 타입인 경우: XML data_type에 따라 LOUTITEMREFPTRNIDNAME 설정
		    		if (LYOUTITEMREFPTRNIDNAME.equals("S")){
		    			LYOUTITEMREFPTRNIDNAME = "String";
		    		}else if (LYOUTITEMREFPTRNIDNAME.equals("N")){
		    			LYOUTITEMREFPTRNIDNAME = "Integer";
		    			LOUTITEMBASCVAL = StringUtil.stringFormat( LOUTITEMBASCVAL, true, '0', Integer.parseInt("".equals(LOUTITEMLENCNT) ? "0" : LOUTITEMLENCNT));
		    		}else if (LYOUTITEMREFPTRNIDNAME.equals("D")){
		    			LYOUTITEMREFPTRNIDNAME = "Integer";
		    		}else if (LYOUTITEMREFPTRNIDNAME.equals("X")){
		    			LYOUTITEMREFPTRNIDNAME = "";
		    			throw new Exception("지원되지 않은 데이터 타입(X:String2) 입니다. 항목:"+LOUTITEMNAME+", 데이터타입:"+fldType);
		    		}else{
		    			throw new Exception("정의되지 않은 데이터 타입 입니다. 항목:"+LOUTITEMNAME+", 데이터타입:"+fldType);
		    		}
		    	} else {
		    		// [수정 2026-01-14] GROUP/GRID 타입인 경우 Unknown으로 설정
		    		LYOUTITEMREFPTRNIDNAME = "Unknown";
		    	}

		    	layoutItem.put("LOUTITEMBASCVAL", LOUTITEMBASCVAL);
		    	layoutItem.put("LOUTITEMMSKYN", "");
		    	layoutItem.put("LOUTDPTCNT", String.valueOf(lyoutDptCnt)); 
		    	layoutItem.put("DECPTLENCNT", "".equals(DECPTLENCNT.trim()) ? "0" : DECPTLENCNT);
		    	layoutItem.put("LOUTITEMREFPTRNIDNAME", LYOUTITEMREFPTRNIDNAME); 
		    	layoutItem.put("LOUTITEMMASKLENGTH", "");

		    	layoutDto.addLayoutItemData(layoutItem);
			}
	    }

	    /**
	     * mappingItemTrans를 DTO 기반으로 변환한 메서드
	     * [수정 2026-01-12] TR03 저장 구조 변경
	     *   - CNVSNRSULTITEMPATHNAME: 타겟 레이아웃 경로 (레이아웃명.상위경로.필드명)
	     *   - CNVSNCMDNAME: 소스 레이아웃 경로 (레이아웃명.상위경로.필드명)
	     *   - CNVSNITEMBASCVAL: NULL
	     */
	    private void mappingItemTransDto(String parentNodeName, List<Element> mappingNodeList, TransformDataDto transformDto, String loutNameTR01, String loutNameTarget, String loutNameIn
	    		, HashMap<String,Vector<String>> mappingOptionItem
	    		,HashMap<String,HashMap<String,String>> itemAttrInput
				,HashMap<String,HashMap<String,String>> itemAttrOutput
				,String tb_ob_dscd) throws Exception {

	    	int cnvsnItemSerNo = 0;

	    	for (int k=0;k<mappingNodeList.size();k++){
				Element inoutMapNode = mappingNodeList.get(k);
				List<Element> inoutMapNodeList = inoutMapNode.getChildren();

				String outputName = "";
				String outputType = "";
				String inputName = "";
				String inputType = "";
				String cnvsncmdname = "";

				for (int l=0;l<inoutMapNodeList.size();l++){
					Element itemNode = inoutMapNodeList.get(l);

					// [수정 2026-01-09] XML 구조 변경 대응: output_name/input_name → target_eng_nm/source_eng_nm
				if("output_name".equals(itemNode.getName()) || "target_eng_nm".equals(itemNode.getName())){
						outputName = itemNode.getText();
						outputName = outputName.replaceFirst(EIMS_DUP_PATTERN, "");
					} else if("input_name".equals(itemNode.getName()) || "source_eng_nm".equals(itemNode.getName())){
						inputName = itemNode.getText();
						inputName = inputName.replaceFirst(EIMS_DUP_PATTERN, "");
					}
				}

				// 매핑 제외 처리
				if(mappingOptionItem != null && mappingOptionItem.get(_EXCLUDE).contains(outputName)){
					continue;
				}
				if(mappingOptionItem != null && mappingOptionItem.get(_EXCLUDE).contains(inputName)){
					continue;
				}

				cnvsnItemSerNo++;

				// 기본 매핑
				if(StringUtils.isNotBlank(inputName) && StringUtils.isNotBlank(outputName)){
					HashMap<String, String> transformItem = new HashMap<>();
					transformItem.put("CNVSNNAME", loutNameTR01);

					// [수정 2026-01-12] 타겟 경로 생성 (레이아웃명.상위경로.필드명)
					String targetPath = buildTransformPath(loutNameTarget, outputName, itemAttrOutput);
					transformItem.put("CNVSNRSULTITEMPATHNAME", targetPath);

					// [수정 2026-01-12] 소스 경로를 CNVSNCMDNAME에 저장 (레이아웃명.상위경로.필드명)
					String sourcePath = buildTransformPath(loutNameIn, inputName, itemAttrInput);
					transformItem.put("CNVSNCMDNAME", sourcePath);

					// [수정 2026-01-12] CNVSNITEMBASCVAL은 NULL
					transformItem.put("CNVSNITEMBASCVAL", null);

					transformItem.put("CNVSNITEMSERNO", String.valueOf(cnvsnItemSerNo));
					transformDto.addTransformItemData(transformItem);
				}
	    	}
	    }

	    /**
	     * [추가 2026-01-12] Transform 경로 생성 메서드
	     * 레이아웃명.상위경로.필드명 형태로 경로 생성
	     * GRID(G)인 경우 [*] 추가, GROUP(R)인 경우 . 으로 구분
	     */
	    private String buildTransformPath(String layoutName, String fieldPath, HashMap<String,HashMap<String,String>> itemAttr) {
	    	StringBuilder path = new StringBuilder();
	    	path.append(layoutName).append(".");

	    	// "/" 구분자로 경로 분리
	    	String[] pathParts = fieldPath.split("/");

	    	for (int i = 0; i < pathParts.length; i++) {
	    		String part = pathParts[i];

	    		if (i < pathParts.length - 1) {
	    			// 상위 경로 (GRID/GROUP)
	    			if (itemAttr != null && itemAttr.get(part) != null) {
	    				String itemType = itemAttr.get(part).get(this._ITEM_TYPE);
	    				if ("G".equals(itemType)) {
	    					// GRID인 경우 [*] 추가
	    					path.append(part).append("[*].");
	    				} else if ("R".equals(itemType)) {
	    					// GROUP인 경우 . 만 추가
	    					path.append(part).append(".");
	    				} else {
	    					// 그 외의 경우
	    					path.append(part).append(".");
	    				}
	    			} else {
	    				path.append(part).append(".");
	    			}
	    		} else {
	    			// 마지막 필드명
	    			path.append(part);
	    		}
	    	}

	    	return path.toString();
	    }

	    // [수정 2025-12-27] jdom2 마이그레이션 - NodeList -> List<Element>
	    private void msgItemTrans(String messageNodeName, List<Element> elementList, StringBuffer outSbKS, String eaiBizWkDstCd, String loutName
	    		, HashMap<String, Vector<String>> mappingOptionItem
	    		, HashMap<String,HashMap<String,String>> itemAttr) throws Exception {    
		
	    	String LOUTNAME = loutName;
			String LOUTITEMNAME = "";
			String LOUTITEMSERNO = "";
			String LOUTITEMIDNAME = "";
			String PARNTLOUTITEMIDNAME = "";
			String LOUTITEMDESC = "";
			String LOUTITEMNODEPTRNIDNAME = "";
			String LOUTITEMPTRNIDNAME = "";
			String LOUTITEMPATHNAME = "";
			String LOUTITEMLENCNT = "";
			String LOUTITEMREFINFO = "";
			String LOUTITEMREFINFO2 = "";
			String LOUTITEMOCCURPTRNDSTCD = "";
			String LOUTITEMMAXOCCURNOITM = "";
			String LOUTITEMMINOCCURNOITM = "";
			String LOUTITEMBASCVAL = "";
			String LOUTITEMMSKYN = "";
			String LYOUTDPTCNT = "";
			String DECPTLENCNT = "";
			String LYOUTITEMREFPTRNIDNAME = "";
			String LOUTITEMMASKLENGTH = "";
			
			String LOUTITEMREFINFO2_1 = "";
			String fldType = "";
			String LOUTITEMNAME_1 = "";
			String grid_cnt_ref_seq = "";
			String ency_fmcd = "";
			String itm_msk_fncn_kdcd = "";
			String itm_dr_yn = "";
			
			//String decrypt_ency = "";		//damoecrypt 암호화실명번호 eng_nm
	    	//String encrypt_ency = "";		//damoencrypt 암호화실명번호 eng_nm
			
			int LOUTITEMIDNAME_INIT = 1000;	//LOUTITEMIDNAME 초기 시작값
			int headerFldCnt = 0;
			int loutItemSerNo = 0;
			int depth = 1;
			int prvDepth = 0;
			int lyoutDptCnt = 2; //2부터 시작한다. 1은 전문명
			boolean isSkipFld = false;
			int [] parntLoutItemIDName = new int[11]; //상위 항목, depth는 최대 10
			parntLoutItemIDName[1] = 0; //시작초기값, depth=1 이면 0
			parntLoutItemIDName[2] = 1000; //시작초기값, depth=2 이면 1000
			
//			headerFields.put(loutName,new ArrayList<String>()); //초기화
	    	
			HashMap <String,Object>targetinputMsgMap = new HashMap<String,Object>();
			
			for (int k=0;k<elementList.size();k++){   //<msg>
				
				Element msgNode = elementList.get(k);
				List<Element> msgNodeList = msgNode.getChildren();
				
				isSkipFld = false;					
		    	
		    	for (int l=0;l<msgNodeList.size();l++){ //<항목>
					 Element itemNode = msgNodeList.get(l);
					 
				     if("eng_nm".equals(itemNode.getName())){
				    	 //LOUTITEMNAME = itemNode.getText().toLowerCase();
				    	 LOUTITEMNAME = itemNode.getText();
				    	 // EIMS 중복 필드 패턴 제거
				    	 LOUTITEMNAME = LOUTITEMNAME.replaceFirst(EIMS_DUP_PATTERN, "");
				    	 
				    	 targetinputMsgMap.put(msgNode.getAttributeValue("seq"), LOUTITEMNAME);
				    	 
				    	 itemAttr.put(LOUTITEMNAME, new HashMap<String,String>()); // 
				    	 
				    	 //KRXR,KRXC 업무의 경우 대외전문에서 grid count 삭제(KRX),, EIMS는 grid_cnt가 필수임.
				    	 if ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName)) {
				    		 
				    		 if( (LOUTITEMNAME.matches("GRID_.*CNT")//"GRID_CNT".equals(LOUTITEMNAME) 
				    				 && "KRR,KRC".indexOf(eaiBizWkDstCd) > -1 ) //
				    				 || LOUTITEMNAME.startsWith("X_") //XX_로 시작하는 필드는 제외하고 등록한다.
				    				 ){			    			    			 
				    			 isSkipFld = true;
				    			 break;
					    	 } 	    		 
				    	 }
				    	 
				    	 if(!isSkipFld)loutItemSerNo++;
				    	 
				     } else if("kor_nm".equals(itemNode.getName())){
				    	 LOUTITEMDESC = itemNode.getText();
				     } else if("length".equals(itemNode.getName())){
				    	 //LOUTITEMLENCNT = itemNode.getText();
				     } else if("itm_tlm_len".equals(itemNode.getName())){
				    	 //소수점을 포함한 실제 전문 길이값
				    	 LOUTITEMLENCNT = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ITEM_LEN, LOUTITEMLENCNT); //
				     } else if("fld_type".equals(itemNode.getName())){
				    	 fldType = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ITEM_TYPE, fldType);			    	 
				     } else if("data_type".equals(itemNode.getName())){
				    	 LYOUTITEMREFPTRNIDNAME = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._DATA_TYPE, LYOUTITEMREFPTRNIDNAME); //
				     } else if("grid_cnt_ref_seq".equals(itemNode.getName())){
				    	 grid_cnt_ref_seq = itemNode.getText();
				     } else if("ency_fmcd".equals(itemNode.getName())){
				    	 ency_fmcd = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._ENCY_FMCD, ency_fmcd);
				    	 
				     } else if("itm_msk_fncn_kdcd".equals(itemNode.getName())){
				    	 itm_msk_fncn_kdcd = itemNode.getText();
				     } else if("itm_dr_yn".equals(itemNode.getName())){ //헤더여부 Y/N
				    	 itm_dr_yn = itemNode.getText();
				    	 itemAttr.get(LOUTITEMNAME).put(this._HEADERYN, itm_dr_yn);
				    	 
				    	 if("Y".equals(itm_dr_yn) 
				    			 && ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))){
				    		headerFldCnt++;
				    	//	headerFields.get(loutName).add(LOUTITEMNAME);
				    		
				    	 }
				    	 
				     } else if("depth".equals(itemNode.getName())){ //헤더여부 Y/N
				    	 prvDepth = depth;
				    	 depth = Integer.parseInt(itemNode.getText());
				     } else if("point_length".equals(itemNode.getName())){ //Decimal(D)인경우 소수 길이
				    	 DECPTLENCNT = itemNode.getText(); //소수점길이
				     }		 
				}
		    	
		    	if(isSkipFld)continue;
		    	
		    	
		    	
		    	    		
		    	/*
		    	 * KRXR,KRXC업무..
		    	 * EIMS depth 기능이 안되어 헤더여부로 판단.
		    	 * 헤더여부 Y 이면 "header" field 추가.
		    	 */
		    	if(headerFldCnt == 1 && "Y".equals(itm_dr_yn) //첫번째 header 이면..두번째 header이면 headerFldCnt=2, header가 아니면 여기 통과.
		    			&& ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))
		    			&& "KRR,KRC".indexOf(eaiBizWkDstCd) > -1
		    			){
		    		/*******LOUTITEMNAME = "header";
		    		
		    		LOUTITEMSERNO = ; //						     
				    LOUTITEMIDNAME = ;
				    //PARNTLOUTITEMIDNAME = String.valueOf(jj);
				    PARNTLOUTITEMIDNAME = ;
				    LOUTITEMNODEPTRNIDNAME = ;
				    LOUTITEMPTRNIDNAME = ;
				    LOUTITEMPATHNAME = "";
				    LOUTITEMREFINFO = "";
				    LOUTITEMREFINFO2 = "";
				    LOUTITEMOCCURPTRNDSTCD = "";
				    LOUTITEMMAXOCCURNOITM = String.valueOf("1");
				    LOUTITEMMINOCCURNOITM = String.valueOf("1");
				    LOUTITEMBASCVAL = "";
				    LOUTITEMMSKYN = "";
				    LYOUTDPTCNT = ; //header field depth = 2
				    DECPTLENCNT = String.valueOf("0");
				    LOUTITEMMASKLENGTH = "";
			    	
			    	LOUTITEMLENCNT = String.valueOf("0");
					LYOUTITEMREFPTRNIDNAME = String.valueOf("");*/
					
					
		    		outSbKS.append("\n");    				    	
				    outSbKS.append(LOUTNAME+";");
				    outSbKS.append("header;");
				    outSbKS.append(String.valueOf(loutItemSerNo)+";");
				    outSbKS.append(String.valueOf(LOUTITEMIDNAME_INIT+loutItemSerNo)+";");
				    outSbKS.append(String.valueOf(parntLoutItemIDName[depth+1])+";");
				    outSbKS.append("Header block;");  //LOUTITEMDESC
				    outSbKS.append(String.valueOf(ItemNodeType.GROUP.getNumber())+";");
				    outSbKS.append(String.valueOf(ItemDataType.UNKNOWN.getNumber())+";");
				    outSbKS.append(";"); //LOUTITEMPATHNAME
				    outSbKS.append("0;");  //LOUTITEMLENCNT+
				    outSbKS.append(";"); //LOUTITEMREFINFO
				    outSbKS.append(";"); //LOUTITEMREFINFO2
				    outSbKS.append(";"); //LOUTITEMOCCURPTRNDSTCD
				    outSbKS.append("1;"); //LOUTITEMMAXOCCURNOITM+
				    outSbKS.append("1;"); //LOUTITEMMINOCCURNOITM+
				    outSbKS.append(";");  //LOUTITEMBASCVAL+
				    outSbKS.append(";");  //LOUTITEMMSKYN+
				    outSbKS.append("2;"); //LYOUTDPTCNT
				    outSbKS.append("0;");  //DECPTLENCNT+
					outSbKS.append(";");  //LYOUTITEMREFPTRNIDNAME+
					outSbKS.append(";");  //LOUTITEMMASKLENGTH+
					
					loutItemSerNo++; //임의로 하나 중가시킨다.
					prvDepth--; //다음과 비교시
					    							
		    	} 
		    	
		    	
		    	
		    	//Header Field일 경우 2증가
		    	if("Y".equals(itm_dr_yn)
		    			&& ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))
		    			) lyoutDptCnt = depth + 2;
		    	else lyoutDptCnt = depth + 1; 
		    	
		    	/*
	    		if (LYOUTDPTCNT_1.equals("C")){
		    		LYOUTDPTCNT = String.valueOf("4");
		    	}else if (LYOUTDPTCNT_1.equals("F")){
		    		LOUTITEMNAME_1 = LOUTITEMNAME;
		    		LYOUTDPTCNT = String.valueOf("3");
		    	}else if (LYOUTDPTCNT_1.equals("G")){
		    		LOUTITEMBASCVAL = String.valueOf("00000");
		    		LYOUTDPTCNT = String.valueOf("3");
		    	}*/
		    	
		    	//depth가 증가하면 이전 seq를 지정
		    	if(depth == prvDepth+1){
		    			    		
		    		//if(headerFldCnt > 0 && "F".equals(LYOUTDPTCNT_1)) lyoutDptCnt = depth + 2; 
		    		//else lyoutDptCnt = depth + 1; 
		    		
		    		parntLoutItemIDName[lyoutDptCnt] = LOUTITEMIDNAME_INIT + loutItemSerNo - 1; 
		    		    		
		    	}
		    	
		    	LOUTITEMSERNO = String.valueOf(loutItemSerNo); //						     
			    LOUTITEMIDNAME = String.valueOf(LOUTITEMIDNAME_INIT+loutItemSerNo);
			    //PARNTLOUTITEMIDNAME = String.valueOf(jj);
			    PARNTLOUTITEMIDNAME = String.valueOf(parntLoutItemIDName[lyoutDptCnt]);
			    LOUTITEMNODEPTRNIDNAME = String.valueOf(ItemNodeType.FIELD.getNumber());
			    LOUTITEMPTRNIDNAME = String.valueOf(ItemDataType.BYTEARRAY.getNumber());
			    LOUTITEMPATHNAME = "";
			    LOUTITEMREFINFO = "";
			    LOUTITEMREFINFO2 = "";
			    LOUTITEMOCCURPTRNDSTCD = "";
			    LOUTITEMMAXOCCURNOITM = String.valueOf("1");
			    LOUTITEMMINOCCURNOITM = String.valueOf("1");
			    LOUTITEMBASCVAL = "";
			    LOUTITEMMSKYN = "";
			    LYOUTDPTCNT = String.valueOf(lyoutDptCnt);	
			    if ("".equals(DECPTLENCNT.trim()))DECPTLENCNT = String.valueOf("0"); //소수점 길이
			    LOUTITEMMASKLENGTH = "";
		    	
			    //GRID, GROUP 일 경우
		    	if (fldType.equals("G") || fldType.equals("R")){
			    	 //jj = LOUTITEMIDNAME_INIT;
			    	 LOUTITEMNODEPTRNIDNAME = String.valueOf(ItemNodeType.GROUP.getNumber());
			    	 LOUTITEMPTRNIDNAME = String.valueOf(ItemDataType.UNKNOWN.getNumber());
			    	 LOUTITEMLENCNT = String.valueOf("0");
			    	 //LOUTITEMREFINFO2 = LOUTITEMNAME_1;
			    	//KRXR,KRXC 업무의 경우 대외전문에서 grid count ref항목사제,, EIMS는 grid_cnt가 필수임.
//			    	 if (("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName)) 
//			    			 && "KRR,KRC".indexOf(eaiBizWkDstCd) > -1) {	    		 
//			    		 LOUTITEMREFINFO2 = "";
//			    	 } else {
			    		 //LOUTITEMREFINFO2 = (String) targetinputMsgMap.get(grid_cnt_ref_seq);
			    	 
				    	 if (fldType.equals("G")) {
				    		 if(StringUtils.isNotBlank(grid_cnt_ref_seq) 
				    				 && targetinputMsgMap.get(grid_cnt_ref_seq)!=null){
				    			 LOUTITEMREFINFO2 = (String) targetinputMsgMap.get(grid_cnt_ref_seq);
				    		 }
				    		 LOUTITEMOCCURPTRNDSTCD = String.valueOf("*");
				    		 LOUTITEMMAXOCCURNOITM = String.valueOf("-1");
					    	 LOUTITEMMINOCCURNOITM = String.valueOf("0");
				    	 }
				    	 else {
				    		 // [수정 2026-01-17] GROUP인 경우 LOUTITEMOCCURPTRNDSTCD를 빈값으로 설정
				    		 LOUTITEMOCCURPTRNDSTCD = "";
				    		 LOUTITEMMAXOCCURNOITM = String.valueOf("1");
					    	 LOUTITEMMINOCCURNOITM = String.valueOf("1");
				    	 }
//			    	 }
			    	 
			    	 //LOUTITEMBASCVAL = String.valueOf("00000"); //필요한지 확인 필요? ref count항목이 없으므로 ..
			    	 
			    	 if(mappingOptionItem!=null){
			    		//grid count reference 항목  mapping 제외
			    		 if("source_input".equals(messageNodeName) || "source_output".equals(messageNodeName))
			    			 mappingOptionItem.get(_EXCLUDE).add(LOUTITEMREFINFO2); 
			    		 
			    	 }
			    	 
			    } else {
			    	LOUTITEMREFINFO2 = "";
			    }
		    	
		    	//length 길이 없을 경우 0 세팅
		    	if ("".equals(LOUTITEMLENCNT)){
		    		LOUTITEMLENCNT = String.valueOf("0");
		    	}
		    	
		    	if (!fldType.equals("G") && !fldType.equals("R")){
		    		if (LYOUTITEMREFPTRNIDNAME.equals("S")){ //String
			    		LYOUTITEMREFPTRNIDNAME = String.valueOf("String");
			    	}else if (LYOUTITEMREFPTRNIDNAME.equals("N")){ //Numeric
			    		LYOUTITEMREFPTRNIDNAME = String.valueOf("Integer");
			    		LOUTITEMBASCVAL = StringUtil.stringFormat( LOUTITEMBASCVAL, true, '0', Integer.parseInt(LOUTITEMLENCNT)); //0으로 fill처리
			    	}else if (LYOUTITEMREFPTRNIDNAME.equals("D")){ //Decimal
			    		LYOUTITEMREFPTRNIDNAME = String.valueOf("Integer");
			    	}else if (LYOUTITEMREFPTRNIDNAME.equals("X")){ //String2(특수변환을 위한 한글)
			    		LYOUTITEMREFPTRNIDNAME = String.valueOf("");
			    		throw new Exception("지원되지 않은 데이터 타입(X:String2) 입니다. 항목:"+LOUTITEMNAME+", 데이터타입:"+fldType);
			    	}else{
			    		throw new Exception("정의되지 않은 데이터 타입 입니다. 항목:"+LOUTITEMNAME+", 데이터타입:"+fldType);
			    	}
		    	} else {
		    		// [수정 2026-01-14] GROUP/GRID 타입인 경우 Unknown으로 설정
		    		LYOUTITEMREFPTRNIDNAME = "Unknown";
		    	}

		    	//암호화실명번호 eng_nm 추출, E10(양방향), E20(단방향)
	/*	    	if (ency_fmcd.equals("E20") && mappingOptionItem != null){
		    		//decrypt_ency = LOUTITEMNAME;
		    		mappingOptionItem.get(_DECRYPT).add(LOUTITEMNAME);
		    	}
	*/	    	
		    	
		//    	if (itm_msk_fncn_kdcd.length() > 0 ){
		//    		if ( !"M001".equals(itm_msk_fncn_kdcd)){
		//    			LOUTITEMMSKYN = String.valueOf("Y");
		//    			LOUTITEMMASKLENGTH = String.valueOf("2");
		//    		}
		//    	}
		    	
				outSbKS.append("\n");    				    	
			    outSbKS.append(LOUTNAME+";");
			    outSbKS.append(LOUTITEMNAME+";");
			    outSbKS.append(LOUTITEMSERNO+";");
			    outSbKS.append(LOUTITEMIDNAME+";");
			    outSbKS.append(PARNTLOUTITEMIDNAME+";");
			    outSbKS.append(LOUTITEMDESC+";");
			    outSbKS.append(LOUTITEMNODEPTRNIDNAME+";");
			    outSbKS.append(LOUTITEMPTRNIDNAME+";");
			    outSbKS.append(LOUTITEMPATHNAME+";");
			    outSbKS.append(LOUTITEMLENCNT+";");
			    outSbKS.append(LOUTITEMREFINFO+";");
			    outSbKS.append(LOUTITEMREFINFO2+";");
			    outSbKS.append(LOUTITEMOCCURPTRNDSTCD+";");
			    outSbKS.append(LOUTITEMMAXOCCURNOITM+";");
			    outSbKS.append(LOUTITEMMINOCCURNOITM+";");
			    outSbKS.append(LOUTITEMBASCVAL+";");
			    outSbKS.append(LOUTITEMMSKYN+";");
			    outSbKS.append(LYOUTDPTCNT+";");
			    outSbKS.append(DECPTLENCNT+";");
				outSbKS.append(LYOUTITEMREFPTRNIDNAME+";");
				outSbKS.append(LOUTITEMMASKLENGTH+";");
			}
		
	    }
	    
	    /**
	     * 매핑변환 
	     * @param messageNodeName
	     * @param mappingNode
	     * @param outSbTR03 
	     * @param eaiBizWkDstCd
	     * @param loutNameTR01  매핑명
	     * @param loutNameTarget 대상항목(매칭결과항목)
	     * @param loutNameIn  입력항목
	     * @param mappingExcludItem 매핑제외항목 예)그리드카운트
	     */
	    private void mappingItemTrans(String parentNodeName, List<Element> mappingNodeList, StringBuffer outSbTR03, String loutNameTR01, String loutNameTarget, String loutNameIn
	    		, HashMap<String,Vector<String>> mappingOptionItem
	    		//, HashMap<String,ArrayList<String>> headerFields
	    		,HashMap<String,HashMap<String,String>> itemAttrInput 	//
				,HashMap<String,HashMap<String,String>> itemAttrOutput 	//
				,String tb_ob_dscd //당타발 구분
	    		) throws Exception
	    		{

		    	String source_seq 	 = "";
		    	String source_eng_nm = "";
		    	String target_seq 	 = "";
		    	String target_eng_nm = "";
		    	
		 //   	String source_in_gridnm = ""; //input   grid_cnt_nm
		//		String decrypt_ency = "";
		
		    	String [] source_eng_nms = null;
		    	String source_eng_nm_sub = null;
		    	
		    	String [] target_eng_nms = null;
		    	String target_eng_nm_sub = null; 
		    	String strGrid = ".";
	    			
				for (int k=0;k<mappingNodeList.size();k++){   //<mapp>
					
					Element mappNode = mappingNodeList.get(k);
					List<Element> mappNodeList = mappNode.getChildren();
			    	
			    	for (int l=0;l<mappNodeList.size();l++){ //<항목>
						Element itemNode = mappNodeList.get(l);
						     if("source_seq".equals(itemNode.getName())){
						    	 //LOUTITEMNAME = itemNode.getText().toLowerCase();
						    	 source_seq = itemNode.getText();
						     }else if("source_eng_nm".equals(itemNode.getName())){
						    	 source_eng_nm = itemNode.getText();
						    	 // EIMS 중복 패턴 제거
						    	 source_eng_nm = source_eng_nm.replaceFirst(EIMS_DUP_PATTERN, "");
						     }else if("target_seq".equals(itemNode.getName())){
						    	 target_seq = itemNode.getText();
						     }else if("target_eng_nm".equals(itemNode.getName())){
						    	 target_eng_nm = itemNode.getText();
						    	 // EIMS 중복 패턴 제거
						    	 target_eng_nm = target_eng_nm.replaceFirst(EIMS_DUP_PATTERN, "");
						     } 
					}
			 
			    	
			    	logger.debug("inputmappingNodeList ###################:"+source_seq+","+source_eng_nm);
			    	//KRC_KRXFR9000012S1_CBSS.nameGroup[*].scndName[*].scndName1
			    	/*
			    	 * 		<mapp>
	                                <source_seq>3/5</source_seq>
	                                <source_eng_nm>GRID/GRID_2_CNT</source_eng_nm>
	                                <target_seq>3/5</target_seq>
	                                <target_eng_nm>GRID/GRID_2_CNT</target_eng_nm>
	                                <function ref="move" />
	                        </mapp>
	                        <mapp>
	                                <source_seq>3/6/7</source_seq>
	                                <source_eng_nm>GRID/ADR/SUMR_END_DT</source_eng_nm>
	                                <target_seq>3/6/7</target_seq>
	                                <target_eng_nm>GRID/ADR/SUMR_END_DT</target_eng_nm>
	                                <function ref="move" />
	                        </mapp>
			    	 */
			    	
					if (source_seq.contains("/")  || target_seq.contains("/")){  //그리드 OR 그룹일경우...
						
						source_eng_nms = source_eng_nm.split("/"); //.substring(source_eng_nm.lastIndexOf("/")+1);
						source_eng_nm_sub = source_eng_nms[source_eng_nms.length-1];
								
						//그리드 칼럼인경우
//						if("C".equals(itemAttrInput.get(source_eng_nm_sub).get(this._ITEM_TYPE))){
//							strGrid = "[*].";
//						}				
						//20210923 target이 그룹/그리드인지 판단추가. 
						target_eng_nms = target_eng_nm.split("/");
						target_eng_nm_sub = target_eng_nms[target_eng_nms.length-1];
						
						if (( "input_mapping".equals(parentNodeName) && !mappingOptionItem.get(_EXCLUDE).contains(source_eng_nm_sub)) //input전문 매핑일경우
								|| ("output_mapping".equals(parentNodeName) && !mappingOptionItem.get(_EXCLUDE).contains(target_eng_nm_sub)) //output전문 매핑일 경우
								){  //그리드건수 매핑을 안함.
							
			    			/****CNVSNRSULTITEMPATHNAME****/
			    			outSbTR03.append("\n");    				    	
						    outSbTR03.append(loutNameTR01+";"); //"@loutNameTR01S@"
						    //outSbTR03.append(loutNameTarget+"."+target_eng_nm.substring(0,target_eng_nm.lastIndexOf("/"))+"[*]."+target_eng_nm.substring(target_eng_nm.lastIndexOf("/")+1)+";");
						    
						    outSbTR03.append(loutNameTarget+".");

						    for (int i=0;i<target_eng_nms.length-1;i++){ //다중배열 처리

	                            if("G".equals(itemAttrOutput.get(target_eng_nms[i]).get(this._ITEM_TYPE))){
	    				    		outSbTR03.append(target_eng_nms[i]+"[*].");
	    				    	} else if("R".equals(itemAttrOutput.get(target_eng_nms[i]).get(this._ITEM_TYPE))){
	    				    		outSbTR03.append(target_eng_nms[i]+".");
	    				    	} else {
	    				    		throw new Exception("Malformed mapping rule of "+target_eng_nm+", "+target_eng_nms[i]+" should be Grid or Group, but "+itemAttrOutput.get(target_eng_nms[i]).get(this._ITEM_TYPE));
	    				    	}
						    }					 
						       
						    outSbTR03.append(target_eng_nms[target_eng_nms.length-1]+";");
						    
						    /****CNVSNCMDNAME****/
						    //if (source_eng_nm.equals(decrypt_ency )){
						    //if ((mappingOptionItem.get(_DECRYPT).contains(source_eng_nm_sub))){	 //복호화
						    //String[] directions = {"당발요청", "당발응답", "타발요청", "타발응답"};
//						    String[] oldDirections = {"당발요청", "타발응답"};
						    
						    String adjectSecret = "NO"; //2023.04.14
						    
						    String direction = getDirection( tb_ob_dscd, parentNodeName);

						    if ( direction.equals("당발요청") || direction.equals("타발응답") ) { // case : 당발요청 / 타발응답 -- 계정계에서 나가는 외부로 거래
						    	if( "E20".equals(itemAttrInput.get(source_eng_nm_sub).get(this._ENCY_FMCD))) {
							    	if ( parsingContext.hasEncryptionInfo() ) { // 암호화 관련 정보가 존재하는지 체크 -- 대칭키 암호화 기능 삽입 2023.03.30 by 김성한
//							    		String secureFunction = ( direction.equals( "당발요청") || direction.equals( "타발응답") ) ? "encryptcommon(" : "decryptcommon(";
//							    		outSbTR03.append(secureFunction);
							    		outSbTR03.append("encryptcommon(");
							    		outSbTR03.append("\""+  parsingContext.getEncryptionKey() + "\", ");
							    		
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("algo") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("iv") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("secretKey") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("extOption") + "\", ");
							    		adjectSecret = "YES"; // 2023.04.14
							    	} else { // 대칭키 암호화 기능 삽입전 복호화 코드
							    		outSbTR03.append("damodecrypt(");
							    	}
							    } else{
							    	outSbTR03.append("trim(");						    							    							    
							    }
						    } else if ((direction.equals("당발응답") || direction.equals("타발요청") ) &&  "E20".equals(itemAttrInput.get(source_eng_nm_sub).get(this._ENCY_FMCD)) && parsingContext.hasEncryptionInfo()) {
						    	// case
					    		outSbTR03.append("decryptcommon(");
					    		outSbTR03.append("\""+  parsingContext.getEncryptionKey() + "\", ");
						    	
						    }
//						    if (("1".equals(tb_ob_dscd) && "input_mapping".equals(parentNodeName))
//						    		|| ("2".equals(tb_ob_dscd) && "output_mapping".equals(parentNodeName))
//						    		){
//						    	if("E20".equals(itemAttrInput.get(source_eng_nm_sub).get(this._ENCY_FMCD))){
//						    	
////						    		outSbTR03.append("damodecrypt("); -- old 
//						    	
//							    	if ( eimsGlobalVariableMap.get("algo") != null ) { // 암호화 관련 정보가 존재하는지 체크 -- 2023.03.30 대칭키 암호화 기능 삽입
//							    		outSbTR03.append("encryptcommon("); 
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("algo") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("iv") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("secretKey") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("extOption") + "\", ");
//							    	} else { // 대칭키 암호화 기능 삽입전 복호화 코드
//							    		outSbTR03.append("damodecrypt(");
//							    	}
//						    	
//						    	
//						    	
//							    }else{
//							    	//JSON일경우 trim 변환
//							    	outSbTR03.append("trim(");
//							    }
//						    }
						    
						    else {
						    	// NUMBER Type인 경우 0 left padding
						    	if ("N".equals(itemAttrOutput.get(target_eng_nms[target_eng_nms.length-1]).get(_DATA_TYPE))) {
						    		outSbTR03.append("leftpad(");
						    	}
						    }
						    
//						    outSbTR03.append(loutNameIn+".");
						    
						    
					    	if ( adjectSecret.equals("NO")) 
					    		outSbTR03.append(loutNameIn+".");
					    	else {
					    		outSbTR03.append("trim("+ loutNameIn+"."); // 게정계 평문이 암호화 될때 평문을 trim한다음에 암호화 함수를 적용한다. 2023.04.14
					    	}
					    	

						    for (int i=0;i<source_eng_nms.length-1;i++){ //다중배열처리
						    	if( "G".equals(itemAttrInput.get(source_eng_nms[i]).get(this._ITEM_TYPE)) ){
						    		outSbTR03.append(source_eng_nms[i]+"[*].");
						    	} else if( "R".equals(itemAttrInput.get(source_eng_nms[i]).get(this._ITEM_TYPE)) ){
						    		outSbTR03.append(source_eng_nms[i]+".");
						    	} else {
						    		throw new Exception("Malformed mapping rule of "+source_eng_nm+", "+source_eng_nms[i]+" should be Grid or Group, but "+itemAttrInput.get(source_eng_nms[i]).get(this._ITEM_TYPE));
						    	}
						    }
						    
						    if (("1".equals(tb_ob_dscd) && "input_mapping".equals(parentNodeName))
						    		|| ("2".equals(tb_ob_dscd) && "output_mapping".equals(parentNodeName))
						    		){
						    	if ( adjectSecret.equals("NO")) 
						    	   outSbTR03.append(source_eng_nms[source_eng_nms.length-1]+");");
						    	else 
						    		outSbTR03.append(source_eng_nms[source_eng_nms.length-1]+"));"); // 암호화에 따른 trim ) 추가 	2023.04.14
						    } else {
						    	//outSbTR03.append(source_eng_nms[source_eng_nms.length-1]+";");
						    	
						    	// NUMBER Type인 경우 0 left padding 20210420
						    	if ("N".equals(itemAttrOutput.get(target_eng_nms[target_eng_nms.length-1]).get(_DATA_TYPE))) {
						    		String itemLen = itemAttrOutput.get(target_eng_nms[target_eng_nms.length-1]).get(_ITEM_LEN);
						    		outSbTR03.append(source_eng_nms[source_eng_nms.length-1] + ", " + itemLen + "  ,\"0\");");
						    	} else {
						    		outSbTR03.append(source_eng_nms[source_eng_nms.length-1]+";");
						    	}
						    }
						    
						    outSbTR03.append(";"); //CNVSNITEMBASCVAL, default value
			    			outSbTR03.append(source_seq.substring(source_seq.lastIndexOf("/")+1)+";"); //CNVSNITEMSERNO
			    			
			    		} else {
			    			logger.info("####[_EXCLUDE]"+source_eng_nm+", "+mappingOptionItem.get(_EXCLUDE).contains(source_eng_nm_sub));
			    		}
			    		
			    	} else {  //field 일경우  
			    		
			    		if ( ("input_mapping".equals(parentNodeName) && !mappingOptionItem.get(_EXCLUDE).contains(source_eng_nm))
			    				|| ("output_mapping".equals(parentNodeName) && !mappingOptionItem.get(_EXCLUDE).contains(target_eng_nm))
			    				){ //그리드건수 매핑을 안함.	
			    			
			    			/*CNVSNRSULTITEMPATHNAME*/
					    	outSbTR03.append("\n");    				    	
						    outSbTR03.append(loutNameTR01+";"); //"@loutNameTR01S@"
						    outSbTR03.append(loutNameTarget);
						    if("input_mapping".equals(parentNodeName) 
						    		&& "Y".equals(itemAttrOutput.get(target_eng_nm).get(this._HEADERYN))
						    		//&& headerFields.get(loutNameTarget).contains(target_eng_nm)
						    		){
						    	outSbTR03.append(".header"); //header 강제생성.
						    } 
						    outSbTR03.append("."+target_eng_nm+";");
						    
						    
						    /* CNVSNCMDNAME */
						    //if (source_eng_nm.equals(decrypt_ency)){
						    //if ((mappingOptionItem.get(_DECRYPT).contains(source_eng_nm))){		//복호화
//						    if (("1".equals(tb_ob_dscd) && "input_mapping".equals(parentNodeName))
//						    		|| ("2".equals(tb_ob_dscd) && "output_mapping".equals(parentNodeName))
//						    		){
//						    String[] directions = {"당발요청", "당발응답", "타발요청", "타발응답"};
//						    String[] oldDirections = {"당발요청", "타발응답"};
						    String direction = getDirection( tb_ob_dscd, parentNodeName);
						    String adjectSecret = "NO"; // 2023.04.14
						    if ( direction.equals("당발요청") || direction.equals("타발응답") ) { // case : 당발요청 / 타발응답 -- 계정계에서 나가는 외부로 거래
						    	if( "E20".equals(itemAttrInput.get(source_eng_nm).get(this._ENCY_FMCD))){ //
							    	if ( parsingContext.hasEncryptionInfo() ) { // 암호화 관련 정보가 존재하는지 체크 -- 대칭키 암호화 기능 삽입 2023.03.30 by 김성한
//							    		String secureFunction = ( direction.equals( "당발요청") || direction.equals( "타발응답") ) ? "encryptcommon(" : "decryptcommon(";
//							    		outSbTR03.append(secureFunction);
							    		outSbTR03.append("encryptcommon(");
							    		outSbTR03.append("\""+  parsingContext.getEncryptionKey() + "\", ");		
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("algo") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("iv") + "\", ");
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("secretKey") + "\", "); 
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("extOption") + "\", ");
							    		adjectSecret = "YES"; // 2023.04.14
//							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("extOption") + "\", "+loutNameIn); -- old
							    	} else { // 대칭키 암호화 기능 삽입전 복호화 코드
							    		outSbTR03.append("damodecrypt("+loutNameIn);
							    	}
							    } else{
							    	outSbTR03.append("trim("+loutNameIn);						    							    							    
							    }
						    	if ( adjectSecret.equals("NO")) 
						    		outSbTR03.append("."+source_eng_nm+");");
						    	else {
						    		outSbTR03.append("trim("+ loutNameIn+"."+source_eng_nm+"));"); // 게정계 평문이 암호화 될때 평문을 trim한다음에 암호화 함수를 적용한다. // 2023.04.14
						    	}
						    
						    } else if ((direction.equals("당발응답") || direction.equals("타발요청") ) &&  "E20".equals(itemAttrInput.get(source_eng_nm).get(this._ENCY_FMCD)) && parsingContext.hasEncryptionInfo()) {
					    		outSbTR03.append("decryptcommon(");
					    		outSbTR03.append("\""+  parsingContext.getEncryptionKey() + "\", ");		
					    		
//					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("algo") + "\", ");
//					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("iv") + "\", ");
//					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("secretKey") + "\", ");
//					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("extOption") + "\", ");
					    		outSbTR03.append( loutNameIn+"."+source_eng_nm+");");
						    } else {	//output mapping		
						    	
						    	/*outSbTR03.append(loutNameIn);
						    	if("Y".equals(itemAttrInput.get(source_eng_nm).get(this._HEADERYN))){
						    		outSbTR03.append(".header");
						    	}	
						    	
						    	outSbTR03.append("."+source_eng_nm+";");
						    	*/
						    	
						    	String headerAppend = "";
						    	if ("Y".equals(itemAttrInput.get(source_eng_nm).get(this._HEADERYN))){
						    		headerAppend = ".header";
						    	}
						    	
						    	// NUMBER Type인 경우 0 left padding
						    	if ("N".equals(itemAttrOutput.get(target_eng_nm).get(_DATA_TYPE))) {
						    		String itemLen = itemAttrOutput.get(target_eng_nm).get(_ITEM_LEN);
						    		outSbTR03.append("leftpad(" + loutNameIn + headerAppend + "." + source_eng_nm + ", " + itemLen + "  ,\"0\");");
						    	} else {					    	
							    	outSbTR03.append(loutNameIn);
						    		outSbTR03.append(headerAppend + "."+source_eng_nm+";");
						    	}
						    	
						    	
						    }
						    outSbTR03.append(";");
						    outSbTR03.append(source_seq+";");								    
						} else {
				    		logger.info("####[_EXCLUDE]"+source_eng_nm+", "+mappingOptionItem.get(_EXCLUDE).contains(source_eng_nm));
				    	}
			    	}	
				}
			
			//}
			
			logger.debug("mappingItemTrans)lontName:"+loutNameTR01);
			logger.debug("mappingItemTrans)outSbTR03:"+outSbTR03.toString());
		
	    }
	    
	    // 당발요청, 타발응답 : "encryptcommon("
	    // 당발응답, 타발요청 : "decryptcommon("
	    private String getDirection(String tb_ob_dscd, String parentNodeName) {
	    	String direction = "";
		    if ("1".equals(tb_ob_dscd) && "input_mapping".equals(parentNodeName)) {
		    	direction = "당발요청";
		    } else if ("1".equals(tb_ob_dscd) && "output_mapping".equals(parentNodeName)) {
		    	direction = "당발응답";
		    } else if ("2".equals(tb_ob_dscd) && "input_mapping".equals(parentNodeName)) {
		    	direction = "타발요청";
		    } else if ("2".equals(tb_ob_dscd) && "output_mapping".equals(parentNodeName)) {
		    	direction = "타발응답";
		    }


		    return direction;
		}

		/**
		 * [추가 2026-01-08] 어댑터 그룹으로부터 어댑터 코드를 추출
		 * @param adapterGroup 어댑터 그룹 Entity
		 * @return 어댑터 코드 (RESTOUT, WEBTOUT, SOCKETOUT, HTTPOUT)
		 */
		private String extractAdapterCode(AdapterGroup adapterGroup) {
			if (adapterGroup == null || adapterGroup.getAdptrbzwkgroupname() == null) {
				return "";
			}

			String adapterName = adapterGroup.getAdptrbzwkgroupname();

			// EX_로 시작하면 무조건 RESTOUT
			if (adapterName.startsWith("EX_")) {
				return "RESTOUT";
			}

			// IN_이 포함되면 어댑터명에서 추출
			if (adapterName.contains("IN_")) {
				if (adapterName.contains("WBT")) {
					return "WEBTOUT";
				} else if (adapterName.contains("NET")) {
					return "SOCKETOUT";
				} else if (adapterName.contains("HTT")) {
					return "HTTPOUT";
				} else if (adapterName.contains("RST")) {
					return "RESTOUT";
				}
			}
			return "";
		}

		/**
		 * [추가 2026-01-08] HE01 데이터 생성
		 * [수정 2026-01-13] src_trn_user_id, tb_ob_dscd 파라미터 추가, AUTHOR/TRANTYPE/EAISEVRDSTCD/USEYN 설정
		 * [수정 2026-01-23] FLOWCTRLROUTNAME null 체크 추가, INTERNALEXTERNALDVCD = tb_ob_dscd 추가
		 */
		private HashMap<String, String> buildHE01(String interfaceS, String EAIBZWKDSTCD_1, AdapterGroup ADPTRGROUP_100,
				Map<String, Object> interfaceInfo_2, String interfaceName, String user_id, String src_trn_user_id, String tb_ob_dscd) {
			return InterfaceDataDto.buildTSEAIHE01()
				.eaisvcname(interfaceS)
				.eaibzwkdstcd(EAIBZWKDSTCD_1)
				.svchmseonot("0")
				.svcmotivusedstcd(ADPTRGROUP_100 != null && "1".equals(ADPTRGROUP_100.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
				.svcprcesdsticname("SINGLE")
				.flowctrlroutname(interfaceInfo_2 != null && interfaceInfo_2.get("FLOWCTRLROUTNAME") != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC")  // [수정 2026-01-23] null 체크 추가
				.intgradsticname("ONLINE")
				.svcbfclmnlogyn("1")
				.gstatsysadptrbzwkgroupname(ADPTRGROUP_100 != null ? ADPTRGROUP_100.getAdptrbzwkgroupname() : "")
				.sevrloglvelno("0")
				.svcloglvelno("3")
				.eaisvcdesc(interfaceName)
				.simyn("N")
				.createby(user_id)
				.updateby(user_id)
				.createon(DateUtil.getDateTime())
				.updateon(DateUtil.getDateTime())
				.author(src_trn_user_id)  // [추가 2026-01-13] AUTHOR = src_trn_user_id
				.dmnderrchngidname(tb_ob_dscd)  // [추가 2026-01-13] DMNDERRCHNGIDNAME = tb_ob_dscd
				.eaisevrdstcd("F")  // [추가 2026-01-13] EAISEVRDSTCD = F 고정
				.trantype("R")  // [추가 2026-01-13] TRANTYPE = R 고정
				.useyn("1")  // [추가 2026-01-13] USEYN = 1 고정
				.internalexternaldvcd(tb_ob_dscd)  // [추가 2026-01-23] INTERNALEXTERNALDVCD = tb_ob_dscd
				.withDefaults()
				.build();
		}

		/**
		 * [추가 2026-01-08] HE02 데이터 생성
		 * [수정 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 세팅
		 */
		private HashMap<String, String> buildHE02(String interfaceS, String svcprcssno, AdapterGroup adapterGroup,
				String EAIBZWKDSTCD_1, String loutNameTR01S, String loutNameTR01R, String nextsvcprcssno,
				AdapterGroup outbndAdapterGroup, String PRPTY2VAL_2, String restOption, Map<String, Object> interfaceInfo) {
			String outbndroutname = adapterResolver.extractAdapterCode(outbndAdapterGroup);
			String restoptionValue = "RESTOUT".equals(outbndroutname) ?
				(StringUtils.isNotBlank(restOption) ? restOption : (interfaceInfo != null ? (String)interfaceInfo.get("RESTOPTION") : "")) : "";

			return InterfaceDataDto.buildTSEAIHE02()
				.eaisvcname(interfaceS)
				.svcprcssno(svcprcssno)
				.psvintfacdsticname(adapterGroup != null && "1".equals(adapterGroup.getPairAdapterYn()) ? "ASYN" : "SYNC") // [수정 2026-01-13] PAIRADAPTERYN: 0=SYNC, 1=ASYN
				.psvsysbzwkdstcd(EAIBZWKDSTCD_1)
				.psvsysidname("EAIDOM")
				.psvsysadptrbzwkgroupname(adapterGroup != null ? adapterGroup.getAdptrbzwkgroupname() : "")
				.chngeonot(loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0")
				.chngmsgidname(loutNameTR01S != null ? loutNameTR01S : "")
				.bascrspnschngeonot(loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0")
				.bascrspnschngmsgidname(loutNameTR01R != null ? loutNameTR01R : "")
				.nextsvcprcssno(nextsvcprcssno != null ? nextsvcprcssno : "")
				.outbndroutname(outbndroutname)
				.toutval(PRPTY2VAL_2)
				.hdrctrldstcd("01")
				.restoption(restoptionValue)
				.withDefaults()
				.build();
		}

		/**
		 * [추가 2026-01-27] OUTBNDROUTNAME이 RESTOUT인 경우에만 restoption 반환
		 */
		private String getRestOptionIfRestout(String outbndroutname, String restOption, Map<String, Object> interfaceInfo) {
			if (!"RESTOUT".equals(outbndroutname)) {
				return "";
			}
			if (StringUtils.isNotBlank(restOption)) {
				return restOption;
			}
			if (interfaceInfo != null && interfaceInfo.get("RESTOPTION") != null) {
				return (String) interfaceInfo.get("RESTOPTION");
			}
			return "";
		}

		/**
		 * [추가 2026-01-09] Common 섹션 파싱
		 */
		private void parseCommonSection(Element commonNode, Map<String, String> outputData) {
			List<Element> commonNodeList = commonNode.getChildren();

			for (Element itemNode : commonNodeList) {
				String nodeName = itemNode.getName();
				String nodeText = itemNode.getText();

				if ("source_sys_cd".equals(nodeName)) {
					outputData.put("source_sys_cd", nodeText);
				} else if ("target_sys_cd".equals(nodeName)) {
					outputData.put("target_sys_cd", nodeText);
				} else if ("src_trn_cd".equals(nodeName)) {
					parsingContext.setSrcTrnCd(nodeText == null ? "" : nodeText);
				} else if ("user_id".equals(nodeName)) {
					outputData.put("user_id", nodeText);
				} else if ("inp_srvc_tlm_id".equals(nodeName)) {
					parsingContext.setInpSrvcTlmId(nodeText == null ? "" : nodeText);
				}
			}

			// user_id 기본값 설정
			String userId = outputData.get("user_id");
			if (userId == null || "".equals(userId.trim())) {
				outputData.put("user_id", "eims");
			}
		}

		/**
		 * [추가 2026-01-09] Attribute 섹션 파싱
		 */
		private void parseAttributeSection(Element attributeNode, Map<String, String> outputData) {
			List<Element> attributeNodeList = attributeNode.getChildren();

			for (Element itemNode : attributeNodeList) {
				String nodeName = itemNode.getName();
				String nodeText = itemNode.getText();

				if ("tb_ob_dscd".equals(nodeName)) {
					outputData.put("tb_ob_dscd", nodeText);
					parsingContext.setTbObDscd(nodeText);
				} else if ("frot_bzwr_cd".equals(nodeName)) {
					outputData.put("frot_bzwr_cd", nodeText);
					parsingContext.setFrotBzwrCd(nodeText == null ? "" : nodeText);
				} else if ("trn_type".equals(nodeName)) {
					outputData.put("trn_type", nodeText);
				} else if ("src_api_url_adr".equals(nodeName)) {
					outputData.put("api_url_adr", nodeText);
				} else if ("src_http_req_mtd_dscd".equals(nodeName)) {
					outputData.put("http_req_mtd_dscd", nodeText);
				} else if ("frot_ists_cd".equals(nodeName)) {
					outputData.put("frot_ists_cd", nodeText);
					parsingContext.setFrotIstsCd(nodeText == null ? "" : nodeText);
				} else if ("src_dat_type".equals(nodeName)) {
					outputData.put("srcDatType", nodeText);
				} else if ("tgt_dat_type".equals(nodeName)) {
					outputData.put("tgtDatType", nodeText);
				} else if ("sm_chr_gth".equals(nodeName)) {
					outputData.put("charEncodingSrc", nodeText);
				} else if ("recp_chr_gth".equals(nodeName)) {
					outputData.put("charEncodingTgt", nodeText);
				} else if ("md_kdcd".equals(nodeName)) {
					parsingContext.setMdKdcd(nodeText == null ? "" : nodeText);
				} else if ("frot_trn_dscd".equals(nodeName)) {
					parsingContext.setFrotTrnDscd(nodeText == null ? "" : nodeText);
				} else if ("ftlm_bycl_cd".equals(nodeName)) {
					parsingContext.setFtlmByclCd(nodeText == null ? "" : nodeText);
				} else if ("recp_svr_dis_id".equals(nodeName)) {
					outputData.put("recp_svr_dis_id", nodeText);
					parsingContext.setRecpSvrDisId(nodeText == null ? "" : nodeText);
				} else if ("rest_option".equals(nodeName)) {
					outputData.put("restOption", nodeText);
				}
			}
		}

		/**
		 * [추가 2026-01-09] 데이터 타입 설정
		 * [수정 2026-01-20] UJSON → JSON 통합 (to-be에서는 UJSON 타입 없음)
		 */
		private String determineDataType(String datType, String charEncoding) {
			if ("J".equals(datType)) {
				return "JSON";
			} else if ("F".equals(datType)) {
				return "BYTES";
			} else if ("X".equals(datType)) {
				return "XML";
			}
			return "JSON"; // default
		}

		/**
		 * [추가 2026-01-13] 데이터타입 코드를 LOUTITEMPTRNIDNAME 코드로 변환
		 * [수정 2026-01-18] ItemDataType Enum 활용으로 변경
		 * JSON/XML에서 사용하는 데이터타입 매핑 (첫 글자)
		 * S:STRING, N:NUMBER, D:DATE, O:OBJECT, I:INT, L:LONG, F:FLOAT, B:BOOLEAN
		 * 미정의시 STRING 기본값
		 */
		private String convertDataTypeToCode(String dataType) {
			if (dataType == null || dataType.isEmpty()) {
				return String.valueOf(ItemDataType.STRING.getNumber());
			}
			// [수정 2026-01-20] N(숫자)인 경우 BIGDECIMAL(2118)로 변경
			switch (dataType) {
				case "S": return String.valueOf(ItemDataType.STRING.getNumber());
				case "N": return String.valueOf(ItemDataType.BIGDECIMAL.getNumber());
				case "D": return String.valueOf(ItemDataType.DATE.getNumber());
				case "O": return String.valueOf(ItemDataType.OBJECT.getNumber());
				case "I": return String.valueOf(ItemDataType.INT.getNumber());
				case "L": return String.valueOf(ItemDataType.LONG.getNumber());
				case "F": return String.valueOf(ItemDataType.FLOAT.getNumber());
				case "B": return String.valueOf(ItemDataType.BOOLEAN.getNumber());
				default: return String.valueOf(ItemDataType.STRING.getNumber());
			}
		}

		/**
		 * [추가 2026-01-13] HTTP 요청 메소드 코드를 메소드명으로 변환
		 * 1:POST, 2:GET, 3:PUT, 4:DELETE
		 */
		private String convertHttpMethodCode(String code) {
			if (code == null || code.isEmpty()) {
				return "";
			}
			switch (code) {
				case "1": return "POST";
				case "2": return "GET";
				case "3": return "PUT";
				case "4": return "DELETE";
				default: return code; // 이미 메소드명이면 그대로 반환
			}
		}

		/**
		 * [추가 2026-01-15] URL 경로 조합 (/ 중복/누락 방지)
		 * 예: "/api/path/" + "/extra" -> "/api/path/extra"
		 *     "/api/path" + "extra" -> "/api/path/extra"
		 */
		private String joinUrlPaths(String... paths) {
			StringBuilder result = new StringBuilder();
			for (String path : paths) {
				if (path == null || path.isEmpty()) {
					continue;
				}
				if (result.length() > 0) {
					// 앞 경로 끝의 / 제거
					while (result.length() > 0 && result.charAt(result.length() - 1) == '/') {
						result.deleteCharAt(result.length() - 1);
					}
					// 뒤 경로 앞의 / 제거 후 / 하나 추가
					String trimmedPath = path;
					while (trimmedPath.startsWith("/")) {
						trimmedPath = trimmedPath.substring(1);
					}
					if (!trimmedPath.isEmpty()) {
						result.append("/").append(trimmedPath);
					}
				} else {
					result.append(path);
				}
			}
			return result.toString();
		}

		/**
		 * [추가 2026-01-09] 인터페이스 타입 결정
		 */
		private String determineInterfaceType(String interfaceType, String tbObDscd) throws Exception {
			if ("2".equals(interfaceType)) {
				if ("1".equals(tbObDscd)) {
					return "S1"; // 당발
				} else if ("2".equals(tbObDscd)) {
					return "S2"; // 타발
				}
			}
			throw new Exception("[_interface_type error]. The interface_type should be 2, but " + interfaceType);
		}

		/**
		 * [추가 2026-01-09] Layout 이름 생성
		 */
		private Map<String, String> generateLayoutNames(String frotBzwrCd, String interfaceId,
				String sourceSysCd, String targetSysCd, String interType, boolean isStandardYn) {
			Map<String, String> layoutNames = new HashMap<>();

			layoutNames.put("loutNameAS", frotBzwrCd + "_" + interfaceId + "_" + sourceSysCd + "S");
			layoutNames.put("loutNameAR", frotBzwrCd + "_" + interfaceId + "_" + sourceSysCd + "R");
			layoutNames.put("loutNameKS", frotBzwrCd + "_" + interfaceId + "_" + targetSysCd + "S");
			layoutNames.put("loutNameKR", frotBzwrCd + "_" + interfaceId + "_" + targetSysCd + "R");

			if (isStandardYn) {
				layoutNames.put("loutNameTR01S", "TRANSFORM_" + frotBzwrCd + "_" + interfaceId + interType + "_REQ");
				layoutNames.put("loutNameTR01R", "TRANSFORM_" + frotBzwrCd + "_" + interfaceId + interType + "_RES");
			} else {
				layoutNames.put("loutNameTR01S", "");
				layoutNames.put("loutNameTR01R", "");
			}

			layoutNames.put("interfaceS", interfaceId + interType);
			layoutNames.put("interfaceR", interfaceId + interType);

			return layoutNames;
		}

		/**
		 * [추가 2025-12-27] jdom2 마이그레이션 - 인터페이스별 어댑터 목록 조회
		 * [수정 2025-12-27] JPA 마이그레이션 - ServiceMessageLoader 사용
		 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
		 */
		public List<Map<String, Object>> interfaceAdapterList(String interfaceS) {
	        List<Map<String, Object>> InterfaceAdapList = new ArrayList<>();

	        try {
	            // JPA로 서비스 메시지 조회 (TSEAIHE02)
	            List<ServiceMessageEntity> serviceMessages =
	                serviceMessageLoader.findByEaisvcname(interfaceS);

	            if (serviceMessages != null) {
	                for (ServiceMessageEntity sm : serviceMessages) {
	                    HashMap<String, Object> map = new HashMap<>();
	                    map.put("EAISVCNAME", sm.getId().getEaisvcname());
	                    map.put("SVCPRCSSNO", sm.getId().getSvcprcssno());
	                    map.put("PSVSYSADPTRBZWKGROUPNAME", sm.getPsvsysadptrbzwkgroupname());
	                    map.put("RESTOPTION", sm.getRestoption());
	                    InterfaceAdapList.add(map);
	                }
	            }
	        } catch (Exception e) {
	            // [추가 2026-01-04] 조회 실패 시 빈 리스트 반환 (데이터가 아직 flush 되지 않은 경우)
	            logger.debug("interfaceAdapterList 조회 실패 (데이터 미저장 상태일 수 있음): " + e.getMessage());
	        }
			return InterfaceAdapList;
		}

	/**
	 * [추가 2025-12-27] jdom2 마이그레이션 - 어댑터 목록 조회
	 * [수정 2025-12-27] JPA 마이그레이션 - AdapterGroupService 사용
	 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
	 */
	public List<Map<String, String>> AdapterselectList() {
        // JPA로 전체 어댑터 그룹 조회
        List<Map<String, String>> AdapterList = new ArrayList<>();
        Iterable<AdapterGroup> adapterGroups = adapterGroupService.findAll();

        for (AdapterGroup ag : adapterGroups) {
        	HashMap<String, String> map = new HashMap<>();
        	map.put("ADPTRBZWKGROUPNAME", ag.getAdptrbzwkgroupname());
        	map.put("ADPTRMSGPTRNCD", ag.getAdptrmsgptrncd());
        	map.put("EAIBZWKDSTCD", ag.getEaibzwkdstcd());
        	map.put("ADPTRCD", ag.getAdptrcd());
        	map.put("ADPTRMSGDSTCD", ag.getAdptrmsgdstcd());
        	map.put("ADPTRIODSTCD", ag.getAdptriodstcd());
        	map.put("REFCLSNAME", ag.getRefclsname());
        	map.put("SNDRCVHMSLOGYN", ag.getSndrcvhmslogyn());
        	map.put("ADPTRUSEYN", ag.getAdptruseyn());
        	map.put("SPCFCLUUSEYN", ag.getSpcfcluuseyn());
        	map.put("ADPTRBZWKGROUPDESC", ag.getAdptrbzwkgroupdesc());
        	AdapterList.add(map);
        }

        return AdapterList;
	}

	/**
	 * [추가 2025-12-28] JPA 마이그레이션 - 업무구분 목록 조회
	 * [수정 2025-12-28] UnifBwkTpService 사용하여 업무구분 정보 조회
	 */
	public List<Map<String, String>> bzwrList() {
        List<Map<String, String>> bzwrList = new ArrayList<>();
        Iterable<UnifBwkTp> unifBwkTps = unifBwkTpService.findAll();

        for (UnifBwkTp ubk : unifBwkTps) {
            HashMap<String, String> map = new HashMap<>();
            map.put("EAIBZWKDSTCD", ubk.getEaibzwkdstcd());
            map.put("BZWKDSTICDESC", ubk.getBzwkdsticdesc());
            bzwrList.add(map);
        }
		return bzwrList;
	}

	/**
	 * [추가 2025-12-27] jdom2 마이그레이션 - 어댑터 그룹별 목록 조회
	 * [수정 2025-12-27] JPA 마이그레이션 - AdapterGroupService 사용
	 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
	 * [수정 2026-01-03] AdapterProps 초기화를 Service 레벨로 이동 (트랜잭션 전파 문제 해결)
	 */
	public List<Map<String, String>> selectListByAdapterGroupName(String adptrbzwkgroupname) {
        List<Map<String, String>> AdaptPropList = new ArrayList<>();

        // [수정 2026-01-03] Service에서 AdapterProps까지 초기화하여 반환
        Optional<AdapterGroup> agOpt = adapterGroupService.findByIdWithAdapters(adptrbzwkgroupname);

        if (agOpt.isPresent()) {
            AdapterGroup ag = agOpt.get();

            // 어댑터 그룹의 어댑터들을 조회
            if (ag.getAdapters() != null) {
                for (Adapter adapter : ag.getAdapters()) {
                    if (adapter.getAdapterPropGroup() != null && adapter.getAdapterPropGroup().getAdapterProps() != null) {
                        for (AdapterProp prop : adapter.getAdapterPropGroup().getAdapterProps()) {
                            HashMap<String, String> map = new HashMap<>();
                            map.put("PRPTYGROUPNAME", prop.getId().getPrptygroupname());
                            map.put("PRPTYNAME", prop.getId().getPrptyname());
                            map.put("PRPTY2VAL", prop.getPrpty2val());
                            AdaptPropList.add(map);
                        }
                    }
                }
            }
        }
		return AdaptPropList;
	}

	/**
	 * [추가 2025-12-27] jdom2 마이그레이션 - 프로퍼티 그룹별 목록 조회
	 * [수정 2025-12-28] JPA 마이그레이션 - AdapterPropService 사용
	 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
	 */
	public List<Map<String, String>> selectListByPropertyGroupName(String groupname) {
        // JPA로 프로퍼티 조회
        List<Map<String, String>> AdaptPropList = adapterPropService.findByPropertyGroupName(groupname);
		return AdaptPropList;
	}

	/**
	 * [추가 2025-12-27] jdom2 마이그레이션 - 암호화 관련 설정 초기화
	 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
	 */
	private void initSecurityINB() {
	  	String algo = "";
	  	String iv = "";
	  	String secretKey = "";
	  	String extOption = "";

    	try {
    		// [수정 2026-01-24] AdapterResolver 사용
    		List<Map<String, String>> AdapterPropList  = adapterResolver.selectListByPropertyGroupName("CryptoKey");

        	HashMap<String,String> cryptoMap = new HashMap<String,String>();
        	for(Map<String,String> m : AdapterPropList){
        		cryptoMap.put((String) m.get("PRPTYNAME"), (String)m.get("PRPTY2VAL"));
        	}

			String key = parsingContext.getEncryptionKey();

			String keyValue = cryptoMap.get(key);
			logger.debug("Crypto : " + key + " : " +  keyValue);

			if (keyValue == null) {
				logger.debug("This is no CryptoKey : "+ key );
			} else {
				String[] cryptoInfo = keyValue.split(",");
				 if (cryptoInfo.length != 4){
						logger.debug("invalid cryptoInfo count" );
				 } else {
					algo = cryptoInfo[0].equals("n/a") ? "" : cryptoInfo[0];
					iv  = cryptoInfo[1].equals("n/a") ? "" : cryptoInfo[1];
					secretKey = cryptoInfo[2].equals("n/a") ? "" : cryptoInfo[2];
					extOption =  cryptoInfo[3].equals("n/a") ? "" : cryptoInfo[3];
				 }
			}

		} catch (Exception e) {
			logger.debug(e.getCause());
		}

	  	parsingContext.setAlgo(algo);
	  	parsingContext.setIv(iv);
	  	parsingContext.setSecretKey(secretKey);
	  	parsingContext.setExtOption(extOption);

	  }

	/**
	 * [수정 2026-01-02] TO-BE 어댑터 명명 규칙 기반 어댑터 조회 메서드
	 *
	 * 당발/타발 개념:
	 * - 당발 (1): 내부시스템 → 대외기관
	 * - 타발 (2): 대외기관 → 내부시스템
	 *
	 * 명명 규칙:
	 * - 내부 시스템 어댑터: IN_로 시작
	 * - 대외기관 어댑터: EX_로 시작
	 * - Server(수신): _S 포함
	 * - Client(송신): _C 포함
	 *
	 * @param tbObDscd 당발(1)/타발(2) 구분
	 * @param sourceSysCd 송신 시스템 코드
	 * @param targetSysCd 수신 시스템 코드
	 * @param frotBzwrCd 대외 업무 코드
	 * @return INBOUND, OUTBOUND 어댑터명을 담은 Map
	 */
	private Map<String, List<AdapterGroup>> findAdaptersToBeNaming(String tbObDscd, String frot_ists_cd, String sourceSysCd, String targetSysCd, String frotBzwrCd) {
		Map<String, List<AdapterGroup>> result = new HashMap<>();

		try {
			if ("1".equals(tbObDscd)) {
				// 당발 (1): 내부시스템 → 대외기관
				logger.debug("[당발] 내부시스템(" + sourceSysCd + ") → 대외기관(" + targetSysCd + "), 업무코드: " + frotBzwrCd);

				// INBOUND: 내부 백엔드시스템 INBOUND 어댑터 (내부에서 수신)
				// 패턴: IN_{target_sys_cd}_%_S% (프로토콜 와일드카드)
				// 예시: IN_BLF_RST_S_9999_01
				logger.debug("[TO-BE 당발 INBOUND] 검색 패턴: IN_" + sourceSysCd + "_%_S%");
				List<AdapterGroup> inboundAdapters = adapterGroupEMSRepository.findInternalInboundAdapter(sourceSysCd);
				logger.debug("[TO-BE 당발 INBOUND] 내부시스템 서버 어댑터 후보: " + inboundAdapters.size());

				for (AdapterGroup ag : inboundAdapters) {
					logger.debug("[TO-BE 당발 INBOUND] 후보: " + ag.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ag.getEaibzwkdstcd());
				}

				result.put("INBOUND", inboundAdapters);

				// OUTBOUND: 대외기관 OUTBOUND 어댑터 (대외기관으로 송신)
				// 패턴: EX_{frot_ists_cd}_{frot_bzwr_cd}% 까지 검색
				// 예시: EX_B001_CDBC_C_4432_01
				logger.debug("[TO-BE 당발 OUTBOUND] 검색 패턴: EX_" + frot_ists_cd + "_" + frotBzwrCd + "%");
				List<AdapterGroup> outboundAdapters = adapterGroupEMSRepository.findExternalOutboundAdapter(frot_ists_cd, frotBzwrCd);
				logger.debug("[TO-BE 당발 OUTBOUND] 대외기관 클라이언트 어댑터 후보: " + outboundAdapters.size());

				for (AdapterGroup ag : outboundAdapters) {
					logger.debug("[TO-BE 당발 OUTBOUND] 후보: " + ag.getAdptrbzwkgroupname());
				}

				result.put("OUTBOUND", outboundAdapters);

			} else if ("2".equals(tbObDscd)) {
				// 타발 (2): 대외기관 → 내부시스템
				logger.debug("[타발] 대외기관(" + sourceSysCd + ") → 내부시스템(" + targetSysCd + "), 업무코드: " + frotBzwrCd);

				// INBOUND: 대외기관 INBOUND 어댑터 (대외기관에서 수신)
				// 패턴: EX_{frot_ists_cd}_{frot_bzwr_cd}_S% 까지 검색
				// 예시: EX_B001_CBDC_S_7890_01
				logger.debug("[TO-BE 타발 INBOUND] 검색 패턴: EX_" + sourceSysCd + "_" + frotBzwrCd + "_S%");
				List<AdapterGroup> inboundAdapters = adapterGroupEMSRepository.findExternalInboundAdapter(sourceSysCd, frotBzwrCd);
				logger.debug("[TO-BE 타발 INBOUND] 대외기관 서버 어댑터 후보: " + inboundAdapters.size());

				for (AdapterGroup ag : inboundAdapters) {
					logger.debug("[TO-BE 타발 INBOUND] 후보: " + ag.getAdptrbzwkgroupname());
				}

				result.put("INBOUND", inboundAdapters);

				// OUTBOUND: 내부 백엔드시스템 OUTBOUND 어댑터 (내부시스템으로 송신)
				// 패턴: IN_{target_sys_cd}_%_C% (프로토콜 와일드카드)
				// 예시: IN_BLF_RST_C_9999_01
				logger.debug("[TO-BE 타발 OUTBOUND] 검색 패턴: IN_" + targetSysCd + "_%_C%");
				List<AdapterGroup> outboundAdapters = adapterGroupEMSRepository.findInternalOutboundAdapter(targetSysCd);
				logger.debug("[TO-BE 타발 OUTBOUND] 내부시스템 클라이언트 어댑터 후보: " + outboundAdapters.size());

				for (AdapterGroup ag : outboundAdapters) {
					logger.debug("[TO-BE 타발 OUTBOUND] 후보: " + ag.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ag.getEaibzwkdstcd());
				}

				result.put("OUTBOUND", outboundAdapters);
			}
		} catch (Exception e) {
			logger.error("[어댑터] 어댑터 조회 중 오류 발생", e);
		}

		return result;
	}

	/**
	 * [추가 2026-01-14] 인터페이스 관련 데이터 삭제
	 * [수정 2026-01-15] actionType 파라미터 추가 (D: 삭제)
	 * HE01, HE02, TR07, TR08, TR01, TR02, TR03, FR01, MS02 등 삭제
	 * JPA Loader를 사용하여 삭제
	 */
	@Override
	@Transactional
	public HashMap<String, Object> deleteEIMSData(String interfaceId, String serviceType, String bzwkDstcd, String actionType) throws Exception {
		HashMap<String, Object> result = new HashMap<>();
		StringBuilder deleteLog = new StringBuilder();
		int totalDeleted = 0;

		// [수정 2026-01-16] 삭제 전 HE01에서 AUTHOR, EAISVCNAME 조회 (이력 저장용)
		String author = null;
		String eaiSvcName = null;

		try {
			logger.info("[DELETE_INTERFACE] 삭제 시작 - interfaceId: " + interfaceId + ", serviceType: " + serviceType + ", bzwkDstcd: " + bzwkDstcd);

			// [수정 2026-01-14] Native Query로 삭제 (JPA derived query 대신)
			String likePattern = "%" + interfaceId + "%";
			String startPattern = interfaceId + "%";

			// [수정 2026-01-16] HE01에서 AUTHOR, EAISVCNAME 조회 (삭제 전)
			try {
				@SuppressWarnings("unchecked")
				List<Object[]> he01Result = entityManager.createNativeQuery(
					"SELECT AUTHOR, EAISVCNAME FROM TSEAIHE01 WHERE EAISVCNAME LIKE :pattern")
					.setParameter("pattern", startPattern)
					.setMaxResults(1)
					.getResultList();
				if (he01Result != null && !he01Result.isEmpty()) {
					Object[] row = he01Result.get(0);
					author = row[0] != null ? row[0].toString() : null;
					eaiSvcName = row[1] != null ? row[1].toString() : null;
					logger.debug("[DELETE_INTERFACE] HE01 조회 - author: " + author + ", eaiSvcName: " + eaiSvcName);
				}
			} catch (Exception he01Ex) {
				logger.warn("[DELETE_INTERFACE] HE01 조회 실패 - " + he01Ex.getMessage());
			}

			// 1. HS05 (TSEAIHS05) - 내부표준전문 아이템 삭제
			// [수정 2026-01-15] HS04 서브쿼리로 삭제 (HS04 삭제 전에 먼저 실행해야 함)
			int hs05Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHS05 WHERE BZWKSVCKEYNAME IN (SELECT BZWKSVCKEYNAME FROM TSEAIHS04 WHERE EAISVCNAME LIKE :pattern)")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("HS05: ").append(hs05Deleted).append(",");
			totalDeleted += hs05Deleted;

			// 2. HS04 (TSEAIHS04) - 내부표준전문 매핑정보 삭제
			int hs04Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHS04 WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("HS04: ").append(hs04Deleted).append(",");
			totalDeleted += hs04Deleted;

			// 3. HE02 (TSEAIHE02) - 서비스 메시지 삭제
			int he02Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHE02 WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("HE02: ").append(he02Deleted).append(",");
			totalDeleted += he02Deleted;

			// 4. FR01 (TSEAIFR01) - 조건별 라우팅 정보 삭제
			int fr01Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIFR01 WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("FR01: ").append(fr01Deleted).append(",");
			totalDeleted += fr01Deleted;

			// 5. HE01 (TSEAIHE01) - EAI 인터페이스 서비스 삭제
			int he01Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIHE01 WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("HE01: ").append(he01Deleted).append(",");
			totalDeleted += he01Deleted;

			// 6. MS02 (TSEAIMS02) - 참조 메시지 삭제
			int ms02Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAIMS02 WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", startPattern)
				.executeUpdate();
			deleteLog.append("MS02: ").append(ms02Deleted).append(",");
			totalDeleted += ms02Deleted;

			// 7. TR08 (TSEAITR08) - 레이아웃 아이템 삭제 (interfaceId 포함된 레이아웃)
			int tr08Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR08 WHERE LOUTNAME LIKE :pattern")
				.setParameter("pattern", likePattern)
				.executeUpdate();
			deleteLog.append("TR08: ").append(tr08Deleted).append(",");
			totalDeleted += tr08Deleted;

			// 8. TR07 (TSEAITR07) - 레이아웃 삭제
			int tr07Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR07 WHERE LOUTNAME LIKE :pattern")
				.setParameter("pattern", likePattern)
				.executeUpdate();
			deleteLog.append("TR07: ").append(tr07Deleted).append(",");
			totalDeleted += tr07Deleted;

			// 9. TR03 (TSEAITR03) - 변환 아이템 삭제 (TR01의 자식)
			int tr03Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR03 WHERE CNVSNNAME LIKE :pattern")
				.setParameter("pattern", likePattern)
				.executeUpdate();
			deleteLog.append("TR03: ").append(tr03Deleted).append(",");
			totalDeleted += tr03Deleted;

			// 10. TR02 (TSEAITR02) - 변환 타입 삭제 (TR01의 자식)
			int tr02Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR02 WHERE CNVSNNAME LIKE :pattern")
				.setParameter("pattern", likePattern)
				.executeUpdate();
			deleteLog.append("TR02: ").append(tr02Deleted).append(",");
			totalDeleted += tr02Deleted;

			// 11. TR01 (TSEAITR01) - 변환 삭제
			int tr01Deleted = entityManager.createNativeQuery(
				"DELETE FROM TSEAITR01 WHERE CNVSNNAME LIKE :pattern")
				.setParameter("pattern", likePattern)
				.executeUpdate();
			deleteLog.append("TR01: ").append(tr01Deleted).append("");
			totalDeleted += tr01Deleted;

			entityManager.flush();

			result.put("status", "success");
			result.put("message", "삭제 완료 - 총 " + totalDeleted + "건 (" + deleteLog.toString() + ")");
			result.put("totalDeleted", totalDeleted);

			logger.info("[DELETE_INTERFACE] 삭제 완료 - " + deleteLog.toString());

			// [2026-01-15] Insert delete history (TSEAIRM26) [수정 2026-01-24] DeployHistoryManager 사용
			// [수정 2026-01-16] Delete는 버전 증가 없으므로 verinfo null (기본값 사용), HE01에서 조회한 author, eaiSvcName 전달
			deployHistoryManager.insertDeployHistory(interfaceId, actionType, serviceType, null, null, author, eaiSvcName, "SUCCESS", null);

		} catch (Exception e) {
			logger.error("[DELETE_INTERFACE] Delete error", e);
			result.put("status", "error");
			result.put("message", e.getMessage());

			// [2026-01-15] Insert delete failure history (TSEAIRM26) [수정 2026-01-24] DeployHistoryManager 사용
			// [수정 2026-01-16] Delete 실패 시 verinfo null (기본값 사용), HE01에서 조회한 author, eaiSvcName 전달
			try {
				deployHistoryManager.insertDeployHistory(interfaceId, actionType, serviceType, null, null, author, eaiSvcName, "ERROR", e.getMessage());
			} catch (Exception historyEx) {
				logger.error("[DELETE_INTERFACE] History save failed", historyEx);
			}

			throw e;
		}

		return result;
	}

	/**
	 * [추가 2026-01-20] 이전 배포 내용과 동일한지 비교
	 * @param eaiSvcName EAI 서비스명
	 * @param newContent 새로 배포할 XML content
	 * @return 동일하면 true, 다르면 false
	 */
	private boolean isSameAsLastDeployContent(String eaiSvcName, String newContent) {
		try {
			if (newContent == null || newContent.isEmpty()) {
				logger.debug("[버전비교] newContent is empty");
				return false;
			}

			logger.debug("[버전비교] Query previous deploy - eaiSvcName: " + eaiSvcName);
			Optional<MMILog> lastLog = mmiLogRepository.findFirstByIdEaiSvcNameOrderByIdMsgDpstHmsDesc(eaiSvcName);

			if (!lastLog.isPresent()) {
				logger.info("[버전비교] No previous deploy history (new deploy) - eaiSvcName: " + eaiSvcName);
				return false;
			}

			String lastContent = lastLog.get().getContent();
			if (lastContent == null) {
				logger.info("[버전비교] Previous deploy content is null - eaiSvcName: " + eaiSvcName);
				return false;
			}

			boolean isSame = lastContent.equals(newContent);
			if (isSame) {
				logger.info("[버전비교] Same content as previous deploy - eaiSvcName: " + eaiSvcName);
			} else {
				logger.debug("[버전비교] Different content from previous deploy - eaiSvcName: " + eaiSvcName + ", lastLen: " + lastContent.length() + ", newLen: " + newContent.length());
			}
			return isSame;

		} catch (Exception e) {
			logger.warn("[버전비교] Query failed - eaiSvcName: " + eaiSvcName, e);
		}
		return false;
	}

	/**
	 * [2026-01-15] Increment HE01 VERINFO by 1
	 * [수정 2026-01-16] 증가된 버전을 반환하도록 변경
	 * @param interfaceId Interface ID
	 * @return 증가된 버전 (실패 시 "00001")
	 */
	private String incrementVerinfo(String interfaceId) {
		String newVerinfo = "00001";
		try {
			int updated = entityManager.createNativeQuery(
				"UPDATE TSEAIHE01 SET VERINFO = LPAD(TO_NUMBER(NVL(VERINFO, '00000')) + 1, 5, '0') WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", interfaceId + "%")
				.executeUpdate();

			// 증가된 버전 조회
			if (updated > 0) {
				try {
					Object verinfoObj = entityManager.createNativeQuery(
						"SELECT VERINFO FROM TSEAIHE01 WHERE EAISVCNAME LIKE :pattern")
						.setParameter("pattern", interfaceId + "%")
						.setMaxResults(1)
						.getSingleResult();
					if (verinfoObj != null) {
						newVerinfo = verinfoObj.toString();
					}
				} catch (Exception e) {
					logger.debug("[incrementVerinfo] VERINFO query failed after update");
				}
			}

			logger.info("[incrementVerinfo] VERINFO incremented - interfaceId: " + interfaceId + ", updated: " + updated + ", newVerinfo: " + newVerinfo);
		} catch (Exception e) {
			logger.error("[incrementVerinfo] VERINFO increment failed", e);
		}
		return newVerinfo;
	}

	/**
	 * [2026-01-15] Insert deploy history (TSEAIRM26)
	 * [수정 2026-01-16] JPA Entity (MMILog) 방식으로 변경 - MMILogRepository 사용
	 * [수정 2026-01-16] verinfo 파라미터 추가 (incrementVerinfo에서 반환된 값 사용)
	 * [수정 2026-01-16] author, eaiSvcName 파라미터 추가 (HE01의 AUTHOR→DEPLOYID, EAISVCNAME)
	 * [수정 2026-01-17] INTERFACEID → EAISVCNAME 컬럼명 변경
	 * @param interfaceId Interface ID (파일명 기반, fallback용)
	 * @param actionType Action type (U: Upload, D: Delete)
	 * @param serviceType Service type
	 * @param content XML content (null for delete)
	 * @param verinfo Version info (null이면 "00000" 사용)
	 * @param author HE01 AUTHOR 값 (DEPLOYID로 저장, null이면 "SYSTEM")
	 * @param eaiSvcName HE01 EAISVCNAME 값 (EAISVCNAME으로 저장, null이면 interfaceId 사용)
	 * @param resultCd Result code (SUCCESS, ERROR)
	 * @param resultMsg Result message
	 */
	private void insertDeployHistory(String interfaceId, String actionType, String serviceType, String content, String verinfo, String author, String eaiSvcName, String resultCd, String resultMsg) {
		try {
			// Current timestamp (yyyyMMddHHmmssSSS)
			String msgDpstHms = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());

			// verinfo가 null이면 기본값 사용
			if (verinfo == null || verinfo.isEmpty()) {
				verinfo = "00000";
			}

			// [수정 2026-01-16] author가 null이면 기본값 사용
			String deployId = (author != null && !author.isEmpty()) ? author : "SYSTEM";

			// [수정 2026-01-17] eaiSvcName이 null이면 interfaceId 사용
			String actualEaiSvcName = (eaiSvcName != null && !eaiSvcName.isEmpty()) ? eaiSvcName : interfaceId;

			// [수정 2026-01-17] JPA Entity 방식으로 저장 - EAISVCNAME 컬럼 사용
			MMILogId mmiLogId = new MMILogId(msgDpstHms, actualEaiSvcName);
			MMILog mmiLog = new MMILog();
			mmiLog.setId(mmiLogId);
			mmiLog.setVerinfo(verinfo);
			mmiLog.setActionType(actionType);
			mmiLog.setDeployId(deployId); // [수정 2026-01-16] HE01 AUTHOR 값 사용
			mmiLog.setContent(content);
			mmiLog.setResultCd(resultCd);
			mmiLog.setResultMsg(resultMsg != null && resultMsg.length() > 500 ? resultMsg.substring(0, 500) : resultMsg);

			mmiLogRepository.save(mmiLog);

			logger.info("[insertDeployHistory] History saved - eaiSvcName: " + actualEaiSvcName + ", actionType: " + actionType + ", verinfo: " + verinfo + ", deployId: " + deployId + ", resultCd: " + resultCd);

		} catch (Exception e) {
			logger.error("[insertDeployHistory] History save failed", e);
		}
	}

}
