package com.eactive.eai.rms.bap.manage.comm.code;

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
import com.eactive.eai.rms.bat.manage.comm.code.BatCodeService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class ComErrMessageManController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapCodeService")
	private BapCodeService bapCodeService;
	
	@Autowired
	@Qualifier("batCodeService")
	private BatCodeService batCodeService;
	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.view")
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
	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo ,@RequestParam(name = "searchMsg", required = false) String searchMsg, @RequestParam(name = "searchDesc", required = false) String searchDesc, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(searchMsg != null && searchDesc != null && searchSvrDstcd != null && "BAT".equals(searchSvrDstcd)){
			map = batCodeService.selectList( pageVo.getStartNum(), pageVo.getEndNum(), searchMsg, searchDesc);
		}else if (searchMsg != null && searchDesc != null){
			map = bapCodeService.selectList( pageVo.getStartNum(), pageVo.getEndNum(), searchMsg, searchDesc);
		}
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "msg", required = false) String msg, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			map = batCodeService.selectDetail(msg);
		}else{
			map = bapCodeService.selectDetail(msg);
		}

		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			paramMap.put("msgId", paramMap.get("msg"));
			batCodeService.insert(paramMap);
		}else{
			bapCodeService.insert(paramMap);
		}
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.code.UpdateCodeMessageCommand",(String)paramMap.get("msg"));
		agentUtilService.broadcast(command);
		return null;
		
	}	
	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			paramMap.put("msgId", paramMap.get("msg"));
			batCodeService.update(paramMap);
		}else{
			bapCodeService.update(paramMap);
		}
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.code.UpdateCodeMessageCommand",(String)paramMap.get("msg"));
		agentUtilService.broadcast(command);

		return null;
		
	}
	@RequestMapping(value= "/bap/admin/common/comErrMessageMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			paramMap.put("msgId", paramMap.get("msg"));
			batCodeService.delete(paramMap);
		}else{
			bapCodeService.delete(paramMap);
		}
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.code.RemoveCodeMessageCommand",(String)paramMap.get("msg"));
		agentUtilService.broadcast(command);
		return null;
		
	}	
}