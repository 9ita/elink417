package com.eactive.eai.common.logger;

import com.eactive.eai.common.message.EAIMessage;

import java.util.Properties;

public interface AdditionalLogger {
	public void log(EAIMessage message) throws Exception;	
}
