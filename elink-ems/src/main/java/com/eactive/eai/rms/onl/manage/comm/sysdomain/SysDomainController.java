package com.eactive.eai.rms.onl.manage.comm.sysdomain;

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

import com.eactive.eai.rms.common.base.OnlBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

/**
 * <pre>
 *     1. 기능 : 에러코드 관리 화면의 컨트롤러
 * </pre>
 *
 * @author : 
 * @version : $Revision: 1.24 $
 * @since : rms 1.0
 */

@Controller
public class SysDomainController extends OnlBaseAnnotationController  {

	@Autowired
	@Qualifier("sysDomainService")
	private SysDomainService service; 
	
	
	@RequestMapping(value= "/onl/admin/common/sysDomainMan.view")
	private String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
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
	@RequestMapping(value= "/onl/admin/common/sysDomainMan.json", params = "cmd=LIST")
	private ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo ,@RequestParam(name = "searchSysDomnName", required = false) String searchSysDomnName, @RequestParam(name = "searchSysDomnDesc", required = false) String searchSysDomnDesc) throws Exception {
		
		HashMap map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), searchSysDomnName, searchSysDomnDesc);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map resultMap = new HashMap();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/onl/admin/common/sysDomainMan.json",params = "cmd=DETAIL")
	private ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response,@RequestParam(name = "sysDomnName", required = false) String sysDomnName) throws Exception {
		
		HashMap map = service.selectDetail(sysDomnName);

		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/onl/admin/common/sysDomainMan.json",params = "cmd=INSERT")
	private String insert(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map  ) throws Exception {
	
		service.insert(map);
		return null;
		
	}	
	@RequestMapping(value= "/onl/admin/common/sysDomainMan.json",params = "cmd=UPDATE")
	private String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map  ) throws Exception {
		
		service.update(map);
		return null;
		
	}
	@RequestMapping(value= "/onl/admin/common/sysDomainMan.json",params = "cmd=DELETE")
	private String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "sysDomnName", required = false) String sysDomnName ) throws Exception {
		HashMap paramMap = new HashMap();
		paramMap.put("sysDomnName", sysDomnName);		
		service.delete(paramMap);
		return null;
		
	}	


}