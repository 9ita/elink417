package com.eactive.eai.rms.onl.manage.inflow.inflow;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.base.OnlBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.vo.GridResponse;

@Controller
public class InflowInterfaceControlManController extends OnlBaseAnnotationController {

	@Autowired
	private InflowControlManService service;

	@Autowired
	private ComboService comboService;

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.view")
	public String viewList() {
		return "/onl/admin/inflow/inflowInterfaceControlMan";
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.view", params = "cmd=DETAIL")
	public String viewDetail() {
		return "/onl/admin/inflow/inflowInterfaceControlManDetail";
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<InflowControlManUI>> selectList(HttpServletRequest request, Pageable pageVo,
			@RequestParam(name = "searchName", required = false) String searchName) {
		Page<InflowControlManUI> uiPage = service.selectInterfaceList(pageVo, searchName);
		return ResponseEntity.ok(new GridResponse<>(uiPage));
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.json", params = "cmd=DETAIL")
	public ResponseEntity<InflowControlManUI> selectDetail(HttpServletRequest request, HttpServletResponse response,
			@RequestParam(name = "name", required = false) String name) {
		InflowControlManUI ui = service.selectInterfaceDetail(name);
		return ResponseEntity.ok(ui);
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.json", params = "cmd=UPDATE")
	public String save(HttpServletRequest request, HttpServletResponse response, InflowControlManUI ui)
			throws Exception {
		service.mergeInterface(ui);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.inflow.ReloadInflowInterfaceControlCommand",
				ui.getName());
		agentUtilService.broadcast(command);
		return null;
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.json", params = "cmd=DELETE")
	public String delete(HttpServletRequest request, HttpServletResponse response, @RequestParam(name = "name", required = false) String name) throws Exception {
		service.deleteInterface(name);
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.inflow.RemoveInflowInterfaceControlCommand",
				name);
		agentUtilService.broadcast(command);
		return null;
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowInterfaceControlMan.json", params = "cmd=LIST_INIT_COMBO")
	public ModelAndView initCombo(HttpServletRequest request, HttpServletResponse response) {
		List<ComboVo> useYnRows = comboService.getFromCode("USE_YN");
		List<ComboVo> timeUnitRows = comboService.getFromCode("INFLOW_CTRL_TIME_UNIT");
		Map<String, List<ComboVo>> resultMap = new HashMap<>();
		resultMap.put("useYnRows", useYnRows);
		resultMap.put("timeUnitRows", timeUnitRows);
		return new ModelAndView("jsonView", resultMap);
	}

}