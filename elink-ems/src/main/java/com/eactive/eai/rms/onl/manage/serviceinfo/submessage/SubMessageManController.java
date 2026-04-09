package com.eactive.eai.rms.onl.manage.serviceinfo.submessage;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.common.vo.SimpleResponse;
import com.eactive.eai.rms.onl.manage.serviceinfo.subdefault.SubExtendedColumnDefinitionUI;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;

@Controller
public class SubMessageManController extends BaseController {

	private SubMessageService subMessageService;

	@Autowired
	public SubMessageManController(SubMessageService service) {
		this.subMessageService = service;
	}

	@GetMapping(value = "/onl/admin/service/subMessageMan.view")
	public String viewList() {
		return "/onl/admin/service/subMessageMan";
	}

	@GetMapping(value = "/onl/admin/service/subMessageMan.view", params = "cmd=DETAIL")
	public String viewDetail() {
		return "/onl/admin/service/subMessageManDetail";
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<SubMessageUI>> selectList(Pageable pageable, @RequestParam(name = "searchBzwkSvcKeyName", required = false) String searchBzwkSvcKeyName, @RequestParam(name = "searchConvertedIfId", required = false) String searchConvertedIfId) {
		Page<SubMessageUI> page = subMessageService.selectList(pageable, searchBzwkSvcKeyName, searchConvertedIfId);
		return ResponseEntity.ok(new GridResponse<>(page));
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=DETAIL")
	public ResponseEntity<SubMessageUI> selectDetail(@RequestParam(name = "bzwkSvcKeyName", required = false) String bzwkSvcKeyName) {
		SubMessageUI subMessageUI = subMessageService.selectDetail(bzwkSvcKeyName);
		List<SubExtendedColumnDefinitionUI> keyList = subMessageService.selectDetailForKey();
		subMessageUI.setSubExtendedColumnDefinitionUIs(keyList);
		return ResponseEntity.ok(subMessageUI);
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=INSERT")
	public ResponseEntity<Void> insert(@RequestParam Map<String, Object> map, SubMessageUI subMessageUI) {
		subMessageService.insert(map, subMessageUI);

		// 메모리 정보 Reload
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.ReloadSubMessageCommand", subMessageUI.getBzwkSvcKeyName());
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok().build();

	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=UPDATE")
	public ResponseEntity<Void> update(@RequestParam Map<String, Object> map, SubMessageUI subMessageUI) {

		map.put("modfimgtstusdstcd", "1");
		map.put("eailastamndyms", DatetimeUtil.getCurrentTimeMillis());

		subMessageService.update(map, subMessageUI);

		// 메모리 정보 Reload
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.ReloadSubMessageCommand", map.get("bzwkSvcKeyName"));
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok().build();

	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=DELETE")
	public ResponseEntity<Void> delete(@RequestParam(name = "bzwkSvcKeyName", required = false) String bzwkSvcKeyName) {

		subMessageService.delete(bzwkSvcKeyName);

		// 메모리 정보 Reload(삭제 후)
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.RemoveSubMessageCommand", bzwkSvcKeyName);
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=LIST_COMBO")
	public ResponseEntity<Map<String, List<ComboVo>>> selectCombo(HttpServletRequest request,
			HttpServletResponse response) {
		Map<String, List<ComboVo>> map = subMessageService.selectCombo();
		return ResponseEntity.ok(map);
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=LIST_DETAIL_COMBO")
	public ResponseEntity<Map<String, List<ComboVo>>> selectDetailCombo(HttpServletRequest request,
			HttpServletResponse response) {
		Map<String, List<ComboVo>> map = subMessageService.selectDetailCombo();
		return ResponseEntity.ok(map);
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=CLONE")
	public String clone(HttpServletRequest request, HttpServletResponse response, @RequestParam Map<String, Object> map,
			@RequestParam(name = "bzwkSvcKeyNameClone", required = false) String bzwkSvcKeyNameClone) throws Exception {
		subMessageService.clone(map, bzwkSvcKeyNameClone);

		// 메모리 정보 Reload
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.ReloadSubMessageCommand", bzwkSvcKeyNameClone);
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return null;
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=INITIALIZES")
	public ResponseEntity<SimpleResponse> initializes() {

		// 메모리 정보 Reload
		String message;
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.ReloadSubMessageCommand", "ALL");
			message = CommonUtil.getMapString(agentUtilService.broadcast(command), true);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok(SimpleResponse.of(message));
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=INITIALIZE")
	public ResponseEntity<SimpleResponse> initialize(@RequestParam(name = "bzwkSvcKeyName", required = false) String bzwkSvcKeyName) {

		// 메모리 정보 Reload
		String message;
		try {
			CommonCommand command = new CommonCommand("com.ext.eai.agent.submessage.ReloadSubMessageCommand", bzwkSvcKeyName);
			message = CommonUtil.getMapString(agentUtilService.broadcast(command), true);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok(SimpleResponse.of(message));
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(@RequestParam(name = "bzwkSvcKeyName", required = false) String bzwkSvcKeyName, @RequestParam(name = "convertedIfId", required = false) String convertedIfId) {
		HashMap<String, Object> resultMap = new HashMap<>();
		List<Map<String, Object>> list = subMessageService.selectListToExcel(bzwkSvcKeyName, convertedIfId);

		resultMap.put("datas", list);
		return new ModelAndView("excelView", resultMap);
	}

	@PostMapping(value = "/onl/admin/service/subMessageMan.json", params = "cmd=LIST_COLUMN")
	public ModelAndView selectColumnList() {

		Map<String, Object> map = new HashMap<>();
		List list = subMessageService.selectColumnList();
		map.put("list", list);
		ModelAndView modelAndView = new ModelAndView("jsonView", map);
		return modelAndView;
	}
}
