package com.eactive.eai.rms.bap.manage.comm.lifecycle;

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

import com.eactive.eai.rms.bat.manage.comm.lifecycle.BatLifecycleService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class ComLifecycleController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("BapLifecycleService")
	private BapLifecycleService bapService;

	@Autowired
	@Qualifier("BatLifecycleService")
	private BatLifecycleService batService;	
	
	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.view")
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
	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			map = batService.selectList( pageVo.getStartNum(), pageVo.getEndNum());
		}else{
			map = bapService.selectList( pageVo.getStartNum(), pageVo.getEndNum());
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

	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> paramMap, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			map = batService.selectDetail(paramMap);
		}else{
			map = bapService.selectDetail(paramMap);
		}

		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map  , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			batService.insert(map);
		}else{
			bapService.insert(map);
		}
		
		return null;
		
	}	
	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			batService.update(map);
		}else{
			bapService.update(map);
		}
		return null;
		
	}
	@RequestMapping(value= "/bap/admin/common/comLifecycleMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			batService.delete(map);
		}else{
			bapService.delete(map);
		}
		
		return null;
		
	}	
}