package com.eactive.eai.adapter.http.dynamic.filter;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.http.HttpStatusException;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.util.IpUtil;

public class AdapterAllowIPListRequestFilter implements HttpAdapterRequestFilter {
	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);

	@Override
	public boolean beforeRequestLogging() {
		return true;
	}

	@Override
	public byte[] doRequestFilter(AdapterVO adapterVo, Properties adapterProp, byte[] message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		String requestIp = IpWhiteListRequestFilter.getClientIp(request);
		try {
			String allowedIps = prop.getProperty(HttpAdapterServiceKey.ALLOW_IP, "");
			if (StringUtils.isBlank(allowedIps)) {
				return message;
			}

			if (!IpUtil.isMatchIp(allowedIps, requestIp)) {
				throw new HttpStatusException("This IP was not allowed-" + requestIp, HttpStatus.FORBIDDEN.value());
			}
		} catch (HttpStatusException e) {
			logger.debug(e.getMessage());
			throw e;
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw new JwtAuthException(JwtAuthRequestFilter.ERROR_AUTHORIZATION_FAIL,
					"Client IP check failed-" + requestIp);
		}

		return message;
	}
}
