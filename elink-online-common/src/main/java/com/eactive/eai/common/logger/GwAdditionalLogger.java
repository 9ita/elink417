package com.eactive.eai.common.logger;

import com.eactive.eai.inbound.processor.GatewayLogVO;

public interface GwAdditionalLogger {
	public void log(GatewayLogVO vo , long msgYms, Object data) throws Exception;
}
