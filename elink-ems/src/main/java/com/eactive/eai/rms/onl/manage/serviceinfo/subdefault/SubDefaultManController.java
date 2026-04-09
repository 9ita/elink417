package com.eactive.eai.rms.onl.manage.serviceinfo.subdefault;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.vo.GridResponse;

@Controller
public class SubDefaultManController extends BaseController {

	@Autowired
	private SubDefaultManService subDefaultManService;

	@Autowired
	private ComboService comboService;

	@GetMapping(value = "/onl/admin/service/subDefaultMan.view")
	public String view() {
		return "/onl/admin/service/subDefaultMan";
	}

	@GetMapping(value = "/onl/admin/service/subDefaultMan.view", params = "cmd=DETAIL")
	public String viewDetail() {
		return "/onl/admin/service/subDefaultManDetail";
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<SubExtendedColumnDefinitionUI>> selectList(Pageable pageable,
			@RequestParam(name = "searchColumnName", required = false) String searchColumnName, @RequestParam(name = "searchColumnDesc", required = false) String searchColumnDesc) {

		Page<SubExtendedColumnDefinitionUI> page = subDefaultManService
				.selectList(pageable, searchColumnName, searchColumnDesc);

		return ResponseEntity.ok(new GridResponse<>(page));

	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=LIST_DETAIL_COMBO")
	public ResponseEntity<Map<String, Object>> selectDetailCombo() {
		List<ComboVo> listYn = comboService.getFromCode("YN");

		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("ynList", listYn);

		return ResponseEntity.ok(resultMap);
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=DETAIL")
	public ResponseEntity<SubExtendedColumnDefinitionUI> selectDetail(@RequestParam(name = "columnName", required = false) String columnName) {
		SubExtendedColumnDefinitionUI extendedColumnDefinitionUI = subDefaultManService.selectDetail(columnName);
		return ResponseEntity.ok(extendedColumnDefinitionUI);
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=INSERT")
	public ResponseEntity<Void> insert(SubExtendedColumnDefinitionUI extendedColumnDefinitionUI) {

		subDefaultManService.insert(extendedColumnDefinitionUI);

		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=UPDATE")
	public ResponseEntity<Void> update(SubExtendedColumnDefinitionUI extendedColumnDefinitionUI) {
		subDefaultManService.update(extendedColumnDefinitionUI);
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.json", params = "cmd=DELETE")
	public ResponseEntity<Void> delete(@RequestParam(name = "columnName", required = false) String columnName) {
		subDefaultManService.delete(columnName);
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/service/subDefaultMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(@RequestParam(name = "searchColumnName", required = false) String searchColumnName, @RequestParam(name = "searchColumnDesc", required = false) String searchColumnDesc) {

		List<Map<String, Object>> list = subDefaultManService.selectListToExcel(searchColumnName, searchColumnDesc);

		Map<String, Object> resultMap = new HashMap<>();

		resultMap.put("datas", list);
		return new ModelAndView("excelView", resultMap);
	}

}
