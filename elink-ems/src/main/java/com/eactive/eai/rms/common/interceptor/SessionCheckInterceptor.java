package com.eactive.eai.rms.common.interceptor;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.ClassUtils;
import org.apache.log4j.Logger;
import org.springframework.web.servlet.HandlerInterceptor;

import com.eactive.eai.rms.common.login.LoginVo;
import com.eactive.eai.rms.common.login.SessionManager;


public class SessionCheckInterceptor implements HandlerInterceptor {
	/**
	 * Logger for this class
	 */
	@SuppressWarnings("unused")
	private static final Logger logger = Logger
							.getLogger(SessionCheckInterceptor.class);


	@Override
	public boolean preHandle(HttpServletRequest request,
							HttpServletResponse response, Object handler)
							throws Exception {

		// 2026.03.12 Spring 6 호환성: HandlerInterceptorAdapter 제거 후에도 세션 검증 규칙은 변경하지 않는다.
		boolean valid = false;

		LoginVo loginVo = SessionManager.getLoginVo(request);

		if (loginVo != null) {
			SessionManager.setLoginVo(loginVo);
		}

		org.springframework.web.method.HandlerMethod h = (org.springframework.web.method.HandlerMethod) handler;
		Class<?> clazz = h.getBeanType();

		if (ClassUtils.isAssignable(clazz, InterceptorSkipController.class)) {
			valid = true;
		} else {
			String roleId = SessionManager.getRoleIdString(request);
			String userName = SessionManager.getUserName(request);

			if (StringUtils.isBlank(roleId) || StringUtils.isBlank(userName)
									|| loginVo == null) {
				valid = false;
			} else {
				valid = true;
			}

		}

		if (!valid) {
			request.getRequestDispatcher("/").forward(request, response);
		}

		return valid;

	}

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
		// 2026.03.12 Spring 6 호환성: 요청 종료 시 ThreadLocal 로그인 정보를 정리한다.
		SessionManager.clearLoginVo();
	}

}
