package com.eactive.eai.rms.bap.manage.message.messageitem;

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
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class BapMessageItemController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapMessageItemService")
	private BapMessageItemService service;
	
	@RequestMapping(value= "/bap/admin/message/messageItemMan.view")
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
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json", params = "cmd=LIST")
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

	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "MsgItemDsticName", required = false) String MsgItemDsticName) throws Exception {

		HashMap<String, Object> map = service.selectDetail(MsgItemDsticName);
		
		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map ) throws Exception {

		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
		
		service.insert(map);
    	return null;
		
	}
	
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {

		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		paramMap.put("userid", userid );
		
		service.update(paramMap);
		
		List<Map<String, Object>> list = service.getMsgGroupDstcd(paramMap);
    	if(list != null && list.size() > 0) {
        	for (int i = 0; i < list.size(); i++) {
        		Map<String, Object> hm = list.get(i);
        		CommonCommand command = new CommonCommand("com.eactive.eai.agent.telegram.UpdateTelegramCommand",hm.get("MSGGROUPDSTCD"));
        		agentUtilService.broadcast(command);
        	}
    	}

		return null;
		
	}
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		
		service.delete(paramMap);
		List<Map<String, Object>> list = service.getMsgGroupDstcd(paramMap);
    	if(list != null && list.size() > 1) {
        	for (int i = 0; i < list.size(); i++) {
        		Map<String, Object> hm = list.get(i);
        		CommonCommand command = new CommonCommand("com.eactive.eai.agent.telegram.UpdateTelegramCommand",hm.get("MSGGROUPDSTCD"));
        		agentUtilService.broadcast(command);
        	}
    	}

		return null;
		
	}
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=LIST_DELETE")
	public String deleteList(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		for (String msgItemDsticName : paramMap.get("msgItemDsticNameList").toString().split(",")) {
			HashMap<String, Object> paramDetail = new HashMap<String,Object>();
			paramDetail.put("msgItemDsticName", msgItemDsticName);			
			service.delete(paramDetail);
		}
		return null;
		
	}	
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=CLONE")
	public ModelAndView clone(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map ) throws Exception {
		
		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
		
		service.insert(map);
		
		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
		
	}	
	@SuppressWarnings("unchecked")
	@RequestMapping(value= "/bap/admin/message/messageItemMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
		HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {		

		List<Map<String, Object>> msgItemList = new ArrayList<Map<String, Object>>();
		for (String msgItemDsticName : map.get("msgItemDsticNameList").toString().split(",")) {
			HashMap<String, Object> msgItem = service.selectDetail(msgItemDsticName);
			msgItemList.add((Map<String, Object>)msgItem.get("list"));
		}
		
		HashMap<String,Object> messageItem = new HashMap<String,Object>();
		messageItem.put("list", msgItemList);
		messageItem.put("userid",com.eactive.eai.rms.common.login.SessionManager.getUserId(request));
		messageItem.put("fileName", map.get("fileName"));
		messageItem.put("svrType", map.get("svrType"));

    	ModelAndView modelAndView = new ModelAndView("jsonView",service.mkInserSqlForMsgItem(messageItem));	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/message/messageItemMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {
		
		return "/bap/admin/common/filedownload";
	}
}