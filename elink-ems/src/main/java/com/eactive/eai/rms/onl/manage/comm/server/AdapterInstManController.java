package com.eactive.eai.rms.onl.manage.comm.server;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.rms.common.util.CamelCaseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.vo.GridResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdapterInstManController extends BaseController {

	private AdapterInstManService adapterInstManService;

	@Autowired
	public AdapterInstManController(AdapterInstManService adapterInstManService) {
		this.adapterInstManService = adapterInstManService;
	}

	@RequestMapping(value= "/onl/admin/common/adapterInstMan.view")
	private String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}

	@RequestMapping(value = "/onl/admin/common/adapterInstMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<AdapterInstUI>> selectList(@RequestParam(name = "searchAdptGrpName", required = false) String searchAdptGrpName, @RequestParam(name = "searchPortNum", required = false) String searchPortNum) {
		List<AdapterInstUI> adapterInstUIs = new ArrayList<>();
		if (searchAdptGrpName != null && searchPortNum != null) {
			adapterInstUIs = adapterInstManService.selectList(searchAdptGrpName, searchPortNum);
		}

		return ResponseEntity.ok(new GridResponse<>(adapterInstUIs));
	}

	@RequestMapping(value = "/onl/admin/common/adapterInstMan.json", params = "cmd=LIST_SUB")
	public ResponseEntity<GridResponse<Map<String, Object>>> selectSubList(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "searchAdptGrpName", required = false) String searchAdptGrpName) {
		List<Map<String, Object>> map = adapterInstManService.selectSubList(searchAdptGrpName);
		return ResponseEntity.ok(new GridResponse<>(map));
	}

	@RequestMapping(value = "/onl/admin/common/adapterInstMan.json", params = "cmd=TRANSACTION_STARTSTOP")
	public ResponseEntity<Map<String, Object>> transactionStartStop(@RequestParam(name = "eaiInstanceName", required = false) String eaiInstanceName, @RequestParam(name = "control", required = false) String control,
			@RequestParam(name = "adapterGroupName", required = false) String adapterGroupName, @RequestParam(name = "adapterName", required = false) String adapterName, @RequestParam(name = "level", required = false) String level) throws Exception {

		Map<String, Object> resultMap = adapterInstManService
				.transactionStartStop(eaiInstanceName, control, adapterGroupName, adapterName, level);
		return ResponseEntity.ok(resultMap);
	}
	@RequestMapping(value= "/onl/admin/common/adapterInstMan.json", params = "cmd=POPUP_LIST")
	public ResponseEntity<String> popupAdapterStatus(@RequestParam(name = "engineUrl", required = false) String engineUrl, @RequestParam(name = "adptGrp", required = false) String adptGrp, @RequestParam(name = "adptName", required = false) String adptName) {

		logger.info("POPUP PARAMS: " + adptGrp + "." + adptName);

		try {
			adptGrp 	= URLDecoder.decode(adptGrp.replaceAll(" ", ""), "UTF-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			adptName 	= URLDecoder.decode(adptName.replaceAll(" ",  ""), "UTF-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		logger.info("POPUP DECODE: " + adptGrp + "." + adptName);

		try {

			String message = adapterInstManService.retriveAdapterShow(engineUrl, adptGrp+"."+adptName);
			return ResponseEntity.ok().body(message);

		} catch (Exception e) {
			logger.error(e);
			return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
		}

	}
}