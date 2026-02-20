package com.eactive.eai.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Map;

import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.util.Logger;

public class HttpURLConnectionUtil {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private HttpURLConnectionUtil() {

	}

	public static String httpCall(String urlStr, String httpMethod) {
		return httpCall(urlStr, httpMethod, Charset.defaultCharset().toString());
	}

	public static String httpCall(String urlStr, String httpMethod, String encoding) {
		logger.debug("httpCall (" + httpMethod + ") : " + urlStr);
		StringBuilder result = new StringBuilder();

		HttpURLConnection conn = null;
		BufferedReader rd = null;
		try {
			conn = (HttpURLConnection) new URL(urlStr).openConnection();
			conn.setRequestMethod(httpMethod);
			if (conn.getResponseCode() >= 200 && conn.getResponseCode() <= 300) {
				InputStreamReader inputStreamReader = new InputStreamReader(conn.getInputStream(), encoding);
				rd = new BufferedReader(inputStreamReader);
			} else {
				logger.error(urlStr + " / ResponseCode : " + conn.getResponseCode());
				return null;
			}

			String line;

			while ((line = rd.readLine()) != null) {
				result.append(line);
			}
		} catch (Exception e) {
			logger.error(urlStr + e.getMessage());
			return null;
		} finally {
			if (rd != null)
				try {
					rd.close();
				} catch (IOException e) {
					;
				}
			if (conn != null)
				conn.disconnect();
		}

		return result.toString();
	}

	public static String httpCall(String urlStr, String httpMethod, String encoding, Map<String, String> paramMap) {

		if (paramMap.size() < 0) {
			return httpCall(urlStr, httpMethod, encoding);
		}

		StringBuilder sb = new StringBuilder();
		sb.append(urlStr);
		sb.append("?");

		paramMap.forEach((k, v) -> {
			sb.append(k);
			sb.append("=");
			sb.append(v);
			sb.append("&");
		});

		return httpCall(sb.toString(), httpMethod, encoding);
	}

	public static String eLinkHttpCall(String instName, String httpMethod, String subUrl, String encoding,
			Map<String, String> paramMap) {
		String urlStr = null;
		EAIServerManager mgr = EAIServerManager.getInstance();
		EAIServerVO server = mgr.getEAIServer(instName);
		if (server == null)
			return null;

		urlStr = "http://" + server.getAddress() + ":" + server.getPort();
		urlStr = urlStr + (subUrl.startsWith("/") ? "" : "/") + subUrl;
		return httpCall(urlStr, httpMethod, encoding, paramMap);
	}
}
