package com.eactive.eai.common.routing.rmi;

import com.eactive.eai.common.message.EAIMessage;

import java.util.Properties;

public interface RemoteProxy {
	public EAIMessage callService(EAIMessage eaiMessage, Properties callProp) ;
}
