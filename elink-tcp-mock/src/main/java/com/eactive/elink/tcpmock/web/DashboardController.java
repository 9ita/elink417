package com.eactive.elink.tcpmock.web;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

	private final TcpMockProperties properties;

	public DashboardController(TcpMockProperties properties) {
		this.properties = properties;
	}

	@GetMapping("/")
	public String dashboard(Model model) {
		model.addAttribute("properties", properties);
		return "dashboard";
	}
}
