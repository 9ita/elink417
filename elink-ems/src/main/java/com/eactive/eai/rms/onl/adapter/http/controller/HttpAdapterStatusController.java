package com.eactive.eai.rms.onl.adapter.http.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.spring.BaseController;

@Controller
public class HttpAdapterStatusController extends BaseController {

	@RequestMapping("/adapter/http/httpAdapterStatus.do")
	public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		return null;
	}

	private void findList(HttpServletRequest request, HttpServletResponse response, Map model) throws Exception {

	}
}