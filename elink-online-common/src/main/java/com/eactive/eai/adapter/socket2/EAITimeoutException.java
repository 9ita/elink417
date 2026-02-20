package com.eactive.eai.adapter.socket2;

import com.eactive.eai.adapter.EAIException;

public class EAITimeoutException extends EAIException {
	
	public EAITimeoutException(String msg) {
		super(msg);
	}
	
	public EAITimeoutException(String msg, Throwable cause) {
		super(msg, cause);
	}	
}
