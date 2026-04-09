package com.eactive.eai.rms.bat.monitoring.eimsrcvlog;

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

import com.eactive.eai.rms.common.base.BatBaseAnnotationController;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class EimsRcvLogMonitorController extends BatBaseAnnotationController  {

	@Autowired
	@Qualifier("eimsRcvLogMonitorService")
	private EimsRcvLogMonitorService service;
	
	@RequestMapping(value= "/bat/transaction/eimsrcvlog/eimsRcvLog.view")
	public String viewListBatch(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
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
	@RequestMapping(value= "/bat/transaction/eimsrcvlog/eimsRcvLog.json", params = "cmd=LIST")
	public ModelAndView selectListBatch(HttpServletRequest request,
			JsonPageVo pageVo ,@RequestParam HashMap<String,Object> paramap) throws Exception {
		
		String userid = SessionManager.getUserId(request);
		paramap.put("loginEmpno", userid);
		
		HashMap<String, Object> map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}
	
	@RequestMapping(value= "/bat/transaction/eimsrcvlog/eimsRcvLog.json" , params = "cmd=DETAIL")
	public ModelAndView selectDetailRegData(HttpServletRequest request, 
			HttpServletResponse response, @RequestParam(name = "sn", required = false) String sn, @RequestParam(name = "regDate", required = false) String regDate) throws Exception {
		HashMap<String, Object> map = service.selectLogDetail(sn, regDate);
		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		return modelAndView;
	}
	
	@RequestMapping(value= "/bat/transaction/eimsrcvlog/eimsRcvLogDetail.view")
	public String selectDetailViewBat(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "DETAIL".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}	
	
}