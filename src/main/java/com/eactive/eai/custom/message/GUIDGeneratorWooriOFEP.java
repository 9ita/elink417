package com.eactive.eai.custom.message;

import java.text.SimpleDateFormat;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.server.Keys;

public class GUIDGeneratorWooriOFEP {
	private static final SimpleDateFormat SDF_YYYYMMDD = new SimpleDateFormat("yyyyMMdd");
	private static final SimpleDateFormat SDF_HHMMSS = new SimpleDateFormat("HHmmssSSS");
	private static int seq = 1;

	// - MCA/FEP/EAI: 전문 작성일(8) + Hostname(8) + 거래시분초(8) + 관리번호(8)
	public synchronized static String getGUID() {
		String day = (SDF_YYYYMMDD).format(new java.util.Date());
		String time = (SDF_HHMMSS).format(new java.util.Date());
		String guid = day + HOST_NAME + time.substring(0, 8) + INST_NAME + String.format("%03d", seq);

		seq++;
		if (seq > 999) {
			seq = 1;
		}

		return guid;

	}

	private static String HOST_NAME;
	private static String INST_NAME;
	static {
		String hostname = "";
		String serverName = "";
		try {
			hostname = java.net.InetAddress.getLocalHost().getHostName() + "ZZZZZZZZ";
			serverName = System.getProperty(Keys.SERVER_KEY);
		} catch (Exception e) {
			hostname = "ZZZZZZZZ";
			serverName = "00";
		}

		HOST_NAME = hostname.substring(0, 8).toUpperCase();
		INST_NAME = "NOF" + StringUtils.right(serverName, 2);
	}
}
