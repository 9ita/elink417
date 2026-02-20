package com.eactive.eai.adapter.socket2;

import com.eactive.eai.adapter.EAIException;

public class EAIConnectException extends EAIException {
	
	public EAIConnectException(String msg) {
		super(msg);
	}
	
	public EAIConnectException(String msg, Throwable cause) {
		super(msg, cause);
	}	
}
