package com.eactive.eai.rms.common.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.net.URI;
import java.net.URISyntaxException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* 
 * GS인증 보안성 관련 크로스사이트 스크립팅(XSS), Web Cache Deception, 잘못된 리다이렉션 등의 보안 취약점을 방지하기 위한 필터. 
 */
public class CrossScriptingFilter implements Filter {

	private static final Logger logger = LoggerFactory
							.getLogger(CrossScriptingFilter.class);

	private static final List<String> STATIC_FILE_PATTERNS = Arrays.asList(
							";.css", ";.js", ";.jpg", ";.jpeg", ";.png",
							";.gif", ";.ico", ";.svg",
							";.woff", ";.woff2", ";.ttf", ";.eot", ";.otf",
							";.mp3", ";.mp4", ";.webm",
							";.avi", ";.mkv", ";.mov", ";.zip", ";.rar",
							";.tar", ";.gz");


	private boolean checkReturnUrl(HttpServletRequest request,
							String returnUrl) {
		String uri = request.getRequestURL().toString();

		// scheme 제거를 replace 으로 하지 않고 URI 객체를 통하여 비교
		String requestHost;
		String returnHost;
		try {
			requestHost = new URI(uri).getHost();
			returnHost = new URI(returnUrl).getHost();
		} catch (URISyntaxException e) {
			logger.error("Invalid URL: {}", returnUrl, e);
			return false;
		}

		boolean isValidUrl = requestHost != null && requestHost.equalsIgnoreCase(returnHost);

		logger.debug("checkReturnUrl => requestHost: {}, returnHost: {}", requestHost, returnHost);
		return isValidUrl;
	}

	public void doFilter(ServletRequest req, ServletResponse res,
							FilterChain chain)
							throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		// Web Cache Deception
		response.setHeader("Cache-Control",
								"no-store, no-cache, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);

		// HSTS
		response.setHeader("Strict-Transport-Security",
								"max-age=31536000; includeSubDomains; preload");

		StringBuffer url = request.getRequestURL();

		for (String pattern : STATIC_FILE_PATTERNS) {

			if (url.toString().contains(pattern)) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST,
										"Invalid request");
				return;
			}

		}

		String returnUrl = request.getParameter("returnUrl");

		if (StringUtils.isNotBlank(returnUrl)
								&& !checkReturnUrl(request, returnUrl)) {

			logger.debug("CrossScriptingFilter] bad request. -  {} ",
									returnUrl);

			response.sendError(HttpServletResponse.SC_BAD_REQUEST,
									"bad request. - " + returnUrl);
			return;

		}

		if (StringUtils.equalsAnyIgnoreCase(request.getMethod(), "OPTIONS", "TRACE", "PUT", "DELETE")) {
			response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
			return;
		}

		chain.doFilter(new RequestWrapper(request), response);
	}

}
