package com.eactive.eai.rms.onl.manage.authserver.client;

import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.base.OnlBaseAnnotationController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.data.entity.onl.authserver.ClientSearch;

@Controller
public class ClientController extends OnlBaseAnnotationController {

	private ClientManService clientManService;

	@Autowired
	public ClientController(ClientManService clientManService) {
		this.clientManService = clientManService;
	}

	
	@GetMapping(value = "/onl/admin/authserver/clientMan.view")
	public void view() {
		// view
	}

	@GetMapping(value = "/onl/admin/authserver/clientMan.view", params = "cmd=DETAIL")
	public String viewList() {
		return "/onl/admin/authserver/clientManDetail";
	}

	@PostMapping(value = "/onl/admin/authserver/clientMan.json", params = "cmd=LIST")
	public ResponseEntity<GridResponse<ClientUI>> selectList(@SortDefault("clientname") Pageable pageable,
			ClientSearch clientSearch) {
		Page<ClientUI> page = clientManService.selectList(pageable, clientSearch);
		return ResponseEntity.ok(new GridResponse<>(page));
	}

	@PostMapping(value = "/onl/admin/authserver/clientMan.json", params = "cmd=DETAIL")
	public ResponseEntity<ClientUI> selectDetail(@RequestParam(name = "clientId", required = false) String clientId) {
		ClientUI clientUI = clientManService.selectDetail(clientId);
		return ResponseEntity.ok(clientUI);
	}

	@PostMapping(value = "/onl/admin/authserver/clientMan.json", params = "cmd=INSERT")
	public ResponseEntity<Void> insert(ClientUI clientUI) {
		clientManService.insert(clientUI);

		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.authserver.ReloadClientCommand", clientUI.getClientId());
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}
		
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/authserver/clientMan.json", params = "cmd=UPDATE")
	public ResponseEntity<Void> update(ClientUI clientUI) {
		clientManService.update(clientUI);

		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.authserver.ReloadClientCommand", clientUI.getClientId());
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}
		
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/onl/admin/authserver/clientMan.json", params = "cmd=DELETE")
	public ResponseEntity<Void> delete(@RequestParam(name = "clientId", required = false) String clientId) {
		clientManService.delete(clientId);

		try {
			CommonCommand command = new CommonCommand("com.eactive.eai.agent.authserver.ReloadClientCommand", clientId);
			agentUtilService.broadcast(command);
		} catch (Exception e) {
			throw new EMSRuntimeException(e);
		}
		
		return ResponseEntity.ok().build();
	}
}
