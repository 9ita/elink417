package com.eactive.eai.authserver.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.eactive.eai.adapter.http.dynamic.filter.IpWhiteListRequestFilter;
import com.eactive.eai.authserver.dao.TokenIssuanceHistoryDAO;
import com.eactive.eai.authserver.service.OAuth2Manager;
import com.eactive.eai.authserver.vo.ClientVO;
import com.eactive.eai.authserver.vo.TokenIssuanceHistoryVO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;

public class OAuthTokenLoggingFilter implements Filter {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		if (!httpRequest.getRequestURI().equals(AuthorizationServerConfig.TOKEN_ENDPOINT)) {
			chain.doFilter(request, response);
			return;
		}

		// 응답 캐싱 래퍼 생성
		ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(httpResponse);

		try {
			chain.doFilter(httpRequest, responseWrapper);
		} finally {
			logTokenHistory(httpRequest, responseWrapper);
			responseWrapper.copyBodyToResponse();
		}
	}

	private void logTokenHistory(HttpServletRequest request, ContentCachingResponseWrapper response) {
		try {
			String clientId = request.getParameter("client_id");

			if (StringUtils.isBlank(clientId)) {
				clientId = extractClientIdFromHost(request);
			}

			TokenIssuanceHistoryVO vo = new TokenIssuanceHistoryVO();
			vo.setClientid(clientId);
			vo.setGranttype(request.getParameter("grant_type"));
			vo.setScope(request.getParameter("scope"));
			vo.setIpaddr(IpWhiteListRequestFilter.getClientIp(request));
			vo.setHttpstatus(String.valueOf(response.getStatus()));
			vo.setIssuedat(LocalDateTime.now());

			// 필요시 body 사용
			// byte[] body = response.getContentAsByteArray();

			ClientVO clientVo = OAuth2Manager.getInstance().getClientDeatilsStore().get(clientId);
			if (clientVo != null) {
				vo.setClientname(clientVo.getRegisteredClient().getClientName());
				Duration duration = clientVo.getRegisteredClient().getTokenSettings().getAccessTokenTimeToLive();
				if (duration != null) {
					vo.setAccesstokenvalidityseconds(String.valueOf(duration.getSeconds()));
				}
			}

			TokenIssuanceHistoryDAO dao = ApplicationContextProvider.getContext()
					.getBean(TokenIssuanceHistoryDAO.class);
			dao.saveTokenIssuanceHistory(vo);
		} catch (DAOException e) {
			logger.error("TokenIssuanceHistory] save TokenIssuanceHistory Error", e);
		}
	}

	private String extractClientIdFromHost(HttpServletRequest request) {
		String header = request.getHeader("Authorization");

		// Basic 방식으로 들어온 경우 (예: Basic Y2xpZW50X2lkOnNlY3JldA==)
		if (header != null && header.toLowerCase().startsWith("basic ")) {
			try {
				String base64Credentials = header.substring(6);
				byte[] credentialBytes = Base64.getDecoder().decode(base64Credentials);
				String credentials = new String(credentialBytes, StandardCharsets.UTF_8);

				// credentials 형태는 "client_id:client_secret"
				final String[] values = credentials.split(":", 2);
				if (values.length > 0) {
					return values[0];
				}
			} catch (Exception e) {
			}
		}
		return "UNKNOWN_CLIENT";
	}

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void destroy() {
	}
}
