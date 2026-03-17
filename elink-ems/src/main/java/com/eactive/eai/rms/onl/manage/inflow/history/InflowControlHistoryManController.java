package com.eactive.eai.rms.onl.manage.inflow.history;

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

import com.eactive.eai.rms.common.base.OnlBaseAnnotationController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.google.gson.Gson;

@Controller
public class InflowControlHistoryManController extends OnlBaseAnnotationController {

	@Autowired
	private InflowControlHistoryManService service;

	@RequestMapping(value = "/onl/admin/inflow/inflowControlHistoryMan.view")
	public String viewList() {
		return "/onl/admin/inflow/inflowControlHistoryMan";
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowControlHistoryMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<InflowControlHistoryManUI>> selectList(HttpServletRequest request,
			Pageable pageable, InflowControlHistoryManUISearch uiSearch) {
		Page<InflowControlHistoryManUI> uiPage = service.selectList(pageable, uiSearch);
		return ResponseEntity.ok(new GridResponse<>(uiPage));
	}

	@RequestMapping(value = "/onl/admin/inflow/inflowControlHistoryMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(HttpServletRequest request, HttpServletResponse response,
			InflowControlHistoryManUISearch uiSearch, @RequestParam Map<String, Object> paramMap) {
		String headersStr = (String) paramMap.get("headersStr");
		headersStr = headersStr.substring(0, headersStr.length() - 1);
		paramMap.put("headersStr", headersStr);

		Gson gson = new Gson();
		List<HashMap<String, Object>> list = service.selectListToExcel(uiSearch);

		String jsonStr = gson.toJson(list);
		@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list2 = gson.fromJson(jsonStr, HashMap[].class);

		String[] headers = gson.fromJson((String) paramMap.get("header"), String[].class);
		String[] headerTitles = gson.fromJson((String) paramMap.get("headerTitle"), String[].class);
		
		HashMap<String, Object> resultMap = new HashMap<>();
		resultMap.put("headers", headers);
		resultMap.put("headerTitles", headerTitles);
		resultMap.put("datas", list2);
		resultMap.put("fileName", paramMap.get("fileName"));
		return new ModelAndView("excelView", resultMap);
	}

}