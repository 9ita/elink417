package com.eactive.eai.rms.bap.manage.work.kikwan;

import java.util.HashMap;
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
public class BapKikwanController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapKikwanService")
	private BapKikwanService service;

	@RequestMapping(value= "/bap/admin/work/kikwanMan.view")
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
	@RequestMapping(value= "/bap/admin/work/kikwanMan.json", params = "cmd=LIST")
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

	@RequestMapping(value= "/bap/admin/work/kikwanMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "kikwanCd", required = false) String kikwanCd) throws Exception {

		HashMap<String, Object> map = new HashMap<String, Object>();
		if (kikwanCd != null) {
			map = service.selectDetail(kikwanCd);
		}
		
		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/work/kikwanMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map ) throws Exception {

		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
    	service.insert(map);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.kikwaninfo.UpdateKikwaninfoCommand",(String)map.get("kikwanCd"));
		agentUtilService.broadcast(command);
		return null;
		
	}	
	@RequestMapping(value= "/bap/admin/work/kikwanMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {

		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		paramMap.put("userid", userid );
		service.update(paramMap);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.kikwaninfo.UpdateKikwaninfoCommand",(String)paramMap.get("kikwanCd"));
		agentUtilService.broadcast(command);
		return null;
		
	}
	@RequestMapping(value= "/bap/admin/work/kikwanMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap ) throws Exception {
		service.delete(paramMap);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.kikwaninfo.RemoveKikwaninfoCommand",(String)paramMap.get("kikwanCd"));
		agentUtilService.broadcast(command);
		return null;
		
	}
}