package com.eactive.eai.custom.message;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.service.DefaultInterfaceMapper;
import com.ext.eai.common.stdmessage.STDMessageKeys;

@SuppressWarnings("serial")
public class InterfaceMapperHMS extends DefaultInterfaceMapper {
	
	public String getEaiSvcCode(StandardMessage standardMessage) {
		String eaiSvcCode = null;
		String interfaceId = getInterfaceId(standardMessage);
		String returnType = getSendRecvDivision(standardMessage); // S | R
		String inExDivision ="1";
		if (interfaceId == null)
			interfaceId = "";
		interfaceId = interfaceId.trim();

		// TODO : site에 맞게 조합해야 함.
		eaiSvcCode = interfaceId + returnType + StringUtils.defaultString(inExDivision);
		return eaiSvcCode;
	}
	
	public String getGuid(StandardMessage standardMessage) {
		return "GUID";
	}
	
	@Override
	public String getSendRecvDivision(StandardMessage standardMessage) {
//		String sendRecvDivision = super.getSendRecvDivision(standardMessage);
//		if (StringUtils.equals(sendRecvDivision, "Q")) {
//			return STDMessageKeys.SEND_RECV_CD_SEND;
//		} else {
//			return sendRecvDivision;
//		}
		// TODO : 비동기 응답일 경우에 대한  Case를 확인해야 함.
		return STDMessageKeys.SEND_RECV_CD_SEND;
	}
}
