package com.eactive.eai.rms.onl.common.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.util.StringUtils;

@Controller
public class ServerListController extends BaseController {
	protected final Logger logger = Logger.getLogger(getClass());

	@RequestMapping("/bizcommon/serverList.do")
	public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String cmd = request.getParameter("cmd");
		// ALL:전체, SELECT:선택
		String type = StringUtils.getStringValue(request.getParameter("type"), "");

		return null;
	}

}
