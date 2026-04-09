package com.eactive.eai.rms.onl.manage.adapter.messagekey;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.base.OnlBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.common.vo.SimpleResponse;

import lombok.NonNull;

@Controller
public class MessageKeyController extends OnlBaseAnnotationController {

	private MessageKeyManService messageKeyManService;

	private ComboService comboService;

	@Autowired
	public MessageKeyController(@NonNull MessageKeyManService messageKeyManService,
			@NonNull ComboService comboService) {
		this.messageKeyManService = messageKeyManService;
		this.comboService = comboService;
	}

	@GetMapping(value = "/onl/admin/adapter/messageKeyMan.view")
	public String viewList() {
		return "/onl/admin/adapter/messageKeyMan";
	}

	@GetMapping(value = "/onl/admin/adapter/messageKeyMan.view", params = "cmd=DETAIL")
	public String viewDetail() {
		return "/onl/admin/adapter/messageKeyManDetail";
	}

	@GetMapping(value = "/onl/admin/adapter/messageKeyMan.view", params = "cmd=NEW")
	public String viewNew() {
		return "/onl/admin/adapter/messageKeyManNew";
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=LIST_GROUP")
	public ResponseEntity<GridResponse<MessageKeyUI>> selectListNew(@SortDefault("id") Pageable pageable,
			@RequestParam(name = "searchAdptrBzwkGroupName", required = false) String searchAdptrBzwkGroupName, @RequestParam(name = "searchIoDstcd", required = false) String searchIoDstcd) {

		Page<MessageKeyUI> page = messageKeyManService.selectListByGroup(pageable, searchAdptrBzwkGroupName, searchIoDstcd);
		return ResponseEntity.ok(new GridResponse<>(page));

	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=DETAIL")
	public ResponseEntity<GridResponse<MessageKeyUI>> selectDetail(@RequestParam(name = "adptrBzwkGroupName", required = false) String adptrBzwkGroupName, @RequestParam(name = "msgDstcd", required = false) String msgDstcd,
			@RequestParam(name = "ioDstcd", required = false) String ioDstcd, @RequestParam(name = "groupInorNo", required = false) Integer groupInorNo) {

		List<MessageKeyUI> list = messageKeyManService.selectDetail(adptrBzwkGroupName, msgDstcd, ioDstcd, groupInorNo);
		return ResponseEntity.ok(new GridResponse<>(list));
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=DELETE")
	public ResponseEntity<Void> delete(MessageKeyUI messageKeyUI) {
		long cnt = messageKeyManService.delete(messageKeyUI);
		String key = messageKeyUI.getAdptrBzwkGroupName() + "," + messageKeyUI.getIoDstcd();

		if (cnt == 0) {
			try {
				CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.RemoveMessageKeyCommand", key);
				agentUtilService.broadcast(command);
			} catch (Exception e) {
				throw new EMSRuntimeException(e);
			}
		} else if (cnt > 0) {
			try {
				CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyCommand", key);
				agentUtilService.broadcast(command);
			} catch (Exception e) {
				throw new EMSRuntimeException(e);
			}
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=INSERT")
	public ResponseEntity<Void> insert(MessageKeyUI messageKeyUI) {
		messageKeyManService.insert(messageKeyUI);
		String key = messageKeyUI.getAdptrBzwkGroupName() + "," + messageKeyUI.getIoDstcd();
		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyCommand", key);
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=UPDATE")
	public ResponseEntity<Void> update(MessageKeyUI messageKeyUI) {

		messageKeyManService.update(messageKeyUI);
		String key = messageKeyUI.getAdptrBzwkGroupName() + "," + messageKeyUI.getIoDstcd();

		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyCommand", key);
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=LIST_INIT_COMBO")
	public ResponseEntity<Map<String, Object>> initCombo(HttpServletRequest request, HttpServletResponse response,
			@RequestParam(name = "eaiSvcName", required = false) String eaiSvcName) {

		List<ComboVo> listAdapter = comboService.getFromAdapterGroup();
		List<ComboVo> listMsgTypes = comboService.getFromCode("MSG_TYPES");
		List<ComboVo> listExrTypes = comboService.getFromCode("EXR_TYPES");
		List<ComboVo> listSevrTypes = comboService.getFromCode("INOUT_TYPE");

		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("adapterRows", listAdapter);
		resultMap.put("msgTypeRows", listMsgTypes);
		resultMap.put("exrTypeRows", listExrTypes);
		resultMap.put("sevrTypeRows", listSevrTypes);

		return ResponseEntity.ok(resultMap);
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=INITIALIZES")
	public ResponseEntity<SimpleResponse> initializes(HttpServletRequest request, HttpServletResponse response) {
		String message;
		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyCommand", "ALL");
			message = CommonUtil.getMapString(agentUtilService.broadcast(command), true);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok(SimpleResponse.of(message));
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.json", params = "cmd=INITIALIZE")
	public ResponseEntity<SimpleResponse> initialize(HttpServletRequest request, HttpServletResponse response,
			@RequestParam(name = "adptrBzwkGroupName", required = false) String adptrBzwkGroupName, @RequestParam(name = "ioDstcd", required = false) String ioDstcd) {
		String key = adptrBzwkGroupName + "," + ioDstcd;

		String message;
		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.messagekey.ReloadMessageKeyCommand", key);
			message = CommonUtil.getMapString(agentUtilService.broadcast(command), true);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}

		return ResponseEntity.ok(SimpleResponse.of(message));
	}

	@PostMapping(value = "/onl/admin/adapter/messageKeyMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(@SortDefault("id") Sort pageable, @RequestParam(name = "searchAdptrBzwkGroupName", required = false) String searchAdptrBzwkGroupName,
			@RequestParam(name = "searchIoDstcd", required = false) String searchIoDstcd) {

		HashMap<String, Object> resultMap = new HashMap<>();
		List<Map<String, Object>> datas = messageKeyManService
				.selectListToExcel(searchAdptrBzwkGroupName, searchIoDstcd);
		resultMap.put("datas", datas);

		return new ModelAndView("excelView", resultMap);

	}

}
