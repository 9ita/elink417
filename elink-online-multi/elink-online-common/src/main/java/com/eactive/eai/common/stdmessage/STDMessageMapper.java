package com.eactive.eai.common.stdmessage;

import com.eactive.eai.message.StandardMessage;

public interface STDMessageMapper {

	public void storeMessageHeader(String traceKey, StandardMessage standardMessage, String extBizCd, String type, String encode)
			throws Exception ;

	public String getStoredMessageFixedHeader(String traceKey, String applCd, String encode) throws Exception ;
}
