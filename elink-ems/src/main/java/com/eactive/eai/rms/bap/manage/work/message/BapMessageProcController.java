package com.eactive.eai.rms.bap.manage.work.message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.bap.tansaction.transactionStatus.BapTransactionStatusService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.google.gson.Gson;

@Controller
public class BapMessageProcController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapMessageProcService")
	private BapMessageProcService service;
	
	@Autowired
	@Qualifier("bapTransactionStatusService")
	private BapTransactionStatusService statusService;
	
	@Autowired
	private BapMessageProcSqlService sqlService;

	@Autowired
	private ComboService comboService;
	
    @Autowired
    private IbatisComboService ibatisComboService;

	@RequestMapping(value= "/bap/admin/work/messageProcMan.view")
	public String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}
	
	/**
	 * @param request
	 * @param response
	 * @throws Exception
	 */
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request, JsonPageVo pageVo , @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		HashMap<String, Object> map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> param) throws Exception {
		
		HashMap<String, Object> map = service.selectDetail(param);
		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=INSERT")
	public ModelAndView insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData, @RequestParam(name = "sysConnList", required = false) String sysConnList ) throws Exception {
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
    	@SuppressWarnings("unchecked")
    	HashMap<String, Object> connList = gson.fromJson(sysConnList, HashMap.class);
		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
    	int result = service.insert(map,list, connList);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.rule.dirInfo.RefreshAllJobCommand");
		agentUtilService.broadcast(command);
    	command = new CommonCommand("com.eactive.eai.agent.teleproperty.UpdatePropertyCommand",(String)map.get("prptyGroupName"));
		agentUtilService.broadcast(command);

    	HashMap<String, Object> resultMap = new HashMap<String,Object>();
    	resultMap.put("result", result);
    	ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		
    	return modelAndView;
		
	}	
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=UPDATE")
	public ModelAndView update(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData, @RequestParam(name = "sysConnList", required = false) String sysConnList ) throws Exception {

    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
    	@SuppressWarnings("unchecked")
    	HashMap<String, Object> connList = gson.fromJson(sysConnList, HashMap.class);
		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid);
		int result = service.update(map, list, connList);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.rule.dirInfo.RefreshAllJobCommand");
		agentUtilService.broadcast(command);
    	command = new CommonCommand("com.eactive.eai.agent.teleproperty.UpdatePropertyCommand",(String)map.get("prptyGroupName"));
		agentUtilService.broadcast(command);
		
		HashMap<String, Object> resultMap = new HashMap<String,Object>();
		resultMap.put("result", result);
    	ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
    	
		return modelAndView;
		
	}
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		service.delete(paramMap);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.rule.dirInfo.RefreshAllJobCommand");
		agentUtilService.broadcast(command);
		return null;
		
	}
	@SuppressWarnings("unchecked")
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=LIST_DELETE")
	public String deleteList(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map ) throws Exception {

		for (String bjobMsgDstcd : map.get("bjobMsgDstcdList").toString().split(",")) {
			HashMap<String, Object> paramDetail = new HashMap<String,Object>();
			paramDetail.put("bjobMsgDstcd", bjobMsgDstcd);
			HashMap<String, Object> messageProcDetail = service.selectDetail(paramDetail);
			HashMap<String, Object> detail = (HashMap<String, Object>)messageProcDetail.get("detail");
			String bjobBzwkDstcd = detail.get("BJOBBZWKDSTCD").toString();
			String bjobTranDstcdName = detail.get("BJOBTRANDSTCDNAME").toString();
			String prptyGroupName = bjobTranDstcdName.isEmpty() ? "TelegramInfo{" + bjobBzwkDstcd + "}" : "TelegramInfo{" + bjobBzwkDstcd + "_" + bjobTranDstcdName + "}";
			
			HashMap<String,Object> messageProcMap = new HashMap<String,Object>();
			messageProcMap.put("bjobMsgDstcd", bjobMsgDstcd);
			messageProcMap.put("prptyGroupName", prptyGroupName);
			service.delete(messageProcMap);
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.rule.dirInfo.RefreshAllJobCommand");
			agentUtilService.broadcast(command);
		}
		return null;
	}
		
	@SuppressWarnings("unchecked")
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initGroupCoCdCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		List<ComboVo> groupCoCd      = comboService.getFromCode("EAIGROUPCOCD");		
		List<Map<String, Object>> bjobBzwkDstcd  = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ02", "BJOBBZWKDSTCD", "BJOBBZWKNAME");		
		List<Map<String, Object>> sysCd          = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ11", "SYSCD", "SYSNAME");		
		List<Map<String, Object>> uapplCd        = ibatisComboService.selectListComboForTableWithCode("TSEAICM01", "TRIM(EAIBZWKDSTCD)", "BZWKDSTICNAME");
		List<ComboVo> useYn     = comboService.getFromCode("USE_YN");
		List<ComboVo> useYnType     = comboService.getFromCode("USE_YN_TYPE");
		List<Map<String, Object>> osidInstiDstcd  = statusService.selectOsidInstiDstcd("");
		List<Map<String, String>> sndScriptName  = new ArrayList<Map<String, String>>();
		
//		CommonCommand command = new CommonCommand("com.eactive.eai.agent.makeDir.GetScriptListCommand","");
//		Map<String, Object> returnMap = agentUtilService.broadcast(command);
//		Iterator<String> iter = returnMap.keySet().iterator();
//		String svrName = iter.next();
//
//		ArrayList<String> sndScriptNameList = new ArrayList<String>();
//		if (returnMap != null && returnMap.get(svrName) instanceof List) {
//			sndScriptNameList = (ArrayList<String>)returnMap.get(svrName);
//			for (String sndScriptNameItem : sndScriptNameList) {
//				HashMap<String, String> map = new HashMap<String, String>();
//				String item = sndScriptNameItem.replaceAll("\\\\", "/");
//				map.put( "CODE", item);
//				map.put( "NAME", item);
//				sndScriptName.add(map);
//			}
//		}

		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("bjobBzwkDstcd"	, bjobBzwkDstcd);
		resultMap.put("groupCoCd"		, groupCoCd);
		resultMap.put("sysCd"			, sysCd);
		resultMap.put("uapplCd"			, uapplCd);
		resultMap.put("sndScriptName"	, sndScriptName);
		resultMap.put("useYn"			, useYn);
		resultMap.put("useYnType"		, useYnType);
		resultMap.put("osidInstiDstcd"	, osidInstiDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;                
    }     

	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=LIST_PROP")
    public ModelAndView getProps( HttpServletRequest request,
            /*HttpServletResponse response, @RequestParam  String bjobBzwkDstcd) throws Exception {*/
		HttpServletResponse response, @RequestParam  String bjobBzwkDstcd, String bjobTranDstcdName) throws Exception {
	    	
		logger.debug("bjobBzwkDstcd--->" + bjobBzwkDstcd);
		logger.debug("bjobTranDstcdName--->" + bjobTranDstcdName);
		
		String propGroupName = "";
		if (bjobBzwkDstcd != null && bjobTranDstcdName != null) {
			propGroupName = bjobTranDstcdName.isEmpty() ? "TelegramInfo{" + bjobBzwkDstcd + "}" : "TelegramInfo{" + bjobBzwkDstcd + "_" + bjobTranDstcdName + "}";
		}
		HashMap<String, Object> map = service.getProps(bjobBzwkDstcd, propGroupName);		

		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
    }     
	
	@RequestMapping(value= "/bap/admin/work/messageProcMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
		HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {		
		
//		map.put("userid",com.eactive.eai.rms.common.login.SessionManager.getUserId(request));
//    	ModelAndView modelAndView = new ModelAndView("jsonView",service.mkInsertSqlForMsgProc(map));
		
		String sql = sqlService.bapMessageProcSql(map);
		
		Map<String, String> resultMap = new HashMap<>();
		resultMap.put("sql", sql);
		
		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/work/messageProcMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {

		return "/bap/admin/common/filedownload";
	}
}