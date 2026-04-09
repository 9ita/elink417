package com.eactive.eai.rms.bat.manage.rule.batchSystemInfo;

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

import com.eactive.eai.rms.bat.manage.comm.property.BatPropertyDao;
import com.eactive.eai.rms.common.acl.user.BizDao;
import com.eactive.eai.rms.common.base.BatBaseAnnotationController;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.google.gson.Gson;

@Controller
public class BatSystemInfoController extends BatBaseAnnotationController  {

	@Autowired
	@Qualifier("batSystemInfoService")
	private BatSystemInfoService service;
	
	@Autowired
	@Qualifier("bizDao")
	private BizDao bizDao;
	
	@Autowired
	@Qualifier("batPropertyDao")
	private BatPropertyDao bzSysDao;
	
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.view")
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
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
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

    @RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
    	
		String userId = SessionManager.getUserId(request);
		HashMap<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("userId", userId);
		paramMap.put("prptyGroupId", "BzSystem");

		List<Map<String, Object>> listBiz   = bzSysDao.propertyDetail(paramMap);		
        
        Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bizList"         , listBiz);
		
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }   

	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response,@RequestParam(name = "envRdvs", required = false) String envRdvs, @RequestParam(name = "systemCd", required = false) String systemCd, @RequestParam(name = "batchType", required = false) String batchType, @RequestParam(name = "useYN", required = false) String useYN) throws Exception {
		if(useYN.equals("사용") == true) {
			useYN = "1";
		} else {
			useYN = "0";
		}
		
		HashMap<String, Object> map = service.selectDetail(envRdvs, systemCd, batchType, useYN);

		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=INSERT")
	public ModelAndView insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {
		
		String userid = SessionManager.getUserId(request);
		map.put("userid", userid);
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
    	service.insert(map,list);

		
		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
				
		return modelAndView;
	}	
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData) throws Exception {
		String userid = SessionManager.getUserId(request);
		map.put("userid", userid);
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
		
		service.update(map, list);
		
		return null;
	}
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map ) throws Exception {
		service.delete(map);
		return null;
	}	
	@SuppressWarnings("unchecked")
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=LIST_DELETE")
	public String deleteList(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map, @RequestParam(name = "delList", required = false) String delList) throws Exception {
		Gson gson = new Gson();
		HashMap<String,Object>[] delArr =  gson.fromJson(delList, HashMap[].class);
		for(HashMap<String, Object> delO : delArr) {
			String useyn = (String)delO.get("USEYN");
			if(useyn.equals("사용") == true) {
				delO.put("USEYN", "1");
			} else {
				delO.put("USEYN", "0");
			}
			service.delete(delO);
		}
		return null;
	}

	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {

    	//ModelAndView modelAndView = new ModelAndView("jsonView",service.mkInserSqlForSched(map));	
		
		return null;
	}
	@RequestMapping(value= "/bat/admin/batchSystemInfo/batchSystemInfoMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {
		
		return "/bat/admin/common/filedownload";
	}
}