package com.eactive.eai.rms.onl.transaction.apim;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.eactive.eai.rms.common.util.PoiUtils;
import com.eactive.eai.rms.onl.manage.rule.layout.LayoutManService;
import com.eactive.eai.rms.onl.manage.rule.layout.ui.LayoutItemUI;
import com.eactive.eai.rms.onl.manage.rule.layout.ui.LayoutUI;
import com.eactive.eai.rms.onl.manage.rule.transform2.Transform2Service;
import com.eactive.eai.rms.onl.manage.rule.transform2.ui.TransformItemUI;
import com.eactive.eai.rms.onl.manage.rule.transform2.ui.TransformUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.*;
import com.eactive.eai.rms.onl.transaction.apim.ui.ApiInterfaceExportData;
import com.eactive.eai.rms.onl.transaction.apim.ui.ApiInterfaceExportSetUI;
import com.eactive.eai.rms.onl.transaction.apim.ui.ApiInterfaceReloadSyncSet;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jetbrains.annotations.NotNull;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.adapter.Keys;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.QEAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.messagekey.MessageKey;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.rms.common.base.OnlBaseService;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageService;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageUISearch;
import com.eactive.eai.rms.data.entity.onl.eaimsg.ServiceMessageService;
import com.eactive.eai.rms.data.entity.onl.layout.LayoutService;
import com.eactive.eai.rms.data.entity.onl.messagekey.MessageKeyService;
import com.eactive.eai.rms.onl.common.exception.BizException;
import com.eactive.eai.rms.onl.manage.adapter.adapter.AdapterManService;
import com.eactive.eai.rms.onl.manage.adapter.adapter.ui.AdapterGroupUI;
import com.eactive.eai.rms.onl.manage.adapter.adapter.ui.AdapterPropUI;
import com.eactive.eai.rms.onl.manage.adapter.adapter.ui.AdapterUI;
import com.eactive.eai.rms.onl.transaction.apim.mapping.ApiInterfaceUIMapper;
import com.eactive.eai.rms.onl.transaction.apim.mapping.BizCodeMapper;
import com.eactive.eai.rms.onl.transaction.apim.ui.ApiInterfaceUI;
import com.eactive.eai.rms.onl.transaction.apim.vo.BizCodeVo;
import com.eactive.eai.rms.onl.transaction.apim.vo.RestOption;
import com.eactive.eai.transformer.transform.loader.TransformLoader;
import com.eactive.eai.transformer.util.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.core.Tuple;
import org.springframework.web.multipart.MultipartFile;

@Transactional
@Repository
public class ApiInterfaceService extends OnlBaseService {

	private static final Logger logger = Logger.getLogger(ApiInterfaceService.class);

	public static final String STEMSG_SERVICE_URL_DELIMITER = "|";

	public static final String STEMSG_METHOD_DELIMITER = ":";

	public static final String STEMSG_SERVICE_HEADER_DELIMITER = "^";

	public static final String STEMSG_HEADER_SEPARATOR = ";";

	@Autowired
	MessageKeyService messageKeyService;

	@Autowired
	private ApiInterfaceUIMapper apiInterfaceUIMapper;

	@Autowired
	private EAIMessageService eaiMessageQueryService;

	@Autowired
	private ServiceMessageService serviceMessageQueryService;

	@Autowired
	private StdMessageUIMapper stdMessageUIMapper;

	@Autowired
	private StandardMessageInfoQueryServiceForApi standardMessageInfoQueryService;

	@Autowired
	private AdapterManService adapterService;

	@Autowired
	private LayoutService layoutService;

	@Autowired
	private LayoutManService layoutManService;

	@Autowired
	private Transform2Service transform2Service;

	@Autowired
	private TransformLoader transformLoader;

	@Autowired
	private ComboService comboService;

	@Autowired
	private BizCodeMapper bizCodeMapper;

	@Autowired
	private StdMessageManService stdMessageManService;

	@Autowired
	private BizCodeQueryServiceForApi bizCodeQueryServiceForApi;

	public Page<ApiInterfaceUI> selectList(EAIMessageUISearch eaiMessageUISearch, Pageable pageable) {
		Page<Tuple> tuples = eaiMessageQueryService.selectList(eaiMessageUISearch, pageable);

		return tuples.map(tuple -> {
			EAIMessageEntity eaiMessageEntity = tuple.get(QEAIMessageEntity.eAIMessageEntity);

			ApiInterfaceUI apiInterfaceUI;
			if(eaiMessageEntity.getServiceMessages() != null && eaiMessageEntity.getServiceMessages().size() > 0){
				apiInterfaceUI = apiInterfaceUIMapper.toVo(eaiMessageEntity, eaiMessageEntity.getServiceMessages().get(0));
			}else{
				apiInterfaceUI = apiInterfaceUIMapper.toVo(eaiMessageEntity);
			}

			return apiInterfaceUI;
		});
	}

	public HashMap selectCombo(String userId) throws Exception {

		List<BizCodeVo> voList = bizCodeMapper.toVoList(bizCodeQueryServiceForApi.selectUserBizCodes(userId));
		// 전체 목록수 얻기
		HashMap map = new HashMap();
		map.put("bizList", voList);

		return map;
	}

	public ApiInterfaceUI selectDetail(String eaiSvcName) throws Exception {
		EAIMessageEntity eaiMessageEntity = eaiMessageQueryService.findById(eaiSvcName).get();
		ApiInterfaceUI apiInterfaceUI;
		ServiceMessageEntity serviceMessageEntity = null;
		List<ServiceMessageEntity> serviceMessageEntityList = eaiMessageEntity.getServiceMessages();
		if(serviceMessageEntityList != null && serviceMessageEntityList.size() > 0){
			serviceMessageEntity = serviceMessageEntityList.get(0);
			apiInterfaceUI = apiInterfaceUIMapper.toVo(eaiMessageEntity, serviceMessageEntity);
		}else{
			apiInterfaceUI = apiInterfaceUIMapper.toVo(eaiMessageEntity);
		}

			// 레이아웃 이름 설정
		setLayoutNames(apiInterfaceUI, eaiMessageEntity.getEaibzwkdstcd(), eaiSvcName);
		String transformYn = "N";

		if(serviceMessageEntity != null){
			String requestTranform = serviceMessageEntity.getChngmsgidname();
			apiInterfaceUI.setRequestTransform(requestTranform);
			String responseTranform = serviceMessageEntity.getBascrspnschngmsgidname();
			apiInterfaceUI.setResponseTransform(responseTranform);

			if("1".equals(serviceMessageEntity.getChngeonot()) || "1".equals(serviceMessageEntity.getBascrspnschngeonot()) ){// 요청이나 응답 변환 여부
				transformYn = "Y";
			}

			String restOptionStr = serviceMessageEntity.getRestoption();

			if(StringUtils.isNotBlank(restOptionStr)) {
				ObjectMapper mapper = new ObjectMapper();
				RestOption restOption = mapper.readValue(restOptionStr, RestOption.class);

				apiInterfaceUI.setOutboundHttpMethod(restOption.getMethod());
				apiInterfaceUI.setOutboundRestPath(restOption.getExtraPath());
				if(StringUtils.isNotBlank(restOption.getContentType())){
					apiInterfaceUI.setRestContentType(restOption.getContentType());
				}
			}
		}

		apiInterfaceUI.setTransformYn(transformYn);

		Optional<StandardMessageInfo> optional = standardMessageInfoQueryService.findByEaiSvcName(eaiSvcName);
		if(optional.isPresent()){
			StandardMessageInfo standardMessageInfo = optional.get();
			StdMessageUI stdMessageUI = stdMessageUIMapper.toVo(standardMessageInfo);

			String stdKey = stdMessageUI.getBzwkSvcKeyName();
			String inboundRestPath = StringUtils.substringAfter(stdKey, STEMSG_SERVICE_URL_DELIMITER);
			apiInterfaceUI.setInboundRestPath(inboundRestPath);

			apiInterfaceUI.setStandardMessageItems(stdMessageUI.getStandardMessageItems());

			String inboundHttpMethod;
			if(StringUtils.contains(stdKey, STEMSG_SERVICE_HEADER_DELIMITER)){
				inboundHttpMethod = StringUtils.substringBetween(stdKey, STEMSG_METHOD_DELIMITER, STEMSG_SERVICE_HEADER_DELIMITER);
				String headerRoutingValueString = StringUtils.substringAfter(stdKey, STEMSG_SERVICE_HEADER_DELIMITER);

				List<String> headerValues = new ArrayList<>();
				String[] values = headerRoutingValueString.split(ApiInterfaceService.STEMSG_HEADER_SEPARATOR);

				for (String value : values) {
					headerValues.add(value);
				}
				apiInterfaceUI.setHeaderValues(headerValues);
			}else {
				inboundHttpMethod = StringUtils.substringBetween(stdKey, STEMSG_METHOD_DELIMITER, STEMSG_SERVICE_URL_DELIMITER);
			}

			apiInterfaceUI.setInboundHttpMethod(inboundHttpMethod == null ?  "" :inboundHttpMethod.toLowerCase());
		}

		return apiInterfaceUI;
	}

	private void setLayoutNames(ApiInterfaceUI apiInterfaceUI, String bzcd, String eaiSvcName) {
		String[] types = {"SRCS", "TGTS", "TGTR", "SRCR"};
		for (String type : types) {
			String layoutName = bzcd + "_" + eaiSvcName + "_" + type;
			boolean hasLayout = layoutService.findById(layoutName).isPresent();
			if (hasLayout) {
				// 각 타입에 대한 서로 다른 속성을 설정한다고 가정
				// 실제 setter에 맞게 이 부분을 업데이트하세요
				switch (type) {
					case "SRCS":
						apiInterfaceUI.setInboundRequestLayout(layoutName);
						break;
					case "TGTS":
						apiInterfaceUI.setOutboundRequestLayout(layoutName);
						break;
					case "TGTR":
						apiInterfaceUI.setOutboundResponseLayout(layoutName);
						break;
					case "SRCR":
						apiInterfaceUI.setInboundResponseLayout(layoutName);
						break;
				}
			}
		}
	}

	public HashMap selectDetailCombo(String userId) throws Exception {
		HashMap paramMap = new HashMap();
		paramMap.put("userId", userId);

		//업무구분
		List<BizCodeVo> listBiz = bizCodeMapper.toVoList(bizCodeQueryServiceForApi.selectUserBizCodes(userId));
		//당타발구분
		List<ComboVo> listIo = comboService.getFromCode("IO_TYPE");
		//전문요청구분
		List listReqRes = comboService.getFromCode("REQRES_TYPE");
		//송수신방법
		List listSyncAsync = comboService.getFromCode("SYNCASYNC_TYPE");
		//거래흐름(INBOUND);
		List<AdapterGroupUI> listFrom = adapterService.selectListComboForAdptrIoDstcd("IN");
		//거래흐름(OUTBOUND);
		List<AdapterGroupUI> listTo = adapterService.selectListComboForAdptrIoDstcd("OU");

		List<ExtendedColumnDefinitionUI> stdCommonFieldDefinitions = stdMessageManService.selectColumnList();

		Map<String, List<String>> fromAdapterMessageKeyMap = new HashMap<>();

		listFrom.forEach(adapterGroup -> {
			String adapterGroupName = adapterGroup.getAdptrbzwkgroupname();
			List<String> messageKeyGroup = getFirstBzwkfldnameListsByGroup(adapterGroupName);
			if(messageKeyGroup != null && messageKeyGroup.size() > 0){
				fromAdapterMessageKeyMap.put(adapterGroupName, messageKeyGroup);
			}
		});

		HashMap map = new HashMap();

		map.put("bizList", listBiz);
		map.put("ioList", listIo);
		map.put("reqResList", listReqRes);
		map.put("syncAsyncList", listSyncAsync);
		map.put("fromList", listFrom);
		map.put("fromAdapterMessageKeyMap", fromAdapterMessageKeyMap);
		map.put("stdCommonFieldDefinitions", stdCommonFieldDefinitions);
		map.put("toList", listTo);

		return map;
	}

	public HashMap getHttpAdapterInfo(String adapterGroupName) throws Exception {
		AdapterGroupUI adapterGroup = adapterService.selectDetail(adapterGroupName);
		String adptriodstcd = adapterGroup.getAdptriodstcd();
		StringBuilder urlPathBuilder = new StringBuilder();

		for(AdapterUI adapter : adapterGroup.getAdapters()) {
			String url = null;
			for (AdapterPropUI prop : adapter.getAdapterPropGroup().getAdapterProps()) {
				String propName = "I".equals(adptriodstcd) ? "API_PATH" : "URL";
				if (propName.equals(prop.getPrptyname())) {
					url = prop.getPrpty2val();
					break;
				}
			}

			if (url != null) {
				if (urlPathBuilder.length() > 100) {
					urlPathBuilder.append("...");
					break;
				}
				if (urlPathBuilder.length() > 0) {
					urlPathBuilder.append(", "); // 기존에 문자열이 있다면 쉼표 추가
				}
				urlPathBuilder.append(url); // 새로운 URL 부분 추가
			}
		}
		String urlPath = urlPathBuilder.toString(); // 최종 문자열 얻기

		HashMap<String, String> resultMap = new HashMap<>();
		resultMap.put("urlPath", urlPath);
		resultMap.put("adapterMessageGroupType", adapterGroup.getAdptrmsgptrncd());
		return resultMap;
	}

	public AdapterGroupUI selectAdapterGroupDetail(String adapterGroupName) throws Exception {
		return adapterService.selectDetail(adapterGroupName);
	}

	public void update(ApiInterfaceUI apiInterfaceUI) throws Exception {
		String eaiSvcName = apiInterfaceUI.getEaiSvcName();

		EAIMessageEntity eaiMessageEntity = eaiMessageQueryService.getById(eaiSvcName);
		apiInterfaceUIMapper.updateEaiMessageEntity(apiInterfaceUI, eaiMessageEntity);
		eaiMessageQueryService.save(eaiMessageEntity);

		List<ServiceMessageEntity> serviceMessageEntityList = eaiMessageEntity.getServiceMessages();

		if(eaiMessageEntity.getServiceMessages().size() > 0){
			ServiceMessageEntity serviceMessageEntity = eaiMessageEntity.getServiceMessages().get(0);
			apiInterfaceUIMapper.updateServiceMessageEntity(apiInterfaceUI, serviceMessageEntity);
		}else{
			ServiceMessageEntity serviceMessageEntity = apiInterfaceUIMapper.toServiceMessageEntity(apiInterfaceUI);
			serviceMessageEntityList.add(serviceMessageEntity);
		}

		setServiceMessageRoutingInfo(apiInterfaceUI, eaiMessageEntity, serviceMessageEntityList);

		for(ServiceMessageEntity serviceMessageEntity : serviceMessageEntityList){
			serviceMessageQueryService.save(serviceMessageEntity);
		}

		AdapterGroupUI adapterGroup = adapterService.selectDetail(apiInterfaceUI.getFromAdapter());
		if(!Keys.IF_STANDARD.equals(adapterGroup.getAdptrmsgptrncd())) {
			mergeStdMessage(adapterGroup, apiInterfaceUI);
		}
	}

	private void setRouterAndRestOption(ServiceMessageEntity serviceMessageEntity, String adapterGroupName, String method, String restPath, String restContentType) throws Exception {
		AdapterGroupUI outboundAdapter = adapterService.selectDetail(adapterGroupName);
		if(outboundAdapter == null){
			throw new Exception("아웃바운드 어댑터 오류입니다.");
		}

		String outbndRoutName;
		switch (outboundAdapter.getAdptrcd()){
			case "HTT": outbndRoutName = "HTTPOUT"; break;
			case "NET": outbndRoutName = "SOCKETOUT"; break;
			default:
				outbndRoutName = "RESTOUT";
				break;
		}

		serviceMessageEntity.setOutbndroutname(outbndRoutName);

		if("RESTOUT".equals(outbndRoutName) && !Keys.IF_STANDARD.equals(outboundAdapter.getAdptrmsgptrncd())) {
			String restOption = getRestOption(method, restPath, restContentType);
			serviceMessageEntity.setRestoption(restOption);
		}
	}

	private void setServiceMessageRoutingInfo(ApiInterfaceUI vo, EAIMessageEntity eaiMessageEntity, List<ServiceMessageEntity> serviceMessageEntityList) throws Exception{
		ServiceMessageEntity serviceMessageEntity = serviceMessageEntityList.get(0);
		setRouterAndRestOption(serviceMessageEntity, vo.getToAdapter(), vo.getOutboundHttpMethod(), vo.getOutboundRestPath(), vo.getRestContentType());
	}

	private static String getRestOption(String outboundHttpMethod, String outboundRestPath, String contentType) {
		String restOption;
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("method", outboundHttpMethod);
		jsonObject.put("extraPath", outboundRestPath);

		String pathType = outboundRestPath.matches(".*\\{[a-zA-Z]+\\}.*") ? "variableUrlRequest" : "simpleRequest";
		jsonObject.put("type", pathType);

		if(StringUtils.isNotBlank(contentType)){
			jsonObject.put("contentType", contentType);
		}

		restOption = jsonObject.toString();
		return restOption;
	}

	@NotNull
	private String getRouterByAdapter(String adapterGroupName) throws Exception {
		AdapterGroupUI outboundAdapter = adapterService.selectDetail(adapterGroupName);
		if(outboundAdapter == null){
			throw new Exception("아웃바운드 어댑터 오류입니다.");
		}

		boolean isRestOut = false;
		HashMap<String, Object> paramMap = new HashMap<>();
		String outbndRoutName;
		switch ((String) outboundAdapter.getAdptrcd()){
			case "HTT": outbndRoutName = "HTTPOUT"; break;
			case "NET": outbndRoutName = "SOCKETOUT"; break;
			default:
				outbndRoutName = "RESTOUT";
			break;
		}
		return outbndRoutName;
	}


	public void insert(ApiInterfaceUI apiInterfaceUI) throws Exception {
		String eaiSvcName = apiInterfaceUI.getEaiSvcName();

		Optional<EAIMessageEntity> optional = eaiMessageQueryService.findById(eaiSvcName);
		if (optional.isPresent()) {
			String bzwkDstcd = optional.get().getEaibzwkdstcd();
			throw new BizException("업무명[" + bzwkDstcd + "]로 이미 등록된 인터페이스입니다.\n조회가 되지 않을 시 담당자에게 문의바랍니다.");
		}

		EAIMessageEntity eaiMessageEntity = apiInterfaceUIMapper.toEaiMessageEntity(apiInterfaceUI);
		ServiceMessageEntity serviceMessageEntity = apiInterfaceUIMapper.toServiceMessageEntity(apiInterfaceUI);
		serviceMessageEntity.setEaimessage(eaiMessageEntity);
		List<ServiceMessageEntity> serviceMessageEntityList = new ArrayList<>();
		serviceMessageEntityList.add(serviceMessageEntity);
		eaiMessageEntity.setServiceMessages(serviceMessageEntityList);

		setServiceMessageRoutingInfo(apiInterfaceUI, eaiMessageEntity, serviceMessageEntityList);

		eaiMessageQueryService.save(eaiMessageEntity);

		AdapterGroupUI adapterGroup = adapterService.selectDetail(apiInterfaceUI.getFromAdapter());
		if(!Keys.IF_STANDARD.equals(adapterGroup.getAdptrmsgptrncd())) {
			mergeStdMessage(adapterGroup, apiInterfaceUI);
		}
	}


	public String mergeStdMessage(AdapterGroupUI adapterGroup, ApiInterfaceUI vo) throws Exception {
		logger.info ("내부 표준 전문 INSERT");
		// 내부 표준 전문 INSERT
		// 비표준에서 표준으로 가는 경우 표준으로 전환하기 위한 정보 이므로 내부로 갈 때만 처리

		String eaiServiceName = vo.getEaiSvcName();

		if(!"RST".equals(adapterGroup.getAdptrcd())) {
			throw new RuntimeException("인바운드 어댑터가 타입이 REST가 아닙니다. 타입을 확인하세요");
		}

		StandardMessageInfo standardMessageInfo = apiInterfaceUIMapper.toStandardMessageInfo(vo);

		standardMessageInfoQueryService.deleteByEaiSvcName(eaiServiceName);
		standardMessageInfoQueryService.save(standardMessageInfo);

		return standardMessageInfo.getBzwksvckeyname();
	}


	public String delete(ApiInterfaceUI apiInterfaceUI) throws Exception {
		String bzwksvckeyname = null;
		String eaiSvcName = apiInterfaceUI.getEaiSvcName();
		Optional<StandardMessageInfo> optionalStandardMessageInfo = standardMessageInfoQueryService.findByEaiSvcName(apiInterfaceUI.getEaiSvcName());
		if(optionalStandardMessageInfo.isPresent()) {
			StandardMessageInfo standardMessageInfo = optionalStandardMessageInfo.get();
			bzwksvckeyname = standardMessageInfo.getBzwksvckeyname();
			standardMessageInfoQueryService.deleteByEaiSvcName(eaiSvcName);
		}

		if (StringUtils.isNotBlank(eaiSvcName)) {
			eaiMessageQueryService.deleteById(eaiSvcName);
		}
		deleteIfNotBlank(apiInterfaceUI.getRequestTransform(), transformLoader::deleteById);
		deleteIfNotBlank(apiInterfaceUI.getResponseTransform(), transformLoader::deleteById);
		deleteIfNotBlank(apiInterfaceUI.getInboundRequestLayout(), layoutService::deleteById);
		deleteIfNotBlank(apiInterfaceUI.getOutboundRequestLayout(), layoutService::deleteById);
		deleteIfNotBlank(apiInterfaceUI.getInboundResponseLayout(), layoutService::deleteById);
		deleteIfNotBlank(apiInterfaceUI.getOutboundResponseLayout(), layoutService::deleteById);

		return bzwksvckeyname;
	}



	private void deleteIfNotBlank(String value, Consumer<String> deleteFunction) throws Exception {
		if (StringUtils.isNotBlank(value)) {
			deleteFunction.accept(value);
		}
	}

	protected List<String> getFirstBzwkfldnameListsByGroup(String adapterGroupName){
		List<List<String>> messageKeyGroupList = getBzwkfldnameListsByGroup(adapterGroupName);
		if(messageKeyGroupList == null || messageKeyGroupList.size() == 0){
			return null;
		}

		return messageKeyGroupList.get(0);
	}

	protected List<List<String>> getBzwkfldnameListsByGroup(String adapterGroupName){
		List<MessageKey> messageKeys = messageKeyService.findByAdptrBzwkGroupNameAndIoDstcd(adapterGroupName, "I", true);
		// groupinorno 별로 MessageKey 객체들을 그룹화합니다.
		Map<Integer, List<MessageKey>> groupedByGroupNo = messageKeys.stream()
				.collect(Collectors.groupingBy(key -> key.getId().getGroupinorno()));

		List<List<String>> headerNamesLists = new ArrayList<>();
		// 각 그룹별로 bzwkfldname 값을 추출하여 리스트로 만듭니다.
		for (Map.Entry<Integer, List<MessageKey>> entry : groupedByGroupNo.entrySet()) {
			List<MessageKey> groupedKeys = entry.getValue();
			List<String> headerNames = new ArrayList<>();

			for (MessageKey key : groupedKeys) {
				headerNames.add(key.getBzwkfldname());
			}

			headerNamesLists.add(headerNames);
		}

		return headerNamesLists;
	}


	public ApiInterfaceExportData exportInterfaceToExcel(String interfaceId) throws Exception {
		ApiInterfaceUI apiInterfaceUI = selectDetail(interfaceId);

		try (Workbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("인터페이스");

			// 먼저 LayoutUI 정보를 시트 상단에 배치
			createInterfaceForm(apiInterfaceUI, sheet, workbook);

			if("Y".equals(apiInterfaceUI.getTransformYn())) {
				layoutManService.addLayoutExcelSheet(apiInterfaceUI.getInboundRequestLayout(), workbook, "인바운드 요청 레이아웃");
				layoutManService.addLayoutExcelSheet(apiInterfaceUI.getOutboundRequestLayout(), workbook, "아웃바운드 요청 레이아웃");
				transform2Service.addTransformExcelSheet(apiInterfaceUI.getRequestTransform(), workbook, "요청 변환");
				layoutManService.addLayoutExcelSheet(apiInterfaceUI.getOutboundResponseLayout(), workbook, "아웃바운드 응답 레이아웃");
				layoutManService.addLayoutExcelSheet(apiInterfaceUI.getInboundResponseLayout(), workbook, "인바운드 응답 레이아웃");
				transform2Service.addTransformExcelSheet(apiInterfaceUI.getResponseTransform(), workbook, "응답 변환");
			}

			try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
				workbook.write(byteArrayOutputStream);
				return new ApiInterfaceExportData(apiInterfaceUI, byteArrayOutputStream.toByteArray());
			}
		}
	}

	private void createInterfaceForm(ApiInterfaceUI apiInterfaceUI, Sheet sheet, Workbook workbook) {
		int height = 25;
		// 헤더 스타일 생성 및 설정
		CellStyle headerStyle = PoiUtils.createHeaderCellStyle(workbook);
		// 텍스트 스타일 생성 및 설정
		CellStyle textStyle = PoiUtils.createTextCellStyle(workbook);

		CellStyle titleStyle = PoiUtils.createTitleCellStyle(workbook);

		int ci = 0;
		sheet.setColumnWidth(ci++, 200*30);
		sheet.setColumnWidth(ci++, 300*30);
		sheet.setColumnWidth(ci++, 200*30);
		sheet.setColumnWidth(ci++, 300*30);
		sheet.setColumnWidth(ci++, 200*30);
		sheet.setColumnWidth(ci, 300*30);

		int rowNum = 0;
		rowNum = addTitle(sheet, rowNum, titleStyle, "기본 설정");

		Row row = sheet.createRow(rowNum++);
		row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
		int cellIndex = 0; // 초기 셀 인덱스
		createCell(row, cellIndex++, headerStyle, "타입");
		createCell(row, cellIndex++, textStyle, "INTERFACE");
		createCell(row, cellIndex++, headerStyle, "업무구분");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getEaiBzwkDstcd());
		createCell(row, cellIndex++, headerStyle, "인터페이스 ID");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getEaiSvcName());
		row = sheet.createRow(rowNum++);
		row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
		cellIndex = 0; // 초기 셀 인덱스
		createCell(row, cellIndex++, headerStyle, "설명");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getEaiSvcDesc());
		createCell(row, cellIndex++, headerStyle, "변환여부(Y/N)");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getTransformYn());

		rowNum = addTitle(sheet, ++rowNum, titleStyle, "어댑터 설정");
		row = sheet.createRow(rowNum++);
		row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
		cellIndex = 0; // 초기 셀 인덱스
		createCell(row, cellIndex++, headerStyle, "인바운드 어댑터");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getFromAdapter());
		createCell(row, cellIndex++, headerStyle, "아웃바운드 어댑터");
		createCell(row, cellIndex, textStyle, apiInterfaceUI.getToAdapter());

		rowNum = addTitle(sheet, ++rowNum, titleStyle, "REST 설정");
		row = sheet.createRow(rowNum++);
		row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
		cellIndex = 0; // 초기 셀 인덱스
		createCell(row, cellIndex++, headerStyle, "수신 메소드");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getInboundHttpMethod());
		createCell(row, cellIndex++, headerStyle, "수신 PATH(URL)");
		createCell(row, cellIndex, textStyle, apiInterfaceUI.getInboundRestPath());
		row = sheet.createRow(rowNum++);
		row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
		cellIndex = 0; // 초기 셀 인덱스
		createCell(row, cellIndex++, headerStyle, "송신 메소드");
		createCell(row, cellIndex++, textStyle, apiInterfaceUI.getOutboundHttpMethod());
		createCell(row, cellIndex++, headerStyle, "송신 PATH(URL)");
		createCell(row, cellIndex, textStyle, apiInterfaceUI.getOutboundRestPath());

		if("Y".equals(apiInterfaceUI.getTransformYn())) {
			rowNum = addTitle(sheet, ++rowNum, titleStyle, "변환 설정");
			row = sheet.createRow(rowNum++);
			row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
			cellIndex = 0; // 초기 셀 인덱스
			createCell(row, cellIndex++, headerStyle, "인바운드 요청 레이아웃");
			createCell(row, cellIndex++, textStyle, apiInterfaceUI.getInboundRequestLayout());
			createCell(row, cellIndex++, headerStyle, "요청 변환");
			createCell(row, cellIndex++, textStyle, apiInterfaceUI.getRequestTransform());
			createCell(row, cellIndex++, headerStyle, "아웃바운드 요청 레이아웃");
			createCell(row, cellIndex, textStyle, apiInterfaceUI.getOutboundRequestLayout());
			row = sheet.createRow(rowNum);
			row.setHeightInPoints(height); // 행 높이를 20 포인트로 설정
			cellIndex = 0; // 초기 셀 인덱스
			createCell(row, cellIndex++, headerStyle, "인바운드 응답 레이아웃");
			createCell(row, cellIndex++, textStyle, apiInterfaceUI.getInboundResponseLayout());
			createCell(row, cellIndex++, headerStyle, "응답 변환");
			createCell(row, cellIndex++, textStyle, apiInterfaceUI.getResponseTransform());
			createCell(row, cellIndex++, headerStyle, "아웃바운드 응답 레이아웃");
			createCell(row, cellIndex, textStyle, apiInterfaceUI.getOutboundResponseLayout());
		}
	}

	private int addTitle(Sheet sheet, int rowNum, CellStyle titleStyle, String title) {
		Row row = sheet.createRow(rowNum++);
		row.setHeightInPoints(30); // 행 높이를 20 포인트로 설정
		createCell(row, 0, titleStyle, title);
		return rowNum;
	}

	private void createCell(Row row, int cellIndex, CellStyle cellStyle, String value){
		Cell cell = row.createCell(cellIndex);
		cell.setCellValue(value);
		cell.setCellStyle(cellStyle);
	}

	public void settingInterfaceId(ApiInterfaceUI apiInterfaceUI, String elinkServiceId){
		String interfaceId = elinkServiceId.substring(0, elinkServiceId.length() - 2); // 처음부터 끝에서 두 번째 문자 전까지 추출
		String sendRecvType = elinkServiceId.substring(elinkServiceId.length() - 2, elinkServiceId.length() - 1); // 끝에서 두 번째 글자
		int inOutType = Integer.parseInt(elinkServiceId.substring(elinkServiceId.length() - 1)); // 마지막 글자

		apiInterfaceUI.setInterfaceId(interfaceId);
		apiInterfaceUI.setSendRecvType(sendRecvType);
		apiInterfaceUI.setInOutType(inOutType);
	}

	public ApiInterfaceUI importInterfaceExcelSheet(Sheet sheet) throws Exception {
		String bizCode = PoiUtils.getCellValue(sheet, 1, 3);
		String elinkServiceId = PoiUtils.getCellValue(sheet, 1, 5);

		String interfaceDesc = PoiUtils.getCellValue(sheet, 2, 1);
		String transformYn = PoiUtils.getCellValue(sheet, 2, 3);

		String inboundAdapterGroupName = PoiUtils.getCellValue(sheet, 5, 1);
		String outboundAdapterGroupName = PoiUtils.getCellValue(sheet, 5, 3);

		String inboundHttpMethod = PoiUtils.getCellValue(sheet, 8, 1);
		String inboundRestPath = PoiUtils.getCellValue(sheet, 8, 3);
		String outboundHttpMethod = PoiUtils.getCellValue(sheet, 9, 1);
		String outboundRestPath = PoiUtils.getCellValue(sheet, 9, 3);

		ApiInterfaceUI apiInterfaceUI = new ApiInterfaceUI();
		settingInterfaceId(apiInterfaceUI, elinkServiceId);

		apiInterfaceUI.setEaiBzwkDstcd(bizCode);
		apiInterfaceUI.setEaiSvcName(elinkServiceId);
		apiInterfaceUI.setEaiSvcDesc(interfaceDesc);
		apiInterfaceUI.setTransformYn(transformYn);

		apiInterfaceUI.setFromAdapter(inboundAdapterGroupName);
		apiInterfaceUI.setToAdapter(outboundAdapterGroupName);

		apiInterfaceUI.setInboundHttpMethod(inboundHttpMethod);
		apiInterfaceUI.setInboundRestPath(inboundRestPath);
		apiInterfaceUI.setOutboundHttpMethod(outboundHttpMethod);
		apiInterfaceUI.setOutboundRestPath(outboundRestPath);

		apiInterfaceUI.setIsHeaderRouting(false);

		if("Y".equals(transformYn)){
			apiInterfaceUI.setInboundRequestLayout(PoiUtils.getCellValue(sheet, 12, 1));
			apiInterfaceUI.setRequestTransform(PoiUtils.getCellValue(sheet, 12, 3));
			apiInterfaceUI.setOutboundRequestLayout(PoiUtils.getCellValue(sheet, 12, 5));
			apiInterfaceUI.setInboundResponseLayout(PoiUtils.getCellValue(sheet, 13, 1));
			apiInterfaceUI.setResponseTransform(PoiUtils.getCellValue(sheet, 13, 3));
			apiInterfaceUI.setOutboundResponseLayout(PoiUtils.getCellValue(sheet, 13, 5));
		}

		importApiInterfaceUi(apiInterfaceUI);

		return apiInterfaceUI;
	}

	private void importApiInterfaceUi(ApiInterfaceUI apiInterfaceUI) throws Exception {
		String elinkServiceId = apiInterfaceUI.getEaiSvcName();
		if(!eaiMessageQueryService.existsById(elinkServiceId)){
			insert(apiInterfaceUI);
		}else{
			update(apiInterfaceUI);
		}
	}

	public ApiInterfaceReloadSyncSet importInterfaceFromExcel(MultipartFile file) throws Exception {
		if (file.isEmpty()) {
			throw new IOException("File is empty");
		}
		Workbook workbook;

		try (InputStream inputStream = file.getInputStream()) {
			workbook = new XSSFWorkbook(inputStream);
		}

		ApiInterfaceReloadSyncSet apiInterfaceReloadSyncSet = new ApiInterfaceReloadSyncSet();
		List<LayoutUI> layoutUIList = new ArrayList<>();
		apiInterfaceReloadSyncSet.setLayoutUIList(layoutUIList);
		List<TransformUI> transformUIList = new ArrayList<>();
		apiInterfaceReloadSyncSet.setTransformUIList(transformUIList);

		Iterator<Sheet> iterator = workbook.sheetIterator();
		while(iterator.hasNext()) {
			Sheet sheet = iterator.next();
			String type = PoiUtils.getCellValue(sheet, 1, 1);
			if(StringUtils.isBlank(type)){
				type = PoiUtils.getCellValue(sheet, 1, 2);
			}
			switch (type){
				case "INTERFACE":
					ApiInterfaceUI apiInterfaceUI = importInterfaceExcelSheet(sheet);
					apiInterfaceReloadSyncSet.setApiInterfaceUI(apiInterfaceUI);
					break;
				case "LAYOUT":
					layoutUIList.add(layoutManService.importLayoutExcelSheet(sheet));
					break;
				case "TRANSFORM":
					transformUIList.add(transform2Service.importTransformExcelSheet(sheet));
					break;
			}
		}
		return apiInterfaceReloadSyncSet;
	}

	public ApiInterfaceReloadSyncSet importInterfaceFromJson(MultipartFile file) throws Exception {
		if (file.isEmpty()) {
			throw new IOException("File is empty");
		}

 		try (InputStream inputStream = file.getInputStream()) {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.registerModule(new JavaTimeModule());
			ApiInterfaceExportSetUI apiInterfaceExportSetUI = objectMapper.readValue(inputStream, ApiInterfaceExportSetUI.class);

			ApiInterfaceReloadSyncSet apiInterfaceReloadSyncSet = new ApiInterfaceReloadSyncSet();
			List<LayoutUI> layoutUIList = new ArrayList<>();
			apiInterfaceReloadSyncSet.setLayoutUIList(layoutUIList);

			importAndAddReloadSetLayout(layoutUIList, apiInterfaceExportSetUI.getInboundRequestLayout());
			importAndAddReloadSetLayout(layoutUIList, apiInterfaceExportSetUI.getOutboundRequestLayout());
			importAndAddReloadSetLayout(layoutUIList, apiInterfaceExportSetUI.getOutboundResponseLayout());
			importAndAddReloadSetLayout(layoutUIList, apiInterfaceExportSetUI.getInboundResponseLayout());

			List<TransformUI> transformUIList = new ArrayList<>();
			apiInterfaceReloadSyncSet.setTransformUIList(transformUIList);
			importAndAddReloadSetTransform(transformUIList, apiInterfaceExportSetUI.getRequestTransform());
			importAndAddReloadSetTransform(transformUIList, apiInterfaceExportSetUI.getResponseTransform());

			importApiInterfaceUi(apiInterfaceExportSetUI.getApiInterfaceUI());
			apiInterfaceReloadSyncSet.setApiInterfaceUI(apiInterfaceExportSetUI.getApiInterfaceUI());

			return apiInterfaceReloadSyncSet;
		}
	}

	private void importAndAddReloadSetLayout(List<LayoutUI> layoutUIList, LayoutUI layoutUI){
		if(layoutUI == null){
			return;
		}
		layoutManService.importLayoutUi(layoutUI);
		layoutUIList.add(layoutUI);
	}

	private void importAndAddReloadSetTransform(List<TransformUI> transformUIList, TransformUI transformUI){
		if(transformUI == null){
			return;
		}
		transform2Service.importTransformUi(transformUI);
		transformUIList.add(transformUI);
	}

	public ApiInterfaceExportData exportInterfaceToJson(String elinkServiceId) throws Exception {
		ApiInterfaceUI apiInterfaceUI = selectDetail(elinkServiceId);
		settingInterfaceId(apiInterfaceUI, elinkServiceId);

		ApiInterfaceExportSetUI apiInterfaceExportSetUI = new ApiInterfaceExportSetUI();
		apiInterfaceExportSetUI.setApiInterfaceUI(apiInterfaceUI);

		if("Y".equals(apiInterfaceUI.getTransformYn())){
			apiInterfaceExportSetUI.setInboundRequestLayout(layoutManService.getLayoutUiToExport(apiInterfaceUI.getInboundRequestLayout()));
			apiInterfaceExportSetUI.setOutboundRequestLayout(layoutManService.getLayoutUiToExport(apiInterfaceUI.getOutboundRequestLayout()));
			apiInterfaceExportSetUI.setOutboundResponseLayout(layoutManService.getLayoutUiToExport(apiInterfaceUI.getOutboundResponseLayout()));
			apiInterfaceExportSetUI.setInboundResponseLayout(layoutManService.getLayoutUiToExport(apiInterfaceUI.getInboundResponseLayout()));

			apiInterfaceExportSetUI.setRequestTransform(transform2Service.getTransformUiToExport(apiInterfaceUI.getRequestTransform()));
			apiInterfaceExportSetUI.setResponseTransform(transform2Service.getTransformUiToExport(apiInterfaceUI.getResponseTransform()));
		}

		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		ObjectWriter writer = objectMapper.writerWithDefaultPrettyPrinter();
        byte[] jsonBytes = writer.writeValueAsBytes(apiInterfaceExportSetUI);
		return new ApiInterfaceExportData(apiInterfaceUI, jsonBytes);
	}

	public String changeToTargetLayoutUI(LayoutUI layoutUI, String newBizCd, String newApiInterfaceId){
		if(layoutUI == null)
			return null;
		layoutUI.setBzwkDsticName(newBizCd);
		String loutName = layoutUI.getLoutName();

		String replacementBeforeUnderscore = newBizCd;
		String replacementBetweenUnderscores = newApiInterfaceId;

		// 정규 표현식 패턴: 첫 번째 언더바 전의 단어와 두 번째 언더바 사이의 단어를 찾기 위한 패턴
		String regex = "(^[^_]+)|(?<=_)\\w+(?=_)";
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(loutName);

		// 첫 번째 매칭된 부분(언더바 전의 단어)과 두 번째 매칭된 부분(언더바 사이의 단어)을 대체
		String updatedString = matcher.replaceFirst(replacementBeforeUnderscore);  // 첫 번째 매칭된 부분 대체
		updatedString = updatedString.replaceFirst("(?<=_)\\w+(?=_)", replacementBetweenUnderscores);  // 두 번째 매칭된 부분 대체

		layoutUI.setLoutName(updatedString);

		for(LayoutItemUI layoutItemUI : layoutUI.getLayoutItems()){
			layoutItemUI.setLoutName(updatedString);
		}

		layoutManService.importLayoutUi(layoutUI);

		return updatedString;
	}

	public String changeToTargetTransformUI(TransformUI transformUI, String newBizCd, String newApiInterfaceId, String srcLayoutName, String tgtLayoutName){
		if(transformUI == null)
			return null;
		transformUI.setEaiBzwkDstcd(newBizCd);

		String replacementSecondWord = newBizCd;
		String replacementThirdWord = newApiInterfaceId;

		String cnvsnName = transformUI.getCnvsnName();

		// 정규 표현식 패턴: 언더바로 구분된 단어들을 캡처하는 패턴
		String regex = "([^_]+)_([^_]+)_([^_]+)_([^_]+)";
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(cnvsnName);

		// 매칭된 부분을 새로운 단어로 대체
		String updatedString = matcher.replaceAll("$1_" + replacementSecondWord + "_" + replacementThirdWord + "_$4");

		transformUI.setCnvsnName(updatedString);

		transformUI.setSrcLayoutName(srcLayoutName);
		transformUI.setTgtLayoutName(tgtLayoutName);

		for(TransformItemUI transformItemUI : transformUI.getGridData()){
			transformItemUI.setCnvsnName(updatedString);

			String tgtPath = transformItemUI.getCnvsnRsultItemPathName().replaceFirst("^[^.]+", tgtLayoutName);
			transformItemUI.setCnvsnRsultItemPathName(tgtPath);
			String srcPath = transformItemUI.getCnvsncmdname().replaceFirst("^[^.]+", srcLayoutName);
			transformItemUI.setCnvsncmdname(srcPath);
		}

		transform2Service.importTransformUi(transformUI);

		return updatedString;
	}

	public ApiInterfaceUI cloneApiInterface(ApiInterfaceUI orgApiInterfaceUI, String newBizCd, String newApiInterfaceId, String newInboundHttpMethod, String newInboundRestPath) throws Exception {
		Optional<EAIMessageEntity> optional = eaiMessageQueryService.findById(newApiInterfaceId);
		if (optional.isPresent()) {
			String bzwkDstcd = optional.get().getEaibzwkdstcd();
			throw new BizException("[" + bzwkDstcd + "]["+newApiInterfaceId+"]로 이미 등록된 인터페이스입니다.\n조회가 되지 않을 시 담당자에게 문의바랍니다.");
		}

		ApiInterfaceUI apiInterfaceUI = orgApiInterfaceUI;
		apiInterfaceUI.setEaiBzwkDstcd(newBizCd);
		settingInterfaceId(apiInterfaceUI, newApiInterfaceId);
		apiInterfaceUI.setEaiSvcName(newApiInterfaceId);
		apiInterfaceUI.setInboundHttpMethod(newInboundHttpMethod);
		apiInterfaceUI.setInboundRestPath(newInboundRestPath);

		if("Y".equals(apiInterfaceUI.getTransformYn())){
			apiInterfaceUI.setInboundRequestLayout(changeToTargetLayoutUI(layoutManService.getLayoutUiToExport(apiInterfaceUI.getInboundRequestLayout()), newBizCd, newApiInterfaceId));
			apiInterfaceUI.setOutboundRequestLayout(changeToTargetLayoutUI(layoutManService.getLayoutUiToExport(apiInterfaceUI.getOutboundRequestLayout()), newBizCd, newApiInterfaceId));
			apiInterfaceUI.setOutboundResponseLayout(changeToTargetLayoutUI(layoutManService.getLayoutUiToExport(apiInterfaceUI.getOutboundResponseLayout()), newBizCd, newApiInterfaceId));
			apiInterfaceUI.setInboundResponseLayout(changeToTargetLayoutUI(layoutManService.getLayoutUiToExport(apiInterfaceUI.getInboundResponseLayout()), newBizCd, newApiInterfaceId));

			apiInterfaceUI.setRequestTransform(changeToTargetTransformUI(transform2Service.getTransformUiToExport(apiInterfaceUI.getRequestTransform()), newBizCd, newApiInterfaceId, apiInterfaceUI.getInboundRequestLayout(), apiInterfaceUI.getOutboundRequestLayout()));
			apiInterfaceUI.setResponseTransform(changeToTargetTransformUI(transform2Service.getTransformUiToExport(apiInterfaceUI.getResponseTransform()), newBizCd, newApiInterfaceId, apiInterfaceUI.getOutboundResponseLayout(), apiInterfaceUI.getInboundResponseLayout()));
		}

		importApiInterfaceUi(apiInterfaceUI);

		return apiInterfaceUI;
	}
}
