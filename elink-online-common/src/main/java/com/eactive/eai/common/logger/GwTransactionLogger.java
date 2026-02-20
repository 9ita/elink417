package com.eactive.eai.common.logger;

import com.eactive.eai.inbound.processor.GatewayLogVO;

public interface GwTransactionLogger {
	public void log(GatewayLogVO vo, long msgYms, Object data) throws EAILogException;
	public int logCount();
	public int errCount();
	public void resetCount();
}
