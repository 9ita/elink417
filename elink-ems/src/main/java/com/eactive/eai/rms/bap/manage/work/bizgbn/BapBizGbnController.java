package com.eactive.eai.rms.bap.manage.work.bizgbn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.google.gson.Gson;

@Controller
public class BapBizGbnController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapBizGbnService")
	private BapBizGbnService service;

	@Autowired
	private ComboService comboService;
	
    @Autowired
    private IbatisComboService ibatisComboService;

	@RequestMapping(value= "/bap/admin/work/bizGbnMan.view")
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
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json", params = "cmd=LIST")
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

	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "bjobBzwkDstcd", required = false) String bjobBzwkDstcd) throws Exception {
		
		HashMap<String, Object> map = service.selectDetail(bjobBzwkDstcd);

		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData ) throws Exception {
    	Gson gson = new Gson();


    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
    	service.insert(map,list);
		
    	if ( ((String)map.get("thisMsgUseYn")).equals("1")){
    		String[] arg = new String[2];
    		arg[0] = (String)map.get("bjobBzwkDstcd");
    		arg[1] = (String)map.get("bjobBzwkName");
    		CommonCommand command = new CommonCommand("com.eactive.eai.agent.makeDir.MakeDirProcessCommand",arg);
    		agentUtilService.broadcast(command);
    	}

		return null;
	}	
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> map, @RequestParam(name = "gridData", required = false) String gridData ) throws Exception {


    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
		String userid = com.eactive.eai.rms.common.login.SessionManager.getUserId(request);
		map.put("userid", userid );
		service.update(map, list);

      // 업무구분코드 명 기준으로 폴더 생성, 업무구분코드는 생성 후 변경이 불가능한 컬럼으로 해당 기능은 사용하지 않음 23.11.02 김기영
//      if ( ((String)map.get("thisMsgUseYn")).equals("1")){
//          String[] arg = new String[4];
//          arg[0] = (String)map.get("oldBjobBzwkName");
//          arg[1] = (String)map.get("bjobBzwkDstcd");
//          arg[2] = (String)map.get("bjobBzwkName");
//          arg[3] = (String)map.get("bjobBzwkDstcd");
//          CommonCommand command = new CommonCommand("com.eactive.eai.agent.makeDir.RenameDirProcessCommand",arg);
//          agentUtilService.broadcast(command);
//       }

		return null;
	}
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> map ) throws Exception {
		
		service.delete(map);

		if ( ((String)map.get("thisMsgUseYn")).equals("1")){
    		String[] arg = new String[2];
    		arg[0] = (String)map.get("bjobBzwkDstcd");
    		arg[1] = (String)map.get("bjobBzwkName");
    		CommonCommand command = new CommonCommand("com.eactive.eai.agent.makeDir.RemoveDirProcessCommand",arg);
    		agentUtilService.broadcast(command);
    	}

		return null;
	}

	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initGroupCoCdCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		List<ComboVo> groupCoCd     = comboService.getFromCode("EAIGROUPCOCD");		
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("groupCoCd"         , groupCoCd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);	
		
		return modelAndView;            
    }     

	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json", params = "cmd=LIST_SESSION")
	public String putInSession(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		HttpSession session = request.getSession();
		String searchBjobBzwkName = (String)paramMap.get("searchbjobBzwkName");
		if (searchBjobBzwkName != null) {
			session.setAttribute("searchBjobBzwkName", searchBjobBzwkName);
		}
		
		return null;
	}
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=LIST_BJOB_BZWK_COMBO")
    public ModelAndView initBjobBzwkDstcdCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		List<Map<String, Object>> bjobBzwkDstcd     = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ02", "BJOBBZWKDSTCD", "BJOBBZWKNAME");		
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bjobBzwkDstcd"         , bjobBzwkDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=LIST_PROP")
    public ModelAndView selectProp( HttpServletRequest request,
            HttpServletResponse response, @RequestParam(name = "bjobBzwkDstcd", required = false) String bjobBzwkDstcd) throws Exception {
    	
		HashMap<String, Object> map = service.selectProp(bjobBzwkDstcd);

		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;            
    } 
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
		HttpServletResponse response,@RequestParam HashMap<String,Object> map) throws Exception {		

		String bjobBzwkDstcd = map.get("bjobBzwkDstcd").toString();
		HashMap<String, Object> bizGbnDetail = service.selectDetail(bjobBzwkDstcd);
		bizGbnDetail.put("userid",com.eactive.eai.rms.common.login.SessionManager.getUserId(request));
		bizGbnDetail.putAll(map);
		
    	ModelAndView modelAndView = new ModelAndView("jsonView",service.mkInsertSqlForBizGbn(bizGbnDetail));	
		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/admin/work/bizGbnMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {
		
		return "/bap/admin/common/filedownload";
	}
}