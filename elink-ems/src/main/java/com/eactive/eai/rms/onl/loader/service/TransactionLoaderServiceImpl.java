package com.eactive.eai.rms.onl.loader.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Vector;
// [수정 2025-12-27] jdom2 마이그레이션 - Pattern, Matcher import 추가
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// [수정 2025-12-27] jdom2 마이그레이션 - jdom2 라이브러리로 변경
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.multipart.FilePart;
import org.apache.commons.httpclient.methods.multipart.MultipartRequestEntity;
import org.apache.commons.httpclient.methods.multipart.Part;
import org.apache.commons.httpclient.methods.multipart.StringPart;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.eactive.eai.agent.command.Command;
import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.common.util.StringUtil;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.onl.common.exception.BizException;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;
import com.eactive.eai.rms.onl.common.util.DateUtil;
import com.eactive.eai.rms.onl.common.util.FileUtils;
import com.eactive.eai.rms.onl.common.util.FileWriteUtil;
import com.eactive.eai.rms.onl.loader.controller.LoaderController;
import com.eactive.eai.rms.onl.loader.dao.LoaderDao;
import com.eactive.eai.rms.onl.loader.vo.RuleDeployJobItemVo;
import com.eactive.eai.rms.onl.loader.vo.RuleDeployJobVo;
import com.eactive.eai.rms.onl.loader.dto.ParsedDataDto;
import com.eactive.eai.rms.onl.loader.dto.LayoutDataDto;
import com.eactive.eai.rms.onl.loader.dto.TransformDataDto;
import com.eactive.eai.rms.onl.loader.dto.InterfaceDataDto;

// [추가 2025-12-27] JPA 마이그레이션 - JPA Entity import
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntityId;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessage;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessageId;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntity;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntityId;
import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItemId;
import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItem;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItemId;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtract;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtractId;
import com.eactive.eai.transformer.layout.loader.LayoutLoader;
import com.eactive.eai.transformer.layout.loader.LayoutItemLoader;
import com.eactive.eai.transformer.transform.loader.TransformLoader;
import com.eactive.eai.common.message.loader.EAIMessageLoader;
import com.eactive.eai.common.message.loader.ServiceMessageLoader;
import com.eactive.eai.common.message.loader.EAIReferenceMessageLoader;
import com.eactive.eai.common.message.loader.CondPerRtgInfoLoader;
import com.eactive.eai.common.bizkey.loader.BizKeyLoader;
import com.eactive.eai.common.stdmessage.loader.StandardMessageInfoLoader;
import com.eactive.eai.common.submessage.loader.SubMessageInfoLoader;
import com.eactive.eai.common.b2bextractor.loader.B2BExtractLoader;
import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.entity.onl.adapter.Adapter;
import com.eactive.eai.data.entity.onl.adapter.AdapterProp;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupService;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterPropService;
import com.eactive.eai.rms.data.entity.man.monitoringCode.MonitoringCode;
import com.eactive.eai.rms.data.entity.man.monitoringCode.service.MonitoringCodeService;
import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;

@Service("loaderService")
public class TransactionLoaderServiceImpl extends BaseService implements TransactionLoaderService {

	/** The monitoring context. */
	@Autowired
	@Qualifier("monitoringContext")
	private transient MonitoringContext monitoringContext;

	@Autowired
	@Qualifier("loaderDao")
	private LoaderDao dao;

	// [추가 2025-12-27] JPA 마이그레이션 - JPA Loader 주입
	@Autowired
	private LayoutLoader layoutLoader;

	@Autowired
	private LayoutItemLoader layoutItemLoader;

	@Autowired
	private TransformLoader transformLoader;

	@Autowired
	private EAIMessageLoader eaiMessageLoader;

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

	// [추가 2025-12-28] JPA 마이그레이션 - MonitoringCodeService, AdapterPropService, UnifBwkTpService 추가
	@Autowired
	private MonitoringCodeService monitoringCodeService;

	@Autowired
	private AdapterPropService adapterPropService;

	@Autowired
	private UnifBwkTpService unifBwkTpService;

	@Autowired
	@Qualifier("onlAgentUtilService")
	public AgentUtilService agentUtilService;

	public TransactionLoaderServiceImpl() {
		super();
	}
	private static final Logger logger = Logger.getLogger(TransactionLoaderServiceImpl.class);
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
    
    private HashMap<String, Object> eimsGlobalVariableMap = null;//new HashMap<String, Object>();
	/**
	 * layout loading
	 * [수정 2025-12-27] JPA 마이그레이션 - JPA Loader 사용
	 */
	public void insertLayoutLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		HashMap map = parse(path + fileName);
		if(map !=null) {
			// TSEAITR07 - Layout 정보
			ArrayList layoutList = (ArrayList)map.get("TSEAITR07");
			if(layoutList != null){
				//VERSION 정보 없을 경우 "00000" 로 셋팅
				for (int i=0;i<layoutList.size();i++ ){
					HashMap hm2 = (HashMap)layoutList.get(i);
					if (hm2 != null && !hm2.containsKey("VERINFO")){
						hm2.put("VERINFO", "00000");
						layoutList.set(i, hm2);
					}
				}

				// JPA Entity로 변환하여 저장
				List<LayoutEntity> layoutEntities =
					convertToLayoutEntities(layoutList);
				layoutLoader.saveAll(layoutEntities);
			}

			// TSEAITR08 - Layout Item 정보
			ArrayList layoutItemList = (ArrayList)map.get("TSEAITR08");
			if(layoutItemList != null){
				// JPA Entity로 변환하여 저장
				List<LayoutItemEntity> layoutItemEntities =
					convertToLayoutItemEntities(layoutItemList);
				layoutItemLoader.saveAll(layoutItemEntities);
			}
		}
	}

	/**
	 * [추가 2025-12-27] DTO 기반 Layout Loading
	 * parse() 파일 읽기 없이 DTO에서 직접 데이터를 가져와 저장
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

			// JPA Entity로 변환하여 저장
			List<LayoutEntity> layoutEntities = convertToLayoutEntities(new ArrayList(layoutList));
			layoutLoader.saveAll(layoutEntities);
		}

		// TSEAITR08 - Layout Item 정보
		List<HashMap<String, String>> layoutItemList = layoutData.getLayoutItemList();
		if(layoutItemList != null && !layoutItemList.isEmpty()){
			// JPA Entity로 변환하여 저장
			List<LayoutItemEntity> layoutItemEntities = convertToLayoutItemEntities(new ArrayList(layoutItemList));
			layoutItemLoader.saveAll(layoutItemEntities);
		}
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 LayoutEntity로 변환
	 */
	private List<LayoutEntity> convertToLayoutEntities(ArrayList<HashMap> mapList) {
		List<LayoutEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			LayoutEntity entity =
				new LayoutEntity();

			entity.setLoutname((String)map.get("LOUTNAME"));
			entity.setLoutptrnname((String)map.get("LOUTPTRNNAME"));
			entity.setLoutdesc((String)map.get("LOUTDESC"));
			entity.setEaibzwkdstcd((String)map.get("EAIBZWKDSTCD"));
			entity.setUapplname((String)map.get("UAPPLNAME"));
			entity.setSysintfacname((String)map.get("SYSINTFACNAME"));
			entity.setAuthor((String)map.get("AUTHOR"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 LayoutItemEntity로 변환
	 */
	private List<LayoutItemEntity> convertToLayoutItemEntities(ArrayList<HashMap> mapList) {
		List<LayoutItemEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			LayoutItemEntity entity = new LayoutItemEntity();

			LayoutItemEntityId id = new LayoutItemEntityId();
			id.setLoutname((String)map.get("LOUTNAME"));
			id.setLoutitemname((String)map.get("LOUTITEMNAME"));
			id.setLoutitemserno(toInteger((String)map.get("LOUTITEMSERNO")));
			entity.setId(id);

			entity.setParntloutitemidname(toInteger((String)map.get("PARNTLOUTITEMIDNAME")));
			entity.setLoutitemdesc((String)map.get("LOUTITEMDESC"));
			entity.setLoutitemnodeptrnidname(toInteger((String)map.get("LOUTITEMNODEPTRNIDNAME")));
			entity.setLoutitemptrnidname(toInteger((String)map.get("LOUTITEMPTRNIDNAME")));
			entity.setLoutitempathname((String)map.get("LOUTITEMPATHNAME"));
			entity.setLoutitemlencnt(toInteger((String)map.get("LOUTITEMLENCNT")));
			entity.setLoutitemrefinfo((String)map.get("LOUTITEMREFINFO"));
			entity.setLoutitemrefinfo2((String)map.get("LOUTITEMREFINFO2"));
			entity.setLoutitemoccurptrndstcd((String)map.get("LOUTITEMOCCURPTRNDSTCD"));
			entity.setLoutitemmaxoccurnoitm(toInteger((String)map.get("LOUTITEMMAXOCCURNOITM")));
			entity.setLoutitemminoccurnoitm(toInteger((String)map.get("LOUTITEMMINOCCURNOITM")));
			entity.setLoutitembascval((String)map.get("LOUTITEMBASCVAL"));
			entity.setLoutitemmskyn((String)map.get("LOUTITEMMSKYN"));
			entity.setLoutdptcnt(toInteger((String)map.get("LOUTDPTCNT")));
			entity.setDecptlencnt(toInteger((String)map.get("DECPTLENCNT")));
			entity.setLoutitemrefptrnidname((String)map.get("LOUTITEMREFPTRNIDNAME"));
			entity.setLoutitemmasklength(toInteger((String)map.get("LOUTITEMMASKLENGTH")));
			entity.setMultilang((String)map.get("MULTILANG"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - String을 Integer로 안전하게 변환
	 */
	private Integer toInteger(String value) {
		if (value == null || value.trim().isEmpty()) return null;
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
	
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
    	XPathExpression<Element> expr = xpathFactory.compile("//interface", org.jdom2.filter.Filters.element());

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

    public HashMap<String,Object> insertEIMSLoad(String method, String serviceType , String bzwkDstcd, String fileName, Element element) throws Exception {
    	logger.debug("LoaderLogging	layoutLoad upload2");
    	long sTotalTime = System.currentTimeMillis();
    	HashMap<String,Object> rsltMap = null;
    	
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
        	for(LayoutDataDto layoutData : layoutDataList) {
        		insertLayoutLoading(layoutData);
        	}

        	// Transform 데이터 로딩 (2개: 요청, 응답)
        	List<TransformDataDto> transformDataList = parsedData.getTransformDataList();
        	for(TransformDataDto transformData : transformDataList) {
        		insertTransformLoading(transformData);
        	}

        	// Interface 데이터 로딩
        	InterfaceDataDto interfaceData = parsedData.getInterfaceData();
        	if(interfaceData != null) {
        		insertInterfaceLoading(interfaceData);
        	}

        	// stdMsgKey 설정 (기존 rsltMap 호환성 유지)
        	rsltMap.put("stdMsgKey", parsedData.getStdMsgKey());
        	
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

	        return rsltMap;
	    }catch(Exception e){
	    	
	    	logger.error("EIMS Load Exception " +e.getMessage(),e);
	    	HashMap<String,Object> result = new HashMap<String,Object>();
	    	//_NO FEP INTERFACE ERROR_
	    	if(e.getMessage().indexOf("[_interface_type error]")>-1 
	    			|| e.getMessage().indexOf("[_no_fep_interface error_]")>-1){
	    		result.put("status", "success");
		    	result.put("message", e.getMessage());
	    	} else {
	    		result.put("status", "error");
		    	result.put("message", e.getMessage());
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
	public void insertTransformLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		HashMap map = parse(path + fileName);
		if(map !=null) {
			// TSEAITR01 - Transform 정보
			ArrayList transformList = (ArrayList)map.get("TSEAITR01");
			ArrayList transformTypeList = (ArrayList)map.get("TSEAITR02");
			ArrayList transformItemList = (ArrayList)map.get("TSEAITR03");

			if(transformList != null) {
				//VERSION 정보 없을 경우 "00000" 로 셋팅
				for (int i=0;i<transformList.size();i++ ){
					HashMap hm2 = (HashMap)transformList.get(i);
					if (hm2 != null && !hm2.containsKey("VERINFO")){
						hm2.put("VERINFO", "00000");
						transformList.set(i, hm2);
					}
				}

				// JPA Entity로 변환하여 저장 (TransformEntity가 자식 Entity들을 함께 관리)
				List<TransformEntity> transformEntities = convertToTransformEntities(
					transformList, transformTypeList, transformItemList);
				transformLoader.saveAll(transformEntities);
			}
		}

	}

	/**
	 * [추가 2025-12-27] DTO 기반 Transform Loading
	 * parse() 파일 읽기 없이 DTO에서 직접 데이터를 가져와 저장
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

			// JPA Entity로 변환하여 저장 (TransformEntity가 자식 Entity들을 함께 관리)
			List<TransformEntity> transformEntities = convertToTransformEntities(
				new ArrayList(transformList),
				transformTypeList == null ? null : new ArrayList(transformTypeList),
				transformItemList == null ? null : new ArrayList(transformItemList)
			);
			transformLoader.saveAll(transformEntities);
		}
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 TransformEntity로 변환
	 */
	private List<TransformEntity> convertToTransformEntities(
			ArrayList<HashMap> transformList,
			ArrayList<HashMap> transformTypeList,
			ArrayList<HashMap> transformItemList) {

		List<TransformEntity> entities = new ArrayList<>();

		if (transformList == null) return entities;

		for (HashMap map : transformList) {
			TransformEntity entity = new TransformEntity();

			String cnvsnname = (String)map.get("CNVSNNAME");
			entity.setCnvsnname(cnvsnname);
			entity.setCnvsndesc((String)map.get("CNVSNDESC"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));
			entity.setAuthor((String)map.get("AUTHOR"));

			// TransformType (TSEAITR02) 추가
			if (transformTypeList != null) {
				List<TransformTypeEntity> typeEntities = new ArrayList<>();
				for (HashMap typeMap : transformTypeList) {
					if (cnvsnname.equals(typeMap.get("CNVSNNAME"))) {
						TransformTypeEntity typeEntity = new TransformTypeEntity();
						TransformTypeEntityId typeId = new TransformTypeEntityId();
						typeId.setCnvsnname(cnvsnname);
						typeId.setLoutname((String)typeMap.get("LOUTNAME"));
						typeId.setSourcrsultdstcd((String)typeMap.get("SOURCRSULTDSTCD"));
						typeEntity.setId(typeId);
						typeEntities.add(typeEntity);
					}
				}
				entity.setTransformTypeEntities(typeEntities);
			}

			// TransformItem (TSEAITR03) 추가
			if (transformItemList != null) {
				List<TransformItemEntity> itemEntities = new ArrayList<>();
				for (HashMap itemMap : transformItemList) {
					if (cnvsnname.equals(itemMap.get("CNVSNNAME"))) {
						TransformItemEntity itemEntity = new TransformItemEntity();
						TransformItemEntityId itemId = new TransformItemEntityId();
						itemId.setCnvsnname(cnvsnname);
						itemId.setCnvsnrsultitempathname((String)itemMap.get("CNVSNRSULTITEMPATHNAME"));
						itemEntity.setId(itemId);
						itemEntity.setCnvsnitemserno(toInteger((String)itemMap.get("CNVSNITEMSERNO")));
						itemEntity.setCnvsncmdname((String)itemMap.get("CNVSNCMDNAME"));
						itemEntity.setCnvsnitembascval((String)itemMap.get("CNVSNITEMBASCVAL"));
						itemEntities.add(itemEntity);
					}
				}
				entity.setTransformItemEntities(itemEntities);
			}

			entities.add(entity);
		}

		return entities;
	}
	/**
	 * interface loading
	 */
	public void insertInterfaceLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		//eai메시지          : "TSEAIHE01","TSEAIHE02","TSEAIMS02","TSEAIFR01"
		//필드추출정보        : "TSEAIFR03"
		//내부표준전문        : "TSEAIHS05","TSEAIHS04"  --순서중요
		//라우팅필드추출정보 : "TSEAIFR06"
		String[] tables = {"TSEAIHE01","TSEAIHE02","TSEAIMS02","TSEAIFR01","TSEAIFR03","TSEAIHS05","TSEAIHS04","TSEAIFR06", "TSEAIHS14", "TSEAIHS15"};
		HashMap map = parse(path + fileName);
		if(map !=null) {
			//adapter 존재여부 체크
			HashSet<String> interfaceAdapters = getFileInterfaceAdapterList(map);
			HashSet<String> selectAdapters = new HashSet<String>();

			// JPA로 어댑터 그룹 조회 (DAO 대체)
			for (String adapterName : interfaceAdapters) {
				Optional<AdapterGroup> ag = adapterGroupService.findById(adapterName);
				if (ag.isPresent()) {
					selectAdapters.add(ag.get().getAdptrbzwkgroupname());
				}
			}

			interfaceAdapters.removeAll(selectAdapters);
			if(interfaceAdapters.size() !=0 ){
				throw new Exception("어댑터가 해당서버에 존재하지 않습니다. "+interfaceAdapters.toString());
			}
			adptInstValid(dt,map);
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				//가변적인 데이터 테이블에서 삭제하기
				if(list == null){

					HashMap<String,String> hm = new HashMap<String,String>();
					String[] name =fileName.split("\\.");
					hm.put("EAISVCNAME", name[0]);
					dao.delete(dt, table, hm);

				}else{
					if ("TSEAIHE01".equals(table) ){
						//VERSION 정보 없을 경우 "00000" 로 셋팅
						for (int i=0;i<list.size();i++ ){
							HashMap hm2 = (HashMap)list.get(i);
							if (hm2 != null && !hm2.containsKey("VERINFO")){
								hm2.put("VERINFO", "00000");
								list.set(i, hm2);
							}
						}
					}
					if("TSEAIHS05".equals(table)){
						String[] name =fileName.split("\\.");
						HashMap hm = (HashMap)list.get(0);
						hm.put("EAISVCNAME", name[0]);
						//list.clear();
						list.set(0,hm);
						//적재시 시스템 운영환경구분코드 설정
						/**
						 * 우체국에서는 시스템운영환경을 db load 시에 셋팅
						 */
//						for (int i=0;i<list.size();i++ ){
//							HashMap hm2 = (HashMap)list.get(i);
//							String columnName = (String)hm2.get("COLUMNNAME");
//							if ("COMMON_sysOperEvirnDstcd".equals(columnName)){
//								hm2.put("COLUMNVALUE", SystemUtil.getSysOperEvirnDstcd());
//								list.set(i, hm2);
//								break;
//							}
//						}
					}
					try{
						// JPA로 변경
						switch(table) {
							case "TSEAIHE01":
								eaiMessageLoader.saveAll(convertToEAIMessageEntities(list));
								break;
							case "TSEAIHE02":
								serviceMessageLoader.saveAll(convertToServiceMessageEntities(list));
								break;
							case "TSEAIMS02":
								eaiReferenceMessageLoader.saveAll(convertToEAIReferenceMessageEntities(list));
								break;
							case "TSEAIFR01":
								condPerRtgInfoLoader.saveAll(convertToCondPerRtgInfoEntities(list));
								break;
							case "TSEAIFR03":
								bizKeyLoader.saveAll(convertToBizKeyEntities(list));
								break;
							case "TSEAIHS04":
								standardMessageInfoLoader.saveAll(convertToStandardMessageInfoEntities(list));
								break;
							case "TSEAIHS05":
								standardMessageInfoLoader.saveAll(convertToStandardMessageItemEntities(list));
								break;
							case "TSEAIFR06":
								b2bExtractLoader.saveAll(convertToB2BExtractEntities(list));
								break;
							case "TSEAIHS14":
								subMessageInfoLoader.saveAll(convertToSubMessageInfoEntities(list));
								break;
							case "TSEAIHS15":
								subMessageInfoLoader.saveAll(convertToSubMessageItemEntities(list));
								break;
						}
					}catch(DuplicateKeyException ex){ //Catch SQL Exception
						HashMap hm = (HashMap)list.get(0);
						//String target = "";
						String key = (String)hm.get("BZWKSVCKEYNAME");

						if("TSEAIHS05".equals(table) || "TSEAIHS04".equals(table)){
							String ifId = fileName.split("\\.")[0];
							String tran = ifId.substring(0,ifId.length()-2);
							String dmnd = ifId.substring(ifId.length()-2,ifId.length());
							String chkName = "";
							if(dmnd.equals("S1")){
								chkName= tran+"R1";
							}else if(dmnd.equals("R1")){
								chkName = tran+"S1";
							}
							throw new Exception(ifId+"과 "+chkName +"의 내부표준메시지KEY("+key+") 가 충돌합니다");
						} else if("TSEAIHS15".equals(table) || "TSEAIHS14".equals(table)){
							String ifId = fileName.split("\\.")[0];
							String tran = ifId.substring(0,ifId.length()-2);
							String dmnd = ifId.substring(ifId.length()-2,ifId.length());
							String chkName = "";
							if(dmnd.equals("S1")){
								chkName= tran+"R1";
							}else if(dmnd.equals("R1")){
								chkName = tran+"S1";
							}
							throw new Exception(ifId+"과 "+chkName +"의 서브헤더메시지KEY("+key+") 가 충돌합니다");
						} else {
							throw ex;
						}

					}catch(DataAccessException ex){ //Catch SQL Exception
						throw new Exception(ex);
					}
				}

			}
		}
	}

	/**
	 * [추가 2025-12-27] DTO 기반 Interface Loading
	 * parse() 파일 읽기 없이 DTO에서 직접 데이터를 가져와 저장
	 */
	public void insertInterfaceLoading(InterfaceDataDto interfaceData) throws Exception {
		if(interfaceData == null) return;

		String[] tables = {"TSEAIHE01","TSEAIHE02","TSEAIMS02","TSEAIFR01","TSEAIFR03","TSEAIHS05","TSEAIHS04","TSEAIFR06", "TSEAIHS14", "TSEAIHS15"};

		for (String table : tables){
			List<HashMap<String, String>> list = interfaceData.getTableData(table);

			if(list != null && !list.isEmpty()){
				if ("TSEAIHE01".equals(table)){
					//VERSION 정보 없을 경우 "00000" 로 셋팅
					for (HashMap<String, String> hm : list) {
						if (hm != null && !hm.containsKey("VERINFO")){
							hm.put("VERINFO", "00000");
						}
					}
				}

				try{
					// JPA로 변경
					switch(table) {
						case "TSEAIHE01":
							eaiMessageLoader.saveAll(convertToEAIMessageEntities(new ArrayList(list)));
							break;
						case "TSEAIHE02":
							serviceMessageLoader.saveAll(convertToServiceMessageEntities(new ArrayList(list)));
							break;
						case "TSEAIMS02":
							eaiReferenceMessageLoader.saveAll(convertToEAIReferenceMessageEntities(new ArrayList(list)));
							break;
						case "TSEAIFR01":
							condPerRtgInfoLoader.saveAll(convertToCondPerRtgInfoEntities(new ArrayList(list)));
							break;
						case "TSEAIFR03":
							bizKeyLoader.saveAll(convertToBizKeyEntities(new ArrayList(list)));
							break;
						case "TSEAIHS04":
							standardMessageInfoLoader.saveAll(convertToStandardMessageInfoEntities(new ArrayList(list)));
							break;
						case "TSEAIHS05":
							standardMessageInfoLoader.saveAll(convertToStandardMessageItemEntities(new ArrayList(list)));
							break;
						case "TSEAIFR06":
							b2bExtractLoader.saveAll(convertToB2BExtractEntities(new ArrayList(list)));
							break;
						case "TSEAIHS14":
							subMessageInfoLoader.saveAll(convertToSubMessageInfoEntities(new ArrayList(list)));
							break;
						case "TSEAIHS15":
							subMessageInfoLoader.saveAll(convertToSubMessageItemEntities(new ArrayList(list)));
							break;
					}
				}catch(DuplicateKeyException ex){ //Catch SQL Exception
					throw new Exception("중복 키 에러: " + table + " - " + ex.getMessage());
				}catch(DataAccessException ex){ //Catch SQL Exception
					throw new Exception(ex);
				}
			}
		}
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 EAIMessageEntity로 변환
	 */
	private List<EAIMessageEntity> convertToEAIMessageEntities(ArrayList<HashMap> mapList) {
		List<EAIMessageEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			EAIMessageEntity entity = new EAIMessageEntity();

			entity.setEaisvcname((String)map.get("EAISVCNAME"));
			entity.setAuthor((String)map.get("AUTHOR"));
			entity.setDmnderrchngidname((String)map.get("DMNDERRCHNGIDNAME"));
			entity.setDmnderrfldname((String)map.get("DMNDERRFLDNAME"));
			entity.setEaibzwkdstcd((String)map.get("EAIBZWKDSTCD"));
			entity.setEaigroupcocd((String)map.get("EAIGROUPCOCD"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setEaisvcdesc((String)map.get("EAISVCDESC"));
			entity.setErreaisvcname((String)map.get("ERREAISVCNAME"));
			entity.setExtbizcd((String)map.get("EXTBIZCD"));
			entity.setFlowctrlroutname((String)map.get("FLOWCTRLROUTNAME"));
			entity.setGstatsysadptrbzwkgroupname((String)map.get("GSTATSYSADPTRBZWKGROUPNAME"));
			entity.setInternalexternaldvcd((String)map.get("INTERNALEXTERNALDVCD"));
			entity.setIntgradsticname((String)map.get("INTGRADSTICNAME"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setRefkey((String)map.get("REFKEY"));
			entity.setRspnserrchngidname((String)map.get("RSPNSERRCHNGIDNAME"));
			entity.setRspnserrfldname((String)map.get("RSPNSERRFLDNAME"));
			entity.setSevrloglvelno(toInteger((String)map.get("SEVRLOGLVELNO")));
			entity.setSvcbfclmnlogyn((String)map.get("SVCBFCLMNLOGYN"));
			entity.setSvchmseonot((String)map.get("SVCHMSEONOT"));
			entity.setSvcloglvelno(toInteger((String)map.get("SVCLOGLVELNO")));
			entity.setSvcmotivusedstcd((String)map.get("SVCMOTIVUSEDSTCD"));
			entity.setSvcprcesdsticname((String)map.get("SVCPRCESDSTICNAME"));
			entity.setTrantype((String)map.get("TRANTYPE"));
			entity.setTxid((String)map.get("TXID"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 ServiceMessageEntity로 변환
	 */
	private List<ServiceMessageEntity> convertToServiceMessageEntities(ArrayList<HashMap> mapList) {
		List<ServiceMessageEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			ServiceMessageEntity entity = new ServiceMessageEntity();

			ServiceMessageEntityId id = new ServiceMessageEntityId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			entity.setId(id);

			entity.setBascrspnschngeonot((String)map.get("BASCRSPNSCHNGEONOT"));
			entity.setBascrspnschngmsgidname((String)map.get("BASCRSPNSCHNGMSGIDNAME"));
			entity.setBascrspnsmsgcmprctnt((String)map.get("BASCRSPNSMSGCMPRCTNT"));
			entity.setChngeonot((String)map.get("CHNGEONOT"));
			entity.setChngmsgidname((String)map.get("CHNGMSGIDNAME"));
			entity.setCmpensvcprcssdsticname((String)map.get("CMPENSVCPRCSSDSTICNAME"));
			entity.setErrrspnschngeonot((String)map.get("ERRRSPNSCHNGEONOT"));
			entity.setErrrspnschngmsgidname((String)map.get("ERRRSPNSCHNGMSGIDNAME"));
			entity.setErrrspnsmsgcmprctnt((String)map.get("ERRRSPNSMSGCMPRCTNT"));
			entity.setFlovryn((String)map.get("FLOVRYN"));
			entity.setHdrctrldstcd((String)map.get("HDRCTRLDSTCD"));
			entity.setHdrrefclsname((String)map.get("HDRREFCLSNAME"));
			entity.setNextsvcprcssno(toInteger((String)map.get("NEXTSVCPRCSSNO")));
			entity.setOutbndroutname((String)map.get("OUTBNDROUTNAME"));
			entity.setPsvintfacdsticname((String)map.get("PSVINTFACDSTICNAME"));
			entity.setPsvsysadptrbzwkgroupname((String)map.get("PSVSYSADPTRBZWKGROUPNAME"));
			entity.setPsvsysbzwkdstcd((String)map.get("PSVSYSBZWKDSTCD"));
			entity.setPsvsysidname((String)map.get("PSVSYSIDNAME"));
			entity.setPsvsyssvcdsticname((String)map.get("PSVSYSSVCDSTICNAME"));
			entity.setRestoption((String)map.get("RESTOPTION"));
			entity.setSuppldelyn((String)map.get("SUPPLDELYN"));
			entity.setTimeoutcode((String)map.get("TIMEOUTCODE"));
			String toutval = (String)map.get("TOUTVAL");
			if (toutval != null && !toutval.trim().isEmpty()) {
				try {
					entity.setToutval(Long.parseLong(toutval.trim()));
				} catch (NumberFormatException e) {
					entity.setToutval(null);
				}
			}

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 EAIReferenceMessage로 변환
	 */
	private List<EAIReferenceMessage> convertToEAIReferenceMessageEntities(ArrayList<HashMap> mapList) {
		List<EAIReferenceMessage> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			EAIReferenceMessage entity = new EAIReferenceMessage();

			EAIReferenceMessageId id = new EAIReferenceMessageId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			id.setRefmsgidno(toInteger((String)map.get("REFMSGIDNO")));
			entity.setId(id);

			entity.setRefmsgidname((String)map.get("REFMSGIDNAME"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 CondPerRtgInfoEntity로 변환
	 */
	private List<CondPerRtgInfoEntity> convertToCondPerRtgInfoEntities(ArrayList<HashMap> mapList) {
		List<CondPerRtgInfoEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			CondPerRtgInfoEntity entity = new CondPerRtgInfoEntity();

			CondPerRtgInfoEntityId id = new CondPerRtgInfoEntityId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			id.setRuleserno(toInteger((String)map.get("RULESERNO")));
			entity.setId(id);

			entity.setCmprctnt((String)map.get("CMPRCTNT"));
			entity.setRsultprcssno(toInteger((String)map.get("RSULTPRCSSNO")));
			entity.setRulefldgroupname((String)map.get("RULEFLDGROUPNAME"));
			entity.setRulefldname((String)map.get("RULEFLDNAME"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 BizKey로 변환
	 */
	private List<BizKey> convertToBizKeyEntities(ArrayList<HashMap> mapList) {
		List<BizKey> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			BizKey entity = new BizKey();

			BizKeyId id = new BizKeyId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setEtractdstcd((String)map.get("ETRACTDSTCD"));
			id.setFldprcssno(toInteger((String)map.get("FLDPRCSSNO")));
			entity.setId(id);

			entity.setBzwkfldname((String)map.get("BZWKFLDNAME"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setMsgdstcd((String)map.get("MSGDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 StandardMessageInfo로 변환
	 */
	private List<StandardMessageInfo> convertToStandardMessageInfoEntities(ArrayList<HashMap> mapList) {
		List<StandardMessageInfo> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			StandardMessageInfo entity = new StandardMessageInfo();

			entity.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			entity.setEaisvcname((String)map.get("EAISVCNAME"));
			entity.setEaitranname((String)map.get("EAITRANNAME"));
			entity.setEaisendrecv((String)map.get("EAISENDRECV"));
			entity.setEaidirection((String)map.get("EAIDIRECTION"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 StandardMessageItem로 변환
	 */
	private List<StandardMessageItem> convertToStandardMessageItemEntities(ArrayList<HashMap> mapList) {
		List<StandardMessageItem> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			StandardMessageItem entity = new StandardMessageItem();

			StandardMessageItemId id = new StandardMessageItemId();
			id.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			id.setColumnname((String)map.get("COLUMNNAME"));
			entity.setId(id);

			entity.setColumnvalue((String)map.get("COLUMNVALUE"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 B2BExtract로 변환
	 */
	private List<B2BExtract> convertToB2BExtractEntities(ArrayList<HashMap> mapList) {
		List<B2BExtract> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			B2BExtract entity = new B2BExtract();

			B2BExtractId id = new B2BExtractId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			entity.setId(id);

			entity.setAdptrroutclsname((String)map.get("ADPTRROUTCLSNAME"));
			entity.setSvcroutclsname((String)map.get("SVCROUTCLSNAME"));
			entity.setEaisevrdstcd((String)map.get("EAISEVRDSTCD"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 SubMessageInfo로 변환
	 */
	private List<SubMessageInfo> convertToSubMessageInfoEntities(ArrayList<HashMap> mapList) {
		List<SubMessageInfo> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			SubMessageInfo entity = new SubMessageInfo();

			entity.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * [추가 2025-12-27] JPA 마이그레이션 - HashMap을 SubMessageItem로 변환
	 */
	private List<SubMessageItem> convertToSubMessageItemEntities(ArrayList<HashMap> mapList) {
		List<SubMessageItem> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			SubMessageItem entity = new SubMessageItem();

			SubMessageItemId id = new SubMessageItemId();
			id.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			id.setColumnname((String)map.get("COLUMNNAME"));
			entity.setId(id);

			entity.setColumnvalue((String)map.get("COLUMNVALUE"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * b2b loading
	 */
	public void insertB2BLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		String[] tables = {"TSEAIHE03"};
		HashMap map = parse(path + fileName);
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				if(list != null){
					//HashMap hm = (HashMap)list.get(0);
					adapterGroupValid(dt, map, "TSEAIHE03");
					dao.load( dt , table , list);
				}

			}
		}
	}
	/**
	 * c2r loading
	 */
	public void insertC2RLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		String[] tables = {"TSEAIHE04"};
		HashMap map = parse(path + fileName);
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				if(list != null){
					//HashMap hm = (HashMap)list.get(0);
					adapterGroupValid(dt, map, "TSEAIHE04");
					dao.load( dt , table , list);
				}

			}
		}
	}
	/**
	 * b2b ext loading
	 */
	public void insertB2BExtLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		String[] tables = {"TSEAIFR06"};
		HashMap map = parse(path + fileName);
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList) map.get(table);
				if(list != null){
					dao.load(dt, table, list);
				}
			}
		}
	}
	/**
	 * adapter loading
	 */
	public void insertAdapterLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		HashMap map = parse(path + fileName);
		//TSEAIAD15 삭제 어댑터명 기준
		//TSEAIAD14 삭제 어댑터명 기준
		//TSEAIAD02 삭제
		//TSEAIAD01 삭제
		//TSEAIFR04 삭제
		String[] tables = {"TSEAIAD15","TSEAIAD14","TSEAIAD02","TSEAIAD01","TSEAIFR04"};
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				if(list != null)
					dao.load( dt , table , list);
			}
		}
	}

	/**
	 * adapter loading Sync
	 */
	public void insertAdapterLoadingSync(DataSourceType dt, String path,String fileName)
			throws Exception {

		if(path == null || fileName == null) {
			throw new Exception("path filname is null");
		}
		HashMap map = parse(path + fileName);
		//TSEAIAD15 삭제 어댑터명 기준
		//TSEAIAD14 삭제 어댑터명 기준
		//TSEAIAD02 삭제
		//TSEAIAD01 삭제
		//TSEAIFR04 삭제
		String[] tables = {"TSEAIAD15","TSEAIAD14","TSEAIAD02","TSEAIAD01","TSEAIFR04"};
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				if(list != null)
					dao.adapterLoadSync( dt , table , list);
			}
		}
	}

	/**
	 * adapter loading
	 */
	public void insertAdapterLoadingAll(DataSourceType dt, String path)
			throws Exception {

		File dir = new File(path);
		for ( File file  : dir.listFiles() ){
			if (file.isFile() && file.getName().endsWith(".txt")){
				HashMap map = parse(path + file.getName());
				//TSEAIAD15 삭제 어댑터명 기준
				//TSEAIAD14 삭제 어댑터명 기준
				//TSEAIAD01 삭제
				//TSEAIAD02 삭제
				//TSEAIFR04 삭제
				String[] tables = {"TSEAIAD15","TSEAIAD14","TSEAIAD01","TSEAIAD02","TSEAIFR04"};
				if(map !=null) {
					ArrayList list = null;
					for (String table : tables){
						list = (ArrayList)map.get(table);
						if(list != null)
							dao.load( dt , table , list);
					}
				}
			}
		}
	}

	/**
	 * messageKey loading
	 */
	public void insertMessageKeyLoading(DataSourceType dt, String path,String fileName)
			throws Exception {
		HashMap map = parse(path + fileName);
		//TSEAIFR04 삭제
		String[] tables = {"TSEAIFR04"};
		if(map !=null) {
			ArrayList list = null;
			for (String table : tables){
				list = (ArrayList)map.get(table);
				if(list != null) {
					//HashMap hm = (HashMap)list.get(0);
					adapterGroupValid(dt, map, "TSEAIFR04");

					dao.load( dt , table , list);
				}
			}
		}
	}


	/**
	 * layout downloading
	 */
	public void layoutDownLoading(DataSourceType dt, String path,String loutName)   throws Exception {
		//dao.selectTable(dt,"TSEAITR07", "LoutName", loutName);
		List<LinkedHashMap> listTR07 = dao.selectTableData(dt,"TSEAITR07", "LoutName", loutName);
		if (listTR07 == null || listTR07.size() == 0){
			throw new Exception ("layout data is empty  layoutName =["+loutName+"]") ;
		}

		List<LinkedHashMap> listTR08 = dao.selectDataForTableName(dt,"TSEAITR08", "LoutName", loutName);

		if( listTR08 == null || listTR08.size() == 0) {
			throw new Exception ("layout data is empty  layoutName =["+loutName+"]") ;
		}

		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAITR07",listTR07);
		tables.put("TSEAITR08",listTR08);
		FileWriteUtil.FileWrite(path , loutName+".txt", tables);


	}

	/**
	 * transform downloading
	 */
	public void transformDownLoading(DataSourceType dt, String path,String cnvsnName)
			throws Exception {
		List<LinkedHashMap> listTR01 = dao.selectTableData(dt,"TSEAITR01", "CnvsnName", cnvsnName);
		if( listTR01 == null || listTR01.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}

		List<LinkedHashMap> listTR02 = dao.selectTableData(dt,"TSEAITR02", "CnvsnName", cnvsnName);
		if( listTR02 == null || listTR02.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}

		List<LinkedHashMap> listTR03 = dao.selectDataForTableName(dt,"TSEAITR03", "CnvsnName", cnvsnName);
		if( listTR03 == null || listTR03.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}
		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAITR01",listTR01);
		tables.put("TSEAITR02",listTR02);
		tables.put("TSEAITR03",listTR03);
		FileWriteUtil.FileWrite(path , cnvsnName+".txt", tables);

	}
	public LinkedHashMap<String,List> transformDownLoadingForData(DataSourceType dt, String path,String cnvsnName)
			throws Exception {
		List<LinkedHashMap> listTR01 = dao.selectTableData(dt,"TSEAITR01", "CnvsnName", cnvsnName);
		if( listTR01 == null || listTR01.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}

		List<LinkedHashMap> listTR02 = dao.selectTableData(dt,"TSEAITR02", "CnvsnName", cnvsnName);
		if( listTR02 == null || listTR02.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}

		List<LinkedHashMap> listTR03 = dao.selectDataForTableName(dt,"TSEAITR03", "CnvsnName", cnvsnName);
		if( listTR03 == null || listTR03.size() == 0) {
			throw new Exception ("transform data is empty  transformName =["+cnvsnName+"]") ;
		}
		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAITR01",listTR01);
		tables.put("TSEAITR02",listTR02);
		tables.put("TSEAITR03",listTR03);
		return tables;
	}


	/**
	 * interface downloading
	 */
	public void interfaceDownLoading(DataSourceType dt, String path,String eaiSvcName)   throws Exception {

		List<LinkedHashMap> listHE01 = dao.selectTableData(dt,"TSEAIHE01", "EAISvcName", eaiSvcName);
		if( listHE01 == null || listHE01.size() == 0) {
			throw new Exception ("interface data is empty  interfaceName =["+eaiSvcName+"]") ;
		}

		//TAS거래 > 일반거래로 복사 2020.05.06 추가
		for( LinkedHashMap m : listHE01 ) {
			if("T".equals((String)m.get("TRANTYPE"))){
				m.put("TRANTYPE", "R");
			}
		}

		List<LinkedHashMap> listHE02 = dao.selectTableData(dt,"TSEAIHE02", "EAISvcName", eaiSvcName);
		if( listHE02 == null || listHE02.size() == 0) {
			throw new Exception ("interface data is empty  interfaceName =["+eaiSvcName+"]") ;
		}

		List<LinkedHashMap> listMS02 = dao.selectTableData(dt,"TSEAIMS02", "EAISvcName", eaiSvcName);

		List<LinkedHashMap> listFR01 = dao.selectTableData(dt,"TSEAIFR01", "EAISvcName", eaiSvcName);

		List<LinkedHashMap> listFR03 = dao.selectTableData(dt,"TSEAIFR03", "EAISvcName", eaiSvcName);

		List<LinkedHashMap> listHS04 = dao.selectTableData(dt,"TSEAIHS04", "EAISvcName", eaiSvcName);
		List<LinkedHashMap> listHS05 = new ArrayList<LinkedHashMap>();
		if( listHS04 != null ) {
			for( LinkedHashMap m : listHS04 ) {
				String bzwkSvcKeyName = (String)m.get("BZWKSVCKEYNAME");
				List<LinkedHashMap> list = dao.selectTableData(dt,"TSEAIHS05", "BZWKSVCKEYNAME", bzwkSvcKeyName);
				listHS05.addAll(list);
			}
		}
		List<LinkedHashMap> listFR06 = dao.selectTableData(dt,"TSEAIFR06", "EAISvcName", eaiSvcName);


		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIHE01",listHE01);
		tables.put("TSEAIHE02",listHE02);
		tables.put("TSEAIMS02",listMS02);
		tables.put("TSEAIFR01",listFR01);
		tables.put("TSEAIFR03",listFR03);
		tables.put("TSEAIHS04",listHS04);
		tables.put("TSEAIHS05",listHS05);
		tables.put("TSEAIFR06",listFR06);
		FileWriteUtil.FileWrite(path , eaiSvcName+".txt", tables);

	}
	/**
	 * b2b downloading
	 */
	public void b2bDownLoading(DataSourceType dt, String path,String extnlInstiIdnfiName)
			throws Exception {
		List<LinkedHashMap> listHE03 = dao.selectTableData(dt,"TSEAIHE03", "extnlInstiIdnfiName", extnlInstiIdnfiName);
		if( listHE03 == null || listHE03.size() == 0) {
			throw new Exception ("b2b extractor data is empty  extnlInstiIdnfiName =["+extnlInstiIdnfiName+"]") ;
		}

		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIHE03",listHE03);
		FileWriteUtil.FileWrite(path , extnlInstiIdnfiName+".txt", tables);

	}
	/**
	 * c2r downloading
	 */
	public void c2rDownLoading(DataSourceType dt, String path, String extnlInstiIdnfiName) throws Exception {
		List<LinkedHashMap> listHE04 = dao.selectTableData(dt,"TSEAIHE04", "extnlInstiIdnfiName", extnlInstiIdnfiName);
		if( listHE04 == null || listHE04.size() == 0) {
			throw new Exception ("c2r extractor data is empty  extnlInstiIdnfiName =["+extnlInstiIdnfiName+"]") ;
		}

		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIHE04",listHE04);
		FileWriteUtil.FileWrite(path , extnlInstiIdnfiName+".txt", tables);
	}
	/**
	 * b2bext downloading
	 */
	public void b2bExtDownLoading(DataSourceType dt, String path, String eaiSvcName) throws Exception {
		List<LinkedHashMap> listFR06 = dao.selectTableData(dt, "TSEAIFR06", "eaiSvcName", eaiSvcName);
		if(listFR06 == null || listFR06.size() == 0) {
			throw new Exception ("b2bExt extractor data is empty  eaiSvcName =["+eaiSvcName+"]") ;
		}
		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIFR06", listFR06);
		FileWriteUtil.FileWrite(path , eaiSvcName+".txt", tables);
	}
	/**
	 * adapter downloading
	 */
	public void adapterDownLoading(DataSourceType dt, String path,String adapterName)   throws Exception {

		List<LinkedHashMap> listAD01 = dao.selectTableData(dt,"TSEAIAD01", "AdptrBzwkGroupName", adapterName);
		if( listAD01 == null || listAD01.size() == 0) {
			throw new Exception ("adapter data is empty  adapterName =["+adapterName+"]") ;
		}
		List<LinkedHashMap> listAD02 = dao.selectTableData(dt,"TSEAIAD02", "AdptrBzwkGroupName", adapterName);
		if( listAD02 == null || listAD02.size() == 0) {
			throw new Exception ("adapter data is empty  adapterName =["+adapterName+"]") ;
		}

		List<LinkedHashMap> listAD14 = new ArrayList();
		for(LinkedHashMap lhm : listAD02){
			List<LinkedHashMap> mlistAD14 = dao.selectTableData(dt,"TSEAIAD14", "prptyGroupName", (String)lhm.get("PRPTYGROUPNAME"));
			if( mlistAD14 == null || mlistAD14.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD14) is empty  prptyGroupName =["+lhm.get("PRPTYGROUPNAME")+"]") ;
			}
			if( mlistAD14 != null ) {
				for( LinkedHashMap m : mlistAD14 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
				listAD14.addAll(mlistAD14);
			}


		}

		List<LinkedHashMap> listAD15 = new ArrayList();
		for(LinkedHashMap lhm : listAD02){
			List<LinkedHashMap> mlistAD15 = dao.selectTableData(dt,"TSEAIAD15", "prptyGroupName", (String)lhm.get("PRPTYGROUPNAME"));
			if( mlistAD15 == null || mlistAD15.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD15) is empty  prptyGroupName =["+lhm.get("PRPTYGROUPNAME")+"]") ;
			}
			if( mlistAD15 != null ) {
				for( LinkedHashMap m : mlistAD15 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
				listAD15.addAll(mlistAD15);
			}


		}


		List<LinkedHashMap> listFR04 = dao.selectTableData(dt,"TSEAIFR04", "AdptrBzwkGroupName", adapterName);


		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIAD01",listAD01);
		tables.put("TSEAIAD02",listAD02);
		tables.put("TSEAIAD14",listAD14);
		tables.put("TSEAIAD15",listAD15);
		tables.put("TSEAIFR04",listFR04);
		FileWriteUtil.FileWrite(path , adapterName+".txt", tables);


	}
	/**
	 * adapter downloading
	 */
	public void adapterDownLoading(DataSourceType dt, String path,String adapterName, String prefix)   throws Exception {

		List<LinkedHashMap> listAD01 = dao.selectTableData(dt,"TSEAIAD01", "AdptrBzwkGroupName", adapterName);
		if( listAD01 == null || listAD01.size() == 0) {
			throw new Exception ("adapter data is empty  adapterName =["+adapterName+"]") ;
		}
		List<LinkedHashMap> listAD02 = dao.selectTableData(dt,"TSEAIAD02", "AdptrBzwkGroupName", adapterName);
		if( listAD02 == null || listAD02.size() == 0) {
			throw new Exception ("adapter data is empty  adapterName =["+adapterName+"]") ;
		}
		for(LinkedHashMap ad02 : listAD02){
			String instance =(String)ad02.get("EAISEVRINSTNCNAME");
			if (instance != null && instance.length() >5 && prefix != null){
				String replace = prefix + instance.substring(5);
				ad02.put("EAISEVRINSTNCNAME",replace);
			}
		}

		List<LinkedHashMap> listAD14 = new ArrayList();
		for(LinkedHashMap lhm : listAD02){
			List<LinkedHashMap> mlistAD14 = dao.selectTableData(dt,"TSEAIAD14", "prptyGroupName", (String)lhm.get("PRPTYGROUPNAME"));
			if( mlistAD14 == null || mlistAD14.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD14) is empty  prptyGroupName =["+lhm.get("PRPTYGROUPNAME")+"]") ;
			}
			if( mlistAD14 != null ) {
				for( LinkedHashMap m : mlistAD14 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
				listAD14.addAll(mlistAD14);
			}


		}

		List<LinkedHashMap> listAD15 = new ArrayList();
		for(LinkedHashMap lhm : listAD02){
			List<LinkedHashMap> mlistAD15 = dao.selectTableData(dt,"TSEAIAD15", "prptyGroupName", (String)lhm.get("PRPTYGROUPNAME"));
			if( mlistAD15 == null || mlistAD15.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD15) is empty  prptyGroupName =["+lhm.get("PRPTYGROUPNAME")+"]") ;
			}
			if( mlistAD15 != null ) {
				for( LinkedHashMap m : mlistAD15 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
				listAD15.addAll(mlistAD15);
			}


		}


		List<LinkedHashMap> listFR04 = dao.selectTableData(dt,"TSEAIFR04", "AdptrBzwkGroupName", adapterName);


		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIAD01",listAD01);
		tables.put("TSEAIAD02",listAD02);
		tables.put("TSEAIAD14",listAD14);
		tables.put("TSEAIAD15",listAD15);
		tables.put("TSEAIFR04",listFR04);
		FileWriteUtil.FileWrite(path , adapterName+".txt", tables);


	}

	/**
	 * adapter downloading
	 */
	public void adapterDownLoadingAll(DataSourceType dt, String path, String like)   throws Exception {

		List<LinkedHashMap> listAD01All = dao.selectTableDataLike(dt,"TSEAIAD01", "AdptrBzwkGroupName",like);

		for( LinkedHashMap all : listAD01All ) {
			String adapterName = (String)all.get("ADPTRBZWKGROUPNAME");

			List<LinkedHashMap> listAD01 = dao.selectTableData(dt,"TSEAIAD01", "AdptrBzwkGroupName", adapterName);
			if( listAD01 == null || listAD01.size() == 0) {
				throw new Exception ("adapter data(TSEAIAD01) is empty  adapterName =["+adapterName+"]") ;
			}
			List<LinkedHashMap> listAD02 = dao.selectTableData(dt,"TSEAIAD02", "AdptrBzwkGroupName", adapterName);
			if( listAD02 == null || listAD02.size() == 0) {
				throw new Exception ("adapter data(TSEAIAD02) is empty  adapterName =["+adapterName+"]") ;
			}

			List<LinkedHashMap> listAD14 = dao.selectTableData(dt,"TSEAIAD14", "prptyGroupName", (String) listAD02.get(0).get("PRPTYGROUPNAME"));
			if( listAD14 == null || listAD14.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD14) is empty  prptyGroupName =["+listAD02.get(0).get("PRPTYGROUPNAME")+"]") ;
			}
			if( listAD14 != null ) {
				for( LinkedHashMap m : listAD14 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
			}

			List<LinkedHashMap> listAD15 = dao.selectTableData(dt,"TSEAIAD15", "prptyGroupName", (String)listAD14.get(0).get("PRPTYGROUPNAME"));
			if( listAD15 == null || listAD15.size() == 0) {
				throw new Exception ("adapter propertyGroup data(TSEAIAD15) is empty  prptyGroupName =["+listAD14.get(0).get("PRPTYGROUPNAME")+"]") ;
			}
			if( listAD15 != null ) {
				for( LinkedHashMap m : listAD15 ) {
					m.put("ADPTRBZWKGROUPNAME", adapterName);
				}
			}

			List<LinkedHashMap> listFR04 = dao.selectTableData(dt,"TSEAIFR04", "AdptrBzwkGroupName", adapterName);

			LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
			tables.put("TSEAIAD01",listAD01);
			tables.put("TSEAIAD02",listAD02);
			tables.put("TSEAIAD14",listAD14);
			tables.put("TSEAIAD15",listAD15);
			tables.put("TSEAIFR04",listFR04);
			FileWriteUtil.FileWrite(path , adapterName+".txt", tables);
		}



	}

	/**
	 * layout download list all
	 */
	public void layoutDownLoadingAll(DataSourceType dt, String serviceType)   throws Exception {
		String iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DOWNLOAD_PATH);
		String path = "";
		List elist = new ArrayList();
		List<LinkedHashMap> list =  dao.selectTableDataLike(dt,"TSEAITR07", "LoutName", "%");
		for (int i=0;i<list.size();i++){
			LinkedHashMap lm = list.get(i);
			String loutName = (String)lm.get("LOUTNAME");
			String bzwkDstcd = ((String)lm.get("EAIBZWKDSTCD")).trim();
			path = iomapPath + serviceType + File.separator + bzwkDstcd + File.separator + FileWriteUtil.LAYOUT + File.separator ;
			try{
				layoutDownLoading( dt,  path, loutName);
			}catch(Exception e){

				elist.add(loutName);
				//logger.error(error);
			}
		}
		if(elist.size() > 0){
			StringBuffer sb = new StringBuffer();
			sb.append("layout data is empty  loutName =[");
			for(int i = 0; i< elist.size(); i++){
				sb.append(elist.get(i)+ ", ");
			}
			sb.append("]");
			throw new Exception(sb.toString());
		}
	}
	/**
	 * transform download all
	 */
	public void transformDownLoadingAll(DataSourceType dt, String serviceType) throws Exception {
		String iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DOWNLOAD_PATH);
		String path = "";

		List<LinkedHashMap> list =  dao.selectTableDataLike(dt,"TSEAITR01", "CnvsnName", "%");
		List elist = new ArrayList();
		for (int i=0;i<list.size();i++){
			LinkedHashMap lm = list.get(i);
			String cnvsnName = (String)lm.get("CNVSNNAME");
			String bzwkDstcd = cnvsnName.substring(10,13);
			path = iomapPath + serviceType + File.separator + bzwkDstcd + File.separator + FileWriteUtil.TRANSFORM + File.separator ;
			try{
				transformDownLoading( dt,  path, cnvsnName);
			}catch(Exception e){

				elist.add(cnvsnName);
				//logger.error(error);
			}
		}
		if(elist.size() > 0){
			StringBuffer sb = new StringBuffer();
			sb.append("transform data is empty  cnvsnName =[");
			for(int i = 0; i< elist.size(); i++){
				sb.append(elist.get(i)+ ", ");
			}
			sb.append("]");
			throw new Exception(sb.toString());
		}

	}

	/**
	 * interface download all
	 */
	public void interfaceDownLoadingAll(DataSourceType dt, String serviceType) throws Exception {
		String iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DOWNLOAD_PATH);
		String path = "";
		List elist = new ArrayList();
		List<LinkedHashMap> list =  dao.selectTableDataLike(dt,"TSEAIHE01", "EAISvcName", "%");
		for (int i=0;i<list.size();i++){
			LinkedHashMap lm = list.get(i);
			String eaiSvcName = (String)lm.get("EAISVCNAME");
			String bzwkDstcd = ((String)lm.get("EAIBZWKDSTCD")).trim();
			path = iomapPath + serviceType + File.separator + bzwkDstcd + File.separator + FileWriteUtil.INTERFACE + File.separator ;
			try{
				interfaceDownLoading( dt,  path, eaiSvcName);
			}catch(Exception e){

				elist.add(eaiSvcName);
				//logger.error(error);
			}
		}
		if(elist.size() > 0){
			StringBuffer sb = new StringBuffer();
			sb.append("interface data is empty  eaiSvcName =[");
			for(int i = 0; i< elist.size(); i++){
				sb.append(elist.get(i)+ ", ");
			}
			sb.append("]");
			throw new Exception(sb.toString());
		}
	}

	/**
	 * table loading
	 */
	public void insertTableLoading(DataSourceType dt, String path,String fileName) throws Exception {
		String[] temp = null;
		if(fileName != null){ //취약점소스 수정 2020.08.27
			temp = fileName.split("[.]");
			String tableName = temp[0];

			String[] tables = {tableName};
			HashMap map = parse(path + fileName);
			if(map !=null) {
				ArrayList list = null;
				for (String table : tables){
					list = (ArrayList)map.get(table);
					if(list != null){

						dao.insertTable( dt , table , list);
					}
				}
			}
		}
	}

	/**
	 * table downloading
	 */
	public void tableDownLoading(DataSourceType dt, String path,String tableName) throws Exception {

		List<LinkedHashMap> table = dao.selectTable(dt, tableName, "1", "1");

		if (table == null || table.size() == 0){
			throw new Exception ("table data is empty  tableName =["+tableName+"]") ;
		}

		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put(tableName,table);
		FileWriteUtil.FileWrite(path , tableName+".txt", tables);

	}
	/**
	 * messageKey downloading
	 */
	public void messageKeyDownLoading(DataSourceType dt, String path,String adapterName)   throws Exception {
		List<LinkedHashMap> listFR04 = dao.selectTableData(dt,"TSEAIFR04", "AdptrBzwkGroupName", adapterName);
		LinkedHashMap<String,List> tables= new LinkedHashMap<String,List>();
		tables.put("TSEAIFR04",listFR04);
		FileWriteUtil.FileWrite(path , adapterName+".txt", tables);
	}

	/**
	 * tran block
	 */
	public void tranBlock(DataSourceType dt, String cmd, String type, String value) throws Exception {
		if ("NODE".equals(cmd)){
//    		loaderDao.updateNode(dt,value);
		}else if ("INST".equals(cmd)){
			dao.updateInst(dt,type,value);
		}
	}
	public HashMap parse(String filePath) throws Exception {
		String delimeter = ";";
		HashMap map = new HashMap();
		ArrayList list = null;

		FileReader fr = new FileReader(filePath);
		if(fr == null) {
			return map;
		}
		BufferedReader br = null;
		String lbuff = null;
		String[] header = null;

		try {
			br = new BufferedReader(fr);
			while ((lbuff = br.readLine()) != null) {
				if(lbuff.indexOf(delimeter) < 0) {
					list = new ArrayList();
					map.put(lbuff.toUpperCase(), list);
					if((lbuff = br.readLine()) == null) {
						throw new Exception("File Header parsing Error : "+ filePath);
					}
					header = lbuff.split(delimeter);
					continue;
				}
				if(header == null) continue;
				LinkedHashMap codes = split(header,lbuff, delimeter, header.length);
				list.add(codes);
			}
		}catch(Exception ex) {
			logger.error("parse error", ex);
		}
		finally {
			if(br != null){
				br.close();
			}
		}
		return map;
	}
	private LinkedHashMap split(String[] header, String data, String deli, int size) {
		LinkedHashMap array = new LinkedHashMap();
		String data2 = data + " " +deli;//마지막 에 ";;" 될경우 length 차이가 나서 보정해주는 로직
		String[] s = data2.split(deli);
		for(int i=0; i<s.length-1;i++){
			array.put(header[i], s[i]);
		}
		return array;
	}
	public HashSet<String> getFileInterfaceAdapterList(HashMap map) throws Exception{
		HashSet<String> adapterList = new HashSet<String>();

		String eaiSvcName = "";
		String srcType   = "";
		String tgtType   = "";

		String sndRecvType = "";

		ArrayList he01 = (ArrayList)map.get("TSEAIHE01");
		if (he01 == null || he01.size() == 0){
			throw new Exception("EAI 메시지가 없습니다.");
		}
		HashMap he01row0 = (HashMap)he01.get(0);
		String src = (String)he01row0.get("GSTATSYSADPTRBZWKGROUPNAME");						//기동어댑터명
		srcType    = (String)he01row0.get("SVCMOTIVUSEDSTCD");									//기동인터페이스 유형

		if (StringUtils.isBlank(src)){
			throw new Exception("기동 어댑터가 없습니다.");
		}
		adapterList.add(src);

		ArrayList he02 = (ArrayList)map.get("TSEAIHE02");
		if (he02 == null || he02.size() == 0){
			throw new Exception("EAI 서비스처리정보가 없습니다.");
		}
		HashMap he02row0 = (HashMap)he02.get(0);
		String tgt  = (String)he02row0.get("PSVSYSADPTRBZWKGROUPNAME");						//수동어댑터명
		tgtType     = (String)he02row0.get("PSVINTFACDSTICNAME");							//수동인터페이스 유형
		eaiSvcName  = (String)he02row0.get("EAISVCNAME");									//인터페이스명
		sndRecvType = eaiSvcName.substring(eaiSvcName.length()-2, eaiSvcName.length()-1);	//인터페이스 송수신구분

		//S-A 응답일때 빼고 수동어댑터 체크
		if(srcType.equals("SYNC") && tgtType.equals("ASYN") && sndRecvType.equals("R")){
			;
		}else{
			if(StringUtils.isBlank(tgt)){
				throw new Exception("수동 어댑터가 없습니다.");
			}
			adapterList.add(tgt);
		}
		// A-S > HE01의 인터페이스유형 ASYN이고 HE02의 첫번째 수동인터페이스가 SYNC일 때 -> 수동인터페이스 2개
		if(srcType.equals("ASYN") && tgtType.equals("SYNC")){
			if(he02.size()==1){
				throw new Exception("기동 응답 서비스가 존재하지 않습니다.");
			}
			HashMap he02row1 = (HashMap)he02.get(1);
			tgt = (String)he02row1.get("PSVSYSADPTRBZWKGROUPNAME");
			if(StringUtils.isBlank(tgt)){
				throw new Exception("기동 응답 어댑터가 없습니다.");
			}
			adapterList.add(tgt);
		}
		return adapterList;
	}
	public List<LinkedHashMap> selectTableDataForListValue(DataSourceType dataSourceType, String tableName, String key1, List<String> param1) throws Exception{
		return dao.selectTableDataForListValue( dataSourceType, tableName, key1, param1 );
	}
	public void adptInstValid(DataSourceType dataSourceType, HashMap map) throws Exception{
		boolean ret = true;
		ArrayList he01 = (ArrayList)map.get("TSEAIHE01");
		if (he01 == null || he01.size() == 0){
			ret = false;
			throw new Exception("EAI 메시지가 없습니다.");
		}
		HashMap he01row0 = (HashMap)he01.get(0);
		String eaiSvcName  = (String)he01row0.get("EAISVCNAME");
		String srcType     = (String)he01row0.get("SVCMOTIVUSEDSTCD");
		String srcAdpt	   = (String)he01row0.get("GSTATSYSADPTRBZWKGROUPNAME");						//기동어댑터명

		ArrayList he02 = (ArrayList)map.get("TSEAIHE02");
		if (he02 == null || he02.size() == 0){
			throw new Exception("[EAI서비스코드 : "+eaiSvcName+"] EAI 서비스처리정보가 없습니다.");
		}
		HashMap he02row0 = (HashMap)he02.get(0);
		String tgtAdpt   = (String)he02row0.get("PSVSYSADPTRBZWKGROUPNAME");						//수동어댑터명
		String tgtType   = (String)he02row0.get("PSVINTFACDSTICNAME");

		String sndRecvType = eaiSvcName.substring(eaiSvcName.length()-2, eaiSvcName.length()-1);	//인터페이스 송수신구분


		List<LinkedHashMap> ouAdptInstList = dao.selectTableData(dataSourceType, "TSEAIAD02", "ADPTRBZWKGROUPNAME", tgtAdpt);
		//outBound 어댑터 정보가 없고 그룹명만 있을 때 ____ 비교 X
		if(ouAdptInstList.size()==0){
			return ;
		}

		//기동어댑터와 관계없이 수동어댑터 바인딩된 인스턴스가 ALL일때 우선적으로 PASS (A_S 패턴 포함 - 처리순서1인 어댑터로 비교)
		if("ALL".equals(ouAdptInstList.get(0).get("EAISEVRINSTNCNAME"))){
			return ;
		}

		List<LinkedHashMap> inAdptInstList = dao.selectTableData(dataSourceType, "TSEAIAD02", "ADPTRBZWKGROUPNAME", srcAdpt);
		//inBound 어댑터 정보가 없고 그룹명만 있을 때 ____ 비교 X
		if(inAdptInstList.size()==0){
			return ;
		}
		List<LinkedHashMap> ouAdptInstList2 = new ArrayList<>();

		//S_A 패턴 응답 ___ 비교 X
		if(srcType.equals("SYNC") && tgtType.equals("ASYN") && sndRecvType.equals("R")){
			return ;
		}
		//A_S 패턴
		if(srcType.equals("ASYN") && tgtType.equals("SYNC")){
			if(he02.size()==1){
				throw new Exception("[EAI서비스코드 : "+eaiSvcName+"] 기동 응답 서비스가 존재하지 않습니다.");
			}
			HashMap he02row1 = (HashMap)he02.get(1);
			tgtAdpt = (String)he02row1.get("PSVSYSADPTRBZWKGROUPNAME");
			ouAdptInstList2 = dao.selectTableData(dataSourceType, "TSEAIAD02", "ADPTRBZWKGROUPNAME", tgtAdpt);
		}
		/**
		 * 아래는 SNA 체크임 우체국에서는 안쓰임 시작
		 */
		/*
		//IN 어댑터 List의 ADPTRCD는 다 같음.
		//String adptrName = (String)inAdptInstList.get(0).get("ADPTRBZWKNAME");
		String adptrGrpName = (String)inAdptInstList.get(0).get("ADPTRBZWKGROUPNAME");
		//IN 어댑터가 SNA일때
		boolean flag = false;
		if(adptrGrpName.indexOf("SNA")>=0){
			inAdptInstList.clear();
			List<LinkedHashMap> snaApList = dao.selectSnaAdpApList(dataSourceType, adptrGrpName);
			String svcApCd = eaiSvcName.substring(0,3);	//서비스코드 앞 3자리
			for(LinkedHashMap m : snaApList){
				String apList = (String)m.get("PRPTY2VAL");
				int chk = apList.indexOf(svcApCd);
				if(chk>=0){
					inAdptInstList.add(m);
					flag = true;
				}
			}
			if(!flag){
				ret = false;
				throw new Exception("[EAI서비스코드 : "+eaiSvcName+"] AP코드("+svcApCd+")가 SNA어댑터["+adptrGrpName+"]에 존재하지 않습니다");
			}
		}
		//in out 불일치
		int cnt = inAdptInstList.size();
		String srcAdptName = "";
		String tgtAdptName = "";
		for(HashMap om : ouAdptInstList){
			String ouInst = (String)om.get("EAISEVRINSTNCNAME");
			tgtAdptName = (String)om.get("ADPTRBZWKGROUPNAME");
			if("ALL".equals(ouInst)){
				cnt=0;
				break;
			}
			for(HashMap im : inAdptInstList){
				String inInst =(String)im.get("EAISEVRINSTNCNAME");
				srcAdptName = (String)im.get("ADPTRBZWKGROUPNAME");
				if(ouInst.equals(inInst)){
					cnt--;
					continue;
				}
			}
		}
		if(cnt>0){
			ret = false;
			throw new Exception("[EAI서비스코드 : "+eaiSvcName+"] 기동어댑터와 수동어댑터의 인스턴스가 일치하지 않습니다 [기동 : "+srcAdptName+" / 수동 : "+tgtAdptName+"]");
		}
		if(ouAdptInstList2.size()>0){	//A-S 패턴 수동인터페이스 어댑터2 번째꺼
			int cnt2 = inAdptInstList.size();
			for(HashMap om : ouAdptInstList2){
				String ouInst = (String)om.get("EAISEVRINSTNCNAME");
				tgtAdptName = (String)om.get("ADPTRBZWKGROUPNAME");
				if("ALL".equals(ouInst)){
					cnt2=0;
					break;
				}
				for(HashMap im : inAdptInstList){
					String inInst =(String)im.get("EAISEVRINSTNCNAME");
					srcAdptName = (String)im.get("ADPTRBZWKGROUPNAME");
					if(ouInst.equals(inInst)){
						cnt2--;
						continue;
					}
				}
			}
			if(cnt2>0){
				ret = false;
				throw new Exception("[EAI서비스코드 : "+eaiSvcName+"] 기동어댑터와 수동어댑터의 인스턴스가 일치하지 않습니다 [기동 : "+srcAdptName+" / 수동 : "+tgtAdptName+"]");
			}
		}
		*/
		/**
		 * 아래는 SNA 체크임 우체국에서는 안쓰임 종료
		 */
	}
	public void adapterGroupValid(DataSourceType dt, HashMap map, String table) throws Exception{

		if(map!=null){
			if("TSEAIFR04".equals(table)){
				ArrayList list = (ArrayList)map.get(table);
				if(list != null){
					HashMap hm = (HashMap)list.get(0);
					String adapterGroupName=(String)hm.get("ADPTRBZWKGROUPNAME");
					List adptList = dao.selectTableData(dt, "TSEAIAD01", "ADPTRBZWKGROUPNAME", adapterGroupName);
					if(adptList.size()==0){
						String ioDstcd = (String)hm.get("IODSTCD");
						throw new Exception("메시지 키 관리 [어댑터명 : "+adapterGroupName+" / 기능구분 : "+ioDstcd+"] 에 대한 어댑터가 해당서버에 존재하지 않습니다.");
					}
				}
			}else if("TSEAIHE03".equals(table) || "TSEAIHE04".equals(table)){
				ArrayList list = (ArrayList)map.get(table);
				if(list != null){
					HashMap hm = (HashMap)list.get(0);
					String adapterGroupName=(String)hm.get("PSVSYSADPTRBZWKGROUPNAME");
					List adptList = dao.selectTableData(dt, "TSEAIAD01", "ADPTRBZWKGROUPNAME", adapterGroupName);
					if(adptList.size()==0){
						String extnlInstiIdfiName=(String)hm.get("EXTNLINSTIIDNFINAME");
						String svcPrcssNo = (String)hm.get("SVCPRCSSNO");
						throw new Exception("B2B or C2R 기관 정보 관리 [기관코드 : "+extnlInstiIdfiName+" / 서비스처리순서 : "+svcPrcssNo+"] 에 대한 수동 어댑터가 해당서버에 존재하지 않습니다. ["+adapterGroupName+"]");
					}
				}
			}
		}
	}

	public void makeDataFiles(DataSourceType dt, String downloadPath,
							  HashMap<String, ArrayList<HashMap<String, String>>> listMap) throws Exception {

		// 1. interface 데이터 다운로드
		if (listMap.get(FileWriteUtil.INTERFACE) != null && listMap.get(FileWriteUtil.INTERFACE).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.INTERFACE)) {
				String path = downloadPath + File.separator + data.get("bizCode") + File.separator
						+ FileWriteUtil.INTERFACE + File.separator;
				interfaceDownLoading(dt, path, StringUtils.removeEnd(data.get("programNm"), ".txt"));
			}
		}

		// 2. Layout 데이터 생성
		if (listMap.get(FileWriteUtil.LAYOUT) != null && listMap.get(FileWriteUtil.LAYOUT).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.LAYOUT)) {
				String path = downloadPath + File.separator + data.get("bizCode") + File.separator
						+ FileWriteUtil.LAYOUT + File.separator;
				layoutDownLoading(dt, path, StringUtils.removeEnd(data.get("programNm"), ".txt"));
			}
		}

		// 3. LayoutMapping 데이터 생성
		if (listMap.get(FileWriteUtil.TRANSFORM) != null && listMap.get(FileWriteUtil.TRANSFORM).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.TRANSFORM)) {
				String path = downloadPath + File.separator + data.get("bizCode") + File.separator
						+ FileWriteUtil.TRANSFORM + File.separator;
				transformDownLoading(dt, path, StringUtils.removeEnd(data.get("programNm"), ".txt"));
			}
		}

		// 4. Adapter 데이터 생성
		if (listMap.get(FileWriteUtil.ADAPTER) != null && listMap.get(FileWriteUtil.ADAPTER).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.ADAPTER)) {
				String path = downloadPath + File.separator + data.get("bizCode") + File.separator
						+ FileWriteUtil.ADAPTER + File.separator;
				adapterDownLoading(dt, path, StringUtils.removeEnd(data.get("programNm"), ".txt"));
			}
		}
	}

	public void deployDataToTargetSystem(String url, String downloadPath,
										 HashMap<String, ArrayList<HashMap<String, String>>> listMap, String serviceType) throws Exception {

		// 1. interface 배포
		if (listMap.get(FileWriteUtil.INTERFACE) != null && listMap.get(FileWriteUtil.INTERFACE).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.INTERFACE)) {
				String filePath = downloadPath + data.get("bizCode") + File.separator + FileWriteUtil.INTERFACE
						+ File.separator + data.get("programNm");
				uploadDeployFile(url, filePath, FileWriteUtil.INTERFACE, serviceType, data.get("bizCode"));
			}
		}

		// 2. layout 배포
		if (listMap.get(FileWriteUtil.LAYOUT) != null && listMap.get(FileWriteUtil.LAYOUT).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.LAYOUT)) {
				String filePath = downloadPath + data.get("bizCode") + File.separator + FileWriteUtil.LAYOUT
						+ File.separator + data.get("programNm");
				uploadDeployFile(url, filePath, FileWriteUtil.LAYOUT, serviceType, data.get("bizCode"));
			}
		}

		// 3. LayoutMapping 배포
		if (listMap.get(FileWriteUtil.TRANSFORM) != null && listMap.get(FileWriteUtil.TRANSFORM).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.TRANSFORM)) {
				String filePath = downloadPath + data.get("bizCode") + File.separator + FileWriteUtil.TRANSFORM
						+ File.separator + data.get("programNm");
				uploadDeployFile(url, filePath, FileWriteUtil.TRANSFORM, serviceType, data.get("bizCode"));
			}
		}

		// 4. Adapter 배포
		if (listMap.get(FileWriteUtil.ADAPTER) != null && listMap.get(FileWriteUtil.ADAPTER).size() > 0) {
			for (HashMap<String, String> data : listMap.get(FileWriteUtil.ADAPTER)) {
				String filePath = downloadPath + data.get("bizCode") + File.separator + FileWriteUtil.ADAPTER
						+ File.separator + data.get("programNm");
				uploadDeployFile(url, filePath, FileWriteUtil.ADAPTER, serviceType, data.get("bizCode"));
			}
		}
	}

	public void uploadDeployFile(String url, String localFile, String cmd, String serviceType, String bzwkDstcd)
			throws Exception {
		File file = new File(localFile);
		if (file == null || file.isDirectory()) {
			throw new Exception("No file found" + localFile);
		}

		PostMethod filePost = new PostMethod(url);
		HttpClient client = new HttpClient();
		String encoding = "UTF-8";

		try {
			Part[] parts = new Part[5];
			parts[0] = new StringPart("cmd", cmd, encoding);
			parts[1] = new StringPart("control", "file-upload", encoding);
			parts[2] = new StringPart("serviceType", serviceType, encoding);
			parts[3] = new StringPart("bzwkDstcd", bzwkDstcd, encoding);
			parts[4] = new FilePart("file", file, "application/octet-stream", encoding);

			filePost.setRequestEntity(new MultipartRequestEntity(parts, filePost.getParams()));

			client.getHttpConnectionManager().getParams().setConnectionTimeout(5000);

			int status = client.executeMethod(filePost);
			if (status == HttpStatus.SC_OK) {
				logger.info("Uploaded successfully-" + localFile);
			} else {
				throw new Exception(String.format("Upload failed, HttpStatus=%d, file=%s", status, localFile));
			}
		} catch (Exception e) {
			logger.error("Upload faild-" + localFile);
			logger.error(e.getMessage());
			throw e;
		} finally {
			filePost.releaseConnection();
		}
	}

	/**
	 * 룰정보 등록 및 메모리 적재 요청
	 * Source 시스템에서 사용
	 */
	public void scheduleDeployDataApply(String url, String userId, String userIp, String serviceType, String cmTitle, String cmDate,
										String cmTime, String items) throws Exception {
		PostMethod post = new PostMethod(url);
		HttpClient client = new HttpClient();
		String encoding = "UTF-8";

		try {
			post.setParameter("cmd", "schedule");
			post.setParameter("control", "upload");
			post.setParameter("userId", userId);
			post.setParameter("userIp", userIp);
			post.setParameter("serviceType", serviceType);
			post.setParameter("cmTitle", URLEncoder.encode(cmTitle, encoding));
			post.setParameter("cmDate", cmDate);
			post.setParameter("cmTime", cmTime);
			post.setParameter("items", items);

			client.getHttpConnectionManager().getParams().setConnectionTimeout(5000);

			int status = client.executeMethod(post);
			if (status == HttpStatus.SC_OK) {
				logger.info("Apply Uploaded Data successfully");
			} else {
				throw new Exception("Apply Uploaded Data failed= Check to target System");
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw e;
		} finally {
			post.releaseConnection();
		}
	}

	/**
	 * 룰정보 등록 및 메모리 적재 작업 수행
	 * Target 시스템에서 사용
	 */
	public boolean ruleDataSaveAndLoading(RuleDeployJobVo jobVo) throws Exception {
		if (jobVo == null || jobVo.getItemList() == null || jobVo.getItemList().size() == 0) {
			throw new Exception("No have rule datas");
		}

		if (!DataSourceTypeManager.isDynamicByName(jobVo.getServiceType())) {
			throw new Exception("Undefined service type. Received service type=" + jobVo.getServiceType());
		}

		String uploadPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_PATH);
		uploadPath = StringUtils.removeEnd(uploadPath, File.separator) + File.separator + jobVo.getServiceType()
				+ File.separator;
		String savePath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_AFTER_UPLOAD_PATH);

		DataSourceType dt = DataSourceTypeManager.getDataSourceType(jobVo.getServiceType());
		if (dt != null) {
			DataSourceContextHolder.setDataSourceType(dt);
		}

		for (RuleDeployJobItemVo itemVo : jobVo.getItemList()) {
			logger.debug("itemVo=" + itemVo.toString());
			HashMap result = null;
			String path = uploadPath + itemVo.getBizCode() + File.separator + itemVo.getRuleType() + File.separator;
			if (FileWriteUtil.INTERFACE.equals(itemVo.getRuleType())) {
				insertInterfaceLoading(dt, path, itemVo.getFileName());

				// 1. eaimessage reload(HE01,HE02,FR01,MS02)
				result = syncResult(new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand"),
						itemVo.getFileName());
				if (((String) result.get("status")).equals("error")) {
					throw new Exception(result.toString());
				}

				// 2. 필드추출 정보 reload
				result = syncResultForBizKey(new CommonCommand("com.eactive.eai.agent.bizkey.ReloadBizKeyCommand"),
						itemVo.getFileName(), "TR");
				if (((String) result.get("status")).equals("error")) {
					throw new Exception(result.toString());
				}

				result = syncResultForBizKey(new CommonCommand("com.eactive.eai.agent.bizkey.ReloadBizKeyCommand"),
						itemVo.getFileName(), "AK");
				if (((String) result.get("status")).equals("error")) {
					throw new Exception(result.toString());
				}

				// 3. 내부표준message reload
				// 내부표준전문 키 추출
				HashMap map = parse(path + itemVo.getFileName());
				ArrayList list = (ArrayList) map.get("TSEAIHS04");
				if (list != null && list.size() > 0) {
					HashMap row = (HashMap) list.get(0);
					String bzwkKey = row.get("BZWKSVCKEYNAME") + ".txt";
					result = syncResult(new CommonCommand("com.ext.eai.agent.stdmessage.ReloadSTDMessageCommand"),
							bzwkKey);
				}
			} else if (FileWriteUtil.LAYOUT.equals(itemVo.getRuleType())) {
				insertLayoutLoading(dt, path, itemVo.getFileName());
				result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadLayoutCommand"),
						itemVo.getFileName());
			} else if (FileWriteUtil.TRANSFORM.equals(itemVo.getRuleType())) {
				insertTransformLoading(dt, path, itemVo.getFileName());
				result = syncResult(new CommonCommand("com.eactive.eai.agent.transformer.ReloadTransformCommand"),
						itemVo.getFileName());
			} else if (FileWriteUtil.ADAPTER.equals(itemVo.getRuleType())) {
				insertAdapterLoading(dt, path, itemVo.getFileName());

				// 1. adapter properties reload
				HashMap map = parse(path + itemVo.getFileName());
				ArrayList list = (ArrayList) map.get("TSEAIAD14");
				if (list != null) {
					for (int i = 0; i < list.size(); i++) {
						HashMap row = (HashMap) list.get(i);
						String prptyGroupName = row.get("PRPTYGROUPNAME") + ".txt";
						result = syncResult(
								new CommonCommand("com.eactive.eai.agent.adapter.ReloadAdapterPropGroupCommand"),
								prptyGroupName);
					}
				}

				// 2. adapter reload
				result = syncResult(new CommonCommand("com.eactive.eai.agent.adapter.ReloadAdapterGroupCommand"),
						itemVo.getFileName());

				// 3. message key reload
				result = syncResultForVector(
						new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyListCommand"),
						itemVo.getFileName());
			}

			if (result == null || ("error").equals((String) result.get("status"))) {
				throw new Exception(result.toString());
			} else {
				String today = DateUtil.getDateTime("yyyy-MM-dd");
				String newPath = savePath + today + File.separator + jobVo.getServiceType() + File.separator
						+ itemVo.getBizCode() + File.separator + itemVo.getRuleType() + File.separator;
				try {
					Boolean isMoved = FileUtils.moveFile(path, newPath, itemVo.getFileName(), itemVo.getFileName());
					if (isMoved) {
						logger.info(itemVo.getFileName() + " is moved to " + newPath);
					} else {
						logger.info(itemVo.getFileName() + " is moved NOT to " + newPath);
					}
				} catch (Exception e) {
					logger.info("Failed to move File");
				}
			}
		}

		return true;
	}

	public HashMap syncResult(Command command ,String fileName ) throws Exception {
		//layout 동기화 service 에는 transaction 때문에 문제의 소지가 있음
		HashMap receive =new HashMap();
		String[] name = fileName.split("\\.");
		if (name.length > 0 &&  name[0] != null){
			command.setArgs(name[0]);
			receive = agentUtilService.broadcast(command);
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

	public HashMap syncResultForBizKey(Command command, String fileName, String cls ) throws Exception {
		HashMap receive =new HashMap();
		String[] name = fileName.split("\\.");
		if (name.length > 0 &&  name[0] != null){
			command.setArgs(name[0] + "," + cls);
			receive = agentUtilService.broadcast(command);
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

	public HashMap syncResultForVector(Command command, String fileName) throws Exception {
		HashMap receive = new HashMap();
		String[] name = fileName.split("\\.");
		if (name.length > 0 && name[0] != null) {
			Vector vector = new Vector();
			vector.add(name[0]);
			command.setArgs(vector);
			receive = agentUtilService.broadcast(command);
		}

		String status = "success";
		for (Object o : receive.keySet()) {
			String key = (String) o;
			if (receive.get(key) == null || !"success".equals(receive.get(key))) {
				status = "error";
				break;
			}
		}
		HashMap result = new HashMap();
		result.put("status", status);
		result.put("message", receive.toString());

		if (logger.isInfoEnabled()) {
			logger.info(this.getClass().toString() + "] command = " + command.getClass().toString() + " fileName="
					+ fileName + " status = " + status + " message = " + receive.toString());
		}

		return result;
	}
	 /**
		 * 
		 * @param dt
		 * @param targetPath
		 * @param serviceType
		 * @param node
		 * @return
	     * @throws IOException 
		 */
		public HashMap<String, Object> parseEaiXmlToTxt(DataSourceType dt, String targetPath, Element element) throws Exception
		{
			
			HashMap<String, Object> rsltMap = new HashMap<String, Object>();
			
	    	//String iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DOWNLOAD_PATH);
	    	String iomapPath = monitoringContext.getStringProperty(MonitoringContext.IOMAP_UPLOAD_PATH);
	    	String subPathT = FileWriteUtil.TRANSFORM + File.separator;
	    	String interPathT = FileWriteUtil.INTERFACE + File.separator;
	        String pathT = iomapPath + subPathT ;
	        String pathT_1 = iomapPath + interPathT ;
	        
	        //String b2BOrgGroups = monitoringContext.getStringProperty(MonitoringContext.IOMAP_EIMS_B2BORGGGROUP_CODES);//iomap.eims.B2BOrgGroup.codes
	        //String MDH_BizwkCd = monitoringContext.getStringProperty(MonitoringContext.IOMAP_EIMS_ADAPTER_MDH_BIZWKCD);//iomap.eims.B2BOrgGroup.codes
	        
	        boolean isStandardYn = false;  //표준전문 여부
	        
	        
	        
	        
	    	/**
	    	 * 	TSEAIHE01 변환
	    	 *	EAISVCNAME;EAIBZWKDSTCD;SVCHMSEONOT;SVCMOTIVUSEDSTCD;SVCPRCESDSTICNAME;FLOWCTRLROUTNAME;INTGRADSTICNAME;SVCBFCLMNLOGYN;GSTATSYSADPTRBZWKGROUPNAME;SEVRLOGLVELNO;SVCLOGLVELNO;ERREAISVCNAME;DMNDERRCHNGIDNAME;DMNDERRFLDNAME;RSPNSERRCHNGIDNAME;RSPNSERRFLDNAME;EAISVCDESC;SIMYN;CREATEBY;UPDATEBY;DEVUSERID;BANKUSERID;CREATEON;UPDATEON;REQCHGR;REQCHGRTLNO;RESCHGR;RESCHGRTLNO;
	    	 * CBSFR0005624S1;OPB;0;ASYN;SINGLE;BASEFC;ONLINE;1;_OPB_IN_WBT_AsS{CBS};0;3;;;;;;오픈뱅킹 이용기관 계좌실명조회;N;admin;admin;;;20200116111918;20200116131941;;;;;
	    	 * TSEAIHE02	변환
	    	 * EAISVCNAME;SVCPRCSSNO;PSVINTFACDSTICNAME;PSVSYSBZWKDSTCD;PSVSYSIDNAME;PSVSYSSVCDSTICNAME;PSVSYSADPTRBZWKGROUPNAME;FLOVRYN;CHNGEONOT;CHNGMSGIDNAME;BASCRSPNSMSGCMPRCTNT;BASCRSPNSCHNGEONOT;BASCRSPNSCHNGMSGIDNAME;ERRRSPNSMSGCMPRCTNT;ERRRSPNSCHNGEONOT;ERRRSPNSCHNGMSGIDNAME;NEXTSVCPRCSSNO;OUTBNDROUTNAME;TOUTVAL;CMPENSVCPRCSSDSTICNAME;SUPPLDELYN;HDRCTRLDSTCD;HDRREFCLSNAME;RESTOPTION;
	    	 * CBSFR0005624S1;1;SYNC;OPB;EAIDOM; ;_OPB_OU_RST_SyC{KFTC};0;1;TRANSFORM_OPBK_CBSFR0005624S1_REQ; ;1;TRANSFORM_OPBK_CBSFR0005624S1_RES; ;0; ;1;RESTOUT;45; ;0;01; ;{"type":"simpleRequest","extraPath":"v2.0/account/balance/acnt_num","method":"post"};
	    	 * CBSFR0005624S1;2;ASYN;OPB;EAIDOM;;_OPB_OU_WBT_AsC{CBS};0;0;TRANSFORM_OPBK_CBSFR0005624S1_REQ;;0;TRANSFORM_OPBK_CBSFR0005624S1_RES;;0;;;WEBTOUT;45;;0;01;;;
	    	 */
	    	
	    	StringBuffer outSb01 = new StringBuffer(); //출력할 string buffer
	    	outSb01.append("TSEAIHE01\n");
	    	outSb01.append("EAISVCNAME;EAIBZWKDSTCD;SVCHMSEONOT;SVCMOTIVUSEDSTCD;SVCPRCESDSTICNAME;FLOWCTRLROUTNAME;INTGRADSTICNAME;SVCBFCLMNLOGYN;GSTATSYSADPTRBZWKGROUPNAME;SEVRLOGLVELNO;SVCLOGLVELNO;ERREAISVCNAME;DMNDERRCHNGIDNAME;DMNDERRFLDNAME;RSPNSERRCHNGIDNAME;RSPNSERRFLDNAME;EAISVCDESC;SIMYN;CREATEBY;UPDATEBY;DEVUSERID;BANKUSERID;CREATEON;UPDATEON;REQCHGR;REQCHGRTLNO;RESCHGR;RESCHGRTLNO;");
	    	outSb01.append("\n");
	    	
	    	StringBuffer outSb02 = new StringBuffer(); //출력할 string buffer
	    	outSb02.append("TSEAIHE02\n");
	    	outSb02.append("EAISVCNAME;SVCPRCSSNO;PSVINTFACDSTICNAME;PSVSYSBZWKDSTCD;PSVSYSIDNAME;PSVSYSSVCDSTICNAME;PSVSYSADPTRBZWKGROUPNAME;FLOVRYN;CHNGEONOT;CHNGMSGIDNAME;BASCRSPNSMSGCMPRCTNT;BASCRSPNSCHNGEONOT;BASCRSPNSCHNGMSGIDNAME;ERRRSPNSMSGCMPRCTNT;ERRRSPNSCHNGEONOT;ERRRSPNSCHNGMSGIDNAME;NEXTSVCPRCSSNO;OUTBNDROUTNAME;TOUTVAL;CMPENSVCPRCSSDSTICNAME;SUPPLDELYN;HDRCTRLDSTCD;HDRREFCLSNAME;RESTOPTION;");
	    	outSb02.append("\n");

	    	/**************************************************
			 * 비표준 전문 테이블 20210427
			 **************************************************/
			StringBuffer hs04 = new StringBuffer();
			StringBuffer hs05 = new StringBuffer();

			
	    	/****************************************
	    	 * TSEAITR07 변환
			 * LOUTNAME;LOUTPTRNNAME;LOUTDESC;LASTAMNDHMS;EAIBZWKDSTCD;UAPPLNAME;SYSINTFACNAME;CREATEBY;UPDATEBY;
			 * EAI_OPBNK0001_APIR;BYTES;EAI_OPBNK0001_APIR;2019102214205100;EAI;;;admin;admin;  
	    	 */
	    	// [수정 2025-12-27] jdom2 마이그레이션 - Element.getAttributeValue 사용
	    	String interfaceId = element.getAttributeValue("id");				 //jdom2 Element
	    	String interfaceName = element.getAttributeValue("name"); 	//
	    	
	    	String sendReceiveGb = "S";
	    	//String loutName = "EAI_OPBNK"+interfaceId.substring(8)+"_API"+sendReceiveGb; //CBSFR0005608
	    	//String loutName = "EAI_OPBNK"+interfaceId.substring(8)+"_API"+sendReceiveGb;
	    	
	    	String interfaceId_sub = interfaceId.substring(0, 3);
	    	
	    	StringBuffer outSb07AS = new StringBuffer(); //출력할 string buffer
			outSb07AS.append("TSEAITR07\n");
	    	outSb07AS.append("LOUTNAME;LOUTPTRNNAME;LOUTDESC;LASTAMNDHMS;EAIBZWKDSTCD;UAPPLNAME;SYSINTFACNAME;CREATEBY;UPDATEBY;");
	    	outSb07AS.append("\n");
	    	outSb07AS.append("@loutNameAS@").append(";");
	    	outSb07AS.append("@dataTypeAS@;");//BYTES
	    	outSb07AS.append("@loutNameAS@").append(";");
	    	outSb07AS.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;"
//	    	outSb07AS.append("EAI;;;admin;admin;");
	    	outSb07AS.append("@interfaceId_sub@").append(";");
	    	outSb07AS.append(";;@userId@;@userId@;");
			outSb07AS.append("\n");
			
	    	StringBuffer outSb07KS = new StringBuffer(); //출력할 string buffer
	    	outSb07KS.append("TSEAITR07\n");
	    	outSb07KS.append("LOUTNAME;LOUTPTRNNAME;LOUTDESC;LASTAMNDHMS;EAIBZWKDSTCD;UAPPLNAME;SYSINTFACNAME;CREATEBY;UPDATEBY;");
	    	outSb07KS.append("\n");
	    	outSb07KS.append("@loutNameKS@").append(";");
	    	outSb07KS.append("@dataTypeKS@;"); //UJSON
	    	outSb07KS.append("@loutNameKS@").append(";");
	    	outSb07KS.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;"
	    	outSb07KS.append("@interfaceId_sub@").append(";");    	
	    	outSb07KS.append(";;@userId@;@userId@;");
			outSb07KS.append("\n");
			
			StringBuffer outSb07KR = new StringBuffer(); //출력할 string buffer
	    	outSb07KR.append("TSEAITR07\n");
	    	outSb07KR.append("LOUTNAME;LOUTPTRNNAME;LOUTDESC;LASTAMNDHMS;EAIBZWKDSTCD;UAPPLNAME;SYSINTFACNAME;CREATEBY;UPDATEBY;");
	    	outSb07KR.append("\n");
	    	outSb07KR.append("@loutNameKR@").append(";");
	    	outSb07KR.append("@dataTypeKR@;"); //UJSON
	    	outSb07KR.append("@loutNameKR@").append(";");
	    	outSb07KR.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;"    
	    	outSb07KR.append("@interfaceId_sub@").append(";");
	    	outSb07KR.append(";;@userId@;@userId@;");    	
			outSb07KR.append("\n");
			
			StringBuffer outSb07AR = new StringBuffer(); //출력할 string buffer
	    	outSb07AR.append("TSEAITR07\n");
	    	outSb07AR.append("LOUTNAME;LOUTPTRNNAME;LOUTDESC;LASTAMNDHMS;EAIBZWKDSTCD;UAPPLNAME;SYSINTFACNAME;CREATEBY;UPDATEBY;");
	    	outSb07AR.append("\n");
	    	outSb07AR.append("@loutNameAR@").append(";");
	    	outSb07AR.append("@dataTypeAR@;"); //BYTES
	    	outSb07AR.append("@loutNameAR@").append(";");
	    	outSb07AR.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;" 
	    	outSb07AR.append("@interfaceId_sub@").append(";");
	    	outSb07AR.append(";;@userId@;@userId@;");
			outSb07AR.append("\n");

			
			/***** 매핑 strigbuffer *******************/
			StringBuffer outSbTR01S = new StringBuffer(); //출력할 string buffer
	    	outSbTR01S.append("TSEAITR01\n");
	    	outSbTR01S.append("CNVSNNAME;CNVSNDESC;LASTAMNDHMS;CREATEBY;UPDATEBY;");
	    	outSbTR01S.append("\n");
	    	outSbTR01S.append("@loutNameTR01S@").append(";");
	    	outSbTR01S.append(interfaceName).append(";");
	    	outSbTR01S.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;"    	
	    	outSbTR01S.append("@userId@;@userId@;");
			outSbTR01S.append("\n");
			
			StringBuffer outSbTR02S = new StringBuffer(); //출력할 string buffer
	    	outSbTR02S.append("TSEAITR02\n");
	    	outSbTR02S.append("CNVSNNAME;LOUTNAME;SOURCRSULTDSTCD;");
	    	outSbTR02S.append("\n");
	    	outSbTR02S.append("@loutNameTR01S@").append(";");
	    	outSbTR02S.append("@loutNameAS@").append(";");    	
	    	outSbTR02S.append("SRC_LAYOUT;");
			outSbTR02S.append("\n");
			outSbTR02S.append("@loutNameTR01S@").append(";");
	    	outSbTR02S.append("@loutNameKS@").append(";");    	
	    	outSbTR02S.append("TGT_LAYOUT;");
			outSbTR02S.append("\n");
			
			StringBuffer outSbTR03S = new StringBuffer(); //출력할 string buffer
	    	outSbTR03S.append("TSEAITR03\n");
	    	outSbTR03S.append("CNVSNNAME;CNVSNRSULTITEMPATHNAME;CNVSNCMDNAME;CNVSNITEMBASCVAL;CNVSNITEMSERNO;");  	
	    	
	    	StringBuffer outSbTR01R = new StringBuffer(); //출력할 string buffer
	    	outSbTR01R.append("TSEAITR01\n");
	    	outSbTR01R.append("CNVSNNAME;CNVSNDESC;LASTAMNDHMS;CREATEBY;UPDATEBY;");
	    	outSbTR01R.append("\n");
	    	outSbTR01R.append("@loutNameTR01R@").append(";");
	    	outSbTR01R.append(interfaceName).append(";");
	    	outSbTR01R.append(DateUtil.getDateTimeMilliSecound()).append(";"); //"20191022 142051 00;"    	
	    	outSbTR01R.append("@userId@;@userId@;");
			outSbTR01R.append("\n");
			
			StringBuffer outSbTR02R = new StringBuffer(); //출력할 string buffer		
	    	outSbTR02R.append("TSEAITR02\n");
	    	outSbTR02R.append("CNVSNNAME;LOUTNAME;SOURCRSULTDSTCD;");
	    	outSbTR02R.append("\n");
	    	outSbTR02R.append("@loutNameTR01R@").append(";");
	    	outSbTR02R.append("@loutNameAR@").append(";");    	
	    	outSbTR02R.append("TGT_LAYOUT;");
			outSbTR02R.append("\n");
			outSbTR02R.append("@loutNameTR01R@").append(";");
	    	outSbTR02R.append("@loutNameKR@").append(";");    	
	    	outSbTR02R.append("SRC_LAYOUT;");
			outSbTR02R.append("\n");
			
			StringBuffer outSbTR03R = new StringBuffer(); //출력할 string buffer
	    	outSbTR03R.append("TSEAITR03\n");
	    	outSbTR03R.append("CNVSNNAME;CNVSNRSULTITEMPATHNAME;CNVSNCMDNAME;CNVSNITEMBASCVAL;CNVSNITEMSERNO;");   	
	    	
	    	StringBuffer outSbKS = new StringBuffer(); //출력할 string buffer   S:요청
	    	StringBuffer outSbKR = new StringBuffer(); //출력할 string buffer    R:응답
	    	StringBuffer outSbAS = new StringBuffer(); //출력할 string buffer   S:요청
	    	StringBuffer outSbAR = new StringBuffer(); //출력할 string buffer    R:응답
	    	
	    	
	    	String loutNameAS = "";
	    	String loutNameAR = "";
	    	String loutNameKS = "";
	    	String loutNameKR = "";
	    	String loutNameTR01S = "";
	    	String loutNameTR01R = "";
	    	String interfaceS = "";
	    	String interfaceR = "";
//	    	String interface_sys_cdSR = "";
	    	
	    	String tb_ob_dscd = "";//당타발 구분
			
	    	//json/flat 구분
	    	String dataTypeSrc = "BYTES";
	    	String dataTypeTgt = "UJSON";
	    	String srcDatType = "";
	    	String tgtDatType = "";
	    	
	    	String charEncodingSrc ="";
	    	String charEncodingTgt ="";
			
	    	String source_in_gridnm = "";		//input   grid_cnt_nm
	    	String source_out_gridnm = "";	//output grid_cnt_nm
	    	
	    	String source_sys_cd    = "";
			String target_sys_cd     = "";
			String user_id = "";
			String mappedBzwkCd = ""; //업무구분코드
			
			String frot_bzwr_cd_sub = ""; //attribute frot_bzwr_cd mapping
			
	    	String decrypt_ency = "";		//damoecrypt 암호화실명번호 eng_nm
	    	String encrypt_ency = "";		//damoencrypt 암호화실명번호 eng_nm
	    	HashMap<String,Vector<String>> mappingOptionItemReq = new HashMap<String,Vector<String>>(); //매핑제외항목 REQ Mapping
	    	mappingOptionItemReq.put(_EXCLUDE , new Vector<String>());
	    	HashMap<String,Vector<String>> mappingOptionItemRes = new HashMap<String,Vector<String>>(); //매핑제외항목 RES Mapping
	    	mappingOptionItemRes.put(_EXCLUDE , new Vector<String>());
	    	
	    	//HashMap<String,ArrayList<String>> headerFields = new HashMap<String,ArrayList<String>>(); //Header여부 Y인 필드
	    	
	    	HashMap<String,HashMap<String,String>> itemAttrSourceInput 		= new HashMap<String,HashMap<String,String>>(); //
	    	HashMap<String,HashMap<String,String>> itemAttrSourceOutput 	= new HashMap<String,HashMap<String,String>>(); //
	    	HashMap<String,HashMap<String,String>> itemAttrTargetInput 		= new HashMap<String,HashMap<String,String>>(); //
	    	HashMap<String,HashMap<String,String>> itemAttrTargetOutput 	= new HashMap<String,HashMap<String,String>>(); //
	    	
	    	outSbAS.append("TSEAITR08\n");
	    	outSbAS.append("LOUTNAME;LOUTITEMNAME;LOUTITEMSERNO;LOUTITEMIDNAME;PARNTLOUTITEMIDNAME;LOUTITEMDESC;LOUTITEMNODEPTRNIDNAME;LOUTITEMPTRNIDNAME;LOUTITEMPATHNAME;LOUTITEMLENCNT;LOUTITEMREFINFO;LOUTITEMREFINFO2;LOUTITEMOCCURPTRNDSTCD;LOUTITEMMAXOCCURNOITM;LOUTITEMMINOCCURNOITM;LOUTITEMBASCVAL;LOUTITEMMSKYN;LYOUTDPTCNT;DECPTLENCNT;LYOUTITEMREFPTRNIDNAME;LOUTITEMMASKLENGTH;\n");
	    	outSbAS.append("@loutNameAS@;");
		    outSbAS.append("@loutNameAS@;");
		    outSbAS.append("0;");
		    outSbAS.append("1000;");
		    outSbAS.append("0;");
		    outSbAS.append("@loutNameAS@;");
		    outSbAS.append("2201;");
		    outSbAS.append("2100;");
		    outSbAS.append(";");
		    outSbAS.append("0;");
		    outSbAS.append(";");
		    outSbAS.append(";");
		    outSbAS.append(";");
		    outSbAS.append("0;");
		    outSbAS.append("0;");
		    outSbAS.append(";");
		    outSbAS.append(";");
		    outSbAS.append("1;");
		    outSbAS.append("0;");
			outSbAS.append(";");
			outSbAS.append(";");
	    	
	    	outSbKS.append("TSEAITR08\n");
	    	outSbKS.append("LOUTNAME;LOUTITEMNAME;LOUTITEMSERNO;LOUTITEMIDNAME;PARNTLOUTITEMIDNAME;LOUTITEMDESC;LOUTITEMNODEPTRNIDNAME;LOUTITEMPTRNIDNAME;LOUTITEMPATHNAME;LOUTITEMLENCNT;LOUTITEMREFINFO;LOUTITEMREFINFO2;LOUTITEMOCCURPTRNDSTCD;LOUTITEMMAXOCCURNOITM;LOUTITEMMINOCCURNOITM;LOUTITEMBASCVAL;LOUTITEMMSKYN;LYOUTDPTCNT;DECPTLENCNT;LYOUTITEMREFPTRNIDNAME;LOUTITEMMASKLENGTH;\n");
	    	outSbKS.append("@loutNameKS@;");
		    outSbKS.append("@loutNameKS@;");
		    outSbKS.append("0;");
		    outSbKS.append("1000;");
		    outSbKS.append("0;");
		    outSbKS.append("@loutNameKS@;");
		    outSbKS.append("2201;");
		    outSbKS.append("2100;");
		    outSbKS.append(";");
		    outSbKS.append("0;");
		    outSbKS.append(";");
		    outSbKS.append(";");
		    outSbKS.append(";");
		    outSbKS.append("0;");
		    outSbKS.append("0;");
		    outSbKS.append(";");
		    outSbKS.append(";");
		    outSbKS.append("1;");
		    outSbKS.append("0;");
			outSbKS.append(";");
			outSbKS.append(";");
			//outSbKS.append("\n");

			outSbKR.append("TSEAITR08\n");
	    	outSbKR.append("LOUTNAME;LOUTITEMNAME;LOUTITEMSERNO;LOUTITEMIDNAME;PARNTLOUTITEMIDNAME;LOUTITEMDESC;LOUTITEMNODEPTRNIDNAME;LOUTITEMPTRNIDNAME;LOUTITEMPATHNAME;LOUTITEMLENCNT;LOUTITEMREFINFO;LOUTITEMREFINFO2;LOUTITEMOCCURPTRNDSTCD;LOUTITEMMAXOCCURNOITM;LOUTITEMMINOCCURNOITM;LOUTITEMBASCVAL;LOUTITEMMSKYN;LYOUTDPTCNT;DECPTLENCNT;LYOUTITEMREFPTRNIDNAME;LOUTITEMMASKLENGTH;\n");
	    	outSbKR.append("@loutNameKR@;");
		    outSbKR.append("@loutNameKR@;");
		    outSbKR.append("0;");
		    outSbKR.append("1000;");
		    outSbKR.append("0;");
		    outSbKR.append("@loutNameKR@;");
		    outSbKR.append("2201;");
		    outSbKR.append("2100;");
		    outSbKR.append(";");
		    outSbKR.append("0;");
		    outSbKR.append(";");
		    outSbKR.append(";");
		    outSbKR.append(";");
		    outSbKR.append("0;");
		    outSbKR.append("0;");
		    outSbKR.append(";");
		    outSbKR.append(";");
		    outSbKR.append("1;");
		    outSbKR.append("0;");
			outSbKR.append(";");
			outSbKR.append(";");
			
			outSbAR.append("TSEAITR08\n");
	    	outSbAR.append("LOUTNAME;LOUTITEMNAME;LOUTITEMSERNO;LOUTITEMIDNAME;PARNTLOUTITEMIDNAME;LOUTITEMDESC;LOUTITEMNODEPTRNIDNAME;LOUTITEMPTRNIDNAME;LOUTITEMPATHNAME;LOUTITEMLENCNT;LOUTITEMREFINFO;LOUTITEMREFINFO2;LOUTITEMOCCURPTRNDSTCD;LOUTITEMMAXOCCURNOITM;LOUTITEMMINOCCURNOITM;LOUTITEMBASCVAL;LOUTITEMMSKYN;LYOUTDPTCNT;DECPTLENCNT;LYOUTITEMREFPTRNIDNAME;LOUTITEMMASKLENGTH;\n");
	    	outSbAR.append("@loutNameAR@;");
		    outSbAR.append("@loutNameAR@;");
		    outSbAR.append("0;");
		    outSbAR.append("1000;");
		    outSbAR.append("0;");
		    outSbAR.append("@loutNameAR@;");
		    outSbAR.append("2201;");
		    outSbAR.append("2100;");
		    outSbAR.append(";");
		    outSbAR.append("0;");
		    outSbAR.append(";");
		    outSbAR.append(";");
		    outSbAR.append(";");
		    outSbAR.append("0;");
		    outSbAR.append("0;");
		    outSbAR.append(";");
		    outSbAR.append(";");
		    outSbAR.append("1;");
		    outSbAR.append("0;");
			outSbAR.append(";");
			outSbAR.append(";");
	    	
	    	// [수정 2025-12-27] jdom2 마이그레이션 - getChildren() 사용
	    	List<Element> nodeList = element.getChildren();

	    	eimsGlobalVariableMap = new HashMap<String, Object>(); // 김성한
	    	eimsGlobalVariableMap.put("biz_code", "na"); // default set

	    	for (int i=0;i<nodeList.size();i++){
	    		Element childNode = nodeList.get(i);			
	    		
				if("common".equals(childNode.getName())){
	    			
	    			String interface_sys_cd = "";		    	
			    	
	    			List<Element> commonNodeList = childNode.getChildren();
	    			
	    			for (int m=0;m<commonNodeList.size();m++){
	    				Element itemNode = commonNodeList.get(m);
//	    				logger.error("commonNodeList -- " + itemNode.getName() + ": " + itemNode.getText()); 김성한
	    				if ("interface_sys_cd".equals(itemNode.getName())){
	    					interface_sys_cd = itemNode.getText();
	    				} else if("source_sys_cd".equals(itemNode.getName())){
	    					source_sys_cd = itemNode.getText();
	    				} else if("target_sys_cd".equals(itemNode.getName())){
	    					target_sys_cd = itemNode.getText();
	    				} else if("src_trn_cd".equals(itemNode.getName())){
	    					eimsGlobalVariableMap.put("src_trn_cd", itemNode.getText() == null ? "" : itemNode.getText()); // 거래코드, 2023.05.10 김성한
	    				} else if("user_id".equals(itemNode.getName())){
	    					user_id = itemNode.getText();   					
						}  else if("inp_srvc_tlm_id".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("inp_srvc_tlm_id", itemNode.getText() == null ? "" : itemNode.getText()); // 서비스ID, 2023.05.10 김성한				
						}     				
	    			}
	    			
	    			if(user_id == null || "".equals(user_id.trim()))user_id = "eims";
	    			//interface_sys_cdSR = interface_sys_cd;
	    			
	    		} else if("attribute".equals(childNode.getName())){
	    			String interface_type = childNode.getAttributeValue("interface_type");
	    			
	    			List<Element> attributeNodeList = childNode.getChildren();
	    			
	    			String sm_frot_tmsg_bycl_cd = "";
	    			String recp_frot_tmsg_bycl_cd = "";
	    			String inter_type = "";
	    			String frot_ists_cd = "";
	    			String frot_bzwr_cd = "";
	    			String trn_type = "";
	    			
	    			// Add by GHKIM (2023.08.10) - 수신 서버구분ID 항목 추가
	    			String recp_svr_dis_id = "";
	    			// End Add GHKIM (2023.08.10)
	    			
	    			//20210629 src, tgt 구분으로 변경
	    			//소스 API URL: SRC_API_URL_ADR, 소스 HTTP메소드: SRC_HTTP_REQ_MTD_DSCD / * 타겟 API URL: TGT_API_URL_ADR, 타겟 HTTP메소드: TGT_HTTP_REQ_MTD_DSCD
	    			//String src_api_url_adr = "";
	    			String api_url_adr = "";
	    			//String src_http_req_mtd_dscd = "";
	    			String http_req_mtd_dscd = "";
	    			
	    			String restOption = "";
	    			
	    			
	    			
	    			
	    			for (int m=0;m<attributeNodeList.size();m++){
	    				Element itemNode = attributeNodeList.get(m);
//	    				logger.error("attributeNodeList.getName() -- " + itemNode.getName() + ": " + itemNode.getText()); 김성한

	    				if("tb_ob_dscd".equals(itemNode.getName())){
	    					tb_ob_dscd = itemNode.getText();
	    					eimsGlobalVariableMap.put("tb_ob_dscd", tb_ob_dscd); // 당타발(1/2) 구분 , 김성한
	    				}else if("sm_frot_tmsg_bycl_cd".equals(itemNode.getName())){
	    					sm_frot_tmsg_bycl_cd = itemNode.getText();
	    				}else if("recp_frot_tmsg_bycl_cd".equals(itemNode.getName())){
	    					recp_frot_tmsg_bycl_cd = itemNode.getText();
	    				}else if("frot_bzwr_cd".equals(itemNode.getName())){
	    					frot_bzwr_cd = itemNode.getText();
	    					eimsGlobalVariableMap.put("frot_bzwr_cd", itemNode.getText() == null ? "" : itemNode.getText()); // 업무구분코드 , 김성한
	    				}else if("trn_type".equals(itemNode.getName())){
	    					trn_type = itemNode.getText();
	    				} else if("src_api_url_adr".equals(itemNode.getName())){
	    					api_url_adr = itemNode.getText(); //restOption url
	    				} else if("src_http_req_mtd_dscd".equals(itemNode.getName())){
	    					http_req_mtd_dscd = itemNode.getText(); //restOption method
	    				} else if("frot_ists_cd".equals(itemNode.getName())){
	    					frot_ists_cd = itemNode.getText(); //대외기관코드, 당발인 경우 수신, 타발인경우 송신 시스템코드
	    					eimsGlobalVariableMap.put("frot_ists_cd",  itemNode.getText() == null ? "" :  itemNode.getText()); // 대외기관코드, 김성한
	    				} else if("src_dat_type".equals(itemNode.getName())){ //source 전문type flat, json
	    					/*
	    					 * RAS_DAT_DSCD : 송수신데이터구분코드
								F    Flat
								J    Json
								X    Xml       
	    					 */
	    					srcDatType = itemNode.getText();
	    				} else if("tgt_dat_type".equals(itemNode.getName())){ //target 전문type flat, json
	    					tgtDatType = itemNode.getText();
	    				} else if("sm_chr_gth".equals(itemNode.getName())){ //source 전문 encoding
	    					/*
	    					 * 캐릭터셋 구분코드             
								00    MS949
								01    EUC-KR
								02    EBCDIC
								03    UTF-8
	    					 */
	    					charEncodingSrc = itemNode.getText();
	    				} else if("recp_chr_gth".equals(itemNode.getName())){ //target 전문 encoding
	    					charEncodingTgt = itemNode.getText();
	    			    } else if("md_kdcd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("md_kdcd", itemNode.getText() == null ? "" : itemNode.getText()); // 매체코드, 2023.05.10 김성한  					
						} else if("frot_trn_dscd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("frot_trn_dscd", itemNode.getText() == null ? "" : itemNode.getText()); // 대외 거래구분코드, 2023.05.10 김성한  					
						} else if("ftlm_bycl_cd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("ftlm_bycl_cd", itemNode.getText() == null ? "" : itemNode.getText()); // 대외 전문종별코드, 2023.05.10 김성한  					
						}
	    				
	    				// Add by GHKIM (2023.08.10) - 서버구분ID 항목 추가
						else if ("recp_svr_dis_id".equals(itemNode.getName())) {
							recp_svr_dis_id = itemNode.getText();
							eimsGlobalVariableMap.put("recp_svr_dis_id", itemNode.getText() == null ? "" : itemNode.getText());		// 수신서버구분ID
						}
	    				// End Add GHKIM (2023.08.10)
	    				
	    			}
	    			
	    			initSecurityINB(); // 필드암호화 관련 정보 eimsGlobalVariableMap 초기화, 2023.03.30 김성한
	    			 
	    			//표준전문여부 설정. 당발인경우 소스, 타발인 경우 타켓이 FLAT이면 표준전문
	    			if( ("F".equals(srcDatType) && "1".equals(tb_ob_dscd)) 
	    					|| ("F".equals(tgtDatType) && "2".equals(tb_ob_dscd)) )
	    			{ 
	    				isStandardYn = true; 
	    			} else isStandardYn = false;
	    			
	    			//#######################################
	    			isStandardYn = true; //강제로 표준설정.. OFEP는 표준만 존재
	    			//###########################################
	    			
	    			
	    			if ("J".equals(srcDatType)){
	    				if ("03".equals(charEncodingSrc))dataTypeSrc = "UJSON";
	    				else dataTypeSrc = "JSON";
	    			} else if ("F".equals(srcDatType)) { 
	    				dataTypeSrc = "BYTES";
	    			} else if ("X".equals(srcDatType))dataTypeSrc = "XML";
	    			
	    			if ("J".equals(tgtDatType)){
	    				if ("03".equals(charEncodingTgt))dataTypeTgt = "UJSON";
	    				else dataTypeTgt = "JSON";
	    			} else if ("F".equals(tgtDatType)) {
	    				dataTypeTgt = "BYTES";
	    			} else if ("X".equals(tgtDatType))dataTypeTgt = "XML";
	    			
	    			
	    			
	    			//인터페이스 유형 : interface_type 1:온라인대내/2:온라인대외/3:배치DB/4:배치파일
	    			//당타발구분 : tb_ob_dscd 1: 당발 /2:타발
	    			//송신 대외전문종별코드 : sm_frot_tmsg_bycl_cd 0200:요청
	    			if (interface_type.equals("2")){
	    				if ("1".equals(tb_ob_dscd) ){
	    					inter_type = "S1"; //default값 설정
	    					/*
	    					if ("0200".equals(sm_frot_tmsg_bycl_cd) ){
	    						inter_type = "S1";
	    					} else if ("0210".equals(sm_frot_tmsg_bycl_cd) ){//당발응답은 async-async 일경우, 해당 케이스 없음
	    						inter_type = "R1";
	    					}
	    					*/
	    				} else if ("2".equals(tb_ob_dscd) )
	    			    {
	    			    	inter_type = "S2"; //default값 설정
	    			    	/*
	    			    	if( "0200".equals(sm_frot_tmsg_bycl_cd) ){    			    
	    			    		inter_type = "S2";
	    			    	} else if ("0210".equals(sm_frot_tmsg_bycl_cd) ){ //타발응답은 async-async 일경우, 해당케이스 없음
	    			    		inter_type = "R2";
	    			    	} 
	    			    	*/  			    	
	    				}
	    			} else {
	    				throw new Exception("[_interface_type error]. The interface_type should be 2, but "+interface_type);
	    			}
	    			
	    			//Layout name
	    			loutNameAS = frot_bzwr_cd+"_"+interfaceId+"_"+source_sys_cd+"S";
	    			loutNameAR = frot_bzwr_cd+"_"+interfaceId+"_"+source_sys_cd+"R";
	    			loutNameKS = frot_bzwr_cd+"_"+interfaceId+"_"+target_sys_cd+"S";
	    			loutNameKR = frot_bzwr_cd+"_"+interfaceId+"_"+target_sys_cd+"R";
	    			
	    			//Transform name 표준전문일 경우만
	    			if(isStandardYn){
	    				loutNameTR01S = "TRANSFORM_"+frot_bzwr_cd+"_"+interfaceId+inter_type+"_REQ";
	    				loutNameTR01R = "TRANSFORM_"+frot_bzwr_cd+"_"+interfaceId+inter_type+"_RES";
	    			}
	    			
	    			//Interface name
	    			interfaceS = interfaceId+inter_type;
	    			interfaceR = interfaceId+inter_type;
	    			
//					ljh 20200326 add
//		        	logger.debug("interfaceS interfaceS interfaceS ###################:"+interfaceS.toString());
	    			
	    			//TSEAIHE01, TSEAIHE01 Interface Layout을 위해 어덥터 리스트 가져오기
	    			//dt = DataSourceTypeManager.getDataSourceType(serviceType);
	    	    	
	    	        List<Map<String, String>> adapterList  = AdapterselectList();

	    	        if( adapterList == null || adapterList.size() <= 0 ) {
	    				throw new BizException("어덥터리스트가 없습니다.");
	    			}
	    	        
	    	        String ADPTRBZWKGROUPNAME = null; //new String[AdapterList.size()];
	    	        String EAIBZWKDSTCD = null; //new String[AdapterList.size()];
	    	        String ADPTRCD = null; //new String[AdapterList.size()];
	    	        String ADPTRIODSTCD = null; //new String[AdapterList.size()];
	    	        String OSIDINSTINO = null; //new String[AdapterList.size()];
	    	        String ADPTRUSEYN = null; //new String[AdapterList.size()];
	    	        
	    	        String ADPTRGROUPNAME_100 = "";
	    	        String ADPTRGROUPNAME_200 = "";
	    	        String ADPTRGROUPNAME_300 = "";
	    	        String ADPTRGROUPNAME_400 = "";
	    	        String ADPTRGROUPNAME_100_1 = ""; //해당업무코드의 내부인바운드 어댑터가 없으면 있는 어댑터로 설정한다. 
	    	        String ADPTRGROUPNAME_200_1 = "";
	    	        
	    	        String AS_YN_1 = "";
	    	        String AS_YN_2 = "";
	    	        String AS_YN_3 = "";
	    	        String EAIBZWKDSTCD_1 = "";
	    	        String ADPTRCD_2 = "";
	    	        String ADPTRCD_3 = "";
	    	        //String code = "";
	    	        
	    	        //업무구분 정보 조회 start
	    	        List<Map<String, String>> bzwrList = bzwrList();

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
	    	        //업무구분 정보 조회 end
	    	        
	    	        logger.debug("mappedBzwkCd ###################:"+mappedBzwkCd);
	    	        if (mappedBzwkCd == null || "".equals(mappedBzwkCd)){
	    	        	throw new Exception("매핑된 biz code가 없습니다. 공통코드(BZWR_CD)에 업무코드등록 필요.");
	    	        }
	    	        
	    	        //대외업무구분코드
	    			frot_bzwr_cd_sub = mappedBzwkCd; //frot_bzwr_cd.substring(0,3);
	    	        
	    			logger.debug("source_sys_cd ###################:"+source_sys_cd);
					logger.debug("target_sys_cd ###################:"+target_sys_cd);
					logger.debug("frot_bzwr_cd ###################:"+frot_bzwr_cd);
					logger.debug("trn_type ###################:"+trn_type);
					
		        	// Add by GHKIM (2023.05.10)
		        	boolean find = false;
		        	boolean inbFind = false;	// Inbound 수동 어댑터 Get 여부 (by GHKIM 2023.08.10)
					
	    	        //for (int g = 0; g < adapterList.size() ; g++)
	    	        for (Map<String, String> adapterMap : adapterList)
	    			{
	    				//Map adapterMap = (Map) AdapterList.get(g);
	    				ADPTRBZWKGROUPNAME = (String)adapterMap.get("ADPTRBZWKGROUPNAME");
	    				
	    				EAIBZWKDSTCD = (String)adapterMap.get("EAIBZWKDSTCD");
	    				ADPTRCD = (String)adapterMap.get("ADPTRCD");
	    				ADPTRIODSTCD = (String)adapterMap.get("ADPTRIODSTCD");
	    				OSIDINSTINO = (String)adapterMap.get("OSIDINSTINO");
	    				if(OSIDINSTINO != null)OSIDINSTINO = OSIDINSTINO.trim();
	    				else OSIDINSTINO = "";
	    				ADPTRUSEYN = (String)adapterMap.get("ADPTRUSEYN");
	    				
	    				// 어뎁터명 제외(SOCKET_MONITOR)
	    				if ("SOCKET_MONITOR".equals(ADPTRBZWKGROUPNAME)) continue;
	    				logger.debug("");
	    				logger.debug("---------------- ADPTRBZWKGROUPNAME-------------------------->:"+ADPTRBZWKGROUPNAME);
	    				logger.debug("mappedBzwkCd ###################:"+mappedBzwkCd);
	    				logger.debug("EAIBZWKDSTCD ###################:"+EAIBZWKDSTCD);
	    				logger.debug("ADPTRCD ###################:"+ADPTRCD);
	    				logger.debug("ADPTRIODSTCD ###################:"+ADPTRIODSTCD);
	    				logger.debug("OSIDINSTINO ###################:"+OSIDINSTINO);
	    				logger.debug("ADPTRUSEYN ###################:"+ADPTRUSEYN);
	    				logger.debug("ADPTRBZWKGROUPNAME.substring(16,19) ###################:"+ADPTRBZWKGROUPNAME.substring(16,19));
	    				logger.debug("ADPTRBZWKGROUPNAME.substring(12,14) ###################:"+ADPTRBZWKGROUPNAME.substring(12,14));
	    				
	    				
	    				/******************************************************************************
	    				* 내부어댑터 설정			 
						* EIMS xml parse 항목 source_sys_cd = CBS
						* trn_type =1(동기 양방향),trn_type =2(비동기 양방향),trn_type =3(비동기 단방향)
						* CBS인 경우 trn_type =1(동기 양방향)은 불필요
						* 어덥터 {}안에 값 비교, 어덥터 SY AS 값 비교, IN/OUT구분 값 비교, 코드값에 등록된 값과 어덥터의 업무구분코드 비교
						* 계정계 IF는 trn_type =2(비동기 양방향),trn_type =3(비동기 단방향) 일경우 WEBT adapter선택.
						* CBS인 경우 업무구분 구별없이 내부 어댑터는 하나로 사용한다.
						*/
	    				if ("2".equals(tb_ob_dscd) ){
							//타발
							if ("CBS".equals(target_sys_cd) && !"1".equals(trn_type)){
								if("2".equals(trn_type) ){
									if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) 
											&& "O".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD) 
										){
										ADPTRGROUPNAME_200_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										//EAIBZWKDSTCD_1 = EAIBZWKDSTCD;
										EAIBZWKDSTCD_1 = mappedBzwkCd; //20210407 업무구분코드 수정
									} /*else if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) 
											&& "O".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD) //계정계 OUT 어댑터는 하나로 사용, 업무코드 비교안함.
										){
										ADPTRGROUPNAME_400 = ADPTRBZWKGROUPNAME;
										//EAIBZWKDSTCD_1 = EAIBZWKDSTCD;
										EAIBZWKDSTCD_1 = mappedBzwkCd; //20210407 업무구분코드 수정
									}    */						
								} else if("3".equals(trn_type) ){
									if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) 
											&& "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD)
										){
										ADPTRGROUPNAME_200_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}    						
								}
								//logger.debug("EAIBZWKDSTCD_1 ###################:"+EAIBZWKDSTCD_1);
							} else {

								// [타발 수동 어댑터 SET]
								if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) //20210625 내부 어댑터는 하나. 첫번째 어댑터 선정
										&& ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") )
										//&& MDH_BizwkCd.equals(EAIBZWKDSTCD) //MDP 마이데이터펴준 제공업무 어댑터가 대표 어댑터
								{
									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;  // WING 타발 수동어댑터가 SET됨.
									EAIBZWKDSTCD_1 = mappedBzwkCd;
									logger.debug("tb_ob_dscd:"+tb_ob_dscd+", MDS ADPTRGROUPNAME_200 seleted :"+ADPTRGROUPNAME_200);
									logger.debug("tb_ob_dscd:"+tb_ob_dscd+", EAIBZWKDSTCD_1 selected:"+EAIBZWKDSTCD_1);
								
								}  else if (!inbFind && target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) ) {
									if (ADPTRBZWKGROUPNAME.startsWith("_INB")) {
										ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;  // 공통 타발 수동어댑터가 SET됨.
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										inbFind = true;
									}
									
									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;  // 공통 타발 수동어댑터가 SET됨.
									EAIBZWKDSTCD_1 = mappedBzwkCd;
								}

								
								/*******************************************************************************************************************************************
								 * Add by GHKIM (2023.08.10)
								 * - 인뱅의 경우 시스템코드는 IBS로 하나인데 실제 업무별 컨테이너가 분리되어 있어 IP 및 포트가 다를수 있음
								 * - 인터페이스 배포시 EIMS의 수신시스템 서버구분ID를 확인하여 해당 어댑터로 설정
								 * ex) EIMS 등록 정보 (시스템코드 : IBS / 수신 서버구분ID : IBB) 의 경우 INB_OU_XXXX{IBB} 어댑터를 수동 어댑터로 설정
								 *******************************************************************************************************************************************/
								if (!"CBS".equals(target_sys_cd) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && recp_svr_dis_id.equals(ADPTRBZWKGROUPNAME.substring(16,19))) {
										ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										inbFind = true;
								}
								/* End Add GHKIM (2023.08.10) */
							
								
								//해당 업무의 어댑터가 있으면 재설정 한다.
								if (!inbFind && target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)) {
									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
									EAIBZWKDSTCD_1 = mappedBzwkCd;
									logger.error("tb_ob_dscd:"+tb_ob_dscd+", mappedBzwkCd:"+EAIBZWKDSTCD+", BZWKCD ADPTRGROUPNAME_200 seleted :"+ADPTRGROUPNAME_200); // AAAA
									logger.error("tb_ob_dscd:"+tb_ob_dscd+", EAIBZWKDSTCD_1 selected:"+EAIBZWKDSTCD_1);  // AAAA
								}
								
								if ("2".equals(trn_type)) {	// 비동기 양방향
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) &&  "I".equals(ADPTRIODSTCD)) {	//&& mappedBzwkCd.equals(EAIBZWKDSTCD)
										ADPTRGROUPNAME_300 = ADPTRBZWKGROUPNAME;
										//EAIBZWKDSTCD_1 = mappedBzwkCd;
									}  						
								}
							}
							
							/*
		    				 * [ 타발 기동 어댑터 SET ]
		    				 * 대외기관 Async, Sync 구분은 EIMS에서 정보없음.??판단방법?
		    				 * 오픈API는 대외기관이 Sync로 함. 
		    				 * 업무코드별 OUT Adapter는 하나이어야함.
		    				 * 
		    				 * -------- 여기부터 INB 에서 주석처리함.
		    				 * 
		    				 * 대외기관코드(EIMS 항목, oFEP 항목) : source_sys_cd, OSIDINSTINO 
		    				 * 업무구분코드(EIMS 항목, oFEP 항목) : mappedBzwkCd, EAIBZWKDSTCD :
		    				 * 
		    				 *  기존 WING처리 기준을 선처리한 후 인바운드 공통을 위해 else 타발 조건 brace block 만듬
		    				 *  인터페이스ID대외기관코드과 대외업무코드 조건은 기동어댑터 SET 조건으로 사용하지 않음
		    				 */
		    				if ( OSIDINSTINO != null  && !"".equals(OSIDINSTINO) ){
			    				
		    					if (source_sys_cd.equals(OSIDINSTINO.trim()) && "I".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) 
		    							&& ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING")){ // WING  타발 기동 어댑터 조건
		    						ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;  
		    					} else if ( ADPTRBZWKGROUPNAME.endsWith("{CBS}") &&  
		    								interfaceId.startsWith("EXT") &&
		    								"I".equals(ADPTRIODSTCD) &&
		    								"CBS".equals(target_sys_cd) ){ // 공통 타발 기동 어댑터 조건 - 타발 && REST && 어댑터명 == {EXT} && target_sys_cd == CBS ===> WBT
		    							ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;   
		    							eimsGlobalVariableMap.put("biz_code", "INB");
		    					} else if ( ADPTRBZWKGROUPNAME.endsWith("{EXT}") &&  
	    								interfaceId.startsWith("EXT") &&
	    								"I".equals(ADPTRIODSTCD)  ){ // 공통 타발 기동 어댑터 조건 - 타발 && REST && 어댑터명 == {EXT}    && target_sys_cd != CBS ===> TCP 
		    							ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
		    							eimsGlobalVariableMap.put("biz_code", "INB");
		    					}
		    				    this.eimsGlobalVariableMap.put("source_sys_cd", source_sys_cd);	
			    				logger.debug("ADPTRGROUPNAME_100 ###################:"+ADPTRGROUPNAME_100);
		    				}
						/////타발 end///////////////
							
						} else {
							//당발,
							if ("CBS".equals(source_sys_cd) && !"1".equals(trn_type)){
								if("2".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD) 
										){
					    				logger.debug("ADPTRBZWKGROUPNAME !!!!!!!!:"+ADPTRBZWKGROUPNAME);
					    				logger.debug("target_sys_cd !!!!!!!!:"+target_sys_cd);
					    				logger.debug("ADPTRBZWKGROUPNAME.substring(1,4) !!!!!!!!:"+ADPTRBZWKGROUPNAME.substring(1,4));

										if("WING".equals(target_sys_cd) && "FRM".equals(ADPTRBZWKGROUPNAME.substring(1,4)) ){
											ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
											if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd; //20210407 업무구분코드 수정
										}else if(!"WING".equals(target_sys_cd) && "EXI".equals(ADPTRBZWKGROUPNAME.substring(1,4)) ){
											ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
											if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd; //20210407 업무구분코드 수정
										}
									} else if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD) //계정계 OUT 어댑터는 하나로 사용, 업무코드 비교안함.
										){
										ADPTRGROUPNAME_400 = ADPTRBZWKGROUPNAME;
										//EAIBZWKDSTCD_1 = EAIBZWKDSTCD;
										EAIBZWKDSTCD_1 = mappedBzwkCd; //20210407 업무구분코드 수정
									}    						
								} else if("3".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) 
											//&& mappedBzwkCd.equals(EAIBZWKDSTCD)
										){
										ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}    						
								}
								//logger.debug("EAIBZWKDSTCD_1 ###################:"+EAIBZWKDSTCD_1);
							} else {
								if("1".equals(trn_type) ) {
									// Modify by GHKIM (2023.05.10) - 당발 동기 양방향 (전문가시스템거래) 배포시 기동 어댑터 설정 변경
									// CASE 1> TCP Inbound 어댑터가 인터페이스 업무코드와 매칭되지 않는 경우 - 우선 시스템코드가 동일한 대표 어댑터를 기동 어댑터로 설정
									if (find==false && "IN_NET".equals(ADPTRBZWKGROUPNAME.substring(5,11)) && source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD)) {
											ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
									// CASE 2> 인터페이스의 업무코드와 어댑터의 업무코드가 매칭되는 경우 - 동일업무의 어댑터를 기동 어댑터로 설정
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)) {
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										find = true;
									}
									// End Modify by GHKIM (2023.05.10)
									
								} else if("2".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) 
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) &&  "O".equals(ADPTRIODSTCD) 
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_400 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = EAIBZWKDSTCD;
									}    						
								} else if("3".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) 
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}    						
								}
							}
		    				
		    				
		    				/*
		    				 * 외부어댑터 설정
		    				 * 대외기관 Async, Sync 구분은 EIMS에서 정보없음.
		    				 * 오픈API는 대외기관이 Sync로 함. 300 dapter없음.
		    				 * 업무코드별 OUT Adapter는 하나이어야함.
		    				 */
		    				if ( !"".equals(OSIDINSTINO) && OSIDINSTINO != null ){
			    				/*
		    					if ("CBS".equals(source_sys_cd) ){
			    					if (target_sys_cd.equals(OSIDINSTINO.trim()) && "O".equals(ADPTRIODSTCD) && "RST".equals(ADPTRCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) ){
			    						ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
			    					}
			    				} else {
			    					if (target_sys_cd.equals(OSIDINSTINO.trim()) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) ){ //EAIBZWKDSTCD 체크 추가. 20200909
			    						ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
			    					} else if (target_sys_cd.equals(OSIDINSTINO.trim()) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) ){ //EAIBZWKDSTCD 체크 추가. 20200909
			    						ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
			    					}
			    				}	    				 */
		    					
		    					
								if (target_sys_cd.equals(OSIDINSTINO) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) ){ //EAIBZWKDSTCD 체크 추가. 20200909
		    						ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;  // 수동어뎁터 SET
		    					}
		    					
			    				//logger.debug("ADPTRGROUPNAME_200 ###################:"+ADPTRGROUPNAME_200);
		    				}
		    			}
		    		}//adaptor for-end
	    	        
	    	        // Add by GHKIM (2023.08.10)
	    	        logger.error("[INFO] 배포정보 : 인터페이스 [" + interfaceId + "], 서버구분ID [" + recp_svr_dis_id + "], 업무구분 [" + mappedBzwkCd + "], 기동어댑터 [" + ADPTRGROUPNAME_100 + "], 수동어댑터 [" + ADPTRGROUPNAME_200 + "]");
	    	        // End Add GHKIM (2023.08.10)
	    	        
	    	        //해당업무코드의 내부인바운드 어댑터가 없으면 있는 어댑터로 설정한다. 
	    	        if("".equals(ADPTRGROUPNAME_100))ADPTRGROUPNAME_100 = ADPTRGROUPNAME_100_1;
	    	        if("".equals(ADPTRGROUPNAME_200))ADPTRGROUPNAME_200 = ADPTRGROUPNAME_200_1;
	    	        
	    	        logger.debug("ADPTRGROUPNAME_100 ###################:"+ADPTRGROUPNAME_100);
	    	        logger.debug("ADPTRGROUPNAME_200 ###################:"+ADPTRGROUPNAME_200);
	    	        logger.debug("ADPTRGROUPNAME_300 ###################:"+ADPTRGROUPNAME_300);
	    	        logger.debug("ADPTRGROUPNAME_400 ###################:"+ADPTRGROUPNAME_400);
	    	        
	    	        String adptrbzwkgroupname = "";
	    	        //AdapterProp 등록 된 속성 값을 가지고 옴 start
	    	        adptrbzwkgroupname = ADPTRGROUPNAME_200;
	    	        List<Map<String, String>> AdapterPropList  = selectListByAdapterGroupName(adptrbzwkgroupname);
	    	        
	    	        //String[] PRPTYGROUPNAME = new String[AdapterPropList.size()];
	    	        String PRPTYNAME = null; //new String[AdapterPropList.size()];
	    	        String PRPTY2VAL = null; //new String[AdapterPropList.size()];
	    	       
	    	       // String[] PRPTYDESC = new String[AdapterPropList.size()];
	    	        //String[] DMNKND = new String[AdapterPropList.size()];
	    	        //String[] DOMAINTYPE = new String[AdapterPropList.size()];
	    	        
	    	        String PRPTYNAME_1 = "";
	    	        int iPRPTY2VAL_1 = 30; //default 30초

	    	        if( AdapterPropList == null || AdapterPropList.size() <= 0 ) {
	    				throw new BizException("Adapterprop 값이 없습니다. ");
	    			}
	    	        
	    	        //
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
	    	        
	    	        /*********************************************
	    	         * TSEAIHE02의 어덥터 리스트의 RESTOPTION을 가지고 음 start
	    	         */
	    	        List<Map<String, Object>> interfaceAdapList  = interfaceAdapterList(interfaceS);
	    	        
	    	        //String RESTOPTION_2 = "";
	    	        //String RESTOPTION_3 = "";
	    	        
	    	        Map<String,Object> interfaceInfo_2 = null;
	    	        Map<String,Object> interfaceInfo_3 = null;

	    	        if( interfaceAdapList == null || interfaceAdapList.size() <= 0 ) {
	    	        	logger.debug("#######TSEAIHE02 InterfaceAdapList Table Not List##########");
	    			}else{
	    				
	    				for (int o = 0; o < interfaceAdapList.size() ; o++)
	    	    		{
	    	    	        	//Map InterfaceAdapListMap = (Map) InterfaceAdapList.get(o);
	    	    	        	
	    	    	        	//
	    	    	        	if(ADPTRGROUPNAME_200.equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        		interfaceInfo_2 = interfaceAdapList.get(o);    	    	        			        			
		    	        		} else if (ADPTRGROUPNAME_400.equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        		interfaceInfo_3 = interfaceAdapList.get(o);    	    	        			        			
		    	        		} 
	    	    	        	/*
	    	    	        	//trn_type =1(동기 양방향),trn_type =2(비동기 양방향),trn_type =3(비동기 단방향)
	    	    	        	if("1".equals(trn_type) ){
	    	    	        		if(ADPTRGROUPNAME_200.equals((String)InterfaceAdapListMap.get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        			RESTOPTION_2 = (String)InterfaceAdapListMap.get("RESTOPTION");
	    	    	        			
	    	    	        		}
	    	    	        	}else if("2".equals(trn_type) ){
	    	    	        		if(ADPTRGROUPNAME_200.equals((String)InterfaceAdapListMap.get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        			RESTOPTION_2 = (String)InterfaceAdapListMap.get("RESTOPTION");
	    	    	        		}
	    	    	        		if(ADPTRGROUPNAME_400.equals((String)InterfaceAdapListMap.get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        			RESTOPTION_3 = (String)InterfaceAdapListMap.get("RESTOPTION");
	    	    	        		}
	    	    	        	}else if("3".equals(trn_type) ){
	    	    	        		if(ADPTRGROUPNAME_200.equals((String)InterfaceAdapListMap.get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        			RESTOPTION_2 = (String)InterfaceAdapListMap.get("RESTOPTION");
	    	    	        		}   	    	        		
	    	    	        	}*/
	    	    	        	
	    	    		}
	    			}
	    	        //TSEAIHE02의 어덥터 리스트의 RESTOPTION을 가지고 음 end
	    	        
	    	      //HTTP_TIME_OUT 값 이 밀리세컨드로 들어와서 초 로 변경
	    	        int iPRPTY2VAL = 0;
	    	        String PRPTY2VAL_2 = "";
	    	        
	    	        if(interfaceInfo_2 != null && interfaceInfo_2.get("TOUTVAL") != null
	    	        		&& ((BigDecimal)interfaceInfo_2.get("TOUTVAL")).intValue() > 0 ){
	    	        	PRPTY2VAL_2 = String.valueOf(((BigDecimal)interfaceInfo_2.get("TOUTVAL")).intValue());
	    	        } else {
	    	        	iPRPTY2VAL = iPRPTY2VAL_1; //Integer.parseInt(PRPTY2VAL_1) / 1000; //Int
	    	        	PRPTY2VAL_2 = String.valueOf(iPRPTY2VAL);    	      //String
	    	        }
	    	        //AdapterProp 등록된 속성값을 가지고 옴 end
	    	        
	    	        
	    	        //어덥터1 에 따른  SYNC/ASYN 구분값 세팅
	    	        if ( "As".equals(ADPTRGROUPNAME_100.substring(12,14))){
	    	        	AS_YN_1 = "ASYN";    	        	
	    	        }else {
	    	        	AS_YN_1 = "SYNC";
	    	        }
	    	        
	    	        //어덥터2 에 따른  SYNC/ASYN 구분값 세팅
	    	        if ( "As".equals(ADPTRGROUPNAME_200.substring(12,14))){
	    	        	AS_YN_2 = "ASYN";    	        	
	    	        }else {
	    	        	AS_YN_2 = "SYNC";
	    	        }
	    	        
	    	        //어덥터3 에 따른  SYNC/ASYN 구분값 세팅, 20200420 ADPTRGROUPNAME_400 체크추가.
	    	        if (ADPTRGROUPNAME_400 != null 
	    	        		&& !"".equals(ADPTRGROUPNAME_400)
	    	        		&& "As".equals(ADPTRGROUPNAME_400.substring(12,14))){
	    	        	AS_YN_3 = "ASYN";    	        	
	    	        }else {
	    	        	AS_YN_3 = "SYNC";
	    	        }
	    	        
	    	        //어덥터2 에 따른  어덥터 유형 세팅
	    	        if ( "RST".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "RESTOUT";    	        	
	    	        }else if ( "WBT".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "WEBTOUT";
	    	        }else if ( "NET".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "SOCKETOUT";
	    	        }else if ( "HTT".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "HTTPOUT";
	    	        }
	    	        
	    	        //어덥터3 에 따른  어덥터 유형 세팅
	    	        if (ADPTRGROUPNAME_400 != null && !"".equals(ADPTRGROUPNAME_400)  ){
		    	        if ( "RST".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "RESTOUT";    	        	
		    	        }else if ( "WBT".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "WEBTOUT";
		    	        }else if ( "NET".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "SOCKETOUT";
		    	        }else if ( "HTT".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "HTTPOUT";
		    	        }
	    	        }
	    	        
	    	        /**
	    	         * Method
	    	         */
	    	        String httpMethod = "";
	    	        if(http_req_mtd_dscd != null) {
		    			if( "1".equals(http_req_mtd_dscd.trim()))httpMethod="post" ;
		    			else if( "2".equals(http_req_mtd_dscd.trim()))httpMethod="get" ;
		    			else httpMethod="post"; //default post
		    		}
	    	        
	    	        /**
	    	         * REST OPTION
	    	         */
	/*    	        if(api_url_adr != null && !"".equals(api_url_adr.trim())) {
			    		String type = "simpleRequest";
			    		if("{".indexOf(api_url_adr)> -1 && "}".indexOf(api_url_adr)> -1) type = "variableUrlRequest";
			    		restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\"}";		    		
			    	} 
	*/

	/* Block by GHKIM (2023.06.07)
	 * - Path Variable 처리를 위해 아래 코드를 신규로 대체 (코드상 문법 오류 있음 indexOf)
	                if(api_url_adr != null && !"".equals(api_url_adr.trim())) {
	                    String type = "simpleRequest";
			    		if("{".indexOf(api_url_adr)> -1 && "}".indexOf(api_url_adr)> -1) type = "variableUrlRequest";
	                    
	                    //당발 form/json 전송구분, [form]-->application/x-www-form-urlencoded, [json]-->application/json 
	                    String contentType = "";
	                    if(api_url_adr.startsWith("[form]")){
	                    	contentType="\"contentType\":\"application/x-www-form-urlencoded\"";
	                    	api_url_adr = api_url_adr.replace("[form]", "").replace("[json]", "");
	                        restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\","+contentType+"}";                    
	                    } else {
	                    	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\"}";                    
	                    }
	                }
	 */

	                /**************************************************************************************************************************************************************************
	                 * Modify by GHKIM (2023.06.05)
	                 * Modify by GHKIM (2023.06.16) - Add Multiful PathVariable & sub URI가 없는 경우 처리 추가
	                 * variableUrlRequest Type 처리 from EIMS Data
	                 * - Sample> api/v1/{PARAM_1}/{PARAM_2}
	                 * - Example> {"type" : "variableUrlRequest", "uriVariables" : ["PARAM_1","PARAM_2"], "method" : "GET", "extraPath" : "api/v1/{PARAM_1}/{PARAM_2}"}
	                 **************************************************************************************************************************************************************************/
	    	        // Block by GHKIM (2023.06/16) - Single PathVariable
//	                if (api_url_adr != null && !"".equals(api_url_adr.trim())) {
//	                	String contentType = "";
//	                	String type = "simpleRequest";
//	                    
//	                	String variableKey = "";
//	                	int startPos =  api_url_adr.indexOf("{");
//	                	int endPos = api_url_adr.indexOf("}");
//	                	
//	                    if (startPos > -1 && endPos > -1) {
//	                    	type = "variableUrlRequest";
//	                    	variableKey = api_url_adr.substring(startPos+1, endPos);	// Taxinvoice/{MGTKEY} 에서 "MGTKEY" 추출
//	                    }
	    	        
	            		String contentType = "";
	            		String type = "simpleRequest";
	            		String tempUrl = api_url_adr.trim();
	                    
	                    if (api_url_adr != null && !"".equals(api_url_adr.trim())) {
	                    	int varCount = tempUrl.length() - tempUrl.replace("{", "").length();
	                    	
	                    	if (varCount > 0) {
	                    		type = "variableUrlRequest";
	                    	}
	                    
	                    // PATH Variable 처리 추가
	                    if ("variableUrlRequest".equals(type)) {
	                    	if (tempUrl.indexOf("{") == 0) {
	                    		tempUrl = "/" + tempUrl;
	                    	}

	                    	// PathVariable 변수 목록 추출
	                    	String[] temp = tempUrl.split("\\{|\\}");
	                    	String[] varList = new String[varCount];

	                    	for (int idx=0; idx<varCount; idx++) {
	                    		varList[idx] = temp[2*idx+1];
	                    	}
	                    	
	                    	// restOption 생성
	                    	// {"type" : "variableUrlRequest", "uriVariables" : ["PARAM_1","PARAM_2"], "method" : "GET", "extraPath" : "api/v1/{PARAM_1}/{PARAM_2}"}
	                    	StringBuilder variableKey = new StringBuilder("");
	                    	for (int num = 0; num < varCount; num++) {
	                    		if (num != 0) variableKey.append(",");
	                    		
	                    		variableKey.append("\"");
	                    		variableKey.append(varList[num]);
	                    		variableKey.append("\"");
	                    	}
	                    	restOption = "{\"type\":\"" + type + "\",\"uriVariables\":[" + variableKey + "],\"method\":\"" + httpMethod + "\",\"extraPath\":\"" + api_url_adr.trim() + "\"}";
	                    	
	                    } else if (api_url_adr.startsWith("[form]")) {
	                    	contentType="\"contentType\":\"application/x-www-form-urlencoded\"";
	                    	api_url_adr = api_url_adr.replace("[form]", "").replace("[json]", "");
	                        restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\","+contentType+"}";
	                        
	                    } else if (api_url_adr.startsWith("[filter")) {
	                    	Pattern pattern = Pattern.compile("\\[filter:([^\\]]+)\\](.*)");
	                        Matcher matcher = pattern.matcher(api_url_adr);

	                        if (matcher.find()) {
	                            String filter = matcher.group(1);
	                            String apiPath = matcher.group(2);
	                            
	                        	api_url_adr = apiPath;
	                        	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\",\"filter\":\""+filter+"\"}"; 
	                        }
	                    } else {
	                    	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\"}";                    
	                    }
	                    
	                // sub URI 정보가 없는 경우
	                // {"type":"simpleRequest","extraPath":"","method":"post"}
	                } else {
	                	restOption = "{\"type\":\"" + type + "\",\"extraPath\":\"" + api_url_adr.trim() + "\",\"method\":\"" + httpMethod + "\"}";
	                }
	                    
	                logger.info("#### [restOpetion Info] "+ restOption);
	                /** End Modify by GHKIM (2023.06.05), Modify by GHKIM (2023.06.16) */
	                

	    	        String flowRouter = "BASEFC";
			    	/**
			    	 * 타발은 모두 BASEFC, 당발은 대외기관그룹코드인 경우 B2BFC
			    	 
	    	        if("1".equals(tb_ob_dscd)){
	    	        	if(b2BOrgGroups.indexOf(target_sys_cd)>-1)flowRouter = "B2BFC";
	    	        } 
	    	        */
	    	        //trn_type =1(동기 양방향),trn_type =2(비동기 양방향),trn_type =3(비동기 단방향)    	        
	    	        if("1".equals(trn_type) ){
							//TSEAIHE01
			    	        outSb01.append(interfaceS+";");
					    	outSb01.append(EAIBZWKDSTCD_1+";");
					    	outSb01.append("0;");
					    	outSb01.append(AS_YN_1+";");
					    	outSb01.append("SINGLE;");
					    	if(interfaceInfo_2 != null)outSb01.append((String)interfaceInfo_2.get("FLOWCTRLROUTNAME")+";"); //
					    	else outSb01.append("BASEFC;");
					    	outSb01.append("ONLINE;");
					    	outSb01.append("1;");
					    	outSb01.append(ADPTRGROUPNAME_100+";");
					    	outSb01.append("0;");
					    	outSb01.append("3;");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(interfaceName+";");
					    	outSb01.append("N;");
					    	outSb01.append(user_id+";");
					    	outSb01.append(user_id+";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append("\n");
					    	
					    	//TSEAIHE02 1LINE
			    	        outSb02.append(interfaceS+";");
			    	        outSb02.append("1;");
			    	        outSb02.append(AS_YN_2+";");
					    	outSb02.append(EAIBZWKDSTCD_1+";");
					    	outSb02.append("EAIDOM;");
					    	outSb02.append(";");
					    	outSb02.append(ADPTRGROUPNAME_200+";");
					    	outSb02.append("0;");
					    	if(loutNameTR01S!=null && !"".equals(loutNameTR01S))outSb02.append("1;"); //CHNGEONOT 변환유무 20210618 없음처리 0-없음, 1-있음
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01S+";");
					    	outSb02.append(";");
					    	if(loutNameTR01R!=null && !"".equals(loutNameTR01R))outSb02.append("1;"); //BASCRSPNSCHNGEONOT 기본응답변환유무 없음처리
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01R+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");  
					    	outSb02.append(";");
					    	outSb02.append("1;");
					    	outSb02.append(ADPTRCD_2+";");
					    	outSb02.append(PRPTY2VAL_2+";"); //TOUTVAL
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append("01;");
					    	outSb02.append(";");
					    	if(StringUtils.isNotBlank(restOption))outSb02.append(restOption+";");
					    	else if(interfaceInfo_2 != null)outSb02.append((String)interfaceInfo_2.get("RESTOPTION")+";");
					    	else outSb02.append(";");
						}else if("2".equals(trn_type) ){
			    	        //TSEAIHE01
			    	        outSb01.append(interfaceS+";");
					    	outSb01.append(EAIBZWKDSTCD_1+";");
					    	outSb01.append("0;");
					    	outSb01.append(AS_YN_1+";");
					    	outSb01.append("SINGLE;");
					    	if(interfaceInfo_2 != null) outSb01.append((String)interfaceInfo_2.get("FLOWCTRLROUTNAME")+";");
					    	else outSb01.append("BASEFC;");
					    	outSb01.append("ONLINE;");
					    	outSb01.append("1;");
					    	outSb01.append(ADPTRGROUPNAME_100+";");
					    	outSb01.append("0;");
					    	outSb01.append("3;");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(interfaceName+";");
					    	outSb01.append("N;");
					    	outSb01.append(user_id+";");
					    	outSb01.append(user_id+";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append("\n");
					    	
					    	//TSEAIHE02 1LINE
			    	        outSb02.append(interfaceS+";");
			    	        outSb02.append("1;");
			    	        outSb02.append(AS_YN_2+";");
					    	outSb02.append(EAIBZWKDSTCD_1+";");
					    	outSb02.append("EAIDOM;");
					    	outSb02.append(";");
					    	outSb02.append(ADPTRGROUPNAME_200+";");
					    	outSb02.append("0;");
					    	if(loutNameTR01S!=null && !"".equals(loutNameTR01S))outSb02.append("1;"); //CHNGEONOT 변환유무 20210618 없음처리 0-없음, 1-있음
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01S+";");
					    	outSb02.append(";");
					    	if(loutNameTR01R!=null && !"".equals(loutNameTR01R))outSb02.append("1;"); //BASCRSPNSCHNGEONOT 기본응답변환유무 없음처리
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01R+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append(";");
					    	outSb02.append("1;");
					    	outSb02.append(ADPTRCD_2+";");
					    	outSb02.append(PRPTY2VAL_2+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append("01;");
					    	outSb02.append(";");
					    	if(StringUtils.isNotBlank(restOption))outSb02.append(restOption+";");
					    	else if(interfaceInfo_2 != null) outSb02.append((String)interfaceInfo_2.get("RESTOPTION")+";");
					    	else outSb02.append(";");
					    	outSb02.append("\n");
					    	
					    	//TSEAIHE02 2LINE
					    	outSb02.append(interfaceS+";");
			    	        outSb02.append("2;");
			    	        outSb02.append(AS_YN_3+";");
					    	outSb02.append(EAIBZWKDSTCD_1+";");
					    	outSb02.append("EAIDOM;");
					    	outSb02.append(";");
					    	outSb02.append(ADPTRGROUPNAME_400+";");
					    	outSb02.append("0;");
//					    	if(loutNameTR01S!=null && !"".equals(loutNameTR01S))outSb02.append("1;"); //CHNGEONOT 변환유무 20210618 없음처리 0-없음, 1-있음
//					    	else outSb02.append("0;");
					    	outSb02.append("0;");
//					    	outSb02.append(loutNameTR01S+";");
					    	outSb02.append(";");
					    	outSb02.append(";");
//					    	if(loutNameTR01R!=null && !"".equals(loutNameTR01R))outSb02.append("1;"); //BASCRSPNSCHNGEONOT 기본응답변환유무 없음처리
//					    	else outSb02.append("0;");
					    	outSb02.append("0;");
//					    	outSb02.append(loutNameTR01R+";");
					    	outSb02.append(";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append(";");
					    	outSb02.append(";");
					    	outSb02.append(ADPTRCD_3+";");
					    	outSb02.append(PRPTY2VAL_2+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append("01;");
					    	outSb02.append(";");
					    	if(StringUtils.isNotBlank(restOption))outSb02.append(restOption+";");
					    	else if(interfaceInfo_3 != null)outSb02.append((String)interfaceInfo_3.get("RESTOPTION")+";");
					    	else outSb02.append(";");    						
						}else if("3".equals(trn_type) ){
							//TSEAIHE01
			    	        outSb01.append(interfaceS+";");
					    	outSb01.append(EAIBZWKDSTCD_1+";");
					    	outSb01.append("0;");
					    	outSb01.append(AS_YN_1+";");
					    	outSb01.append("SINGLE;");
					    	if(interfaceInfo_2 != null) outSb01.append((String)interfaceInfo_2.get("FLOWCTRLROUTNAME")+";");
					    	else outSb01.append("BASEFC;");
					    	
					    	outSb01.append("ONLINE;");
					    	outSb01.append("1;");
					    	outSb01.append(ADPTRGROUPNAME_100+";");
					    	outSb01.append("0;");
					    	outSb01.append("3;");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(interfaceName+";");
					    	outSb01.append("N;");
					    	outSb01.append(user_id+";");
					    	outSb01.append(user_id+";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(DateUtil.getDateTime()).append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append(";");
					    	outSb01.append("\n");
					    	
					    	//TSEAIHE02 1LINE
					    	outSb02.append(interfaceS+";");
			    	        outSb02.append("1;");
			    	        outSb02.append(AS_YN_2+";");
					    	outSb02.append(EAIBZWKDSTCD_1+";");
					    	outSb02.append("EAIDOM;");
					    	outSb02.append(";");
					    	outSb02.append(ADPTRGROUPNAME_200+";");
					    	outSb02.append("0;");
					    	if(loutNameTR01S!=null && !"".equals(loutNameTR01S))outSb02.append("1;"); //CHNGEONOT 변환유무 20210618 없음처리 0-없음, 1-있음
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01S+";");
					    	outSb02.append(";");
					    	if(loutNameTR01R!=null && !"".equals(loutNameTR01R))outSb02.append("1;"); //BASCRSPNSCHNGEONOT 기본응답변환유무 없음처리
					    	else outSb02.append("0;");
					    	outSb02.append(loutNameTR01R+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append(";");
					    	outSb02.append("1;");
					    	outSb02.append(ADPTRCD_3+";");
					    	outSb02.append(PRPTY2VAL_2+";");
					    	outSb02.append(";");
					    	outSb02.append("0;");
					    	outSb02.append("01;");
					    	outSb02.append(";");
					    	if(StringUtils.isNotBlank(restOption))outSb02.append(restOption+";");
					    	else if(interfaceInfo_2 != null) outSb02.append((String)interfaceInfo_2.get("RESTOPTION")+";");
					    	else outSb02.append(";");
						}
	    	        
	    	      //표준전문인경우만 타발인 경우.. 비표준 내부표준메시지 설정, 비표준은 무조건생겅
	    	        if (!isStandardYn || (isStandardYn && "2".equals(tb_ob_dscd)) ){
	    	        	/**************************************************
	    	    		 * 비표준 전문 테이블 20210427
	    	    		 * RestUrlAdapterGroupParseRequestAction.perform()에서 업무(채널)+기관 추출, 내부표준메시지 url key = 업무(채널)+기관 추출+url 로 사용한다.
	    	    		 * TSEAIHS04.BZWKSVCKEYNAME PK 라서 중복 URL 걸러야 함.
	    	    		 **************************************************/
	    	        	//
	    	        	String urlKey = null;
	    	        	if (ADPTRGROUPNAME_100 != null 
	    	            		&& ADPTRGROUPNAME_100.length() >= 4 
	    	            		&& ADPTRGROUPNAME_100.indexOf("{") >= 0
	    	            		&& ADPTRGROUPNAME_100.indexOf("}") >= 0
	    	            		&& ADPTRGROUPNAME_100.indexOf("{") < ADPTRGROUPNAME_100.indexOf("}")
	    	            		){
	    	            	String chnl = ADPTRGROUPNAME_100.substring(1,4);
	    	            	int start = ADPTRGROUPNAME_100.indexOf("{")+1;
	    	            	int end = ADPTRGROUPNAME_100.indexOf("}");
	    	            	String inst = ADPTRGROUPNAME_100.substring(start,end);
	    	            	urlKey = chnl + inst;
	    	            }
	    	        	
	    	        	hs04.append("\nTSEAIHS04\n");
	    	    		hs04.append("BZWKSVCKEYNAME;EAISVCNAME;\n");
	    	        	
	    	    		
	    	    		//String BZWKSVCKEYNAME = CamelCaseUtil.converCamelCaseWithBrace(ADPTRGROUPNAME_100,"_")+api_url_adr;
	    	        	/*
	    	        	 * POST, GET 대문자로 추가 20210629
	    	        	 */
	    	    		String BZWKSVCKEYNAME = null; 
	    	        	 //B2BFC 일경우 api url로 등록
	        	        if("B2BFC".equals(flowRouter) ){
	        	        	if(httpMethod != null && !"".equals(httpMethod))
	        	        		BZWKSVCKEYNAME = httpMethod.toUpperCase()+api_url_adr;
	        	        	else
	        	        		BZWKSVCKEYNAME = api_url_adr;
	        	        } else {
	        	        	
	        	        	//어댑터별 URL 등록
	        	        	BZWKSVCKEYNAME = urlKey;
	        	        	if(httpMethod != null && !"".equals(httpMethod) &&  ADPTRGROUPNAME_100.startsWith("_INB}") == false && ADPTRGROUPNAME_100.endsWith("{CBS}") == false && ADPTRGROUPNAME_100.endsWith("{EXT}") == false)
	        	        		BZWKSVCKEYNAME += httpMethod.toUpperCase();
	        	        	else if ( ADPTRGROUPNAME_100.startsWith("_INB}") == false && ADPTRGROUPNAME_100.endsWith("{CBS}") == false && ADPTRGROUPNAME_100.endsWith("{EXT}") == false ) {
	        	        		BZWKSVCKEYNAME += api_url_adr;
	        	        	} else {
	        	        		BZWKSVCKEYNAME = api_url_adr;
	        	        	}
	        	        	
	        	        }
	        	        
	        	        // 타발 인바운트의 경우에만 SET , WING 예외(기존코드 보존을 위함) 김성한
	        	        if (eimsGlobalVariableMap.get("tb_ob_dscd").equals("2") && ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") == false) { 
	        	        	rsltMap.put("stdMsgKey",BZWKSVCKEYNAME);//메세지키 Onl 동기화용..20210602	
	        	        }
	    	        	
	    	        	
	    	        	hs04.append(BZWKSVCKEYNAME+";"); //url key,, 이걸로 서비스 찾아간다.
	    	    		hs04.append(interfaceId+inter_type);
	    	    		hs04.append("\n");
	    	    		
	    	    		if(logger.isDebugEnabled()){
	    	    			logger.debug("####hs04:"+hs04.toString());
	    	    		}
	    	    		hs05.append("TSEAIHS05\n");
	    	    		hs05.append("BZWKSVCKEYNAME;COLUMNNAME;COLUMNVALUE;\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_SCNNO;\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_TLRNO;\n"); //송수신구분, 송신 S, 수신 R
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_PROCSRSLTRCMSSRVCID;\n"); //서비스ID
	    	        	hs05.append(BZWKSVCKEYNAME+";HEADER_MESGDMANDVCD;"+inter_type.substring(0,1)+"\n");//
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_SRVCID;"+interfaceId+"\n"); 
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_SYSOPRTENVDVCD;O\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_OTSDCHNLINSTCD;"+source_sys_cd+"\n"); //대외기관코드
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_GROUPCMPCD;000\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_ORTRRESTRYN;N\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_IFID;"+interfaceId+"\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_TXBRCD;\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_HMABDVCDv;"+inter_type.substring(1,2)+"\n");
	    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_RLTRBRCD;\n");
	    	        	
	    	        	if (eimsGlobalVariableMap.get("tb_ob_dscd").equals("2") && ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") == false) { // 타발 표준전문 값 SET : 김성한
		    	        	hs05.append(BZWKSVCKEYNAME+";HEADER_MD_KDCD;"+eimsGlobalVariableMap.get("md_kdcd")+"\n"); //매체코드
		    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_TRN_CD;"+eimsGlobalVariableMap.get("src_trn_cd")+"\n"); //거래코드
		    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_SRVC_ID;"+eimsGlobalVariableMap.get("inp_srvc_tlm_id")+"\n"); //서비스ID
		    	        	
		    	        	// Add by GHKIM (2023.08.10) - EIMS 등록정보중 수신시스템의 서버구분ID 값 추가
		    	        	hs05.append(BZWKSVCKEYNAME+";COMMON_RECP_SVR_DIS_ID;"+eimsGlobalVariableMap.get("recp_svr_dis_id")+"\n");	// 수신 시스템의 "서버구분ID"
		    	        	// End Add GHKIM (2023.08.10)
	    	        	}
	    	        
	    	        	
	    	        	if(logger.isDebugEnabled()){
	    	        		logger.debug("####hs05:"+hs05.toString());
	    	        	}
	    	        } else {
	    	        	//당발 비표준은 구분방법이..? 추가요청..json, xml인 경우
	    	        }
	    			
	    		} else if("message".equals(childNode.getName())){
	    			
	    			List<Element> messageNodeList = childNode.getChildren();
	    			for (int j=0;j<messageNodeList.size();j++){
	    				Element messageNode = messageNodeList.get(j);
	    				
	    				if("source_input".equals(messageNode.getName())){		//<source_input>
	    					
	    					List<Element> sourceInputNodeList = messageNode.getChildren();
	    					msgItemTrans(messageNode.getName(), sourceInputNodeList, outSbAS, frot_bzwr_cd_sub, loutNameAS, mappingOptionItemReq,itemAttrSourceInput);			
	    				} else if("target_input".equals(messageNode.getName())){ //<target_input>
	    					
	    					List<Element> targetinputNodeList = messageNode.getChildren();
	    					msgItemTrans(messageNode.getName(), targetinputNodeList, outSbKS, frot_bzwr_cd_sub, loutNameKS, null,itemAttrTargetInput);
	    					
	    				} else if("target_output".equals(messageNode.getName())){ //<target_output>
	    					List<Element> targetOutputNodeList = messageNode.getChildren();
	    					msgItemTrans(messageNode.getName(), targetOutputNodeList, outSbKR, frot_bzwr_cd_sub, loutNameKR, null,itemAttrTargetOutput);   					

	    				} else if("source_output".equals(messageNode.getName())){ //<source_output>
	    					List<Element> sourceoutputNodeList = messageNode.getChildren();
	    					msgItemTrans(messageNode.getName(), sourceoutputNodeList, outSbAR, frot_bzwr_cd_sub, loutNameAR, mappingOptionItemRes,itemAttrSourceOutput);
				
	    				} //"source_output" END
	    			}
	    			
	    		} else if("mapping".equals(childNode.getName())){
	    			List<Element> mappingNodeList = childNode.getChildren();
	    			
					for (int j=0;j<mappingNodeList.size();j++){ //<input_mapping> OR <output_mapping>
	    				Element mappingNode = mappingNodeList.get(j);
	    				
	    				if("input_mapping".equals(mappingNode.getName())){
	    					List<Element> inputmappingNodeList = mappingNode.getChildren();
	    					
	    					if (inputmappingNodeList == null || inputmappingNodeList.size() < 1)throw new Exception("No Input Mapping Error");
	    					
	    					//매핑변환
	    					mappingItemTrans(mappingNode.getName(), inputmappingNodeList, outSbTR03S, loutNameTR01S, loutNameKS, loutNameAS
	    							, mappingOptionItemReq, itemAttrSourceInput, itemAttrTargetInput, tb_ob_dscd);								
	    					
	    				} else if("output_mapping".equals(mappingNode.getName())){
	    					List<Element> outputmappingNodeList = mappingNode.getChildren();
	    					
	    					if (outputmappingNodeList == null || outputmappingNodeList.size() < 1)throw new Exception("No Output Mapping Error");
	    					
	    					//매핑변환
	    					mappingItemTrans(mappingNode.getName(),outputmappingNodeList, outSbTR03R, loutNameTR01R, loutNameAR, loutNameKR
	    							, mappingOptionItemRes, itemAttrTargetOutput, itemAttrSourceOutput, tb_ob_dscd);
	    					
	    				}
	    			}
	    		}
	    	}
	  			
	    	//File write
	    	StringBuffer outSbtotKS = new StringBuffer(); //출력할 string buffer
	    	StringBuffer outSbtotKR = new StringBuffer(); //출력할 string buffer
	    	StringBuffer outSbtotAS = new StringBuffer(); //출력할 string buffer
	    	StringBuffer outSbtotAR = new StringBuffer(); //출력할 string buffer
	    	
	    	StringBuffer outSbtotTS = new StringBuffer(); //출력할 string buffer
	    	StringBuffer outSbtotTR = new StringBuffer(); //출력할 string buffer
	    	
	    	StringBuffer outSbtotHE = new StringBuffer(); //출력할 string buffer
	    	
	    	BufferedWriter bwKS = null;
	    	BufferedWriter bwKR = null;
	    	BufferedWriter bwAS = null;
	    	BufferedWriter bwAR = null;    	
	    	BufferedWriter bwTS = null;
	    	BufferedWriter bwTR = null;
	    	
	    	BufferedWriter bwHE = null;
	    	
	    	outSbtotKS.append(outSb07KS.toString().replaceAll("@loutNameKS@",loutNameKS).replaceAll("@interfaceId_sub@",frot_bzwr_cd_sub)
	    			.replaceAll("@userId@", user_id).replaceAll("@dataTypeKS@", dataTypeTgt));
	    	outSbtotKS.append(outSbKS.toString().replaceAll("@loutNameKS@",loutNameKS));    	
	    	
	    	outSbtotKR.append(outSb07KR.toString().replaceAll("@loutNameKR@",loutNameKR).replaceAll("@interfaceId_sub@",frot_bzwr_cd_sub)
	    			.replaceAll("@userId@", user_id).replaceAll("@dataTypeKR@", dataTypeTgt));
	    	outSbtotKR.append(outSbKR.toString().replaceAll("@loutNameKR@",loutNameKR));
	    	
			outSbtotAS.append(outSb07AS.toString().replaceAll("@loutNameAS@",loutNameAS).replaceAll("@interfaceId_sub@",frot_bzwr_cd_sub)
	    			.replaceAll("@userId@", user_id).replaceAll("@dataTypeAS@", dataTypeSrc));
	    	outSbtotAS.append(outSbAS.toString().replaceAll("@loutNameAS@",loutNameAS));    	
	    	
			outSbtotAR.append(outSb07AR.toString().replaceAll("@loutNameAR@",loutNameAR).replaceAll("@interfaceId_sub@",frot_bzwr_cd_sub)
	    			.replaceAll("@userId@", user_id).replaceAll("@dataTypeAR@", dataTypeSrc));
	    	outSbtotAR.append(outSbAR.toString().replaceAll("@loutNameAR@",loutNameAR));
	    	
	    	outSbtotTS.append(outSbTR01S.toString().replaceAll("@loutNameTR01S@",loutNameTR01S).replaceAll("@userId@", user_id));
	    	outSbtotTS.append(outSbTR02S.toString().replaceAll("@loutNameTR01S@",loutNameTR01S).replaceAll("@loutNameAS@",loutNameAS).replaceAll("@loutNameKS@",loutNameKS));
	    	outSbtotTS.append(outSbTR03S.toString());
	    	
	    	outSbtotTR.append(outSbTR01R.toString().replaceAll("@loutNameTR01R@",loutNameTR01R).replaceAll("@userId@", user_id));
	    	outSbtotTR.append(outSbTR02R.toString().replaceAll("@loutNameTR01R@",loutNameTR01R).replaceAll("@loutNameAR@",loutNameAR).replaceAll("@loutNameKR@",loutNameKR));
	    	outSbtotTR.append(outSbTR03R.toString());
	    	
	    	outSbtotHE.append(outSb01.toString());
	    	outSbtotHE.append(outSb02.toString());
	    	outSbtotHE.append(hs04.toString());
	    	outSbtotHE.append(hs05.toString());
	    	    	
	    	File targetFileKS = null;
	    	File targetFileKR = null;
	    	File targetFileAS = null;
	    	File targetFileAR = null;
	    	File targetFileTS = null;
	    	File targetFileTR = null;
	    	File targetFileHE = null;
	    	
	    	try {
//	    		File targetFile = new File(targetPath+targetFileName);
//	    		bw = new BufferedWriter(new FileWriter(targetFile));
//	    		bw.write(outSbtot.toString());   
	    		
	    		targetFileKS = new File(targetPath+loutNameKS+".txt");
	    		bwKS = new BufferedWriter(new FileWriter(targetFileKS));
	    		bwKS.write(outSbtotKS.toString());
	    		
	    		targetFileKR = new File(targetPath+loutNameKR+".txt");
	    		bwKR = new BufferedWriter(new FileWriter(targetFileKR));
	    		bwKR.write(outSbtotKR.toString());
	    		
	    		targetFileAS = new File(targetPath+loutNameAS+".txt");
	    		bwAS = new BufferedWriter(new FileWriter(targetFileAS));
	    		bwAS.write(outSbtotAS.toString());
	    		
	    		targetFileAR = new File(targetPath+loutNameAR+".txt");
	    		bwAR = new BufferedWriter(new FileWriter(targetFileAR));
	    		bwAR.write(outSbtotAR.toString());
	    		
	    		targetFileTS = new File(pathT+loutNameTR01S+".txt");
	    		bwTS = new BufferedWriter(new FileWriter(targetFileTS));
	    		bwTS.write(outSbtotTS.toString());
	    		
	    		targetFileTR = new File(pathT+loutNameTR01R+".txt");
	    		bwTR = new BufferedWriter(new FileWriter(targetFileTR));
	    		bwTR.write(outSbtotTR.toString());
	    		
	    		targetFileHE = new File(pathT_1+interfaceS+".txt");
	    		bwHE = new BufferedWriter(new FileWriter(targetFileHE));
	    		bwHE.write(outSbtotHE.toString());
	    	
	    		
	    		
	    	} catch(Exception e){
	    		logger.error(e.getMessage(),e);
	    	} finally {
	    		bwKS.flush();
	    		bwKS.close();
	    		
	    		bwKR.flush();
	    		bwKR.close();
	    		
	    		bwAS.flush();
	    		bwAS.close();
	    		
	    		bwAR.flush();
	    		bwAR.close();
	    		
	    		bwTS.flush();
	    		bwTS.close();
	    		
	    		bwTR.flush();
	    		bwTR.close();
	    		
	    		bwHE.flush();
	    		bwHE.close();
	    	}
	    		
	    	
	    	String [] targetFilenames = new String [7];
	    	targetFilenames[0] =  targetFileKS.getName();
	    	targetFilenames[1] =  targetFileKR.getName();
	    	targetFilenames[2] =  targetFileAS.getName();
	    	targetFilenames[3] =  targetFileAR.getName();
	    	targetFilenames[4] =  targetFileTS.getName();
	    	targetFilenames[5] =  targetFileTR.getName();
	    	
	    	targetFilenames[6] =  targetFileHE.getName(); //interface 추가 20200114
	    	
	    	rsltMap.put("targetfilenames",targetFilenames);
	    	
	    	if(logger.isDebugEnabled()){
	    		logger.debug("####rsltMap : "+rsltMap.toString());
	    	}
	    	
	    	return rsltMap;

	    }

	    /**
	     * parseEaiXmlToTxt를 DTO 기반으로 대체한 메서드
	     * 파일 I/O 없이 DTO 객체로 직접 반환
	     *
	     * @param dt DataSourceType
	     * @param targetPath 대상 경로 (사용하지 않지만 호환성을 위해 유지)
	     * @param element XML Element
	     * @return ParsedDataDto 파싱된 데이터를 담은 DTO
	     * @throws Exception
	     */
	    // [수정 2025-12-27] DTO 기반 파싱 메소드
	    // [수정 2025-12-28] JPA 마이그레이션으로 DataSourceType 파라미터 제거
	    public ParsedDataDto parseEaiXmlToDto(String targetPath, Element element) throws Exception {

	    	ParsedDataDto parsedData = new ParsedDataDto();

	    	boolean isStandardYn = false;  //표준전문 여부

	    	// [수정 2025-12-27] jdom2 마이그레이션 - Element.getAttributeValue 사용
	    	String interfaceId = element.getAttributeValue("id");
	    	String interfaceName = element.getAttributeValue("name");

	    	String sendReceiveGb = "S";
	    	String interfaceId_sub = interfaceId.substring(0, 3);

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
	    	String dataTypeSrc = "BYTES";
	    	String dataTypeTgt = "UJSON";
	    	String srcDatType = "";
	    	String tgtDatType = "";

	    	String charEncodingSrc ="";
	    	String charEncodingTgt ="";

	    	String source_in_gridnm = "";
	    	String source_out_gridnm = "";

	    	String source_sys_cd    = "";
			String target_sys_cd     = "";
			String user_id = "";
			String mappedBzwkCd = "";

			String frot_bzwr_cd_sub = "";

	    	String decrypt_ency = "";
	    	String encrypt_ency = "";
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

	    	eimsGlobalVariableMap = new HashMap<String, Object>();
	    	eimsGlobalVariableMap.put("biz_code", "na");

	    	// Parse common section
	    	for (int i=0;i<nodeList.size();i++){
	    		Element childNode = nodeList.get(i);

				if("common".equals(childNode.getName())){

	    			String interface_sys_cd = "";

	    			List<Element> commonNodeList = childNode.getChildren();

	    			for (int m=0;m<commonNodeList.size();m++){
	    				Element itemNode = commonNodeList.get(m);
	    				if ("interface_sys_cd".equals(itemNode.getName())){
	    					interface_sys_cd = itemNode.getText();
	    				} else if("source_sys_cd".equals(itemNode.getName())){
	    					source_sys_cd = itemNode.getText();
	    				} else if("target_sys_cd".equals(itemNode.getName())){
	    					target_sys_cd = itemNode.getText();
	    				} else if("src_trn_cd".equals(itemNode.getName())){
	    					eimsGlobalVariableMap.put("src_trn_cd", itemNode.getText() == null ? "" : itemNode.getText());
	    				} else if("user_id".equals(itemNode.getName())){
	    					user_id = itemNode.getText();
						}  else if("inp_srvc_tlm_id".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("inp_srvc_tlm_id", itemNode.getText() == null ? "" : itemNode.getText());
						}
	    			}

	    			if(user_id == null || "".equals(user_id.trim()))user_id = "eims";

	    		} else if("attribute".equals(childNode.getName())){
	    			String interface_type = childNode.getAttributeValue("interface_type");

	    			List<Element> attributeNodeList = childNode.getChildren();

	    			String sm_frot_tmsg_bycl_cd = "";
	    			String recp_frot_tmsg_bycl_cd = "";
	    			String inter_type = "";
	    			String frot_ists_cd = "";
	    			String frot_bzwr_cd = "";
	    			String trn_type = "";
	    			String recp_svr_dis_id = "";
	    			String api_url_adr = "";
	    			String http_req_mtd_dscd = "";
	    			String restOption = "";

	    			for (int m=0;m<attributeNodeList.size();m++){
	    				Element itemNode = attributeNodeList.get(m);

	    				if("tb_ob_dscd".equals(itemNode.getName())){
	    					tb_ob_dscd = itemNode.getText();
	    					eimsGlobalVariableMap.put("tb_ob_dscd", tb_ob_dscd);
	    				}else if("sm_frot_tmsg_bycl_cd".equals(itemNode.getName())){
	    					sm_frot_tmsg_bycl_cd = itemNode.getText();
	    				}else if("recp_frot_tmsg_bycl_cd".equals(itemNode.getName())){
	    					recp_frot_tmsg_bycl_cd = itemNode.getText();
	    				}else if("frot_bzwr_cd".equals(itemNode.getName())){
	    					frot_bzwr_cd = itemNode.getText();
	    					eimsGlobalVariableMap.put("frot_bzwr_cd", itemNode.getText() == null ? "" : itemNode.getText());
	    				}else if("trn_type".equals(itemNode.getName())){
	    					trn_type = itemNode.getText();
	    				} else if("src_api_url_adr".equals(itemNode.getName())){
	    					api_url_adr = itemNode.getText();
	    				} else if("src_http_req_mtd_dscd".equals(itemNode.getName())){
	    					http_req_mtd_dscd = itemNode.getText();
	    				} else if("frot_ists_cd".equals(itemNode.getName())){
	    					frot_ists_cd = itemNode.getText();
	    					eimsGlobalVariableMap.put("frot_ists_cd",  itemNode.getText() == null ? "" :  itemNode.getText());
	    				} else if("src_dat_type".equals(itemNode.getName())){
	    					srcDatType = itemNode.getText();
	    				} else if("tgt_dat_type".equals(itemNode.getName())){
	    					tgtDatType = itemNode.getText();
	    				} else if("sm_chr_gth".equals(itemNode.getName())){
	    					charEncodingSrc = itemNode.getText();
	    				} else if("recp_chr_gth".equals(itemNode.getName())){
	    					charEncodingTgt = itemNode.getText();
	    			    } else if("md_kdcd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("md_kdcd", itemNode.getText() == null ? "" : itemNode.getText());
						} else if("frot_trn_dscd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("frot_trn_dscd", itemNode.getText() == null ? "" : itemNode.getText());
						} else if("ftlm_bycl_cd".equals(itemNode.getName())){
							eimsGlobalVariableMap.put("ftlm_bycl_cd", itemNode.getText() == null ? "" : itemNode.getText());
						} else if ("recp_svr_dis_id".equals(itemNode.getName())) {
							recp_svr_dis_id = itemNode.getText();
							eimsGlobalVariableMap.put("recp_svr_dis_id", itemNode.getText() == null ? "" : itemNode.getText());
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

	    			if ("J".equals(srcDatType)){
	    				if ("03".equals(charEncodingSrc))dataTypeSrc = "UJSON";
	    				else dataTypeSrc = "JSON";
	    			} else if ("F".equals(srcDatType)) {
	    				dataTypeSrc = "BYTES";
	    			} else if ("X".equals(srcDatType))dataTypeSrc = "XML";

	    			if ("J".equals(tgtDatType)){
	    				if ("03".equals(charEncodingTgt))dataTypeTgt = "UJSON";
	    				else dataTypeTgt = "JSON";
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

	    			//어댑터 처리 로직 (기존과 동일)
	    			List<Map<String, String>> adapterList  = AdapterselectList();
	    	        if( adapterList == null || adapterList.size() <= 0 ) {
	    				throw new BizException("어덥터리스트가 없습니다.");
	    			}

	    	        String ADPTRBZWKGROUPNAME = null;
	    	        String EAIBZWKDSTCD = null;
	    	        String ADPTRCD = null;
	    	        String ADPTRIODSTCD = null;
	    	        String OSIDINSTINO = null;
	    	        String ADPTRUSEYN = null;

	    	        String ADPTRGROUPNAME_100 = "";
	    	        String ADPTRGROUPNAME_200 = "";
	    	        String ADPTRGROUPNAME_300 = "";
	    	        String ADPTRGROUPNAME_400 = "";
	    	        String ADPTRGROUPNAME_100_1 = "";
	    	        String ADPTRGROUPNAME_200_1 = "";

	    	        String AS_YN_1 = "";
	    	        String AS_YN_2 = "";
	    	        String AS_YN_3 = "";
	    	        String EAIBZWKDSTCD_1 = "";
	    	        String ADPTRCD_2 = "";
	    	        String ADPTRCD_3 = "";

	    	        //업무구분 정보 조회
	    	        List<Map<String, String>> bzwrList = bzwrList();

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

		        	boolean find = false;
		        	boolean inbFind = false;

	    	        for (Map<String, String> adapterMap : adapterList)
	    			{
	    				ADPTRBZWKGROUPNAME = (String)adapterMap.get("ADPTRBZWKGROUPNAME");
	    				EAIBZWKDSTCD = (String)adapterMap.get("EAIBZWKDSTCD");
	    				ADPTRCD = (String)adapterMap.get("ADPTRCD");
	    				ADPTRIODSTCD = (String)adapterMap.get("ADPTRIODSTCD");
	    				OSIDINSTINO = (String)adapterMap.get("OSIDINSTINO");
	    				if(OSIDINSTINO != null)OSIDINSTINO = OSIDINSTINO.trim();
	    				else OSIDINSTINO = "";
	    				ADPTRUSEYN = (String)adapterMap.get("ADPTRUSEYN");

	    				if ("SOCKET_MONITOR".equals(ADPTRBZWKGROUPNAME)) continue;

	    				// 어댑터 선택 로직 (기존 parseEaiXmlToTxt와 동일)
	    				if ("2".equals(tb_ob_dscd) ){
							//타발
							if ("CBS".equals(target_sys_cd) && !"1".equals(trn_type)){
								if("2".equals(trn_type) ){
									if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14))
											&& "O".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) ){
										ADPTRGROUPNAME_200_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
								} else if("3".equals(trn_type) ){
									if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14))
											&& "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) ){
										ADPTRGROUPNAME_200_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
								}
							} else {
								if (target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)
										&& ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") )
								{
									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
									EAIBZWKDSTCD_1 = mappedBzwkCd;
									logger.debug("tb_ob_dscd:"+tb_ob_dscd+", MDS ADPTRGROUPNAME_200 seleted :"+ADPTRGROUPNAME_200);
									logger.debug("tb_ob_dscd:"+tb_ob_dscd+", EAIBZWKDSTCD_1 selected:"+EAIBZWKDSTCD_1);

								}  else if (!inbFind && target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) ) {
									if (ADPTRBZWKGROUPNAME.startsWith("_INB")) {
										ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										inbFind = true;
									}

									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
									EAIBZWKDSTCD_1 = mappedBzwkCd;
								}

								if (!"CBS".equals(target_sys_cd) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && recp_svr_dis_id.equals(ADPTRBZWKGROUPNAME.substring(16,19))) {
										ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										inbFind = true;
								}

								if (!inbFind && target_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)) {
									ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
									EAIBZWKDSTCD_1 = mappedBzwkCd;
									logger.error("tb_ob_dscd:"+tb_ob_dscd+", mappedBzwkCd:"+EAIBZWKDSTCD+", BZWKCD ADPTRGROUPNAME_200 seleted :"+ADPTRGROUPNAME_200);
									logger.error("tb_ob_dscd:"+tb_ob_dscd+", EAIBZWKDSTCD_1 selected:"+EAIBZWKDSTCD_1);
								}

								if ("2".equals(trn_type)) {
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) &&  "I".equals(ADPTRIODSTCD)) {
										ADPTRGROUPNAME_300 = ADPTRBZWKGROUPNAME;
									}
								}
							}

	    				    if ( OSIDINSTINO != null  && !"".equals(OSIDINSTINO) ){
		    					if (source_sys_cd.equals(OSIDINSTINO.trim()) && "I".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)
		    							&& ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING")){
		    						ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
		    					} else if ( ADPTRBZWKGROUPNAME.endsWith("{CBS}") &&
		    								interfaceId.startsWith("EXT") &&
		    								"I".equals(ADPTRIODSTCD) &&
		    								"CBS".equals(target_sys_cd) ){
		    							ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
		    							eimsGlobalVariableMap.put("biz_code", "INB");
		    					} else if ( ADPTRBZWKGROUPNAME.endsWith("{EXT}") &&
	    								interfaceId.startsWith("EXT") &&
	    								"I".equals(ADPTRIODSTCD)  ){
		    							ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
		    							eimsGlobalVariableMap.put("biz_code", "INB");
		    					}
		    				    this.eimsGlobalVariableMap.put("source_sys_cd", source_sys_cd);
			    				logger.debug("ADPTRGROUPNAME_100 ###################:"+ADPTRGROUPNAME_100);
		    				}
						} else {
							//당발
							if ("CBS".equals(source_sys_cd) && !"1".equals(trn_type)){
								if("2".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) ){
					    				logger.debug("ADPTRBZWKGROUPNAME !!!!!!!!:"+ADPTRBZWKGROUPNAME);
					    				logger.debug("target_sys_cd !!!!!!!!:"+target_sys_cd);
					    				logger.debug("ADPTRBZWKGROUPNAME.substring(1,4) !!!!!!!!:"+ADPTRBZWKGROUPNAME.substring(1,4));

										if("WING".equals(target_sys_cd) && "FRM".equals(ADPTRBZWKGROUPNAME.substring(1,4)) ){
											ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
											if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd;
										}else if(!"WING".equals(target_sys_cd) && "EXI".equals(ADPTRBZWKGROUPNAME.substring(1,4)) ){
											ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
											if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd;
										}
									} else if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "O".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) ){
										ADPTRGROUPNAME_400 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
								} else if("3".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && "WBT".equals(ADPTRCD) ){
										ADPTRGROUPNAME_100_1 = ADPTRBZWKGROUPNAME;
										if(mappedBzwkCd.equals(EAIBZWKDSTCD))ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
								}
							} else {
								if("1".equals(trn_type) ) {
									if (find==false && "IN_NET".equals(ADPTRBZWKGROUPNAME.substring(5,11)) && source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD)) {
											ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
											EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "Sy".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD)) {
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
										find = true;
									}

								} else if("2".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD)
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) &&  "O".equals(ADPTRIODSTCD)
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_400 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = EAIBZWKDSTCD;
									}
								} else if("3".equals(trn_type) ){
									if (source_sys_cd.equals(ADPTRBZWKGROUPNAME.substring(16,19)) && "As".equals(ADPTRBZWKGROUPNAME.substring(12,14)) && "I".equals(ADPTRIODSTCD)
											&& mappedBzwkCd.equals(EAIBZWKDSTCD)){
										ADPTRGROUPNAME_100 = ADPTRBZWKGROUPNAME;
										EAIBZWKDSTCD_1 = mappedBzwkCd;
									}
								}
							}

	    				    if ( !"".equals(OSIDINSTINO) && OSIDINSTINO != null ){
								if (target_sys_cd.equals(OSIDINSTINO) && "O".equals(ADPTRIODSTCD) && mappedBzwkCd.equals(EAIBZWKDSTCD) ){
		    						ADPTRGROUPNAME_200 = ADPTRBZWKGROUPNAME;
		    					}
		    				}
		    			}
	    	        }

	    	        logger.error("[INFO] 배포정보 : 인터페이스 [" + interfaceId + "], 서버구분ID [" + recp_svr_dis_id + "], 업무구분 [" + mappedBzwkCd + "], 기동어댑터 [" + ADPTRGROUPNAME_100 + "], 수동어댑터 [" + ADPTRGROUPNAME_200 + "]");

	    	        if("".equals(ADPTRGROUPNAME_100))ADPTRGROUPNAME_100 = ADPTRGROUPNAME_100_1;
	    	        if("".equals(ADPTRGROUPNAME_200))ADPTRGROUPNAME_200 = ADPTRGROUPNAME_200_1;

	    	        logger.debug("ADPTRGROUPNAME_100 ###################:"+ADPTRGROUPNAME_100);
	    	        logger.debug("ADPTRGROUPNAME_200 ###################:"+ADPTRGROUPNAME_200);
	    	        logger.debug("ADPTRGROUPNAME_300 ###################:"+ADPTRGROUPNAME_300);
	    	        logger.debug("ADPTRGROUPNAME_400 ###################:"+ADPTRGROUPNAME_400);

	    	        String adptrbzwkgroupname = "";
	    	        adptrbzwkgroupname = ADPTRGROUPNAME_200;
	    	        List<Map<String, String>> AdapterPropList  = selectListByAdapterGroupName(adptrbzwkgroupname);

	    	        String PRPTYNAME = null;
	    	        String PRPTY2VAL = null;
	    	        String PRPTYNAME_1 = "";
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

	    	        List<Map<String, Object>> interfaceAdapList  = interfaceAdapterList( interfaceS );

	    	        Map<String,Object> interfaceInfo_2 = null;
	    	        Map<String,Object> interfaceInfo_3 = null;

	    	        if( interfaceAdapList == null || interfaceAdapList.size() <= 0 ) {
	    	        	logger.debug("#######TSEAIHE02 InterfaceAdapList Table Not List##########");
	    			}else{
	    				for (int o = 0; o < interfaceAdapList.size() ; o++)
	    	    		{
	    	    	        	if(ADPTRGROUPNAME_200.equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
	    	    	        		interfaceInfo_2 = interfaceAdapList.get(o);
		    	        		} else if (ADPTRGROUPNAME_400.equals((String)interfaceAdapList.get(o).get("PSVSYSADPTRBZWKGROUPNAME"))){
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

	    	        //어댑터에 따른 SYNC/ASYN 구분값 세팅
	    	        if ( "As".equals(ADPTRGROUPNAME_100.substring(12,14))){
	    	        	AS_YN_1 = "ASYN";
	    	        }else {
	    	        	AS_YN_1 = "SYNC";
	    	        }

	    	        if ( "As".equals(ADPTRGROUPNAME_200.substring(12,14))){
	    	        	AS_YN_2 = "ASYN";
	    	        }else {
	    	        	AS_YN_2 = "SYNC";
	    	        }

	    	        if (ADPTRGROUPNAME_400 != null
	    	        		&& !"".equals(ADPTRGROUPNAME_400)
	    	        		&& "As".equals(ADPTRGROUPNAME_400.substring(12,14))){
	    	        	AS_YN_3 = "ASYN";
	    	        }else {
	    	        	AS_YN_3 = "SYNC";
	    	        }

	    	        if ( "RST".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "RESTOUT";
	    	        }else if ( "WBT".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "WEBTOUT";
	    	        }else if ( "NET".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "SOCKETOUT";
	    	        }else if ( "HTT".equals(ADPTRGROUPNAME_200.substring(8,11))){
	    	        	ADPTRCD_2 = "HTTPOUT";
	    	        }

	    	        if (ADPTRGROUPNAME_400 != null && !"".equals(ADPTRGROUPNAME_400)  ){
		    	        if ( "RST".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "RESTOUT";
		    	        }else if ( "WBT".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "WEBTOUT";
		    	        }else if ( "NET".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "SOCKETOUT";
		    	        }else if ( "HTT".equals(ADPTRGROUPNAME_400.substring(8,11))){
		    	        	ADPTRCD_3 = "HTTPOUT";
		    	        }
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
	    	         */
            		String contentType = "";
            		String type = "simpleRequest";
            		String tempUrl = api_url_adr.trim();

                    if (api_url_adr != null && !"".equals(api_url_adr.trim())) {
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
                    	restOption = "{\"type\":\"" + type + "\",\"uriVariables\":[" + variableKey + "],\"method\":\"" + httpMethod + "\",\"extraPath\":\"" + api_url_adr.trim() + "\"}";

                    } else if (api_url_adr.startsWith("[form]")) {
                    	contentType="\"contentType\":\"application/x-www-form-urlencoded\"";
                    	api_url_adr = api_url_adr.replace("[form]", "").replace("[json]", "");
                        restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\","+contentType+"}";

                    } else if (api_url_adr.startsWith("[filter")) {
                    	Pattern pattern = Pattern.compile("\\[filter:([^\\]]+)\\](.*)");
                        Matcher matcher = pattern.matcher(api_url_adr);

                        if (matcher.find()) {
                            String filter = matcher.group(1);
                            String apiPath = matcher.group(2);

                        	api_url_adr = apiPath;
                        	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\",\"filter\":\""+filter+"\"}";
                        }
                    } else {
                    	restOption = "{\"type\":\""+type+"\",\"extraPath\":\""+api_url_adr.trim()+"\",\"method\":\""+httpMethod+"\"}";
                    }

                } else {
                	restOption = "{\"type\":\"" + type + "\",\"extraPath\":\"" + api_url_adr.trim() + "\",\"method\":\"" + httpMethod + "\"}";
                }

                logger.info("#### [restOpetion Info] "+ restOption);

	    	        String flowRouter = "BASEFC";

	    	        // TSEAIHE01 데이터 생성
	    	        if("1".equals(trn_type) ){
						HashMap<String, String> he01 = new HashMap<>();
						he01.put("EAISVCNAME", interfaceS);
						he01.put("EAIBZWKDSTCD", EAIBZWKDSTCD_1);
						he01.put("SVCHMSEONOT", "0");
						he01.put("SVCMOTIVUSEDSTCD", AS_YN_1);
						he01.put("SVCPRCESDSTICNAME", "SINGLE");
						he01.put("FLOWCTRLROUTNAME", interfaceInfo_2 != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC");
						he01.put("INTGRADSTICNAME", "ONLINE");
						he01.put("SVCBFCLMNLOGYN", "1");
						he01.put("GSTATSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_100);
						he01.put("SEVRLOGLVELNO", "0");
						he01.put("SVCLOGLVELNO", "3");
						he01.put("ERREAISVCNAME", "");
						he01.put("DMNDERRCHNGIDNAME", "");
						he01.put("DMNDERRFLDNAME", "");
						he01.put("RSPNSERRCHNGIDNAME", "");
						he01.put("RSPNSERRFLDNAME", "");
						he01.put("EAISVCDESC", interfaceName);
						he01.put("SIMYN", "N");
						he01.put("CREATEBY", user_id);
						he01.put("UPDATEBY", user_id);
						he01.put("DEVUSERID", "");
						he01.put("BANKUSERID", "");
						he01.put("CREATEON", DateUtil.getDateTime());
						he01.put("UPDATEON", DateUtil.getDateTime());
						he01.put("REQCHGR", "");
						he01.put("REQCHGRTLNO", "");
						he01.put("RESCHGR", "");
						he01.put("RESCHGRTLNO", "");
						interfaceData.addTableData("TSEAIHE01", he01);

						// TSEAIHE02 데이터 생성
						HashMap<String, String> he02 = new HashMap<>();
						he02.put("EAISVCNAME", interfaceS);
						he02.put("SVCPRCSSNO", "1");
						he02.put("PSVINTFACDSTICNAME", AS_YN_2);
						he02.put("PSVSYSBZWKDSTCD", EAIBZWKDSTCD_1);
						he02.put("PSVSYSIDNAME", "EAIDOM");
						he02.put("PSVSYSSVCDSTICNAME", "");
						he02.put("PSVSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_200);
						he02.put("FLOVRYN", "0");
						he02.put("CHNGEONOT", loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0");
						he02.put("CHNGMSGIDNAME", loutNameTR01S);
						he02.put("BASCRSPNSMSGCMPRCTNT", "");
						he02.put("BASCRSPNSCHNGEONOT", loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0");
						he02.put("BASCRSPNSCHNGMSGIDNAME", loutNameTR01R);
						he02.put("ERRRSPNSMSGCMPRCTNT", "");
						he02.put("ERRRSPNSCHNGEONOT", "0");
						he02.put("ERRRSPNSCHNGMSGIDNAME", "");
						he02.put("NEXTSVCPRCSSNO", "1");
						he02.put("OUTBNDROUTNAME", ADPTRCD_2);
						he02.put("TOUTVAL", PRPTY2VAL_2);
						he02.put("CMPENSVCPRCSSDSTICNAME", "");
						he02.put("SUPPLDELYN", "0");
						he02.put("HDRCTRLDSTCD", "01");
						he02.put("HDRREFCLSNAME", "");
						he02.put("RESTOPTION", StringUtils.isNotBlank(restOption) ? restOption : (interfaceInfo_2 != null ? (String)interfaceInfo_2.get("RESTOPTION") : ""));
						interfaceData.addTableData("TSEAIHE02", he02);

					}else if("2".equals(trn_type) ){
						HashMap<String, String> he01 = new HashMap<>();
						he01.put("EAISVCNAME", interfaceS);
						he01.put("EAIBZWKDSTCD", EAIBZWKDSTCD_1);
						he01.put("SVCHMSEONOT", "0");
						he01.put("SVCMOTIVUSEDSTCD", AS_YN_1);
						he01.put("SVCPRCESDSTICNAME", "SINGLE");
						he01.put("FLOWCTRLROUTNAME", interfaceInfo_2 != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC");
						he01.put("INTGRADSTICNAME", "ONLINE");
						he01.put("SVCBFCLMNLOGYN", "1");
						he01.put("GSTATSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_100);
						he01.put("SEVRLOGLVELNO", "0");
						he01.put("SVCLOGLVELNO", "3");
						he01.put("ERREAISVCNAME", "");
						he01.put("DMNDERRCHNGIDNAME", "");
						he01.put("DMNDERRFLDNAME", "");
						he01.put("RSPNSERRCHNGIDNAME", "");
						he01.put("RSPNSERRFLDNAME", "");
						he01.put("EAISVCDESC", interfaceName);
						he01.put("SIMYN", "N");
						he01.put("CREATEBY", user_id);
						he01.put("UPDATEBY", user_id);
						he01.put("DEVUSERID", "");
						he01.put("BANKUSERID", "");
						he01.put("CREATEON", DateUtil.getDateTime());
						he01.put("UPDATEON", DateUtil.getDateTime());
						he01.put("REQCHGR", "");
						he01.put("REQCHGRTLNO", "");
						he01.put("RESCHGR", "");
						he01.put("RESCHGRTLNO", "");
						interfaceData.addTableData("TSEAIHE01", he01);

						// TSEAIHE02 1LINE
						HashMap<String, String> he02_1 = new HashMap<>();
						he02_1.put("EAISVCNAME", interfaceS);
						he02_1.put("SVCPRCSSNO", "1");
						he02_1.put("PSVINTFACDSTICNAME", AS_YN_2);
						he02_1.put("PSVSYSBZWKDSTCD", EAIBZWKDSTCD_1);
						he02_1.put("PSVSYSIDNAME", "EAIDOM");
						he02_1.put("PSVSYSSVCDSTICNAME", "");
						he02_1.put("PSVSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_200);
						he02_1.put("FLOVRYN", "0");
						he02_1.put("CHNGEONOT", loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0");
						he02_1.put("CHNGMSGIDNAME", loutNameTR01S);
						he02_1.put("BASCRSPNSMSGCMPRCTNT", "");
						he02_1.put("BASCRSPNSCHNGEONOT", loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0");
						he02_1.put("BASCRSPNSCHNGMSGIDNAME", loutNameTR01R);
						he02_1.put("ERRRSPNSMSGCMPRCTNT", "");
						he02_1.put("ERRRSPNSCHNGEONOT", "0");
						he02_1.put("ERRRSPNSCHNGMSGIDNAME", "");
						he02_1.put("NEXTSVCPRCSSNO", "1");
						he02_1.put("OUTBNDROUTNAME", ADPTRCD_2);
						he02_1.put("TOUTVAL", PRPTY2VAL_2);
						he02_1.put("CMPENSVCPRCSSDSTICNAME", "");
						he02_1.put("SUPPLDELYN", "0");
						he02_1.put("HDRCTRLDSTCD", "01");
						he02_1.put("HDRREFCLSNAME", "");
						he02_1.put("RESTOPTION", StringUtils.isNotBlank(restOption) ? restOption : (interfaceInfo_2 != null ? (String)interfaceInfo_2.get("RESTOPTION") : ""));
						interfaceData.addTableData("TSEAIHE02", he02_1);

						// TSEAIHE02 2LINE
						HashMap<String, String> he02_2 = new HashMap<>();
						he02_2.put("EAISVCNAME", interfaceS);
						he02_2.put("SVCPRCSSNO", "2");
						he02_2.put("PSVINTFACDSTICNAME", AS_YN_3);
						he02_2.put("PSVSYSBZWKDSTCD", EAIBZWKDSTCD_1);
						he02_2.put("PSVSYSIDNAME", "EAIDOM");
						he02_2.put("PSVSYSSVCDSTICNAME", "");
						he02_2.put("PSVSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_400);
						he02_2.put("FLOVRYN", "0");
						he02_2.put("CHNGEONOT", "0");
						he02_2.put("CHNGMSGIDNAME", "");
						he02_2.put("BASCRSPNSMSGCMPRCTNT", "");
						he02_2.put("BASCRSPNSCHNGEONOT", "0");
						he02_2.put("BASCRSPNSCHNGMSGIDNAME", "");
						he02_2.put("ERRRSPNSMSGCMPRCTNT", "");
						he02_2.put("ERRRSPNSCHNGEONOT", "0");
						he02_2.put("ERRRSPNSCHNGMSGIDNAME", "");
						he02_2.put("NEXTSVCPRCSSNO", "");
						he02_2.put("OUTBNDROUTNAME", ADPTRCD_3);
						he02_2.put("TOUTVAL", PRPTY2VAL_2);
						he02_2.put("CMPENSVCPRCSSDSTICNAME", "");
						he02_2.put("SUPPLDELYN", "0");
						he02_2.put("HDRCTRLDSTCD", "01");
						he02_2.put("HDRREFCLSNAME", "");
						he02_2.put("RESTOPTION", StringUtils.isNotBlank(restOption) ? restOption : (interfaceInfo_3 != null ? (String)interfaceInfo_3.get("RESTOPTION") : ""));
						interfaceData.addTableData("TSEAIHE02", he02_2);

					}else if("3".equals(trn_type) ){
						HashMap<String, String> he01 = new HashMap<>();
						he01.put("EAISVCNAME", interfaceS);
						he01.put("EAIBZWKDSTCD", EAIBZWKDSTCD_1);
						he01.put("SVCHMSEONOT", "0");
						he01.put("SVCMOTIVUSEDSTCD", AS_YN_1);
						he01.put("SVCPRCESDSTICNAME", "SINGLE");
						he01.put("FLOWCTRLROUTNAME", interfaceInfo_2 != null ? (String)interfaceInfo_2.get("FLOWCTRLROUTNAME") : "BASEFC");
						he01.put("INTGRADSTICNAME", "ONLINE");
						he01.put("SVCBFCLMNLOGYN", "1");
						he01.put("GSTATSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_100);
						he01.put("SEVRLOGLVELNO", "0");
						he01.put("SVCLOGLVELNO", "3");
						he01.put("ERREAISVCNAME", "");
						he01.put("DMNDERRCHNGIDNAME", "");
						he01.put("DMNDERRFLDNAME", "");
						he01.put("RSPNSERRCHNGIDNAME", "");
						he01.put("RSPNSERRFLDNAME", "");
						he01.put("EAISVCDESC", interfaceName);
						he01.put("SIMYN", "N");
						he01.put("CREATEBY", user_id);
						he01.put("UPDATEBY", user_id);
						he01.put("DEVUSERID", "");
						he01.put("BANKUSERID", "");
						he01.put("CREATEON", DateUtil.getDateTime());
						he01.put("UPDATEON", DateUtil.getDateTime());
						he01.put("REQCHGR", "");
						he01.put("REQCHGRTLNO", "");
						he01.put("RESCHGR", "");
						he01.put("RESCHGRTLNO", "");
						interfaceData.addTableData("TSEAIHE01", he01);

						// TSEAIHE02 1LINE
						HashMap<String, String> he02 = new HashMap<>();
						he02.put("EAISVCNAME", interfaceS);
						he02.put("SVCPRCSSNO", "1");
						he02.put("PSVINTFACDSTICNAME", AS_YN_2);
						he02.put("PSVSYSBZWKDSTCD", EAIBZWKDSTCD_1);
						he02.put("PSVSYSIDNAME", "EAIDOM");
						he02.put("PSVSYSSVCDSTICNAME", "");
						he02.put("PSVSYSADPTRBZWKGROUPNAME", ADPTRGROUPNAME_200);
						he02.put("FLOVRYN", "0");
						he02.put("CHNGEONOT", loutNameTR01S!=null && !"".equals(loutNameTR01S) ? "1" : "0");
						he02.put("CHNGMSGIDNAME", loutNameTR01S);
						he02.put("BASCRSPNSMSGCMPRCTNT", "");
						he02.put("BASCRSPNSCHNGEONOT", loutNameTR01R!=null && !"".equals(loutNameTR01R) ? "1" : "0");
						he02.put("BASCRSPNSCHNGMSGIDNAME", loutNameTR01R);
						he02.put("ERRRSPNSMSGCMPRCTNT", "");
						he02.put("ERRRSPNSCHNGEONOT", "0");
						he02.put("ERRRSPNSCHNGMSGIDNAME", "");
						he02.put("NEXTSVCPRCSSNO", "1");
						he02.put("OUTBNDROUTNAME", ADPTRCD_3);
						he02.put("TOUTVAL", PRPTY2VAL_2);
						he02.put("CMPENSVCPRCSSDSTICNAME", "");
						he02.put("SUPPLDELYN", "0");
						he02.put("HDRCTRLDSTCD", "01");
						he02.put("HDRREFCLSNAME", "");
						he02.put("RESTOPTION", StringUtils.isNotBlank(restOption) ? restOption : (interfaceInfo_2 != null ? (String)interfaceInfo_2.get("RESTOPTION") : ""));
						interfaceData.addTableData("TSEAIHE02", he02);
					}

	    	      // 비표준 전문 테이블
	    	        if (!isStandardYn || (isStandardYn && "2".equals(tb_ob_dscd)) ){
	    	        	String urlKey = null;
	    	        	if (ADPTRGROUPNAME_100 != null
	    	            		&& ADPTRGROUPNAME_100.length() >= 4
	    	            		&& ADPTRGROUPNAME_100.indexOf("{") >= 0
	    	            		&& ADPTRGROUPNAME_100.indexOf("}") >= 0
	    	            		&& ADPTRGROUPNAME_100.indexOf("{") < ADPTRGROUPNAME_100.indexOf("}")
	    	            		){
	    	            	String chnl = ADPTRGROUPNAME_100.substring(1,4);
	    	            	int start = ADPTRGROUPNAME_100.indexOf("{")+1;
	    	            	int end = ADPTRGROUPNAME_100.indexOf("}");
	    	            	String inst = ADPTRGROUPNAME_100.substring(start,end);
	    	            	urlKey = chnl + inst;
	    	            }

	    	    		String BZWKSVCKEYNAME = null;
	        	         //B2BFC 일경우 api url로 등록
	        	        if("B2BFC".equals(flowRouter) ){
	        	        	if(httpMethod != null && !"".equals(httpMethod))
	        	        		BZWKSVCKEYNAME = httpMethod.toUpperCase()+api_url_adr;
	        	        	else
	        	        		BZWKSVCKEYNAME = api_url_adr;
	        	        } else {
	        	        	//어댑터별 URL 등록
	        	        	BZWKSVCKEYNAME = urlKey;
	        	        	if(httpMethod != null && !"".equals(httpMethod) &&  ADPTRGROUPNAME_100.startsWith("_INB}") == false && ADPTRGROUPNAME_100.endsWith("{CBS}") == false && ADPTRGROUPNAME_100.endsWith("{EXT}") == false)
	        	        		BZWKSVCKEYNAME += httpMethod.toUpperCase();
	        	        	else if ( ADPTRGROUPNAME_100.startsWith("_INB}") == false && ADPTRGROUPNAME_100.endsWith("{CBS}") == false && ADPTRGROUPNAME_100.endsWith("{EXT}") == false ) {
	        	        		BZWKSVCKEYNAME += api_url_adr;
	        	        	} else {
	        	        		BZWKSVCKEYNAME = api_url_adr;
	        	        	}
	        	        }

	        	        if (eimsGlobalVariableMap.get("tb_ob_dscd").equals("2") && ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") == false) {
	        	        	parsedData.setStdMsgKey(BZWKSVCKEYNAME);
	        	        }

	    	        	// TSEAIHS04
	    	        	HashMap<String, String> hs04 = new HashMap<>();
	    	        	hs04.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        	hs04.put("EAISVCNAME", interfaceId+inter_type);
	    	        	interfaceData.addTableData("TSEAIHS04", hs04);

	    	        	// TSEAIHS05
	    	        	String[] hs05Columns = {
	    	        		"COMMON_SCNNO", "COMMON_TLRNO", "COMMON_PROCSRSLTRCMSSRVCID",
	    	        		"COMMON_SRVCID", "COMMON_SYSOPRTENVDVCD", "COMMON_OTSDCHNLINSTCD",
	    	        		"COMMON_GROUPCMPCD", "COMMON_ORTRRESTRYN", "COMMON_IFID",
	    	        		"COMMON_TXBRCD", "COMMON_RLTRBRCD"
	    	        	};
	    	        	String[] hs05Values = {
	    	        		"", "", "", interfaceId, "O", source_sys_cd, "000", "N", interfaceId, "", ""
	    	        	};

	    	        	for (int idx = 0; idx < hs05Columns.length; idx++) {
	    	        		HashMap<String, String> hs05 = new HashMap<>();
	    	        		hs05.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        		hs05.put("COLUMNNAME", hs05Columns[idx]);
	    	        		hs05.put("COLUMNVALUE", hs05Values[idx]);
	    	        		interfaceData.addTableData("TSEAIHS05", hs05);
	    	        	}

	    	        	HashMap<String, String> hs05_1 = new HashMap<>();
	    	        	hs05_1.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        	hs05_1.put("COLUMNNAME", "HEADER_MESGDMANDVCD");
	    	        	hs05_1.put("COLUMNVALUE", inter_type.substring(0,1));
	    	        	interfaceData.addTableData("TSEAIHS05", hs05_1);

	    	        	HashMap<String, String> hs05_2 = new HashMap<>();
	    	        	hs05_2.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
	    	        	hs05_2.put("COLUMNNAME", "COMMON_HMABDVCDv");
	    	        	hs05_2.put("COLUMNVALUE", inter_type.substring(1,2));
	    	        	interfaceData.addTableData("TSEAIHS05", hs05_2);

	    	        	if (eimsGlobalVariableMap.get("tb_ob_dscd").equals("2") && ((String)eimsGlobalVariableMap.get("frot_ists_cd")).equals("WING") == false) {
		    	        	HashMap<String, String> hs05_3 = new HashMap<>();
		    	        	hs05_3.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
		    	        	hs05_3.put("COLUMNNAME", "HEADER_MD_KDCD");
		    	        	hs05_3.put("COLUMNVALUE", (String)eimsGlobalVariableMap.get("md_kdcd"));
		    	        	interfaceData.addTableData("TSEAIHS05", hs05_3);

		    	        	HashMap<String, String> hs05_4 = new HashMap<>();
		    	        	hs05_4.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
		    	        	hs05_4.put("COLUMNNAME", "COMMON_TRN_CD");
		    	        	hs05_4.put("COLUMNVALUE", (String)eimsGlobalVariableMap.get("src_trn_cd"));
		    	        	interfaceData.addTableData("TSEAIHS05", hs05_4);

		    	        	HashMap<String, String> hs05_5 = new HashMap<>();
		    	        	hs05_5.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
		    	        	hs05_5.put("COLUMNNAME", "COMMON_SRVC_ID");
		    	        	hs05_5.put("COLUMNVALUE", (String)eimsGlobalVariableMap.get("inp_srvc_tlm_id"));
		    	        	interfaceData.addTableData("TSEAIHS05", hs05_5);

		    	        	HashMap<String, String> hs05_6 = new HashMap<>();
		    	        	hs05_6.put("BZWKSVCKEYNAME", BZWKSVCKEYNAME);
		    	        	hs05_6.put("COLUMNNAME", "COMMON_RECP_SVR_DIS_ID");
		    	        	hs05_6.put("COLUMNVALUE", (String)eimsGlobalVariableMap.get("recp_svr_dis_id"));
		    	        	interfaceData.addTableData("TSEAIHS05", hs05_6);
	    	        	}
	    	        }

	    		} else if("message".equals(childNode.getName())){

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

	    	// Root 레이아웃 아이템 추가
	    	HashMap<String, String> rootItem = new HashMap<>();
	    	rootItem.put("LOUTNAME", loutName);
	    	rootItem.put("LOUTITEMNAME", loutName);
	    	rootItem.put("LOUTITEMSERNO", "0");
	    	rootItem.put("LOUTITEMIDNAME", "1000");
	    	rootItem.put("PARNTLOUTITEMIDNAME", "0");
	    	rootItem.put("LOUTITEMDESC", loutName);
	    	rootItem.put("LOUTITEMNODEPTRNIDNAME", "2201");
	    	rootItem.put("LOUTITEMPTRNIDNAME", "2100");
	    	rootItem.put("LOUTITEMPATHNAME", "");
	    	rootItem.put("LOUTITEMLENCNT", "0");
	    	rootItem.put("LOUTITEMREFINFO", "");
	    	rootItem.put("LOUTITEMREFINFO2", "");
	    	rootItem.put("LOUTITEMOCCURPTRNDSTCD", "");
	    	rootItem.put("LOUTITEMMAXOCCURNOITM", "0");
	    	rootItem.put("LOUTITEMMINOCCURNOITM", "0");
	    	rootItem.put("LOUTITEMBASCVAL", "");
	    	rootItem.put("LOUTITEMMSKYN", "");
	    	rootItem.put("LYOUTDPTCNT", "1");
	    	rootItem.put("DECPTLENCNT", "0");
	    	rootItem.put("LYOUTITEMREFPTRNIDNAME", "");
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
		    		headerItem.put("LOUTITEMNODEPTRNIDNAME", "2202");
		    		headerItem.put("LOUTITEMPTRNIDNAME", "2100");
		    		headerItem.put("LOUTITEMPATHNAME", "");
		    		headerItem.put("LOUTITEMLENCNT", "0");
		    		headerItem.put("LOUTITEMREFINFO", "");
		    		headerItem.put("LOUTITEMREFINFO2", "");
		    		headerItem.put("LOUTITEMOCCURPTRNDSTCD", "");
		    		headerItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    		headerItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		headerItem.put("LOUTITEMBASCVAL", "");
		    		headerItem.put("LOUTITEMMSKYN", "");
		    		headerItem.put("LYOUTDPTCNT", "2");
		    		headerItem.put("DECPTLENCNT", "0");
		    		headerItem.put("LYOUTITEMREFPTRNIDNAME", "");
		    		headerItem.put("LOUTITEMMASKLENGTH", "");
		    		layoutDto.addLayoutItemData(headerItem);

					loutItemSerNo++;
					prvDepth--;
		    	}

		    	// Depth 처리
		    	if("Y".equals(itm_dr_yn)
		    			&& ("target_input".equals(messageNodeName) || "target_output".equals(messageNodeName))
		    			) lyoutDptCnt = depth + 2;
		    	else lyoutDptCnt = depth + 1;

		    	if(depth == prvDepth+1){
		    		parntLoutItemIDName[lyoutDptCnt] = LOUTITEMIDNAME_INIT + loutItemSerNo - 1;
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
		    		layoutItem.put("LOUTITEMNODEPTRNIDNAME", "2202");
		    		layoutItem.put("LOUTITEMPTRNIDNAME", "2100");
		    		layoutItem.put("LOUTITEMLENCNT", "0");

		    		String LOUTITEMREFINFO2 = "";
		    		if (fldType.equals("G")) {
			    		if(StringUtils.isNotBlank(grid_cnt_ref_seq) && targetinputMsgMap.get(grid_cnt_ref_seq)!=null){
			    			LOUTITEMREFINFO2 = (String) targetinputMsgMap.get(grid_cnt_ref_seq);
			    		}
			    		layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "*");
			    		layoutItem.put("LOUTITEMMAXOCCURNOITM", "-1");
			    		layoutItem.put("LOUTITEMMINOCCURNOITM", "0");
		    		} else {
		    			layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "1");
		    			layoutItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    			layoutItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		}
		    		layoutItem.put("LOUTITEMREFINFO2", LOUTITEMREFINFO2);

		    		if(mappingOptionItem!=null){
		    			if("source_input".equals(messageNodeName) || "source_output".equals(messageNodeName))
		    				mappingOptionItem.get(_EXCLUDE).add(LOUTITEMREFINFO2);
		    		}

		    	} else {
		    		layoutItem.put("LOUTITEMNODEPTRNIDNAME", "2203");
		    		layoutItem.put("LOUTITEMPTRNIDNAME", "2113");
		    		layoutItem.put("LOUTITEMLENCNT", "".equals(LOUTITEMLENCNT) ? "0" : LOUTITEMLENCNT);
		    		layoutItem.put("LOUTITEMOCCURPTRNDSTCD", "");
		    		layoutItem.put("LOUTITEMMAXOCCURNOITM", "1");
		    		layoutItem.put("LOUTITEMMINOCCURNOITM", "1");
		    		layoutItem.put("LOUTITEMREFINFO2", "");
		    	}

		    	layoutItem.put("LOUTITEMPATHNAME", "");
		    	layoutItem.put("LOUTITEMREFINFO", "");

		    	String LOUTITEMBASCVAL = "";
		    	if (!fldType.equals("G") && !fldType.equals("R")){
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
		    	}

		    	layoutItem.put("LOUTITEMBASCVAL", LOUTITEMBASCVAL);
		    	layoutItem.put("LOUTITEMMSKYN", "");
		    	layoutItem.put("LYOUTDPTCNT", String.valueOf(lyoutDptCnt));
		    	layoutItem.put("DECPTLENCNT", "".equals(DECPTLENCNT.trim()) ? "0" : DECPTLENCNT);
		    	layoutItem.put("LYOUTITEMREFPTRNIDNAME", LYOUTITEMREFPTRNIDNAME);
		    	layoutItem.put("LOUTITEMMASKLENGTH", "");

		    	layoutDto.addLayoutItemData(layoutItem);
			}
	    }

	    /**
	     * mappingItemTrans를 DTO 기반으로 변환한 메서드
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

					if("output_name".equals(itemNode.getName())){
						outputName = itemNode.getText();
						outputName = outputName.replaceFirst(EIMS_DUP_PATTERN, "");
					} else if("input_name".equals(itemNode.getName())){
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
					transformItem.put("CNVSNRSULTITEMPATHNAME", loutNameTarget + "." + outputName);
					transformItem.put("CNVSNCMDNAME", "MAPPING");
					transformItem.put("CNVSNITEMBASCVAL", loutNameIn + "." + inputName);
					transformItem.put("CNVSNITEMSERNO", String.valueOf(cnvsnItemSerNo));
					transformDto.addTransformItemData(transformItem);
				}
	    	}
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
				    outSbKS.append(String.valueOf("2202")+";");
				    outSbKS.append(String.valueOf("2100")+";");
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
			    LOUTITEMNODEPTRNIDNAME = String.valueOf("2203");
			    LOUTITEMPTRNIDNAME = String.valueOf("2113");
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
			    	 LOUTITEMNODEPTRNIDNAME = String.valueOf("2202");
			    	 LOUTITEMPTRNIDNAME = String.valueOf("2100");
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
				    		 LOUTITEMOCCURPTRNDSTCD = "1";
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
							    	if ( eimsGlobalVariableMap.get("algo") != null ) { // 암호화 관련 정보가 존재하는지 체크 -- 대칭키 암호화 기능 삽입 2023.03.30 by 김성한
//							    		String secureFunction = ( direction.equals( "당발요청") || direction.equals( "타발응답") ) ? "encryptcommon(" : "decryptcommon(";
//							    		outSbTR03.append(secureFunction); 
							    		outSbTR03.append("encryptcommon(");
							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("frot_ists_cd")+"_"+eimsGlobalVariableMap.get("frot_bzwr_cd") + "\", ");
							    		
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
						    } else if ((direction.equals("당발응답") || direction.equals("타발요청") ) &&  "E20".equals(itemAttrInput.get(source_eng_nm_sub).get(this._ENCY_FMCD)) && eimsGlobalVariableMap.get("algo") != null) {
						    	// case 
					    		outSbTR03.append("decryptcommon(");
					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("frot_ists_cd")+"_"+eimsGlobalVariableMap.get("frot_bzwr_cd") + "\", ");
						    	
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
							    	if ( eimsGlobalVariableMap.get("algo") != null ) { // 암호화 관련 정보가 존재하는지 체크 -- 대칭키 암호화 기능 삽입 2023.03.30 by 김성한
//							    		String secureFunction = ( direction.equals( "당발요청") || direction.equals( "타발응답") ) ? "encryptcommon(" : "decryptcommon(";
//							    		outSbTR03.append(secureFunction); 
							    		outSbTR03.append("encryptcommon(");
							    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("frot_ists_cd")+"_"+eimsGlobalVariableMap.get("frot_bzwr_cd") + "\", ");		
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
						    
						    } else if ((direction.equals("당발응답") || direction.equals("타발요청") ) &&  "E20".equals(itemAttrInput.get(source_eng_nm).get(this._ENCY_FMCD)) && eimsGlobalVariableMap.get("algo") != null) {
					    		outSbTR03.append("decryptcommon(");
					    		outSbTR03.append("\""+  eimsGlobalVariableMap.get("frot_ists_cd")+"_"+eimsGlobalVariableMap.get("frot_bzwr_cd") + "\", ");		
					    		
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
		 * [추가 2025-12-27] jdom2 마이그레이션 - 인터페이스별 어댑터 목록 조회
		 * [수정 2025-12-27] JPA 마이그레이션 - ServiceMessageLoader 사용
		 * [수정 2025-12-28] JPA는 RoutingDataSource로 자동 스키마 처리 - DataSourceType 파라미터 제거
		 */
		public List<Map<String, Object>> interfaceAdapterList(String interfaceS) {
	        List<Map<String, Object>> InterfaceAdapList = new ArrayList<>();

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
	 */
	public List<Map<String, String>> selectListByAdapterGroupName(String adptrbzwkgroupname) {
        List<Map<String, String>> AdaptPropList = new ArrayList<>();

        // JPA로 어댑터 그룹 조회
        Optional<AdapterGroup> agOpt = adapterGroupService.findById(adptrbzwkgroupname);

        if (agOpt.isPresent()) {
            AdapterGroup ag = agOpt.get();

            // 어댑터 그룹의 어댑터들을 조회
            if (ag.getAdapters() != null) {
                for (Adapter adapter : ag.getAdapters()) {
                    // 각 어댑터의 프로퍼티 그룹에서 프로퍼티들을 조회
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

    		List<Map<String, String>> AdapterPropList  = selectListByPropertyGroupName("CryptoKey");

        	HashMap<String,String> cryptoMap = new HashMap<String,String>();
        	for(Map<String,String> m : AdapterPropList){
        		cryptoMap.put((String) m.get("PRPTYNAME"), (String)m.get("PRPTY2VAL"));
        	}

			String key = eimsGlobalVariableMap.get("frot_ists_cd") +"_" + eimsGlobalVariableMap.get("frot_bzwr_cd");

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

	  	eimsGlobalVariableMap.put("algo", algo);
	  	eimsGlobalVariableMap.put("iv", iv);
	  	eimsGlobalVariableMap.put("secretKey", secretKey);
	  	eimsGlobalVariableMap.put("extOption", extOption);

	  }

}
