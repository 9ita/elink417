package com.eactive.eai.custom.message;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.inbound.processor.ProcessVO;
import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.manager.StandardMessageManager;
import com.eactive.eai.message.service.DefaultStandardMessageCoordinator;
import com.eactive.eai.message.service.InterfaceMapper;
import com.eactive.eai.message.service.StandardMessageCoordinator;

public class StandardMessageCoordinatorHMS extends DefaultStandardMessageCoordinator {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public void coordinateAfterCreateMessageByRule(StandardMessage message, Object paramObject, Properties prop) {
		// STD_HEADER.mesgDvcd 설정
//		StandardItem mesgDvcdItem = message.findItem("STD_HEADER.mesgDvcd");
//		if (mesgDvcdItem != null && StringUtils.equals(mesgDvcdItem.getValue(), "S")) {
//			mesgDvcdItem.setValue("Q");
//		}
	}

	public String getSysOprtEnvDvcd(EAIServerManager eaiServerManager) {
		String result = "";
		if (eaiServerManager.isPEAIServer()) { // 운영
			result = "R";
		} else if (eaiServerManager.isDEAIServer()) { // 개발
			result = "D";
		} else if (eaiServerManager.isSEAIServer()) { // 테스트/검증
			result = "T";
		}
		return result;
	}


}
