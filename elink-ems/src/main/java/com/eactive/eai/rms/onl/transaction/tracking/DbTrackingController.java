package com.eactive.eai.rms.onl.transaction.tracking;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.rms.onl.transaction.tracking.ui.HttpAdapterExtraLogUI;
import org.apache.commons.io.HexDump;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.common.EAITable;
import com.eactive.eai.common.logger.HttpAdapterExtraLogVo;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.logging.UserAccessLogger;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupService;
import com.eactive.eai.rms.data.entity.onl.logger.EAILogDetailSearch;
import com.eactive.eai.rms.data.entity.onl.logger.EAILogSearch;
import com.eactive.eai.transformer.message.ISO8583MessageFactory;
import com.eactive.eai.transformer.util.CommonLib;
import com.eactive.eai.transformer.util.IConv;
import com.eactive.eai.transformer.util.ISO8583DumpUtil;
import com.google.gson.Gson;
import com.solab.iso8583.IsoMessage;

@Controller
public class DbTrackingController {
	private static final Logger logger = Logger
							.getLogger(DbTrackingController.class);

	private final DbTrackingService service;
	private final MonitoringContext monitoringContext;
	private final AdapterGroupService adapterGroupService;


	@Autowired
	public DbTrackingController(DbTrackingService service,
							MonitoringContext monitoringContext,
							AdapterGroupService adapterGroupService) {
		this.service = service;
		this.monitoringContext = monitoringContext;
		this.adapterGroupService = adapterGroupService;
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.view")
	public String viewList() {
		return "/onl/transaction/tracking/trackingMan";
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.view", params = "cmd=DETAIL")
	public String viewDetail() {
		return "/onl/transaction/tracking/trackingManDetail";
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.view", params = "cmd=DETAILPOPUP")
	public String viewDetailPopup() {
		return "/onl/transaction/tracking/trackingManDetailpopup";
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.view", params = "cmd=TRANSFORMPOPUP")
	public String viewTransformpopup() {
		return "/onl/transaction/tracking/trackingManTransformpopup";
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.view", params = "cmd=TRANSFORMPOPUP2")
	public String viewTransformpopup2() {
		return "/onl/transaction/tracking/trackingManTransformpopup2";
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<EAILogUI>> selectList(
							HttpServletRequest request, Pageable pageable,
							EAILogSearch eaiLogSearch) {
		UserAccessLogger.log(request, "거래로그DB", "L", "cmd=LIST");
		Page<EAILogUI> page = service.selectList(pageable, eaiLogSearch);
		return ResponseEntity.ok(new GridResponse<>(page));
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL")
	public ResponseEntity<EAILogUI> selectDetail(
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		EAILogUI map = service.selectDetail(eaiLogDetailSearch);

		processDetail(eaiLogDetailSearch, map);

		return ResponseEntity.ok(map);
	}

	private void processDetail(EAILogDetailSearch eaiLogDetailSearch,
							EAILogUI map) {
		processXmlData(map);
		processBizData(eaiLogDetailSearch, map);
		processInputMediaData(map);
		processMsgType(map);
	}

	// XML 데이터 처리
	private void processXmlData(EAILogUI map) {

		map.setXmlDataYn("N"); // xml button hide/show
		map.setOrgDataYn("N"); // detail button hide/show

		String xmlYn = monitoringContext.getStringProperty(
								MonitoringContext.RMS_DBTRACKING_XML_YN, "N");

		if ("Y".equals(xmlYn)) {
			String logProcessNo = map.getLogprcssserno();

			if (("ASYN".equals(map.getSvcmotivusedstcd()) && "ASYN"
									.equals(map.getPsvintfacdsticname())) &&
									("100".equals(logProcessNo) || "300".equals(
															logProcessNo))
									&& ("100".equals(logProcessNo))) {
				map.setOrgDataYn("Y");
			}

			map.setXmlDataYn("Y");
		}

	}

	// 업무 데이터 처리 - 그리드로 보기
	// TODO: 그리드 보기 처리 수정 필요
	private void processBizData(EAILogDetailSearch eaiLogDetailSearch,
							EAILogUI map) {
		map.setBizDataYn("N");

		// table이 선언은 되었으나 service.resultByMessage에도 필요하지 않음.
		// String date = map.getMsgdpstyms();
		// String table = CommonUtil.getLogTable(date, true);
		try {
			String bizData = service.resultByMessage(eaiLogDetailSearch, map,
									"GRID");

			List<BizGridItem> bizGridList = new ArrayList<>();

			if (bizData != null) {
				String[] strArr = bizData.split("\\^LINE\\^");

				for (int i = 0; i < strArr.length; i++) {
					BizGridItem tmp = new BizGridItem();
					String biz = strArr[i];
					String[] bizArr = biz.split("\\^FLD\\^");

					for (int k = 0; k < bizArr.length; k++) {
						tmp.setRownum(i + 1);
						tmp.setName(bizArr[0]);
						tmp.setDesc(bizArr[1]);
						tmp.setValue(bizArr[2]);
						tmp.setLen(bizArr[3]);
					}

					bizGridList.add(tmp);
				}

				map.setBizDataYn("Y");
			}

			map.setBizGridRows(bizGridList);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	// 입력 매체 데이터 처리
	// 입력매체부 팝업 TELGMDMNDDSTCD CHNLDSTCD 수동어댑터가 표준이면서
	// INPTMDIAPARTLLEN(입력매체부 길이가 0이상)
	private boolean determineIsMedia(EAILogUI map, String targetSyncAsync,
							int logSeq, String inptmdiapartllen) {

		Optional<AdapterGroup> targetAdapterInfo = adapterGroupService
								.findById(map.getPsvsysadptrbzwkgroupname());
		String outAdptrMsgPtrnCd = targetAdapterInfo
								.map(AdapterGroup::getAdptrmsgptrncd)
								.orElse("N");

		// 표준 어댑터이고 입력 매체 부분 길이가 0보다 큰 경우 로직 실행
		if (com.eactive.eai.adapter.Keys.IF_STANDARD.equals(outAdptrMsgPtrnCd)
								&& Integer.parseInt(inptmdiapartllen) > 0) {

			// 비동기 서비스 조건 체크
			if ("ASYN".equals(map.getSvcmotivusedstcd())
									&& "ASYN".equals(targetSyncAsync)) {
				return logSeq == 200 || logSeq == 400;
			} else { // 동기 서비스 조건 체크
				return logSeq == 200 || logSeq == 300;
			}

		}

		return false; // 기본적으로 false 반환
	}

	private void processInputMediaData(EAILogUI map) {
		map.setInputMediaDataYn("N");

		String inptmdiapartllen = "0";

		int logSeq = Integer.parseInt(map.getLogprcssserno());
		String targetSyncAsync = map.getPsvintfacdsticname();
		boolean isMedia = determineIsMedia(map, targetSyncAsync, logSeq,
								inptmdiapartllen);

		if (isMedia) {
			map.setInputMediaDataYn("Y");
		}

	}

	// 메시지 유형 처리
	private void processMsgType(EAILogUI map) {
		int logSeq = Integer.parseInt(map.getLogprcssserno());
		String msgType;

		if (logSeq == 100 || logSeq == 400) {
			String sourceAdapter = map.getGstatsysadptrbzwkgroupname();
			Optional<AdapterGroup> sourceAdapterInfo = adapterGroupService
									.findById(sourceAdapter);
			msgType = sourceAdapterInfo.map(AdapterGroup::getAdptrmsgdstcd)
									.orElse("");
		} else {
			msgType = adapterGroupService
									.findById((map.getPsvsysadptrbzwkgroupname()))
									.map(AdapterGroup::getAdptrmsgdstcd)
									.orElse("");
		}

		map.setMsgType(msgType);

		if (ISO8583MessageFactory.isISO8583Message(msgType)) {
			map.setIso8583DataYn("Y");
		}

	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(Pageable pageable,
							EAILogSearch eaiLogSearch) {
		HashMap<String, Object> resultMap = new HashMap<>();

		List<Map<String, Object>> datas = service
								.selectListToExcel(eaiLogSearch);
		resultMap.put("datas", datas);
		return new ModelAndView("excelView", resultMap);
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.excel", params = "cmd=LIST_BIZGRID_TO_EXCEL")
	public ModelAndView listBizGridToExcel(
							@RequestParam Map<String, Object> paramMap) {
		HashMap<String, Object> resultMap = new HashMap<>();
		Gson gson = new Gson();
		String jsonStr = (String) paramMap.get("gridData");
		resultMap.put("datas", gson.fromJson(jsonStr, HashMap[].class));
		return new ModelAndView("excelView", resultMap);
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=LIST_COMBO")
	public ResponseEntity<Map<String, List<ComboVo>>> selectCombo() {
		Map<String, List<ComboVo>> map = service.selectCombo();
		return ResponseEntity.ok(map);
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=LIST_DETAIL_COMBO")
	public ResponseEntity<Map<String, List<ComboVo>>> selectDetailCombo() {

		Map<String, List<ComboVo>> map = service.selectDetailCombo();
		return ResponseEntity.ok(map);
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_XML")
	public String showXML(HttpServletRequest request,
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		String errorMsg = "";

		// 조회테이블 지정
		String date = eaiLogDetailSearch.getMsgDpstYMS();
		String table = CommonUtil.getLogTable(date, true);

		if (table == null || "".equals(table)) {
			// 에러
			errorMsg = "Unable to specify log table name. => time=" + date;
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupXml.jsp";
		}

		// 상세화면에서 업무구분코드는 지정하지 않아도 된다.

		// 조회
		EAILogUI data = service.selectDetail(eaiLogDetailSearch);

		if (data == null) {
			errorMsg = "Data retrieval failed";
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupXml.jsp";
		}

		String xmlData = service.resultByMessage(eaiLogDetailSearch,
								data, "XML");
		logger.warn("xmlData = " + xmlData);
		if (!xmlData.isEmpty())
			request.setAttribute("param", xmlData);
		return "forward:/common/jsp/popupXml.jsp";
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_JSON")
	public String showJSON() {

		return "forward:/common/jsp/popupJson.jsp";
	}

	@GetMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_GRID_POPUP")
	public String showDetailGridPopup() {
		return "forward:/jsp/onl/transaction/tracking/trackingManDetailGridPopup.jsp";
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_INPTMDIA")
	public ModelAndView showINPTMDIA(HttpServletRequest request,
							HttpServletResponse response,
							@RequestParam Map<String, Object> paramMap,
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		EAILogUI map = service.selectDetail(eaiLogDetailSearch);

		// String date = eaiLogDetailSearch.getMsgDpstYMS();
		// String table = CommonUtil.getLogTable(date, true);
		String mediaData = service.resultByMessage(eaiLogDetailSearch,
								map, "MEDIA");

		List<HashMap<String, Object>> mediaGridList = new ArrayList<>();

		if (mediaData != null) {
			String[] strArr = mediaData.split("\\^LINE\\^");

			for (int i = 0; i < strArr.length; i++) {
				HashMap<String, Object> tmp = new HashMap<>();
				String biz = strArr[i];
				String[] bizArr = biz.split("\\^FLD\\^");

				for (int k = 0; k < bizArr.length; k++) {
					tmp.put("rownum", i + 1);
					tmp.put("name", bizArr[0]);
					tmp.put("desc", bizArr[1]);
					tmp.put("value", bizArr[2]);
					tmp.put("len", bizArr[3]);
				}

				mediaGridList.add(tmp);
			}

		}

		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("rows", mediaGridList);
		return new ModelAndView("jsonView", resultMap);
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_EBCDIC")
	public String showEbcdic(HttpServletRequest request,
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		String errorMsg = "";

		// 조회테이블 지정
		String date = eaiLogDetailSearch.getMsgDpstYMS();
		String table = CommonUtil.getLogTable(date, true);

		if (table == null || "".equals(table)) {
			// 에러
			errorMsg = "Unable to specify log table name. => time=" + date;
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupXml.jsp";
		}

		// 조회
		EAILogUI eaiLogUI = service.selectDetail(eaiLogDetailSearch);

		if (eaiLogUI == null) {
			errorMsg = "Data retrieval failed";
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupMessage.jsp";
		}

		String bizData = eaiLogUI.getBzwkdatactnt();
		String printData = "";

		byte[] orgBytes = bizData.getBytes();

		printData = IConv.ebcdicToASCIIWithSOSIEX(orgBytes);

		String[] dump = CommonLib.makeDumpFormat(orgBytes);

		StringBuilder sb = new StringBuilder();

		for (String s : dump) {
			sb.append(s).append("<br>");
		}

		String dumpData = sb.toString();

		if (!printData.isEmpty()) {
			request.setAttribute("bizData", printData);
			request.setAttribute("bizDataHexa", dumpData);
		}

		return "forward:/common/jsp/popupMessage.jsp";
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_ORG")
	public String showOrgMessage(HttpServletRequest request,
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		String errorMsg = "";
		// 상세화면에서 업무구분코드는 지정하지 않아도 된다.
		EAILogUI data = service.selectDetail(eaiLogDetailSearch);

		if (data == null) {
			errorMsg = "Data retrieval failed";
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupMessage.jsp";
		}

		String bizData = data.getBzwkdatactnt();
		request.setAttribute("bizData", bizData);

		return "forward:/common/jsp/popupOrgMessage.jsp";
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_HTTP_LOG")
	public ResponseEntity<HttpAdapterExtraLogUI> selectHttpAdapterExtraLog(
							@RequestParam int dayOfWeekNumber,
							@RequestParam String guid,
							@RequestParam int serviceProcessNumber) {
		return ResponseEntity.ok(service.selectHttpAdapterExtraLog(
								dayOfWeekNumber, guid, serviceProcessNumber));
	}

	@RequestMapping(value = "/onl/transaction/tracking/trackingMan.json", params = "cmd=DETAIL_8583")
	public String showIso8583(HttpServletRequest request,
							EAILogDetailSearch eaiLogDetailSearch)
							throws Exception {
		String errorMsg = "";

		// 조회테이블 지정
		String date = eaiLogDetailSearch.getMsgDpstYMS();
		String table = CommonUtil.getLogTable(date, true);

		if (table == null || "".equals(table)) {
			// 에러
			errorMsg = "Unable to specify log table name. => time=" + date;
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupXml.jsp";
		}

		// 상세화면에서 업무구분코드는 지정하지 않아도 된다.

		// 조회
		EAILogUI data = service.selectDetail(eaiLogDetailSearch);

		if (data == null) {
			errorMsg = "Data retrieval failed";
			request.setAttribute("param", errorMsg);
			return "forward:/common/jsp/popupMessage.jsp";
		}

		String bizData = data.getBzwkdatactnt();
		String adapterName = "";

		try {
			String logPrcssSerno = eaiLogDetailSearch.getLogPrcssSerno();

			if (StringUtils.equalsAny(logPrcssSerno, "200", "300")) {
				adapterName = data.getPsvsysadptrbzwkgroupname();
			} else {
				adapterName = data.getGstatsysadptrbzwkgroupname();
			}

			Optional<AdapterGroup> adapterInfo = adapterGroupService
									.findById(adapterName);
			String adapterMsgType = adapterInfo
									.map(AdapterGroup::getAdptrmsgdstcd)
									.orElse(EAITable.ISO8583_TYPE);

			if (ISO8583MessageFactory.isISO8583Message(adapterMsgType)) {
				byte[] bizDataBytes = bizData.getBytes();
				IsoMessage m = MessageUtil.parseIsoMessage(bizDataBytes,
										adapterMsgType);
				String dump = ISO8583DumpUtil.dumpIsoMessageForEms(m,
										adapterMsgType);
				String result = "[Hex Dump]\n" + dumpstr(bizDataBytes) + "\n";
				result += "[Parsed Iso8583 Message]\n" + dump;
				bizData = result;
			}

		} catch (Exception ex) {
			logger.error("Error generating ISO8583 message", ex);
		}

		request.setAttribute("bizData", bizData);

		return "forward:/common/jsp/popupOrgMessage.jsp";
	}

	public static String dumpstr(final byte[] data) {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

		try {
			HexDump.dump(data, 0, byteArrayOutputStream, 0);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return new String(byteArrayOutputStream.toByteArray());
	}

}
