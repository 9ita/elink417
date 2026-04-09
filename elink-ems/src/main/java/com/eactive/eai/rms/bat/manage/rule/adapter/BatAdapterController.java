package com.eactive.eai.rms.bat.manage.rule.adapter;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.agent.transformer.ReloadLayoutCommand;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.bat.manage.comm.property.BatPropertyDao;
import com.eactive.eai.rms.bat.manage.rule.inter.validation.filename.FilenameMatchRule;
import com.eactive.eai.rms.bat.manage.rule.inter.validation.filename.FilenameMatchRuleFactory;
import com.eactive.eai.rms.common.acl.user.BizDao;
import com.eactive.eai.rms.common.base.BatBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.eactive.eai.rms.common.vo.SimpleResponse;
import com.eactive.eai.rms.ext.kakaocard.aws.AWS_S3BucketService;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import org.springframework.core.io.InputStreamResource;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
public class BatAdapterController extends BatBaseAnnotationController {

	@Autowired
	@Qualifier("batAdapterService")
	private BatAdapterService service;

	@Autowired
	private ComboService comboService;

	@Autowired
	@Qualifier("batPropertyDao")
	private BatPropertyDao bzSysDao;
	
	@Autowired
	private BatAdapterConnectionReportService connReportService;

	@Autowired
	private AWS_S3BucketService awsS3BucketService;

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.view")
	public String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false) String cmd)
			throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())) {
			cmd = "";
		} else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0] + cmd;
	}

	/**
	 * @param request
	 * @param response
	 * @throws Exception
	 */
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request, JsonPageVo pageVo,
			@RequestParam HashMap<String, Object> paramap) throws Exception {

		String userid = SessionManager.getUserId(request);
		paramap.put("loginEmpno", userid);

		HashMap<String, Object> map = service.selectList(pageVo.getStartNum(), pageVo.getEndNum(), paramap);
		pageVo.setTotalCount((Integer) map.get("totalCount"));

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total", pageVo.getTotal()); // 전체 페이지수
		resultMap.put("page", pageVo.getPage()); // 현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());// 전체 레코드건수
		resultMap.put("rows", map.get("list"));

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		return modelAndView;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_INIT_COMBO")
	public ModelAndView initCombo(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String userId = SessionManager.getUserId(request);
		HashMap<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("userId", userId);
		paramMap.put("prptyGroupId", "BzSystem");

		List<Map<String, Object>> listBiz = bzSysDao.propertyDetail(paramMap);
		List<ComboVo> listFtpType = comboService.getFromCode("FTP_TYPE");
		List<ComboVo> listDBType = comboService.getFromCode("DBMS_TYPE");

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bizList", listBiz);
		resultMap.put("listFtpType", listFtpType);
		resultMap.put("listDBType", listDBType);

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_SUBFILE_INIT_COMBO")
	public ModelAndView subFileInitCombo(HttpServletRequest request, HttpServletResponse response) throws Exception {

		List<ComboVo> listChkFileExt = comboService.getFromCode("CHK_FILE_EXT");
		List<ComboVo> listFtpType = comboService.getFromCode("FTP_TYPE");

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("listChkFileExt", listChkFileExt);
		resultMap.put("listFtpType", listFtpType);

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_SUBDB_INIT_COMBO")
	public ModelAndView subDbInitCombo(HttpServletRequest request, HttpServletResponse response) throws Exception {

		List<ComboVo> listDbmsType = comboService.getFromCode("DBMS_TYPE");

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("listDbmsType", listDbmsType);

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request, HttpServletResponse response, @RequestParam(name = "envRdvs", required = false) String envRdvs)
			throws Exception {
		HashMap<String, Object> map = service.selectDetail(envRdvs);
		ModelAndView modelAndView = new ModelAndView("jsonView", map);
		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAIL_REGEX_VALID")
	public ResponseEntity<String> regexValidation(@RequestParam(name = "regex", required = false) String regex, @RequestParam(name = "realFileName", required = false) String realFileName) {
		try {
			FilenameMatchRule rule = FilenameMatchRuleFactory.create(regex);
			boolean fileNameMatch = rule.isFileNameMatch(realFileName);
			return ResponseEntity
					.ok()
					.contentType(MediaType.TEXT_PLAIN)
					.body(fileNameMatch ? "matched" : "NOT matched");
		} catch (Exception e) {
			return ResponseEntity
					.internalServerError()
					.contentType(MediaType.TEXT_PLAIN)
					.body(e.getMessage());
		}
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=INSERT")
	public ResponseEntity<SimpleResponse> insert(HttpServletRequest request, @RequestParam HashMap<String, Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {

		String userid = SessionManager.getUserId(request);
		map.put("userid", userid);
		Gson gson = new Gson();
		@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
		service.insert(map, list);

		HashMap<String, Object> broadcastResult = agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.adapter.ReloadBatchAdapterCommand", map.get("ADPTRCD")));
		agentUtilService.broadcast(new CommonCommand("com.eactive.eai.batch.ftp.bandwidth.throttle.BandwidthThrottleConfigReloadCommand", map.get("ADPTRCD")));
		SimpleResponse simpleResponse = SimpleResponse.of(CommonUtil.getMapString(broadcastResult, true));

		return ResponseEntity
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(simpleResponse);
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATE")
	public ResponseEntity<SimpleResponse> update(HttpServletRequest request, @RequestParam HashMap<String, Object> map) throws Exception {

		String userid = SessionManager.getUserId(request);
		map.put("userid", userid);
		service.update(map);

		HashMap<String, Object> broadcastResult = agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.adapter.ReloadBatchAdapterCommand", map.get("ADPTRCD")));
		agentUtilService.broadcast(new CommonCommand("com.eactive.eai.batch.ftp.bandwidth.throttle.BandwidthThrottleConfigReloadCommand", map.get("ADPTRCD")));
		SimpleResponse simpleResponse = SimpleResponse.of(CommonUtil.getMapString(broadcastResult, true));

		return ResponseEntity
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(simpleResponse);
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DELETE")
	public ResponseEntity<SimpleResponse> delete(HttpServletRequest request, HttpServletResponse response, @RequestParam HashMap<String, Object> map) throws Exception {

		service.delete(map);

		HashMap<String, Object> broadcastResult = agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.adapter.ReloadBatchAdapterCommand", map.get("ADPTRCD")));
		agentUtilService.broadcast(new CommonCommand("com.eactive.eai.batch.ftp.bandwidth.throttle.BandwidthThrottleConfigReloadCommand", map.get("ADPTRCD")));
		SimpleResponse simpleResponse = SimpleResponse.of(CommonUtil.getMapString(broadcastResult, true));

		return ResponseEntity
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(simpleResponse);
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_DELETE")
	public String deleteList(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		String[] adptrCdList = map.get("adptrCdList").toString().split(",");

		for (int i = 0; i < adptrCdList.length; i++) {
			String adptrCd = adptrCdList[i];
			HashMap<String, Object> adptrCdMap = new HashMap<String, Object>();
			adptrCdMap.put("adptrCd", adptrCd);
			service.delete(adptrCdMap);
		}

		agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.adapter.ReloadBatchAdapterListCommand"));
		agentUtilService.broadcast(new CommonCommand("com.eactive.eai.batch.ftp.bandwidth.throttle.BandwidthThrottleConfigReloadCommand", "ALL"));

		return null;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAILDB")
	public ModelAndView selectDetailDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> paraMap) throws Exception {

		HashMap<String, Object> map = service.selectDetailDB(paraMap);

		ModelAndView modelAndView = new ModelAndView("jsonView", map);

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=INSERTDB")
	public ModelAndView insertDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.insertDB(map);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATEDB")
	public ModelAndView updateDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {

		Gson gson = new Gson();
		@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);

		service.updateDB(map, list);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATEDBSEQ")
	public ModelAndView updateDBAdptrSeq(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.updateDBAdptrSeq(map);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DELETEDB")
	public ModelAndView deleteDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.deleteDB(map);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=CLONE")
	public ModelAndView clone(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		map.replace("adptrCdSeq", Integer.valueOf(map.get("adptrCdSeq").toString()) + 1);
		map.replace("intfId", "");

		service.insertDB(map);

		return null;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATE_ALL_DB")
	public ModelAndView updateAllDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.updateAllDB(map);

		return null;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAILFILE")
	public ModelAndView selectDetailFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> paraMap) throws Exception {

		HashMap<String, Object> map = service.selectDetailFile(paraMap);
		ModelAndView modelAndView = new ModelAndView("jsonView", map);

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=INSERTFILE")
   public ModelAndView insertFile(@RequestParam HashMap<String, Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {

      Gson gson = new Gson();
      @SuppressWarnings("unchecked")
      HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);

      service.insertFile(map, list);

		return null;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATEFILE")
	public ModelAndView updateFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {

		Gson gson = new Gson();
		@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);

		service.updateFile(map, list);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATEFILESEQ")
	public ModelAndView updateFileAdptrSeq(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.updateFileAdptrSeq(map);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DELETEFILE")
	public ModelAndView deleteFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.deleteFile(map);

		return null;

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=UPDATE_ALL_FILE")
	public ModelAndView updateAllFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		service.updateAllFile(map);

		return null;
	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(HttpServletRequest request, HttpServletResponse response, @RequestParam(name = "gridData", required = false) String gridData,
			@RequestParam(name = "header", required = false) String header, @RequestParam(name = "headerTitle", required = false) String headerTitle, @RequestParam(name = "fileName", required = false) String fileName, @RequestParam(name = "merge", required = false) String merge) throws Exception {
		HashMap<String, Object> resultMap = new HashMap<String, Object>();

		Gson gson = new Gson();
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
		String[] headers = gson.fromJson(header, String[].class);
		String[] headerTitles = gson.fromJson(headerTitle, String[].class);

		HashMap<String, Object>[] lmerge = null;
		if (merge != null) {
			lmerge = gson.fromJson(merge, HashMap[].class);
		}

		resultMap.put("headers", headers);
		resultMap.put("headerTitles", headerTitles);
		resultMap.put("datas", list);
		resultMap.put("fileName", fileName);
		resultMap.put("merge", lmerge);
		ModelAndView modelAndView = new ModelAndView("excelView", resultMap);

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_DB_CONNECT")
	public ModelAndView connectDB(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		HashMap<String, Object> result = service.connectionDB(map);

		ModelAndView modelAndView = new ModelAndView("jsonView", result);

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_FTP_CONNECT")
	public ModelAndView connectFTP(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		HashMap<String, Object> result = service.connectionFTP(map);

		ModelAndView modelAndView = new ModelAndView("jsonView", result);

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request, HttpServletResponse response,
			@RequestParam HashMap<String, Object> map) throws Exception {

		ModelAndView modelAndView = new ModelAndView("jsonView", service.mkInserSqlForAdptr(map));

		return modelAndView;
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.view", params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {

		return "/bat/admin/common/filedownload";
	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=GEN_ADAPTER_CODE")
	public ModelAndView generateAdapterCode(@RequestParam(name = "paramAdapterCode", required = false) String paramAdapterCode) throws Exception {

		String adapterCode = service.generateAdapterCode(paramAdapterCode);

		Map<String, Object> mapToJson = new HashMap<>();
		mapToJson.put("adapterCode", adapterCode);

		ModelAndView modelAndView = new ModelAndView("jsonView", mapToJson);
		return modelAndView;
	}
	
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_BAT_CONN_ALL")
	public ResponseEntity<GridResponse<AdapterConnectionInfo>> batConnectionReportAll() throws Exception {
		
		List<AdapterConnectionInfo> connInfoList = connReportService.getAdapterConnectionReportAll();
		
		GridResponse<AdapterConnectionInfo> gridResponse = new GridResponse<>();
		gridResponse.setRows(connInfoList);
		
		return ResponseEntity.ok()
				.body(gridResponse);
	}
	
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_BAT_CONN")
	public ResponseEntity<GridResponse<AdapterConnectionInfo>> batConnectionReport(@RequestParam(name = "adapterCode", required = false) String adapterCode) throws Exception {
		
		List<AdapterConnectionInfo> connInfoList = connReportService.getAdapterConnectionReport(adapterCode);
		
		GridResponse<AdapterConnectionInfo> gridResponse = new GridResponse<>();
		gridResponse.setRows(connInfoList);
		
		return ResponseEntity.ok()
				.body(gridResponse);
	}
	
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_BAT_CONN_EXCEL")
	public ResponseEntity<Resource> batConnectionReportExcel() throws Exception {
	
		List<AdapterConnectionInfo> connInfoList = connReportService.getAdapterConnectionReportAll();
		ByteArrayResource xlsxWorkBookResource = connReportService.generateExcelFromConnectionInfoList(connInfoList);
		
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"batConntionInfo.xlsx\"")
				.contentLength(xlsxWorkBookResource.contentLength())
				.body(xlsxWorkBookResource);
		
	}
	
	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_REMOTE_FILES")
	public ResponseEntity<String> batRemoteFilesList(@RequestParam(name = "modalAdapterCode", required = false) String modalAdapterCode, @RequestParam(name = "modalDirectory", required = false) String modalDirectory) throws Exception {
		
		String response = connReportService.getRemoteFilesList(modalAdapterCode, modalDirectory);
		
		return ResponseEntity.ok()
				.body(response);
	}

	@PostMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=LIST_BUCKET")
	public @ResponseBody GridResponse<Map<String, Object>> retrieveFiles(@RequestParam Map<String, String> paramMap) {
		String bucketName = paramMap.get("bucketName");
		String prefix = paramMap.get("prefix");

		Environment env = ApplicationContextProvider.getContext().getBean(Environment.class);
		if (Arrays.stream(env.getActiveProfiles()).anyMatch(Predicate.isEqual("aws"))) {
			GridResponse<Map<String, Object>> bucketFileListGrid = awsS3BucketService.bucketFileList(bucketName, prefix);
			return bucketFileListGrid;
		} else {
			GridResponse<Map<String, Object>> localTemp = new GridResponse<Map<String, Object>>() {{setRows(new ArrayList<>());}};
			return localTemp;
		}
	}

	final static Pattern pattern = Pattern.compile("[^/]+$");

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAIL_S3_DOWNLOAD")
	public ResponseEntity<Object> downloadFile(@RequestParam(name = "bucketName", required = false) String bucketName, @RequestParam(name = "objectKey", required = false) String objectKey) {
		try {
			String fileName = "";
			Matcher matcher = pattern.matcher(objectKey);
			if (matcher.find()) {
				fileName = matcher.group();
			} else {
				fileName = "errorParseFileName";
			}

			ResponseInputStream<GetObjectResponse> fileStream = awsS3BucketService.getFileStream(bucketName, objectKey);
			InputStreamResource streamBody = new InputStreamResource(fileStream);

			return ResponseEntity.ok()
					.header("Content-Disposition", "attachment; filename=" + fileName)
					.contentLength(fileStream.response().contentLength())
					.body(streamBody);
		} catch (Exception e) {
			logger.error(e);
			return ResponseEntity.internalServerError().contentType(new MediaType("text", "plain", StandardCharsets.UTF_8)).body(e.getMessage());
		}

	}

	@RequestMapping(value = "/bat/admin/adapter/adapterMan.json", params = "cmd=DETAIL_S3_ACL")
	public ResponseEntity<String> retrieveAcl(@RequestParam(name = "bucketName", required = false) String bucketName, @RequestParam(name = "objectKey", required = false) String objectKey) {
		try {
			return ResponseEntity.ok()
					.contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
					.body(awsS3BucketService.getFileAuth(bucketName, objectKey));
		} catch (Exception e) {
			logger.error(e);
			return ResponseEntity.internalServerError()
					.contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
					.body(e.getMessage());
		}

	}


}