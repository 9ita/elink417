package com.eactive.eai.rms.bat.manage.rule.interfaceFile;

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

import com.eactive.eai.rms.common.acl.user.BizDao;
import com.eactive.eai.rms.common.base.BatBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class BatInterfaceFileController extends BatBaseAnnotationController  {

	@Autowired
	@Qualifier("batInterfaceFileService")
	private BatInterfaceFileService service;
	
	@Autowired
	@Qualifier("bizDao")
	private BizDao bizDao;
	
	@Autowired
    private ComboService comboService;
	
	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.view")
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
	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json", params = "cmd=LIST")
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

    @RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
		
		// 전송주기
		List<ComboVo> listTransFreq = comboService.getFromCode("TRANS_FREQ");
        
        Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("transFreqList"	, listTransFreq);
		
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }
    
    @RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=DETAIL_INIT_COMBO")
    public ModelAndView initComboDetail( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		String userId = SessionManager.getUserId(request);
		HashMap<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("userId", userId);

		// 업무구분
		List<HashMap<String, Object>> listBiz = bizDao.selectUserBizCodes(paramMap);
		// 인터페이스ID
		List<HashMap<String, Object>> listIntf = service.selectDetailCombo(paramMap);
		// 전송주기
		List<ComboVo> listTransFreq = comboService.getFromCode("TRANS_FREQ");
		
        
        Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("intfList"		, listIntf);
		resultMap.put("bizList"			, listBiz);
		resultMap.put("transFreqList"	, listTransFreq);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }

	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "intfId", required = false) String intfId, @RequestParam(name = "fileNamePtrn", required = false) String fileNamePtrn) throws Exception {
		
		HashMap<String, Object> map = service.selectDetail(intfId, fileNamePtrn);
		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=INSERT")
	public ModelAndView insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {

		service.insert(map);
		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
				
		return modelAndView;

	}	
	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {

		service.update(map);
		return null;
		
	}
	@RequestMapping(value= "/bat/admin/interface/interfaceFileMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map ) throws Exception {
		
		service.delete(map);
		return null;
	}	
}