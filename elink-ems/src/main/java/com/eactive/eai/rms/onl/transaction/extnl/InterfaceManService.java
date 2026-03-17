package com.eactive.eai.rms.onl.transaction.extnl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

import com.eactive.eai.data.entity.onl.adapter.Adapter;
import com.eactive.eai.data.entity.onl.adapter.AdapterProp;
import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.entity.onl.adapter.AdapterPropId;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntityId;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterPropService;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterService;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterTypePropertyId;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterTypePropertyService;
import com.eactive.eai.rms.data.entity.man.chnlInfoIntegration.ChnlInfoIntegrationEntity;
import com.eactive.eai.rms.data.entity.man.chnlInfoIntegration.ChnlInfoIntegrationSearch;
import com.eactive.eai.rms.data.entity.man.chnlInfoIntegration.ChnlInfoIntegrationService;
import com.eactive.eai.rms.data.entity.onl.layout.LayoutService;
import com.eactive.eai.rms.data.entity.onl.transform.TransformService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.method.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.adapter.Keys;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.QEAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.QServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItem;
import com.eactive.eai.rms.common.base.OnlBaseService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageService;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageUISearch;
import com.eactive.eai.rms.data.entity.onl.sequence.SequenceEntity;
import com.eactive.eai.rms.data.entity.onl.sequence.SequenceService;
import com.eactive.eai.rms.data.entity.onl.stdmessage.StandardMessageInfoService;
import com.eactive.eai.rms.onl.common.exception.BizException;
import com.eactive.eai.rms.onl.manage.adapter.adapter.AdapterDao;
import com.eactive.eai.rms.onl.manage.adapter.adapter.AdapterManService;
import com.eactive.eai.rms.onl.manage.adapter.adapter.ui.AdapterGroupUI;
import com.eactive.eai.rms.onl.manage.rule.transform.TransformMappingManService;
import com.eactive.eai.rms.onl.manage.serviceinfo.bizkey.FieldExtractInfoService;
import com.eactive.eai.rms.onl.manage.serviceinfo.bizkey.FieldExtractInfoUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.EaiMsgManService;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.mapping.ServiceMessageUIMapper;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui.CondPerRtgInfoUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui.EAIReferenceMessageUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui.ServiceMessageUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageItemUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageManService;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageUIMapper;
import com.eactive.eai.rms.onl.transaction.apim.StandardMessageInfoQueryServiceForApi;
import com.eactive.eai.rms.onl.transaction.extnl.mapping.InterfaceManUIMapper;
import com.eactive.eai.rms.onl.transaction.extnl.ui.InterfaceUI;
import com.querydsl.core.Tuple;
import com.eactive.eai.rms.data.entity.onl.stdmessage.ExtendedColumnDefinitionService;
import com.eactive.eai.rms.data.entity.onl.stdmessage.ExtendedColumnDefinition;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItemId;


@Service
@Transactional
public class InterfaceManService extends OnlBaseService {

	@Autowired
	@Qualifier("interfaceDao")
	private InterfaceDao dao;

	@Autowired
	@Qualifier("adapterDao")
	private AdapterDao adapterDao;

	@Autowired
	@Qualifier("monitoringContext")
	private MonitoringContext monitoringContext;

	@Autowired
	@Qualifier("transformMappingManService")
	private TransformMappingManService transMapping;

	@Autowired
	@Qualifier("fieldExtractInfoService")
	private FieldExtractInfoService fieldExtractInfoService;

	@Autowired
	private InterfaceManUIMapper interfaceManUIMapper;

	@Autowired
	private AdapterManService adapterManService;

	@Autowired
	private EAIMessageService eaiMessageService;

	@Autowired
	@Qualifier("standardMessageInfoQueryServiceForApi")
	StandardMessageInfoQueryServiceForApi standardMessageInfoQueryServiceForApi;

	@Autowired
	StdMessageManService stdMessageManService;

	@Autowired
	StandardMessageInfoService standardMessageInfoService;

	@Autowired
	StdMessageUIMapper stdMessageUIMapper;

	@Autowired
	EaiMsgManService eaiMsgManService;

	@Autowired
	ServiceMessageUIMapper serviceMessageUIMapper;

	@Autowired
	SequenceService sequenceService;

	@Autowired
	TransformService transformService;

	@Autowired
	LayoutService layoutService;

	@Autowired
	@Qualifier("chnlInfoIntegrationService")
	private ChnlInfoIntegrationService chnlInfoIntegrationService;

	@Autowired
	AdapterPropService adapterPropService;

	@Autowired
	AdapterService adapaterService;

	@Autowired
	AdapterTypePropertyService adapterTypePropertyService;

	@Autowired
	ExtendedColumnDefinitionService extendedColumnDefinitionService;

	@Transactional(readOnly = false, transactionManager = "transactionManager")
	public Page<InterfaceUI> selectList(EAIMessageUISearch eaiMessageUISearch, Pageable pageable) {
		Page<Tuple> tuples = eaiMessageService.selectList(eaiMessageUISearch, pageable);

		return tuples.map(tuple -> {
			EAIMessageEntity eaiMessageEntity = tuple.get(QEAIMessageEntity.eAIMessageEntity);
			String psvsysadptrbzwkgroupname = StringUtils.getStringValue(tuple.get(QServiceMessageEntity.serviceMessageEntity.psvsysadptrbzwkgroupname), "");
			String strIo = "I";
			String strDivCd = eaiMessageEntity.getEaisvcname().substring(eaiMessageEntity.getEaisvcname().length() - 2,
					eaiMessageEntity.getEaisvcname().length());

			if (DataSourceTypeManager.FEP.equals(DataSourceContextHolder.getDataSourceType().getName())
				&& (strDivCd.equals("S1") || strDivCd.equals("R2"))) {
				strIo = "O";
			}

			InterfaceUI interfaceUI = interfaceManUIMapper.toVoWithoutChildren(eaiMessageEntity);
			interfaceUI.setIo(strIo);

			if (!StringUtils.isBlank(psvsysadptrbzwkgroupname)) {
				interfaceUI.setToName(psvsysadptrbzwkgroupname.substring(1, 4));
			} else {
				interfaceUI.setToName(psvsysadptrbzwkgroupname);
			}

			return interfaceUI;
		});
	}

	public InterfaceUI selectDetail(String eaiSvcName) {

		InterfaceUI interfaceUI = eaiMessageService.findById(eaiSvcName).map(interfaceManUIMapper::toVo)
				.orElse(new InterfaceUI());

		String strSvcMotivUseDstcd = "";

		List<ServiceMessageUI> listServiceMessagUI = interfaceUI.getServiceMessages();

		if (listServiceMessagUI != null && listServiceMessagUI.size() > 0) {
			for (int i = 0; i < listServiceMessagUI.size(); i++) {
				if (i == 0) {
					if ("SYNC".equals(interfaceUI.getSvcMotivUseDstcd())
							&& "SYNC".equals(listServiceMessagUI.get(i).getPsvIntfacDsticName())) {
						strSvcMotivUseDstcd = "SYNC";
					} else if ("ASYN".equals(interfaceUI.getSvcMotivUseDstcd())
							&& "ASYN".equals(listServiceMessagUI.get(i).getPsvIntfacDsticName())) {
						strSvcMotivUseDstcd = "ASYN";
					} else if ("SYNC".equals(interfaceUI.getSvcMotivUseDstcd())
							&& "ASYN".equals(listServiceMessagUI.get(i).getPsvIntfacDsticName())) {
						strSvcMotivUseDstcd = "SYNC_ASYN";
					} else if ("ASYN".equals(interfaceUI.getSvcMotivUseDstcd())
							&& "SYNC".equals(listServiceMessagUI.get(i).getPsvIntfacDsticName())) {
						strSvcMotivUseDstcd = "ASYN_SYNC";
					}
					interfaceUI.setToAdapter(listServiceMessagUI.get(i).getPsvSysAdptrBzwkGroupName());
					interfaceUI.setLayoutMappingName(listServiceMessagUI.get(i).getChngMsgIdName());
				} else if (i == 1) {
					interfaceUI.setExtAdapter(listServiceMessagUI.get(i).getPsvSysAdptrBzwkGroupName());
				}
			}
		}

		interfaceUI.setSvcMotivUseDstcd(strSvcMotivUseDstcd);

		String strServiceId = "";
		String strBzwkSvcKeyName = "";
		Iterable<StandardMessageInfo> stdMsgInfo = standardMessageInfoQueryServiceForApi.findByEaiSvcNameList(eaiSvcName);
		interfaceUI.setStandardMessageItems(new ArrayList<>());
		stdMsgInfo.forEach(tmpMsgItem -> {
			List<StandardMessageItem> listStdMsgItem = tmpMsgItem.getStandardMessageItems();
			for (StandardMessageItem tmpItem : listStdMsgItem) {
				if ("COMMON.API_PATH_NM".equals(tmpItem.getId().getColumnname())) {
					tmpItem.setStandardMessageInfo(null);
					interfaceUI.getStandardMessageItems().add(tmpItem);
				}
			}

		});


		if ("FEP".equals(DataSourceContextHolder.getDataSourceType().getName())) {
			setIoBySuffix(interfaceUI);
		} else {
			// FEP 이외에는 당발로 고정
			interfaceUI.setIo("I");
		}

//		interfaceUI.setServiceId(strServiceId);
//		interfaceUI.setBzwkSvcKeyName(strBzwkSvcKeyName);
		if (!interfaceUI.getServiceMessages().isEmpty()
				&& !interfaceUI.getServiceMessages().get(0).getEaiReferenceMessages().isEmpty()) {
			interfaceUI.setLayoutMappingName(
					interfaceUI.getServiceMessages().get(0).getEaiReferenceMessages().get(0).getRefMsgIdName());
		} else {
			interfaceUI.setLayoutMappingName("");
		}

		Page<FieldExtractInfoUI> pgBzwkFldName = fieldExtractInfoService.selectListExceptAK(eaiSvcName, Pageable.unpaged());
		List<FieldExtractInfoUI> arrBzwkFldName = new ArrayList<FieldExtractInfoUI>();

		if (pgBzwkFldName != null && pgBzwkFldName.hasContent()) {
			arrBzwkFldName = pgBzwkFldName.getContent();

			for (int i = 0; i < arrBzwkFldName.size(); i++) {
				if (i == 0) {
					interfaceUI.setBzwkFldName1(arrBzwkFldName.get(i).getBzwkFldName());
				} else if (i == 1) {
					interfaceUI.setBzwkFldName2(arrBzwkFldName.get(i).getBzwkFldName());
				}
			}
		}
		if (!DataSourceContextHolder.getDataSourceType()
				.equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.FEP))) {
			interfaceUI.setSourceSystem(KakaoCardInterfaceNamingRule.getSourceFromIntfId(eaiSvcName));
			interfaceUI.setTargetSystem(KakaoCardInterfaceNamingRule.getTargetFromIntfId(eaiSvcName));
		}

		return interfaceUI;
	}

	private void setIoBySuffix(InterfaceUI interfaceUI) {
		if (!Objects.isNull(interfaceUI.getEaiSvcName())) {
			String eaiSvcName = interfaceUI.getEaiSvcName();
			if (eaiSvcName.endsWith("S1") || eaiSvcName.endsWith("R2")) {
				interfaceUI.setIo("O");
			} else if (eaiSvcName.endsWith("S2") || eaiSvcName.endsWith("R1")) {
				interfaceUI.setIo("I");
			} else {
				interfaceUI.setIo("error");
			}
		} else {
			interfaceUI.setIo("eaisvcname null");
		}
	}

	public void update(InterfaceUI interfaceUI) throws Exception {

		createInterfaceJummun(interfaceUI);
	}

	public String insert(InterfaceUI interfaceUI) throws Exception {
		// 1.중복체크
		Optional<EAIMessageEntity> dupCheck = eaiMessageService.findById(interfaceUI.getEaiSvcName());
		if (dupCheck.isPresent()) {
			String bzwkDstcd = (String) dupCheck.get().getEaibzwkdstcd();
			throw new BizException("업무명[" + bzwkDstcd + "]로 이미 등록된 인터페이스입니다.\n조회가 되지 않을 시 담당자에게 문의바랍니다.");
		}

		// 2.등록
		createInterfaceJummun(interfaceUI);
		return null;
	}

	public void delete(InterfaceUI interfaceUI) throws Exception {

		// 1.추적관리필드 삭제
		fieldExtractInfoService.delete(interfaceUI.getEaiSvcName(), "TR");

		// 2.참조메세지ID 삭제
		// 3.EAI메시지 삭제
		eaiMsgManService.delete(interfaceUI.getEaiSvcName());

		// 4.내부표준전문 삭제
		if (interfaceUI.getBzwkSvcKeyName() != null) {
			Optional<StandardMessageInfo> standardMessageInfo = standardMessageInfoService
					.findById(interfaceUI.getBzwkSvcKeyName());
			if (standardMessageInfo.isPresent()) {
				standardMessageInfoService.delete(standardMessageInfo.get());
			}
		}
	}


	public boolean checkTransform(InterfaceUI interfaceUI) throws Exception {
		// tseaihe02 테이블에 transform 데이터가 있을 경우 transform / layout 삭제 alert 표시
		Optional<EAIMessageEntity> entityTmp = eaiMessageService.findById(interfaceUI.getEaiSvcName());

		if( entityTmp.isPresent() ){
			boolean hasTransformData = entityTmp.get().getServiceMessages().stream()
					.anyMatch(messageEntry -> 1 == messageEntry.getId().getSvcprcssno() &&
							( "1".equals(messageEntry.getChngeonot()) || "1".equals(messageEntry.getBascrspnschngeonot()) || "1".equals(messageEntry.getErrrspnschngeonot()) )
					);
			if( hasTransformData ){
				return true;
			}
		}

		return false;
	}

//	public HashMap selectCombo(String userId) throws Exception {
//		HashMap paramMap = new HashMap();
//		paramMap.put("userId", userId);
// 
//		// 전체 목록수 얻기
//		List list = bizDao.selectUserBizCodes(paramMap);
//		
//		HashMap map = new HashMap();
//
//		map.put("bizList", list);
//
//		return map;
//	}
//	public HashMap selectDetailCombo(String userId) throws Exception {
//		HashMap paramMap = new HashMap();
//		paramMap.put("userId", userId);
// 
//		// 업무구분
//		List listBiz = bizDao.selectUserBizCodes(paramMap);
//
//		// 당타발구분
//		List<ComboVo> listIo = comboService.getFromCode("IO_TYPE");
//
//		// 전문요청구분
//		List<ComboVo> listReqRes = comboService.getFromCode("REQRES_TYPE");
//		// 송수신방법
//		List<ComboVo> listSyncAsync = comboService.getFromCode("SYNCASYNC_TYPE");
//
//		// 거래흐름(INBOUND);
//		paramMap = new HashMap();
//		paramMap.put("adptrIoDstcd", "IN");
//		List listFrom = adapterDao.selectListCombo(paramMap);
//		
//		//거래흐름(OUTBOUND);
//		paramMap = new HashMap();
//		paramMap.put("adptrIoDstcd", "OU");
//		List listTo = adapterDao.selectListCombo(paramMap);
//		//거래흐름(ASBOUND);
//		paramMap = new HashMap();
//		paramMap.put("adptrIoDstcd", "OU");
//		paramMap.put("asyncDstCd", "As");
//		List listExt = adapterDao.selectListCombo(paramMap);
//		
//		HashMap map = new HashMap();
//
//		map.put("bizList", listBiz);
//		map.put("ioList", listIo);
//		map.put("reqResList", listReqRes);
//		map.put("syncAsyncList", listSyncAsync);
//		map.put("fromList", listFrom);
//		map.put("toList", listTo);
//		map.put("extList", listExt);
//
//		return map;
//	}	
	public List<AdapterGroupUI> selectAdapterCombo(String adptrIoDstcd) {
		List<AdapterGroupUI> adapterList = adapterManService.selectListComboForAdptrIoDstcd(adptrIoDstcd);

		// 각 adapter의 responseType 조회
		adapterList.forEach(adapter -> {
			String adapterPropGroup = searchAdapterPropGroupName(adapter.getAdptrbzwkgroupname());
			// 사용되는 propName을 가지고 온다
			AdapterTypePropertyId adapterTypePropertyId = new AdapterTypePropertyId();
			String prptName = adapterTypePropertyService.searchAdapterResponse(adapter.getAdptrcd());
			// 조회한 propGroupName으로 prop값을 가지고 온다.
			AdapterPropId adapterPropId = new AdapterPropId();

			adapterPropId.setPrptygroupname(adapterPropGroup);
			adapterPropId.setPrptyname(prptName);

			Optional<AdapterProp> searchResult = adapterPropService.searchAdapterPropVal(adapterPropId);
            searchResult.ifPresent(prop -> adapter.setResponseType(prop.getPrpty2val()));
		});

		return adapterList;
	}

	public String searchAdapterPropGroupName(String adptrBzwkGroupName){
		Iterable<Adapter> searchAdapter = adapaterService.findByIdAdptrbzwkgroupname(adptrBzwkGroupName);

		for( Adapter tmpAdapter : searchAdapter ){
			if( StringUtils.isNotBlank(tmpAdapter.getPrptygroupname()) ){
				return tmpAdapter.getPrptygroupname();
			}
		}

		return "";
	}

	public String createInterfaceJummun(InterfaceUI interfaceUI) throws Exception {
 		logger.info("-------------------<< createInterfaceJummun >>----------------------------");
		logger.debug("{}", interfaceUI);
		logger.info("-------------------<< session 값체크>>----------------------------");

		boolean isOnline = false;
		for (DataSourceType ds : DataSourceTypeManager.getOnlineDataSourceTypes()) {
			if (ds.getName().equals(DataSourceContextHolder.getDataSourceType().getName())) {
				isOnline = true;
				break;
			}
		}

		if (!isOnline) {
			throw new BizException("로그인 오류 (재로그인 하시기 바랍니다.)");
		}

		String currentDatasourceDstCd = DataSourceContextHolder.getDataSourceType().getName().substring(0, 1);
		interfaceUI.setEaiSevrDstcd(currentDatasourceDstCd);
		interfaceUI.setAuthor(SessionManager.getLoginVo().getUserId());
		interfaceUI.setUseYn("1");
		interfaceUI.setVerInfo("0");
		interfaceUI.setTranType("R");

		logger.info("-1. 내부 표준 전문 INSERT ----------------------------------------------------");
		// 1. 내부 표준 전문 INSERT
		// 비표준에서 표준으로 가는 경우 표준으로 전환하기 위한 정보 이므로 내부로 갈 때만 처리
//		if (!"SYNC_ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) || !(interfaceUI.getEaiSvcName()).endsWith("R1")) { // EAI
//																														// :
//																														// SY_AS
//																														// R01의
//																														// toAdapter는
//																														// 더미
		if( !"SYNC_ASYN".equals(interfaceUI.getSvcMotivUseDstcd())
				|| !( interfaceUI.getEaiSvcName().endsWith("R1") || interfaceUI.getEaiSvcName().endsWith("R2") )){  //SYNC-ASYN 응답인 경우 from ,to adapter체크
			if (interfaceUI.getFromAdapter() == null || interfaceUI.getFromAdapter().isEmpty()
					|| interfaceUI.getToAdapter() == null || interfaceUI.getToAdapter().isEmpty()) {
				throw new BizException("INBOUND/OUTBOUND 설정이 되지 않았습니다.");
			}
		}

		AdapterGroupUI adapterGroup = new AdapterGroupUI();

		try {
			adapterGroup = adapterManService.selectDetail(interfaceUI.getFromAdapter());
		} catch (Throwable e) {
			throw new Exception("INBOUND어댑터 오류입니다.");
		}

		boolean isCurrentDataSourceTypeMCI = DataSourceContextHolder.getDataSourceType().equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.MCI));
		boolean isCurrentDataSourceTypeEAI = DataSourceContextHolder.getDataSourceType().equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.EAI));
		boolean isCurrentDataSourceTypeFEP = DataSourceContextHolder.getDataSourceType().equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.FEP));

		// update 여부 체크위해 상단으로 이동
		EAIMessageEntity insertObj = new EAIMessageEntity();
		Optional<EAIMessageEntity> beforeEAIMessageEntity = eaiMessageService.findById(interfaceUI.getEaiSvcName());
		ObjectMapper objectMapper = new ObjectMapper();
		if (!Keys.IF_STANDARD.equals(adapterGroup.getAdptrmsgptrncd())) { // 내부표준이 아니면 처리
			if (beforeEAIMessageEntity.isPresent()) {

				// update 건이므로 화면에서 가지고 온 값을 interfaceUI의 standardMessageItems 값으로 확인
				List<HashMap<String, String>> stdItemList = objectMapper.readValue(interfaceUI.getStdMsgItems(), new TypeReference<List<HashMap<String, String>>>() {});

				if (stdItemList.get(0).get("columnValue").isEmpty()) {
					throw new Exception("내부표준전문 생성 오류!(API경로 null)");
				}
				if (stdItemList.get(0).get("bzwkSvcKeyName").isEmpty()) {
					throw new Exception("내부표준전문 생성 오류!(업무추출키 null)");
				}
				if ("S".equals(interfaceUI.getSplizDmndDstcd()) && "".equals(stdItemList.get(0).get("columnValue").trim())) { // Send(요청)의
					// 경우만
					throw new Exception("내부표준전문 생성 오류!(API경로 space)");
				}
				if (isCurrentDataSourceTypeFEP && "".equals(stdItemList.get(0).get("bzwkSvcKeyName").trim())) {
					throw new Exception("내부표준전문 생성 오류!(업무추출키 space)");
				}

				// update case 로 판단
				// 기존에 값이 있을 경우 수정처리
				// 기존에 값이 없을 경우 delete 처리(현재 구조상 불가능) 표준전문일 경우 모두 삭제됨
				// 값을 추가할 수 없기 때문에 무조건 수정처리 하는 것으로 판단
				for( Map<String, String> tmpItem : stdItemList ){
					Optional<StandardMessageInfo> tmpStdMsgInfo = standardMessageInfoService.findById(tmpItem.get("bzwkSvcKeyName"));

					if( tmpStdMsgInfo.isPresent() ){
						Optional<StandardMessageItem> apiItem = tmpStdMsgInfo.get().getStandardMessageItems().stream()
								.filter(item -> "COMMON.API_PATH_NM".equals(item.getId().getColumnname()))
								.findFirst();
						if( apiItem.isPresent() ){
							StandardMessageItem standardMessageItem = apiItem.get();
							standardMessageItem.setColumnvalue(tmpItem.get("columnValue"));
							tmpStdMsgInfo.get().getStandardMessageItems().add(standardMessageItem);
						} else {
							StandardMessageItem standardMessageItem = new StandardMessageItem();
							StandardMessageItemId standardMessageItemId = new StandardMessageItemId();
							standardMessageItemId.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
							standardMessageItemId.setColumnname("COMMON.API_PATH_NM");
							standardMessageItem.setId(standardMessageItemId);
							standardMessageItem.setColumnvalue(tmpItem.get("columnValue"));
							tmpStdMsgInfo.get().getStandardMessageItems().add(standardMessageItem);
						}

						standardMessageInfoService.save(tmpStdMsgInfo.get());
					} else {
						// 기존에 존재하는 내부표준 메시지가 없음
						// 신규로 생성
						StdMessageUI stdMessageUI = new StdMessageUI();
						List<StdMessageItemUI> listStdMessageItemUI = new ArrayList<>();
						String strDirection = interfaceUI.getEaiSvcName().substring(interfaceUI.getEaiSvcName().length() - 1);

						stdMessageUI.setBzwkSvcKeyName(interfaceUI.getBzwkSvcKeyName());
						stdMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
						stdMessageUI.setEaiTranName(interfaceUI.getEaiTranName());
						stdMessageUI.setEaiSendRecv(interfaceUI.getSplizDmndDstcd());
						stdMessageUI.setEaiDirection(strDirection);
						stdMessageUI.setEaisevrdstcd(interfaceUI.getEaiSevrDstcd());

						// 내부표준메시지 내부표준메세지 확장컬럼정의에 값이 있는 항목에 대해서 hs05 테이블에 데이터를 넣어준다.
						Iterable<ExtendedColumnDefinition> listExtendedColumnDefinition = extendedColumnDefinitionService.findAllExceptColumnDefaultNotNull();

						listExtendedColumnDefinition.forEach( hs03 -> {
							if( !"COMMON.API_PATH_NM".equals(hs03.getColumnName()) && !"COMMON.OTX_RSTR_YN".equals(hs03.getColumnName()) ){
								StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
								stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
								stdMessageItemUI.setColumnname(hs03.getColumnName());
								stdMessageItemUI.setColumnvalue(hs03.getColumnDefault());
								listStdMessageItemUI.add(stdMessageItemUI);
							}
						});

						StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
						stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
						stdMessageItemUI.setColumnname("COMMON.API_PATH_NM");
						stdMessageItemUI.setColumnvalue(interfaceUI.getServiceId());
						listStdMessageItemUI.add(stdMessageItemUI);

						StdMessageItemUI stdMessageItemUI2 = new StdMessageItemUI();
						stdMessageItemUI2.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
						stdMessageItemUI2.setColumnname("COMMON.OTX_RSTR_YN");
						if( "I".equals(interfaceUI.getIo()) && "R".equals(interfaceUI.getSplizDmndDstcd()) ){
							stdMessageItemUI2.setColumnvalue("Y");
						} else {
							stdMessageItemUI2.setColumnvalue("N");
						}

						listStdMessageItemUI.add(stdMessageItemUI2);
						stdMessageUI.setStandardMessageItems(listStdMessageItemUI);

						StandardMessageInfo insStandardMessageInfo = stdMessageUIMapper.toEntity(stdMessageUI);
						standardMessageInfoService.save(insStandardMessageInfo);
					}
				}
			} else {
				if (interfaceUI.getServiceId().isEmpty()) {
					throw new Exception("내부표준전문 생성 오류!(입력전문ID null)");
				}
				if (interfaceUI.getBzwkSvcKeyName().isEmpty()) {
					throw new Exception("내부표준전문 생성 오류!(업무추출키 null)");
				}

				if ("S".equals(interfaceUI.getSplizDmndDstcd()) && "".equals(interfaceUI.getServiceId().trim())) { // Send(요청)의
					// 경우만
					throw new Exception("내부표준전문 생성 오류!(입력전문ID space)");
				}
				if (isCurrentDataSourceTypeFEP && "".equals(interfaceUI.getBzwkSvcKeyName().trim())) {
					throw new Exception("내부표준전문 생성 오류!(업무추출키 space)");
				}

				// 기존에 데이터가 없을경우 insert 있을 경우 update
				Optional<StandardMessageInfo> standardMessageInfo = standardMessageInfoService.findById(interfaceUI.getBzwkSvcKeyName());

				if (standardMessageInfo.isPresent()) {
					StdMessageUI stdMessageUI = new StdMessageUI();
					String strDirection = interfaceUI.getEaiSvcName().substring(interfaceUI.getEaiSvcName().length() - 1 );

					// 내부표준메시지 내부표준메세지 확장컬럼정의에 값이 있는 항목에 대해서 hs05 테이블에 데이터를 넣어준다.
					Iterable<ExtendedColumnDefinition> listExtendedColumnDefinition = extendedColumnDefinitionService.findAllExceptColumnDefaultNotNull();
					Optional<StandardMessageInfo> standardMessageInfos = standardMessageInfoService.findById(interfaceUI.getBzwkSvcKeyName());

					List<StdMessageItemUI> listStdMessageItemUI = new ArrayList<>();

					if( standardMessageInfos.isPresent() ){

						// hs04 에 데이터 있음
						// 내부표준메시지 확장컬럼정의와 동일한 컬럼값은 skip 없을 경우 insert 처리
						listExtendedColumnDefinition.forEach( hs03 -> {
							Boolean isExist = checkColumnExist(hs03, standardMessageInfos.get());

							// 데이터가 있으면 skip 없으면 insert
							if( !isExist ){
								// 데이터가 없음
								StandardMessageItem standardMessageItem = new StandardMessageItem();
								StandardMessageItemId standardMessageItemId = new StandardMessageItemId();
								standardMessageItemId.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
								standardMessageItemId.setColumnname(hs03.getColumnName());
								standardMessageItem.setId(standardMessageItemId);
								standardMessageItem.setColumnvalue(hs03.getColumnDefault());
								standardMessageInfo.get().getStandardMessageItems().add(standardMessageItem);
							}
						});

						// 화면의 결정 값인 COMMON.API_PATH와 COMMON.OTX_RSTR_YN 값은 화면 기준을 따른다.
						Optional<StandardMessageItem> apiItem = standardMessageInfo.get().getStandardMessageItems().stream()
								.filter(item -> "COMMON.API_PATH_NM".equals(item.getId().getColumnname()))
								.findFirst();

						if( apiItem.isPresent() ){
							// api-path 가 이미 있음 찾아서 수정처리
							StandardMessageItem standardMessageItem = apiItem.get();
							standardMessageItem.setColumnvalue(interfaceUI.getServiceId());
							standardMessageInfo.get().getStandardMessageItems().add(standardMessageItem);
						} else {
							// api-path 가 없음 신규 등록
							StandardMessageItem standardMessageItem = new StandardMessageItem();
							StandardMessageItemId standardMessageItemId = new StandardMessageItemId();
							standardMessageItemId.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
							standardMessageItemId.setColumnname("COMMON.API_PATH_NM");
							standardMessageItem.setId(standardMessageItemId);
							standardMessageItem.setColumnvalue(interfaceUI.getServiceId());
							standardMessageInfo.get().getStandardMessageItems().add(standardMessageItem);
						}

						Optional<StandardMessageItem> otxRstrYnItem = standardMessageInfo.get().getStandardMessageItems().stream()
								.filter(item -> "COMMON.OTX_RSTR_YN".equals(item.getId().getColumnname()))
								.findFirst();

						if( otxRstrYnItem.isPresent() ){
							// 원거래복원여부가 이미 있음 찾아서 수정처리
							StandardMessageItem standardMessageItem = otxRstrYnItem.get();
							standardMessageItem.setColumnvalue(interfaceUI.getServiceId());
							if( "I".equals(interfaceUI.getIo()) && "R".equals(interfaceUI.getSplizDmndDstcd()) ){
								standardMessageItem.setColumnvalue("Y");
							} else {
								standardMessageItem.setColumnvalue("N");
							}
							standardMessageInfo.get().getStandardMessageItems().add(standardMessageItem);
						} else {
							// 원거래복원여부가 없음 신규 등록
							StandardMessageItem standardMessageItem = new StandardMessageItem();
							StandardMessageItemId standardMessageItemId = new StandardMessageItemId();
							standardMessageItemId.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
							standardMessageItemId.setColumnname("COMMON.OTX_RSTR_YN");
							standardMessageItem.setId(standardMessageItemId);
							standardMessageItem.setColumnvalue(interfaceUI.getServiceId());
							if( "I".equals(interfaceUI.getIo()) && "R".equals(interfaceUI.getSplizDmndDstcd()) ){
								standardMessageItem.setColumnvalue("Y");
							} else {
								standardMessageItem.setColumnvalue("N");
							}
							standardMessageInfo.get().getStandardMessageItems().add(standardMessageItem);
						}

						standardMessageInfoService.save(standardMessageInfo.get());

					} else {
						// hs04 에 데이터 없음 insert 와 동일하게 처리
						stdMessageUI.setBzwkSvcKeyName(interfaceUI.getBzwkSvcKeyName());
						stdMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
						stdMessageUI.setEaiTranName(interfaceUI.getEaiTranName());
						stdMessageUI.setEaiSendRecv(interfaceUI.getSplizDmndDstcd());
						stdMessageUI.setEaiDirection(strDirection);
						stdMessageUI.setEaisevrdstcd(interfaceUI.getEaiSevrDstcd());

						// 내부표준메시지 내부표준메세지 확장컬럼정의에 값이 있는 항목에 대해서 hs05 테이블에 데이터를 넣어준다.
						listExtendedColumnDefinition.forEach( hs03 -> {
							if( !"COMMON.API_PATH_NM".equals(hs03.getColumnName()) && !"COMMON.OTX_RSTR_YN".equals(hs03.getColumnName()) ){
								StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
								stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
								stdMessageItemUI.setColumnname(hs03.getColumnName());
								stdMessageItemUI.setColumnvalue(hs03.getColumnDefault());
								listStdMessageItemUI.add(stdMessageItemUI);
							}
						});

						StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
						stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
						stdMessageItemUI.setColumnname("COMMON.API_PATH_NM");
						stdMessageItemUI.setColumnvalue(interfaceUI.getServiceId());
						listStdMessageItemUI.add(stdMessageItemUI);

						StdMessageItemUI stdMessageItemUI2 = new StdMessageItemUI();
						stdMessageItemUI2.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
						stdMessageItemUI2.setColumnname("COMMON.OTX_RSTR_YN");
						if( "I".equals(interfaceUI.getIo()) && "R".equals(interfaceUI.getSplizDmndDstcd()) ){
							stdMessageItemUI2.setColumnvalue("Y");
						} else {
							stdMessageItemUI2.setColumnvalue("N");
						}

						listStdMessageItemUI.add(stdMessageItemUI2);
						stdMessageUI.setStandardMessageItems(listStdMessageItemUI);

						StandardMessageInfo insStandardMessageInfo = stdMessageUIMapper.toEntity(stdMessageUI);
						standardMessageInfoService.save(insStandardMessageInfo);
					}
				} else {
					StdMessageUI stdMessageUI = new StdMessageUI();
					List<StdMessageItemUI> listStdMessageItemUI = new ArrayList<>();
					String strDirection = interfaceUI.getEaiSvcName().substring(interfaceUI.getEaiSvcName().length() - 1);

					stdMessageUI.setBzwkSvcKeyName(interfaceUI.getBzwkSvcKeyName());
					stdMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
					stdMessageUI.setEaiTranName(interfaceUI.getEaiTranName());
					stdMessageUI.setEaiSendRecv(interfaceUI.getSplizDmndDstcd());
					stdMessageUI.setEaiDirection(strDirection);
					stdMessageUI.setEaisevrdstcd(interfaceUI.getEaiSevrDstcd());

					// 내부표준메시지 내부표준메세지 확장컬럼정의에 값이 있는 항목에 대해서 hs05 테이블에 데이터를 넣어준다.
					Iterable<ExtendedColumnDefinition> listExtendedColumnDefinition = extendedColumnDefinitionService.findAllExceptColumnDefaultNotNull();

					listExtendedColumnDefinition.forEach( hs03 -> {
						if( !"COMMON.API_PATH_NM".equals(hs03.getColumnName()) && !"COMMON.OTX_RSTR_YN".equals(hs03.getColumnName()) ){
							StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
							stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
							stdMessageItemUI.setColumnname(hs03.getColumnName());
							stdMessageItemUI.setColumnvalue(hs03.getColumnDefault());
							listStdMessageItemUI.add(stdMessageItemUI);
						}
					});

					StdMessageItemUI stdMessageItemUI = new StdMessageItemUI();
					stdMessageItemUI.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
					stdMessageItemUI.setColumnname("COMMON.API_PATH_NM");
					stdMessageItemUI.setColumnvalue(interfaceUI.getServiceId());
					listStdMessageItemUI.add(stdMessageItemUI);

					StdMessageItemUI stdMessageItemUI2 = new StdMessageItemUI();
					stdMessageItemUI2.setBzwksvckeyname(interfaceUI.getBzwkSvcKeyName());
					stdMessageItemUI2.setColumnname("COMMON.OTX_RSTR_YN");
					if( "I".equals(interfaceUI.getIo()) && "R".equals(interfaceUI.getSplizDmndDstcd()) ){
						stdMessageItemUI2.setColumnvalue("Y");
					} else {
						stdMessageItemUI2.setColumnvalue("N");
					}

					listStdMessageItemUI.add(stdMessageItemUI2);
					stdMessageUI.setStandardMessageItems(listStdMessageItemUI);

					StandardMessageInfo insStandardMessageInfo = stdMessageUIMapper.toEntity(stdMessageUI);
					standardMessageInfoService.save(insStandardMessageInfo);
				}
			}
		} else {
			// 표준전문일 경우
			Iterable<StandardMessageInfo> standardMessageInfo = standardMessageInfoService.findByEaiSvcCode(interfaceUI.getEaiSvcName());
			standardMessageInfo.forEach(item -> {stdMessageManService.delete(item.getBzwksvckeyname());});
		}

		logger.info("-2. EAI메세지 INSERT -------------------------------------------------------");
		if( isCurrentDataSourceTypeMCI || isCurrentDataSourceTypeFEP ){
			// 2. EAI메세지 INSERT
			///////////////////////////////////////////////////////////////////////////////////////////
			// FlowControl 라우팅명 셋팅 - B2B 라우터 설정 확인 ( rms.flowcontrol.b2bfc )
			///////////////////////////////////////////////////////////////////////////////////////////
			String b2bfcs = monitoringContext.getStringProperty(MonitoringContext.RMS_FLOWCONTROL_B2BFC, "");
			if (b2bfcs.indexOf(interfaceUI.getEaiTranName().substring(0, 3)) > -1
					&& interfaceUI.getEaiSvcName().endsWith("2")) {
				interfaceUI.setFlowCtrlRoutName(InterfaceKeys.FCR_B2B);
			} else {
				if (isCurrentDataSourceTypeFEP && interfaceUI.getEaiSvcName().endsWith("R1")) {
					interfaceUI.setFlowCtrlRoutName(InterfaceKeys.FCR_C2R);
				} else {
					interfaceUI.setFlowCtrlRoutName(InterfaceKeys.FCR_BAS);
				}
			}

			///////////////////////////////////////////////////////////////////////////////////////////
			// FlowControl 라우팅명 셋팅 - 큐 설정 확인 ( rms.flowcontrol.queue.[EAI/FEP].[001~012] )
			///////////////////////////////////////////////////////////////////////////////////////////
			for (int i = 1; i <= 12; i++) {
				String propKey = MonitoringContext.RMS_FLOWCONTROL_QUEUE + "."
						+ DataSourceContextHolder.getDataSourceType().getName() + "." + StringUtils.leftPad("" + i, 3, "0");
				String queues = monitoringContext.getStringProperty(propKey, "");
				if (queues.indexOf(interfaceUI.getEaiTranName().substring(0, 3) + interfaceUI.getSplizDmndDstcd()
						+ interfaceUI.getStndTelgmWtinExtnlDstcd()) > -1) {
					interfaceUI.setFlowCtrlRoutName(
							interfaceUI.getFlowCtrlRoutName() + "_" + StringUtils.leftPad("" + i, 3, "0"));
					break;
				}
			}

			///////////////////////////////////////////////////////////////////////////////////////////
			// FailOver 설정 - FailOver 대상(당발요청S2,타발응답R2)이면 사용함으로 셋팅 (
			/////////////////////////////////////////////////////////////////////////////////////////// rms.failover.target.[EAI/FEP]
			/////////////////////////////////////////////////////////////////////////////////////////// )
			///////////////////////////////////////////////////////////////////////////////////////////
			interfaceUI.setFailOver(false);
			if (!(DataSourceTypeManager.EAI.equals(DataSourceContextHolder.getDataSourceType().getName())
					&& "2".equals(interfaceUI.getStndTelgmWtinExtnlDstcd()))
					|| DataSourceTypeManager.EAI.equals(DataSourceContextHolder.getDataSourceType().getName())) {
				String propKey = MonitoringContext.RMS_FAILOVER_TARGET + "."
						+ DataSourceContextHolder.getDataSourceType().getName();
				String failOvers = monitoringContext.getStringProperty(propKey, "");
				if (failOvers.indexOf(interfaceUI.getEaiTranName().substring(0, 3)) > -1) {
					interfaceUI.setFailOver(true);
				}
			}
		} else if ( isCurrentDataSourceTypeEAI ){
			// 2. EAI메세지 INSERT
			///////////////////////////////////////////////////////////////////////////////////////////
			// FlowControl 라우팅명 셋팅 - B2B 라우터 설정 확인 ( ems.tseairm35 )
			///////////////////////////////////////////////////////////////////////////////////////////

			ChnlInfoIntegrationSearch chnlInfoIntegrationSearch = new ChnlInfoIntegrationSearch();

			chnlInfoIntegrationSearch.setSearchDataDstcd("B2B");
			chnlInfoIntegrationSearch.setServiceType(DataSourceTypeManager.EAI);
			chnlInfoIntegrationSearch.setSearchChnnl(interfaceUI.getEaiTranName().substring(4,7));

			List<ChnlInfoIntegrationEntity> enrollList = chnlInfoIntegrationService.selectList(chnlInfoIntegrationSearch);

			if( !enrollList.isEmpty() ){
				interfaceUI.setFlowCtrlRoutName(InterfaceKeys.FCR_B2B);
			} else {
				interfaceUI.setFlowCtrlRoutName(InterfaceKeys.FCR_BAS);
			}

			///////////////////////////////////////////////////////////////////////////////////////////
			// FlowControl 라우팅명 셋팅 - 큐 설정 확인 ( ems.tseairm35 )
			///////////////////////////////////////////////////////////////////////////////////////////
			chnlInfoIntegrationSearch.setSearchDataDstcd("QUEUE");
			chnlInfoIntegrationSearch.setServiceType(DataSourceTypeManager.EAI);
			chnlInfoIntegrationSearch.setSearchChnnl(interfaceUI.getEaiTranName().substring(0, 3) + interfaceUI.getSplizDmndDstcd() + interfaceUI.getStndTelgmWtinExtnlDstcd());

			List<ChnlInfoIntegrationEntity> queueEnrollList = chnlInfoIntegrationService.selectList(chnlInfoIntegrationSearch);

			if( !queueEnrollList.isEmpty() ){
				ChnlInfoIntegrationEntity chnlInfoIntegrationEntity = queueEnrollList.get(0);
				interfaceUI.setFlowCtrlRoutName( interfaceUI.getFlowCtrlRoutName() + "_" + chnlInfoIntegrationEntity.getQueuename());
			}

			///////////////////////////////////////////////////////////////////////////////////////////
			// FailOver 설정 - FailOver 대상(당발요청S2,타발응답R2)이면 사용함으로 셋팅 (
			/////////////////////////////////////////////////////////////////////////////////////////// rms.failover.target.[EAI/FEP]
			/////////////////////////////////////////////////////////////////////////////////////////// )
			///////////////////////////////////////////////////////////////////////////////////////////
			interfaceUI.setFailOver(false);

			chnlInfoIntegrationSearch.setSearchDataDstcd("FAILOVER");
			chnlInfoIntegrationSearch.setServiceType(DataSourceTypeManager.EAI);
			chnlInfoIntegrationSearch.setSearchChnnl(interfaceUI.getEaiTranName().substring(4,7));

			List<ChnlInfoIntegrationEntity> failoverEnrollList = chnlInfoIntegrationService.selectList(chnlInfoIntegrationSearch);

			if( !failoverEnrollList.isEmpty() ){
				interfaceUI.setFailOver(true);
			}
		}

		// 현재시간 구해서 최종수정시각 추가
//        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
//        interfaceUI.setEaiLastAmndYMS(LocalDateTime.parse(String.valueOf(System.currentTimeMillis()), DateTimeFormatter.ofPattern( "yyyyMMddHHmmss")));
		// interfaceUI.setEaiLastAmndYMS(DateUtil.getDateTimeMilliSecound());

		// 화면에서 가져오지 않은 값 기존 값으로 대체
		// insert/update에 사용할 대체 값 생성
		Boolean isUpdate = false;
		List<ServiceMessageEntity> serviceMessages = new ArrayList<ServiceMessageEntity>();
		String chngmsgidname = ""; // 변환메시지ID
		if (beforeEAIMessageEntity.isPresent()) {

			EAIMessageEntity eaiMessageEntity = beforeEAIMessageEntity.get();
			interfaceUI.setEaiBzwkDstcd(
					StringUtils.isNotBlank(interfaceUI.getEaiBzwkDstcd())
							? interfaceUI.getEaiBzwkDstcd()
							: StringUtils.isBlank(eaiMessageEntity.getEaibzwkdstcd()) ? "" : eaiMessageEntity.getEaibzwkdstcd());
			interfaceUI.setFlowCtrlRoutName(
					StringUtils.isNotBlank(interfaceUI.getFlowCtrlRoutName())
							? interfaceUI.getFlowCtrlRoutName()
							: StringUtils.isBlank(eaiMessageEntity.getFlowctrlroutname()) ? "" : eaiMessageEntity.getFlowctrlroutname());
			interfaceUI.setDmndErrChngIdName(
					StringUtils.isNotBlank(interfaceUI.getDmndErrChngIdName())
							? interfaceUI.getDmndErrChngIdName()
							: StringUtils.isBlank(eaiMessageEntity.getDmnderrchngidname()) ? "" : eaiMessageEntity.getDmnderrchngidname());
			interfaceUI.setRspnsErrChngIdName(
					StringUtils.isNotBlank(interfaceUI.getRspnsErrChngIdName())
							? interfaceUI.getRspnsErrChngIdName()
							: StringUtils.isBlank(eaiMessageEntity.getRspnserrchngidname()) ? "" : eaiMessageEntity.getRspnserrchngidname());
			interfaceUI.setRspnsErrFldName(
					StringUtils.isNotBlank(interfaceUI.getRspnsErrFldName())
							? interfaceUI.getRspnsErrFldName()
							: StringUtils.isBlank(eaiMessageEntity.getRspnserrfldname()) ? "" : eaiMessageEntity.getRspnserrfldname());
			interfaceUI.setEaiSevrDstcd(
					StringUtils.isNotBlank(interfaceUI.getEaiSevrDstcd())
							? interfaceUI.getEaiSevrDstcd()
							: StringUtils.isBlank(eaiMessageEntity.getEaisevrdstcd()) ? "" : eaiMessageEntity.getEaisevrdstcd());
			interfaceUI.setEaiGroupCoCd(
					StringUtils.isNotBlank(interfaceUI.getEaiGroupCoCd())
							? interfaceUI.getEaiGroupCoCd()
							: StringUtils.isBlank(eaiMessageEntity.getEaigroupcocd()) ? "" : eaiMessageEntity.getEaigroupcocd());
			interfaceUI.setModfiMgtStusDstcd(
					StringUtils.isNotBlank(interfaceUI.getModfiMgtStusDstcd())
							? interfaceUI.getModfiMgtStusDstcd()
							: StringUtils.isBlank(eaiMessageEntity.getModfimgtstusdstcd()) ? "" : eaiMessageEntity.getModfimgtstusdstcd());
			interfaceUI.setTranType(
					StringUtils.isNotBlank(interfaceUI.getTranType())
							? interfaceUI.getTranType()
							: StringUtils.isBlank(eaiMessageEntity.getTrantype()) ? "" : eaiMessageEntity.getTrantype());
			interfaceUI.setUseYn(
					StringUtils.isNotBlank(interfaceUI.getUseYn())
							? interfaceUI.getUseYn()
							: StringUtils.isBlank(eaiMessageEntity.getUseyn()) ? "" : eaiMessageEntity.getUseyn());

			// update일 경우 기존 entity 를 조회하여 set
			insertObj = eaiMessageService.getById(interfaceUI.getEaiSvcName());
			serviceMessages = insertObj.getServiceMessages();
			isUpdate = true;
		}

		// 기동 어뎁터
		// Async 인 경우 As, Sync인 경우 Sy
		// SOCKET 인 경우 처리 후 개별 수정 하는 것으로 !
		// he01, he02 동시에 interfaceUI 를 사용해야 하기 때문에 구분코드를 type 에 임시 저장하고 해당 값을 사용
		String type = interfaceUI.getSvcMotivUseDstcd();
		if ("ASYN".equals(type) || "SYNC".equals(type)) {
			interfaceUI.setSvcMotivUseDstcd(type);
		} else if ("ASYN_SYNC".equals(type)) {
			interfaceUI.setSvcMotivUseDstcd("ASYN");
		} else if ("SYNC_ASYN".equals(type)) {
			interfaceUI.setSvcMotivUseDstcd("SYNC");
		}

		interfaceUI.setSvcHMSEonot("0");
		interfaceUI.setSvcPrcesDsticName("SINGLE");
		interfaceUI.setIntgraDsticName("ONLINE");
		interfaceUI.setSvcBfClmnLogYn("1");
		interfaceUI.setGstatSysAdptrBzwkGroupName(interfaceUI.getFromAdapter());
		interfaceUI.setSevrLogLvelNo(2);
		interfaceUI.setSvcLogLvelNo(3);

		// serviceMessages 값을 set 필요함 기존값을 그대로 가지고오고 상황에 따라 값을 변경하여 다시 집어넣는다.
		// svcprcssno 가 1 개인 경우 2 개인 경우가 발생할 수 있음

		ServiceMessageUI serviceMessageUI = null;

		if( isUpdate ){
			serviceMessageUI = serviceMessageUIMapper.toVo(serviceMessages.get(0));

			if ("ASYN".equals(type) || "SYNC".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName(type);
			} else if ("ASYN_SYNC".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName("SYNC");
			} else if ("SYNC_ASYN".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName("ASYN");
			}

			serviceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
			serviceMessageUI.setSvcPrcssNo(1);
			serviceMessageUI.setPsvSysBzwkDstcd(interfaceUI.getEaiBzwkDstcd());
			serviceMessageUI.setPsvsysidname("EAIDOM");
			serviceMessageUI.setFlovrYn(interfaceUI.getFailOver() ? "1" : "0");
			serviceMessageUI.setPsvSysAdptrBzwkGroupName(interfaceUI.getToAdapter());

			if ("SYNC_ASYN".equals(type) && interfaceUI.getEaiSvcName().endsWith("R1")) { // EAI에 한함
				serviceMessageUI.setOutbndRoutName("HTTPOUT");
			} else {
				// TODO - FR02 Entity 기준으로 찾아서 세팅
				if ("NET".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("SOCKETOUT");
				} else if ("HTT".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("HTTPOUT");
				} else if ("RST".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("RESTOUT");
				} else if ("WSK".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("WEBSOCK");
				}
			}

			logger.info("-3. 참조메시지ID INSERT ----------------------------------------------------");
			if (interfaceUI.getLayoutMappingName() != null && !interfaceUI.getLayoutMappingName().trim().isEmpty()) {
				// EAIReferenceMessageUI 가 존재함 해당 값 insert
				EAIReferenceMessageUI eaiReferenceMessageUI = new EAIReferenceMessageUI();

				eaiReferenceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
				eaiReferenceMessageUI.setSvcPrcssNo(1);
				eaiReferenceMessageUI.setRefMsgIdNo(1);
				eaiReferenceMessageUI.setRefMsgIdName(interfaceUI.getLayoutMappingName().replaceAll(",", ";"));
				serviceMessageUI.getEaiReferenceMessages().add(eaiReferenceMessageUI);
			}

			logger.debug("--------------------------------------------------------------------------");
			interfaceUI.setServiceMessages(new ArrayList<ServiceMessageUI>());
			interfaceUI.getServiceMessages().add(serviceMessageUI);
		} else {
			serviceMessageUI = new ServiceMessageUI();

			if ("ASYN".equals(type) || "SYNC".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName(type);
			} else if ("ASYN_SYNC".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName("SYNC");
			} else if ("SYNC_ASYN".equals(type)) {
				serviceMessageUI.setPsvIntfacDsticName("ASYN");
			}

			serviceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
			serviceMessageUI.setSvcPrcssNo(1);
			serviceMessageUI.setPsvSysBzwkDstcd(interfaceUI.getEaiBzwkDstcd());
			serviceMessageUI.setPsvsysidname("EAIDOM");
			serviceMessageUI.setPsvSysSvcDsticName(" ");
			serviceMessageUI.setFlovrYn(interfaceUI.getFailOver() ? "1" : "0");
			serviceMessageUI.setChngEonot("0");

			serviceMessageUI.setChngMsgIdName("");
			serviceMessageUI.setBascRspnsMsgCmprCtnt("");
			serviceMessageUI.setBascRspnsChngEonot("0");
			serviceMessageUI.setBascRspnsChngMsgIdName("");
			serviceMessageUI.setErrRspnsMsgCmprCtnt("");
			serviceMessageUI.setErrRspnsChngEonot("0");
			serviceMessageUI.setErrRspnsChngMsgIdName("");
			serviceMessageUI.setNextSvcPrcssNo(1);
			serviceMessageUI.setToutVal(Long.parseLong("60"));
			serviceMessageUI.setCmpenSvcPrcssDsticName("");
			serviceMessageUI.setSupplDelYn("0");
			serviceMessageUI.setHdrCtrlDstcd("01");
			serviceMessageUI.setHdrRefClsName("");
			serviceMessageUI.setRestOption("");
			serviceMessageUI.setPsvSysAdptrBzwkGroupName(interfaceUI.getToAdapter());

			if ("SYNC_ASYN".equals(type) && interfaceUI.getEaiSvcName().endsWith("R1")) { // EAI에 한함
				serviceMessageUI.setPsvSysAdptrBzwkGroupName(" ");
				serviceMessageUI.setOutbndRoutName("HTTPOUT");
			} else {
				// TODO - FR02 Entity 기준으로 찾아서 세팅
				if ("NET".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("SOCKETOUT");
				} else if ("HTT".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("HTTPOUT");
				} else if ("RST".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("RESTOUT");
				} else if ("WSK".equals(interfaceUI.getToAdapter().substring(8, 11))) {
					serviceMessageUI.setOutbndRoutName("WEBSOCK");
				}
			}

			serviceMessageUI.setEaiReferenceMessages(new ArrayList<EAIReferenceMessageUI>());
			serviceMessageUI.setCondPerRtgInfos(new ArrayList<CondPerRtgInfoUI>());

			logger.info("-3. 참조메시지ID INSERT ----------------------------------------------------");
			if (interfaceUI.getLayoutMappingName() != null && !interfaceUI.getLayoutMappingName().trim().isEmpty()) {
				// EAIReferenceMessageUI 가 존재함 해당 값 insert
				EAIReferenceMessageUI eaiReferenceMessageUI = new EAIReferenceMessageUI();

				eaiReferenceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
				eaiReferenceMessageUI.setSvcPrcssNo(1);
				eaiReferenceMessageUI.setRefMsgIdNo(1);
				eaiReferenceMessageUI.setRefMsgIdName(interfaceUI.getLayoutMappingName().replaceAll(",", ";"));
				serviceMessageUI.getEaiReferenceMessages().add(eaiReferenceMessageUI);
			}

			logger.debug("--------------------------------------------------------------------------");
			interfaceUI.setServiceMessages(new ArrayList<ServiceMessageUI>());
			interfaceUI.getServiceMessages().add(serviceMessageUI);

			// 신규시 입력된 레이아웃 정보가 있다면 해당 정보 insert 처리
			// 변환 마스터 : tseaitr01 TransformEntity
			// 변환 레이아웃 : tseaitr02 TransformTypeEntity
			// 변환 레이아웃 : tseaitr07 LayoutEntity
			/* insert 조건
					1 : 변환마스터가 있는지 체크
					1-1 : 변환 마스터가 있을 경우 해당하는 source target 이 있는지 체크
					      있을 경우 해당 하는 값에 대해 transformEntity 에 값을 넣어 저장, layoutEntity 에 값을 넣어 저장
					1-2 : 변환 마스터가 없을 경우 레이아웃이 있는지 체크하고 있을 경우 layoutEntity 에 값을 넣어 저장
					2 : 해당 작업을 REQ, RES, ERR에 대해 수행
			 */
			// transformService.save 사용
			// REQ
			if( StringUtils.isNotBlank(interfaceUI.getCnvsnNameREQ()) ){

				serviceMessageUI.setChngMsgIdName(interfaceUI.getCnvsnNameREQ());
				serviceMessageUI.setChngEonot("1");
				// 변환 마스터에 값이 있음
				TransformEntity transformEntity = new TransformEntity();
				List<TransformTypeEntity> transformTypeEntityList = new ArrayList<TransformTypeEntity>();

				// 변환 마스터 값 SET
				transformEntity.setCnvsnname( interfaceUI.getCnvsnNameREQ() );
				transformEntity.setCnvsndesc( interfaceUI.getEaiSvcDesc() );
				transformEntity.setLastamndhms( LocalDateTime.now() );

				if( transformService.findById(transformEntity.getCnvsnname()).isPresent() ){
					throw new BizException(transformEntity.getCnvsnname() + " 변환 매핑 저장 시 오류가 발생하였습니다.");
				}

				if( "EAI".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("E");
				} else if( "FEP".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("F");
				}

				transformEntity.setUseyn( "1" );

				// source data check
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameREQSource()) ){

					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameREQSource() );
					transformTypeEntityId.setSourcrsultdstcd( "SRC_LAYOUT" );
					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameREQSource().substring(interfaceUI.getLayoutMappingNameREQSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameREQSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSS".equals(strSysCd) || "EXTS".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameREQTarget()) ){
					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameREQTarget() );
					transformTypeEntityId.setSourcrsultdstcd( "TGT_LAYOUT" );

					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameREQTarget().substring(interfaceUI.getLayoutMappingNameREQTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameREQTarget() );
					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSS".equals(strSysCd) || "EXTS".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);

				}

				if( transformTypeEntityList.size() != 0  ){
					transformEntity.setTransformTypeEntities(transformTypeEntityList);
				}

				transformService.save(transformEntity);

			} else {
				// 변환 마스터에 값이 없음
				// tr07 만 insert 처리
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameREQSource()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameREQSource().substring(interfaceUI.getLayoutMappingNameREQSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameREQSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSS".equals(strSysCd) || "EXTS".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameREQTarget()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameREQTarget().substring(interfaceUI.getLayoutMappingNameREQTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameREQTarget() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSS".equals(strSysCd) || "EXTS".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}
			}

			// RES 처리
			if( StringUtils.isNotBlank(interfaceUI.getCnvsnNameRES()) ){
				if( "ASYN".equals(serviceMessageUI.getPsvIntfacDsticName()) && "ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) ){
					// ASYN-ASYN일 경우 RES(응답) 변환을 변환메시지ID 항목에 넣는다.
					serviceMessageUI.setChngMsgIdName(interfaceUI.getCnvsnNameRES());
					serviceMessageUI.setChngEonot("1");
				} else {
					serviceMessageUI.setBascRspnsChngMsgIdName(interfaceUI.getCnvsnNameRES());
					serviceMessageUI.setBascRspnsChngEonot("1");
				}

				// 변환 마스터에 값이 있음
				TransformEntity transformEntity = new TransformEntity();
				List<TransformTypeEntity> transformTypeEntityList = new ArrayList<TransformTypeEntity>();

				// 변환 마스터 값 SET
				transformEntity.setCnvsnname( interfaceUI.getCnvsnNameRES() );
				transformEntity.setCnvsndesc( interfaceUI.getEaiSvcDesc() );
				transformEntity.setLastamndhms( LocalDateTime.now() );

				if( transformService.findById(transformEntity.getCnvsnname()).isPresent() ){
					throw new BizException(transformEntity.getCnvsnname() + " 변환 매핑 저장 시 오류가 발생하였습니다.");
				}

				if( "EAI".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("E");
				} else if( "FEP".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("F");
				}

				transformEntity.setUseyn( "1" );

				// source data check
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameRESSource()) ){
					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameRESSource() );
					if( "ASYN".equals(serviceMessageUI.getPsvIntfacDsticName()) && "ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) ){
						transformTypeEntityId.setSourcrsultdstcd( "SRC_LAYOUT" );
					} else {
						transformTypeEntityId.setSourcrsultdstcd( "TGT_LAYOUT" );
					}

					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameRESSource().substring(interfaceUI.getLayoutMappingNameRESSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameRESSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSR".equals(strSysCd) || "EXTR".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameRESTarget()) ){
					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameRESTarget() );
					if( "ASYN".equals(serviceMessageUI.getPsvIntfacDsticName()) && "ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) ){
						transformTypeEntityId.setSourcrsultdstcd( "TGT_LAYOUT" );
					} else {
						transformTypeEntityId.setSourcrsultdstcd( "SRC_LAYOUT" );
					}

					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameRESTarget().substring(interfaceUI.getLayoutMappingNameRESTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameRESTarget() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSR".equals(strSysCd) || "EXTR".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( transformTypeEntityList.size() != 0  ){
					transformEntity.setTransformTypeEntities(transformTypeEntityList);
				}

				transformService.save(transformEntity);

			} else {
				// 변환 마스터에 값이 없음
				// tr07 만 insert 처리
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameRESSource()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameRESSource().substring(interfaceUI.getLayoutMappingNameRESSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameRESSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSR".equals(strSysCd) || "EXTR".equals(strSysCd)){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameRESTarget()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameRESTarget().substring(interfaceUI.getLayoutMappingNameRESTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameRESTarget() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSR".equals(strSysCd) || "EXTR".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}
			}

			// ERR 처리
			if( StringUtils.isNotBlank(interfaceUI.getCnvsnNameERR()) ){
				serviceMessageUI.setErrRspnsChngMsgIdName(interfaceUI.getCnvsnNameERR());
				serviceMessageUI.setErrRspnsChngEonot("1");
				// 변환 마스터에 값이 있음
				TransformEntity transformEntity = new TransformEntity();
				List<TransformTypeEntity> transformTypeEntityList = new ArrayList<TransformTypeEntity>();

				// 변환 마스터 값 SET
				transformEntity.setCnvsnname( interfaceUI.getCnvsnNameERR() );
				transformEntity.setCnvsndesc( interfaceUI.getEaiSvcDesc() );
				transformEntity.setLastamndhms( LocalDateTime.now() );

				if( transformService.findById(transformEntity.getCnvsnname()).isPresent() ){
					throw new BizException(transformEntity.getCnvsnname() + " 변환 매핑 저장 시 오류가 발생하였습니다.");
				}

				if( "EAI".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("E");
				} else if( "FEP".equals(interfaceUI.getServiceType()) ){
					transformEntity.setEaisevrdstcd("F");
				}

				transformEntity.setUseyn( "1" );

				// source data check
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameERRSource()) ){
					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameERRSource() );
					if( "ASYN".equals(serviceMessageUI.getPsvIntfacDsticName()) && "ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) ){
						transformTypeEntityId.setSourcrsultdstcd( "SRC_LAYOUT" );
					} else {
						transformTypeEntityId.setSourcrsultdstcd( "TGT_LAYOUT" );
					}

					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameERRSource().substring(interfaceUI.getLayoutMappingNameERRSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameERRSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSE".equals(strSysCd) || "EXTE".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);

				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameERRTarget()) ){
					TransformTypeEntity transformTypeEntity = new TransformTypeEntity();
					TransformTypeEntityId transformTypeEntityId = new TransformTypeEntityId();
					// 데이터가 있는 것으로 판단
					transformTypeEntityId.setCnvsnname( transformEntity.getCnvsnname() );
					transformTypeEntityId.setLoutname( interfaceUI.getLayoutMappingNameERRTarget() );
					if( "ASYN".equals(serviceMessageUI.getPsvIntfacDsticName()) && "ASYN".equals(interfaceUI.getSvcMotivUseDstcd()) ){
						transformTypeEntityId.setSourcrsultdstcd( "TGT_LAYOUT" );
					} else {
						transformTypeEntityId.setSourcrsultdstcd( "SRC_LAYOUT" );
					}

					transformTypeEntity.setId(transformTypeEntityId);

					transformTypeEntityList.add(transformTypeEntity);

					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameERRTarget().substring(interfaceUI.getLayoutMappingNameERRTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameERRTarget() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSE".equals(strSysCd) || "EXTE".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}

				if( transformTypeEntityList.size() != 0  ){
					transformEntity.setTransformTypeEntities(transformTypeEntityList);
				}

				transformService.save(transformEntity);

			} else {
				// 변환 마스터에 값이 없음
				// tr07 만 insert 처리
				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameERRSource()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameERRSource().substring(interfaceUI.getLayoutMappingNameERRSource().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameERRSource() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSE".equals(strSysCd) || "EXTE".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);

				}

				if( StringUtils.isNotBlank(interfaceUI.getLayoutMappingNameERRTarget()) ){
					// 데이터가 있는 것으로 판단
					LayoutEntity layoutEntity = new LayoutEntity();
					String strSysCd = interfaceUI.getLayoutMappingNameERRTarget().substring(interfaceUI.getLayoutMappingNameERRTarget().length()-4);

					layoutEntity.setLoutname( interfaceUI.getLayoutMappingNameERRTarget() );

					if( layoutService.findById(layoutEntity.getLoutname()).isPresent() ){
						throw new BizException(layoutEntity.getLoutname() + " 레이아웃 저장 시 오류가 발생하였습니다.");
					}

					// 시스템 코드 추가에 따라 변경 필요함
					if( "CBSE".equals(strSysCd) || "EXTE".equals(strSysCd) ){
						layoutEntity.setLoutptrnname( "BYTES" );
					} else {
						layoutEntity.setLoutptrnname( "JSON" );
					}
					layoutEntity.setLoutdesc( interfaceUI.getEaiSvcDesc() );
					layoutEntity.setLastamndhms( LocalDateTime.now() );

					if( "EAI".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("E");
					} else if( "FEP".equals(interfaceUI.getServiceType()) ){
						layoutEntity.setEaisevrdstcd("F");
					}
					layoutEntity.setSysintfacname( interfaceUI.getEaiTranName() );
					layoutEntity.setEaibzwkdstcd( interfaceUI.getEaiBzwkDstcd() );
					layoutEntity.setUseyn( "1" );

					layoutService.save(layoutEntity);
				}
			}
		}

//        if( isUpdate == true ){
//            interfaceUI.setServiceMessages(new ArrayList<ServiceMessageUI>());
//            interfaceUI.getServiceMessages().add(serviceMessageUI);
//        } else {
//            insertObj.setServiceMessages(new ArrayList<ServiceMessageEntity>());
//            ServiceMessageEntity insSrvMessage = serviceMessageUIMapper.toEntity(serviceMessageUI);
//            insSrvMessage.setEaimessage(insertObj);
//            insertObj.getServiceMessages().add(insSrvMessage);
//        }

		ServiceMessageUI subServiceMessageUI = null;

		if ("ASYN_SYNC".equals(type)) {

			subServiceMessageUI = new ServiceMessageUI();
			Boolean isSubUpdate = false;

			if( serviceMessages.size() > 1 ){
				isSubUpdate = true;
			}

			if( isUpdate && isSubUpdate ){
				subServiceMessageUI = serviceMessageUIMapper.toVo(serviceMessages.get(1));

				if ("S".equals(interfaceUI.getExtAdapter().substring(12, 13))) {
					subServiceMessageUI.setPsvIntfacDsticName("SYNC");
				} else {
					subServiceMessageUI.setPsvIntfacDsticName("ASYN");
				}

				subServiceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
				subServiceMessageUI.setSvcPrcssNo(2);
				subServiceMessageUI.setPsvSysBzwkDstcd(interfaceUI.getEaiBzwkDstcd());
				subServiceMessageUI.setPsvsysidname("EAIDOM");
				subServiceMessageUI.setFlovrYn(interfaceUI.getFailOver() ? "1" : "0");
				subServiceMessageUI.setPsvSysAdptrBzwkGroupName(interfaceUI.getExtAdapter());
				subServiceMessageUI
						.setOutbndRoutName(interfaceUI.getExtAdapter().indexOf("NET") > -1 ? "SOCKETOUT" : "HTTPOUT");

			} else {
				if ("S".equals(interfaceUI.getExtAdapter().substring(12, 13))) {
					subServiceMessageUI.setPsvIntfacDsticName("SYNC");
				} else {
					subServiceMessageUI.setPsvIntfacDsticName("ASYN");
				}

				subServiceMessageUI.setEaiSvcName(interfaceUI.getEaiSvcName());
				subServiceMessageUI.setSvcPrcssNo(2);
				subServiceMessageUI.setPsvSysBzwkDstcd(interfaceUI.getEaiBzwkDstcd());
				subServiceMessageUI.setPsvsysidname("EAIDOM");
				subServiceMessageUI.setPsvSysSvcDsticName(" ");
				subServiceMessageUI.setFlovrYn(interfaceUI.getFailOver() ? "1" : "0");
				subServiceMessageUI.setChngEonot("0");
				subServiceMessageUI.setChngMsgIdName("");
				subServiceMessageUI.setBascRspnsMsgCmprCtnt("");
				subServiceMessageUI.setBascRspnsChngEonot("0");
				subServiceMessageUI.setBascRspnsChngMsgIdName("");
				subServiceMessageUI.setErrRspnsMsgCmprCtnt("");
				subServiceMessageUI.setErrRspnsChngEonot("0");
				subServiceMessageUI.setErrRspnsChngMsgIdName("");
				subServiceMessageUI.setNextSvcPrcssNo(1);
				subServiceMessageUI.setToutVal(Long.parseLong("60"));
				subServiceMessageUI.setCmpenSvcPrcssDsticName("");
				subServiceMessageUI.setSupplDelYn("0");
				subServiceMessageUI.setHdrCtrlDstcd("01");
				subServiceMessageUI.setHdrRefClsName("");
				subServiceMessageUI.setRestOption("");
				subServiceMessageUI.setPsvSysAdptrBzwkGroupName(interfaceUI.getExtAdapter());
				subServiceMessageUI
						.setOutbndRoutName(interfaceUI.getExtAdapter().indexOf("NET") > -1 ? "SOCKETOUT" : "HTTPOUT");

				subServiceMessageUI.setEaiReferenceMessages(new ArrayList<EAIReferenceMessageUI>());
				subServiceMessageUI.setCondPerRtgInfos(new ArrayList<CondPerRtgInfoUI>());
			}

			interfaceUI.getServiceMessages().add(subServiceMessageUI);
		}

		interfaceManUIMapper.updateEntity(interfaceUI, insertObj);

		if (isUpdate == true) {
			insertObj.getServiceMessages().clear();
			ServiceMessageEntity insSrvMessage = serviceMessageUIMapper.toEntity(serviceMessageUI);
			insSrvMessage.setEaimessage(insertObj);
			insertObj.getServiceMessages().add(insSrvMessage);
		} else {
			insertObj.setServiceMessages(new ArrayList<ServiceMessageEntity>());
			ServiceMessageEntity insSrvMessage = serviceMessageUIMapper.toEntity(serviceMessageUI);
			insSrvMessage.setEaimessage(insertObj);
			insertObj.getServiceMessages().add(insSrvMessage);
		}

		if ("ASYN_SYNC".equals(type)) {
			ServiceMessageEntity insSrvMessage2 = serviceMessageUIMapper.toEntity(subServiceMessageUI);
			insSrvMessage2.setEaimessage(insertObj);
			insertObj.getServiceMessages().add(insSrvMessage2);
		}
		
		// FEP가 아닐경우 대외기관코드 공백처리
		if( !isCurrentDataSourceTypeFEP ){
			insertObj.setExtbizcd("");
		}

		// 명시적 업데이트
		insertObj.setEailastamndyms(LocalDateTime.now());

		eaiMessageService.save(insertObj);

		logger.info("-4. 추적관리필드 INSERT -----------------------------------------------------");
		// 4. 추적관리필드 INSERT

		Page<FieldExtractInfoUI> fieldExtractInfoUIList = fieldExtractInfoService
				.selectListExceptAK(interfaceUI.getEaiSvcName(), Pageable.unpaged());

		if (!fieldExtractInfoUIList.isEmpty()) {
			fieldExtractInfoUIList.forEach(e -> fieldExtractInfoService.delete(e.getEaiSvcName(), e.getEtractDstcd()));
		}

		if (interfaceUI.getBzwkFldName1() != null || interfaceUI.getBzwkFldName2() != null ) {

			FieldExtractInfoUI fieldExtractInfoUI = new FieldExtractInfoUI();

			fieldExtractInfoUI.setEaiSvcName(interfaceUI.getEaiSvcName());
			fieldExtractInfoUI.setEtractDstcd("TR");
			fieldExtractInfoUI.setFldprcssno(1);
			fieldExtractInfoUI.setMsgDstcd("ASC");

			if( StringUtils.split(interfaceUI.getLayoutMappingName(), ",").length != 0 ){
				fieldExtractInfoUI.setBzwkFldName(StringUtils.split(interfaceUI.getLayoutMappingName(), ",")[0]);
			}
//			else {
//				fieldExtractInfoUI.setBzwkFldName("");
//			}

			int count = 0;
			if (interfaceUI.getBzwkFldName1() != null && !"".equals(StringUtils.trim(interfaceUI.getBzwkFldName1()))) {
				count++;
			}
			if (interfaceUI.getBzwkFldName2() != null && !"".equals(StringUtils.trim(interfaceUI.getBzwkFldName2()))) {
				count++;
			}
			String[][] bzwkFldArray = new String[count][3];
			String[] bzwkFldsArray = new String[count];
			if (interfaceUI.getBzwkFldName1() != null && !"".equals(StringUtils.trim(interfaceUI.getBzwkFldName1()))) {
				bzwkFldArray[0][0] = StringUtils.trim(interfaceUI.getBzwkFldName1());
				bzwkFldArray[0][1] = "0"; // StringUtils.getStringValue(vo.get("msgFldStartSituVal1"), "0");
				bzwkFldArray[0][2] = "0"; // StringUtils.getStringValue(vo.get("msgFldLen1"), "0");
				bzwkFldsArray[0] = StringUtils.trim(interfaceUI.getBzwkFldName1());
			}
			if (interfaceUI.getBzwkFldName2() != null && !"".equals(StringUtils.trim(interfaceUI.getBzwkFldName2()))) {
				bzwkFldArray[1][0] = StringUtils.trim(interfaceUI.getBzwkFldName2());
				bzwkFldArray[1][1] = "0"; // StringUtils.getStringValue(vo.get("msgFldStartSituVal2"), "0");
				bzwkFldArray[1][2] = "0"; // StringUtils.getStringValue(vo.get("msgFldLen2"), "0");
				bzwkFldsArray[1] = StringUtils.trim(interfaceUI.getBzwkFldName2());
			}
			StringBuilder sb = new StringBuilder();
			sb.append("bzwkFldArray :");
			for (String[] keys : bzwkFldArray) {
				for (String key : keys) {
					sb.append("[" + key + "],");
				}
				sb.append("\n");
			}
			if (logger.isDebugEnabled()) {
				logger.debug("vo.getBzwkFldName1()=[" + interfaceUI.getBzwkFldName1() + "]");
				logger.debug("vo.getBzwkFldName2()=[" + interfaceUI.getBzwkFldName2() + "]");
				logger.debug("{}", sb);
			}
			fieldExtractInfoUI.setBzwkFldNames(bzwkFldsArray);

			fieldExtractInfoService.insert(fieldExtractInfoUI);
		}

		return "";
	}

	private boolean checkColumnExist( ExtendedColumnDefinition extendedColumnDefinition, StandardMessageInfo standardMessageInfo ){
		return standardMessageInfo.getStandardMessageItems().stream().anyMatch(item ->
				extendedColumnDefinition.getColumnName().equals(item.getId().getColumnname()));
	}

	public String getIncresedInterfaceId(HashMap<String, String> paramMap) {

		String source = paramMap.get("source");
		String target = paramMap.get("target");

		String seqStr = String.format("%05d", 1);

		String strInsKey = KakaoCardInterfaceNamingRule.makeSeqKey(source, target);

		Optional<SequenceEntity> seqId = sequenceService.findById(strInsKey);

		if (seqId.isPresent()) {
			seqStr = String.format("%05d", seqId.get().getNext_val() + 1);

			seqId.get().setNext_val(seqId.get().getNext_val() + 1);
			sequenceService.save(seqId.get());
		} else {
			SequenceEntity insSeqEntity = new SequenceEntity();
			insSeqEntity.setSequence_name(strInsKey);
			insSeqEntity.setNext_val(1L);

			sequenceService.save(insSeqEntity);
		}

		return KakaoCardInterfaceNamingRule.sourceTargetToIntfId(source, target, seqStr);
	}

	public Page<InterfaceUI> selectPopList(Pageable pageable, String eaiSvcName, String serviceType) {
		Page<EAIMessageEntity> page = eaiMessageService.findAll(pageable, eaiSvcName);

		List<InterfaceUI> interfaceUIs = page.getContent().stream()
				.map(entity -> convertToInterfaceUI(entity, serviceType)).collect(Collectors.toList());

		return new PageImpl<>(interfaceUIs, pageable, page.getTotalElements());
	}

	public Page<InterfaceUI> selectInterfaceIDList(Pageable pageable, String eaiSvcName, String serviceType) {
		Page<EAIMessageEntity> page = eaiMessageService.findInterfaceIdAll(pageable, eaiSvcName);

		List<InterfaceUI> interfaceUIs = page.getContent().stream()
				.map(entity -> convertToInterfaceUI(entity, serviceType)).collect(Collectors.toList());

		return new PageImpl<>(interfaceUIs, pageable, page.getTotalElements());
	}

	private InterfaceUI convertToInterfaceUI(String eaiSvcName, String serviceType) {
		InterfaceUI interfaceUI = new InterfaceUI();
		Optional<EAIMessageEntity> entityTmp = eaiMessageService.findById(eaiSvcName);

		if( entityTmp.isPresent() ){
			EAIMessageEntity entity = entityTmp.get();
			String getEaiSvcName = entity.getEaisvcname();

			interfaceUI.setEaiSvcName(getEaiSvcName);
			interfaceUI.setEaiBzwkDstcd(entity.getEaibzwkdstcd());
			interfaceUI.setEaiSvcDesc(entity.getEaisvcdesc());
			interfaceUI.setEaiTranName(getEaiSvcName.substring(0, getEaiSvcName.length() - 2));

			String lastTwoChars = getEaiSvcName.substring(getEaiSvcName.length() - 2);

			if ("EAI".equals(serviceType)) {
				interfaceUI.setIo(("S2".equals(lastTwoChars) || "R2".equals(lastTwoChars)) ? "O" : "I");
			} else {
				interfaceUI.setIo(("S2".equals(lastTwoChars) || "R1".equals(lastTwoChars)) ? "O" : "I");
			}

			interfaceUI.setSplizDmndDstcd(lastTwoChars.substring(0, 1)); // set S / R
			interfaceUI.setEaiSevrDstcd(entity.getEaisevrdstcd());
		}

		return interfaceUI;
	}

	private InterfaceUI convertToInterfaceUI(EAIMessageEntity entity, String serviceType) {
		InterfaceUI interfaceUI = new InterfaceUI();
		String getEaiSvcName = entity.getEaisvcname();

		interfaceUI.setEaiSvcName(getEaiSvcName);
		interfaceUI.setEaiBzwkDstcd(entity.getEaibzwkdstcd());
		interfaceUI.setEaiSvcDesc(entity.getEaisvcdesc());
		interfaceUI.setEaiTranName(getEaiSvcName.substring(0, getEaiSvcName.length() - 2));

		String lastTwoChars = getEaiSvcName.substring(getEaiSvcName.length() - 2);

		if ("EAI".equals(serviceType)) {
			interfaceUI.setIo(("S2".equals(lastTwoChars) || "R2".equals(lastTwoChars)) ? "O" : "I");
		} else {
			interfaceUI.setIo(("S2".equals(lastTwoChars) || "R1".equals(lastTwoChars)) ? "O" : "I");
		}

		interfaceUI.setSplizDmndDstcd(lastTwoChars.substring(0, 1)); // set S / R
		interfaceUI.setEaiSevrDstcd(entity.getEaisevrdstcd());

		return interfaceUI;
	}

}
