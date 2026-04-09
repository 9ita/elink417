package com.eactive.eai.rms.bap.manage.message.classinfo;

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

import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class BapClassInfoController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapClassInfoService")
	private BapClassInfoService service;
	
	@RequestMapping(value= "/bap/admin/message/classInfoMan.view")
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
	@RequestMapping(value= "/bap/admin/message/classInfoMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam HashMap<String, Object> paramMap) throws Exception {

		HashMap<String, Object> map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
	}

	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "key", required = false) String key) throws Exception {
		// key = TelgmClsName
		HashMap<String, Object> map = service.selectDetail(key);
		
		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}

	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map ) throws Exception {
    	
		// 클래스명 공백 제거
		map.replace("telgmClsName",map.get("telgmClsName").toString().trim());
		
		service.insert(map);
    	return null;
	}	
	
	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		
		service.update(paramMap);
		
/*		List<Map<String, Object>> list = service.getMsgGroupDstcd(paramMap);
    	if(list != null && list.size() > 1) {
        	for (int i = 0; i < list.size(); i++) {
        		Map<String, Object> hm = list.get(i);
        		CommonCommand command = new CommonCommand("com.eactive.eai.agent.telegram.UpdateTelegramCommand",hm.get("MSGGROUPDSTCD"));
        		agentUtilService.broadcast(command);
        	}
    	}*/

		return null;
	}
	
	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		
		service.delete(paramMap);
		
		//List<Map<String, Object>> list = service.getMsgGroupDstcd(paramMap);
/*    	if(list != null && list.size() > 1) {
        	for (int i = 0; i < list.size(); i++) {
        		Map<String, Object> hm = list.get(i);
        		CommonCommand command = new CommonCommand("com.eactive.eai.agent.telegram.UpdateTelegramCommand",hm.get("MSGGROUPDSTCD"));
        		agentUtilService.broadcast(command);
        	}
    	}*/

		return null;
	}
	
	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=LIST_DELETE")
	public String deleteList(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		for (String telgmClsName : paramMap.get("telgmClsNameList").toString().split(",")) {
			HashMap<String, Object> paramDetail = new HashMap<String,Object>();
			paramDetail.put("telgmClsName", telgmClsName);			
			service.delete(paramDetail);
		}
		
		return null;
	}	
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value= "/bap/admin/message/classInfoMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
		HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {		
		
		List<Map<String, Object>> telgmClsList = new ArrayList<Map<String, Object>>();
		for (String searchTelgmClsName : map.get("searchTelgmClsNameList").toString().split(",")) {
			HashMap<String, Object> telgmCls = service.selectDetail(searchTelgmClsName);
			telgmClsList.add((Map<String, Object>)telgmCls.get("list"));
		}
		
		HashMap<String,Object> telgmClsInfo = new HashMap<String,Object>();
		telgmClsInfo.put("list", telgmClsList);
		telgmClsInfo.put("fileName", map.get("fileName"));
		telgmClsInfo.put("svrType", map.get("svrType"));
		
    	ModelAndView modelAndView = new ModelAndView("jsonView",service.mkInserSqlForClassInfo(telgmClsInfo));	
		
		return modelAndView;
	}	
	
	@RequestMapping(value= "/bap/admin/message/classInfoMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {
		
		return "/bap/admin/common/filedownload";
	}
}