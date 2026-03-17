package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import java.util.Map;
import java.util.StringJoiner;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.rms.common.login.IPAddressUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.eactive.eai.rms.common.acl.audit.port.in.IsAuditableUsecase;
import com.eactive.eai.rms.common.acl.audit.port.in.SaveAuditLogUseCase;
import com.eactive.eai.rms.common.login.LoginVo;
import com.eactive.eai.rms.common.util.CommonConstants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerMapping;

@Slf4j
@RequiredArgsConstructor
@Component
public class AuditLogInterceptor implements HandlerInterceptor {

	private final SaveAuditLogUseCase saveAuditLogUseCase;

	private final IsAuditableUsecase isAuditableUsecase;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

		if (!isAuditableUsecase.isAuditable()) {
			return true;
		}

		try {
			if (handler instanceof HandlerMethod) {
				String logType = ((HandlerMethod) handler).getBeanType().getSimpleName();
				String methodType = ((HandlerMethod) handler).getMethod().getName();
				LoginVo loginVo = (LoginVo) request.getSession().getAttribute(CommonConstants.LOGIN);
				if (loginVo != null) {
					String userId = loginVo.getUserId();
					String command = request.getParameter("cmd");
					String systemCode = request.getParameter("serviceType");
					String remoteAddress = IPAddressUtil.getClientIp(request); // remoteAddr 는 LB IP 잡힘

					String requestUri = (String)request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
					// command 가 null 일 경우 VIEW 로 판단
					if( StringUtils.isEmpty(command) ){
						// modernDashboard 관련 추가
						if( requestUri.contains("modern-dashboard-api.do") ){
							command = "TYPE";
						} else {
							command = "VIEW";
						}
					}

					if( requestUri.contains("view") ){
						String parameters = getParametersAsString(request);
						log.debug("audit log save : logType={}, cmd={}, user={}, parameters={}", logType, command, userId, parameters);
						saveAuditLogUseCase.log(systemCode, logType.concat(".").concat(methodType), command, remoteAddress, userId, parameters);
					} else {
						if( !isAuditableUsecase.isExceptAuditableAuditPoint(userId, command, logType, systemCode) ){

							String parameters = getParametersAsString(request);
							log.debug("audit log save : logType={}, cmd={}, user={}, parameters={}", logType, command, userId, parameters);
							saveAuditLogUseCase.log(systemCode, logType, command, remoteAddress, userId, parameters);

						}
					}
				}
			}
		} catch (Exception e) {
			log.error("AuditLogInterceptor error", e);
		}
		return true;
	}

	private String getParametersAsString(HttpServletRequest request) {
		Map<String, String[]> parameterMap = request.getParameterMap();
		StringJoiner joiner = new StringJoiner("&");
		int totalLength = 0;
		int maxLength = 1000;

		for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
			String key = entry.getKey();
			String value = String.join(",", entry.getValue());
			String keyValue = key + "=" + value;
			int entryLength = keyValue.length();

			if (totalLength + entryLength > maxLength) {
				int remainingLength = maxLength - totalLength;
				if (remainingLength > 0) {
					joiner.add(StringUtils.substring(keyValue, 0, remainingLength));
				} else {
					log.warn("maxLength 초과로 audit parameter 정보 유실되었습니다. keyValue: " + keyValue);
				}
				break;
			} else {
				joiner.add(keyValue);
				totalLength += entryLength;
			}
		}

		return joiner.toString();
	}

}
