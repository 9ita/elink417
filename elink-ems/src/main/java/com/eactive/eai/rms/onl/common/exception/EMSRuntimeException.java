package com.eactive.eai.rms.onl.common.exception;

public class EMSRuntimeException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public EMSRuntimeException() {
		super();
	}

	public EMSRuntimeException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public EMSRuntimeException(String message, Throwable cause) {
		super(message, cause);
	}

	public EMSRuntimeException(String message) {
		super(message);
	}

	public EMSRuntimeException(Throwable cause) {
		super(cause);
	}

}
