package com.eactive.eai.common.routing.rmi;

import java.util.Properties;

public interface GWRemoteProxy {
	public Object callService(Object message, Properties callProp) ;
}
