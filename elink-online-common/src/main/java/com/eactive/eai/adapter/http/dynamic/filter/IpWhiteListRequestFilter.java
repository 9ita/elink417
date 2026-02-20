package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
import com.eactive.eai.authserver.service.OAuth2Manager;
import com.eactive.eai.authserver.vo.ClientVO;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.util.IpUtil;

public class IpWhiteListRequestFilter implements HttpAdapterRequestFilter {
	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);

	@Override
	public boolean beforeRequestLogging() {
		return true;
	}

	@Override
	public byte[] doRequestFilter(AdapterVO adapterVo, Properties adapterProp, byte[] message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		String clientId = assignClientId(prop, request);
		if (StringUtils.isBlank(clientId)) {
			throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL, "Can not find clientId info");
		}

		String requestIp = getClientIp(request);
		try {
			ClientVO client = (ClientVO) OAuth2Manager.getInstance().getClientDeatilsStore().get(clientId);
			if (client == null) {
				throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL, "Can not find client info");
			}

			String allowedIps = client.getAllowedIps();
			if (StringUtils.isBlank(allowedIps)) {
				throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL,
						"Allowed IP is not set in client info");
			}

			if (!IpUtil.isMatchIp(allowedIps, requestIp)) {
				throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL,
						"This IP was not allowed-" + requestIp);
			}
		} catch (JwtAuthException e) {
			logger.debug(e.getMessage());
			throw e;
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL,
					"Client IP check failed-" + requestIp);
		}

		return message;
	}

	public static String getClientIp(HttpServletRequest request) {
		String ipAddress = request.getHeader("X-FORWARDED-FOR");
		if (ipAddress == null) {
			ipAddress = request.getRemoteAddr();
		}
		if (ipAddress.indexOf(",") >= 0) {
			ipAddress = org.springframework.util.StringUtils.tokenizeToStringArray(ipAddress, ",")[0];
		}
		return ipAddress;
	}

	private String assignClientId(Properties prop, HttpServletRequest request) {
		String clientId = null;
		try {
			// 이전 filter에서 셋팅한 clientId 확보
			clientId = prop.getProperty(HttpAdapterServiceSupport.PROPERTIES_NAME_CLIENT_ID);

			// 이전 filter에서 셋팅한 값이 없다면 header 정보에서 확보
			if (StringUtils.isBlank(clientId)) {
				clientId = request.getHeader(HttpAdapterServiceSupport.HEADER_NAME_CLIENT_ID);
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
		}

		return clientId;
	}
}
