package com.eactive.eai.adapter.socket2.protocol.http.servlet;

import com.eactive.eai.adapter.socket2.config.SocketAdapterManager;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.common.util.Logger;

public class AdapterInternalServlet extends AdapterServlet {
	static final SocketAdapterManager manager = SocketAdapterManager.getInstance();
	static Logger logger = SocketLoggerManager.getInstance().getLogger("FileLogger{NET}_HTTP");

	protected String displayAdapterControl(String adapterName) {
		return "";
	}

	protected String displayTracelevelControl(String adapterName, int traceLevel) {
		//return String.format("%4s %-30s : %s \n", "", "trace.level", traceLevel);
		switch (traceLevel) {
			case 0:
				return String.format("%4s %-30s : %s %s %s %s\n", "", "trace.level",
						"<b>0(DEFAULT)</b>",
						"1",
						"2",
						"3");
			case 1:
				return String.format("%4s %-30s : %s %s %s %s\n", "", "trace.level",
						"0",
						"<b>1(INFO)</b>",
						"2",
						"3");
			case 2:
				return String.format("%4s %-30s : %s %s %s %s\n", "", "trace.level",
						"0",
						"1",
						"<b>2(DEBUG)</b>",
						"3");
			case 3:
				return String.format("%4s %-30s : %s %s %s %s\n", "", "trace.level",
						"0",
						"1",
						"2",
						"<b>3(TRACE)</b>");
		}
		return "";
	}
	protected String displayScript(String script){
		return "";
	}
	protected String displayCount(String adapterName, long send, long recv , int error){
		StringBuffer sb = new StringBuffer();
		sb.append(", recv:" + recv);
		sb.append(", send:" + send);
		if (error > 0) {
			sb.append(", ");
			sb.append("<b>");
			sb.append("error:" + error);
			sb.append("</b>");
		} else {
			sb.append(", error:" + error);
		}
		return sb.toString();
	}
}