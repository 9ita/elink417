package com.eactive.eai.rms.bap.manage.schedule.holiday;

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
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;

@Controller
public class BapHolidayController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapHolidayService")
	private BapHolidayService service;

	@Autowired
	private ComboService comboService;
	
    @Autowired
    private IbatisComboService ibatisComboService;

	@RequestMapping(value= "/bap/admin/schedule/holidayMan.view")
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
	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json", params = "cmd=LIST")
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

	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		String bJobMsgScheId = (String)paramMap.get("bJobMsgScheId");
		HashMap<String, Object> map = service.selectDetail(bJobMsgScheId);

		ModelAndView modelAndView = new ModelAndView("jsonView", map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> map) throws Exception {

		service.insert(map);
		String[] args = new String[3];
		args[0] = (String)map.get("holdyDstcd");
		args[1] = (String)map.get("holdyYmd");
		args[2] = (String)map.get("evntSchdrHoldyCtnt");
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.holiday.UpdateHolidayCommand", args);
		agentUtilService.broadcast(command);

		return null;
		
	}	
	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> map ) throws Exception {

		service.update(map);
		String[] args = new String[3];
		args[0] = (String)map.get("holdyDstcd");
		args[1] = (String)map.get("holdyYmd");
		args[2] = (String)map.get("evntSchdrHoldyCtnt");
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.holiday.UpdateHolidayCommand", args);
		agentUtilService.broadcast(command);

		return null;
		
	}
	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> map ) throws Exception {
		service.delete(map);
		String[] args = new String[3];
		args[0] = (String)map.get("holdyDstcd");
		args[1] = (String)map.get("holdyYmd");
		args[2] = (String)map.get("evntSchdrHoldyCtnt");
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.holiday.RemoveHolidayCommand", args);
		agentUtilService.broadcast(command);
		return null;
		
	}

	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initGroupCoCdCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		List<ComboVo> groupCoCd     = comboService.getFromCode("EAIGROUPCOCD");
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("groupCoCd"         , groupCoCd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     

	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=LIST_BJOB_BZWK_COMBO")
    public ModelAndView initBjobBzwkDstcdCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
		List<Map<String, Object>> bjobBzwkDstcd     = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ02", "BJOBBZWKDSTCD", "BJOBBZWKNAME");		
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bjobBzwkDstcd"         , bjobBzwkDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     
	
	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=LIST_ORGAN_FILE")
    public ModelAndView initOrganFileCombo( HttpServletRequest request,
            HttpServletResponse response, @RequestParam(name = "bjobBzwkDstcd", required = false) String bjobBzwkDstcd) throws Exception {
    	
		List<Map<String, Object>> bjobMsgDstcd     = service.selectBjobMsgDstcd(bjobBzwkDstcd);
		List<Map<String, Object>> osidInstiDstcd   = service.selectOsidInstiDstcd(bjobBzwkDstcd);
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bjobMsgDstcd"         , bjobMsgDstcd);
		resultMap.put("osidInstiDstcd"       , osidInstiDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }

	@RequestMapping(value= "/bap/admin/schedule/holidayMan.json",params = "cmd=LIST_SEND_RECV")
    public ModelAndView initSendRecvCombo( HttpServletRequest request,
            HttpServletResponse response, @RequestParam(name = "bjobMsgDstcd", required = false) String bjobMsgDstcd) throws Exception {
    	
		List<Map<String, Object>> bjobPtrnDstcd     = service.selectBjobPtrnDstcd(bjobMsgDstcd);
        
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("bjobPtrnDstcd"         , bjobPtrnDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }
}