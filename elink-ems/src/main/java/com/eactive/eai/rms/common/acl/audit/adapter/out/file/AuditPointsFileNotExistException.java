package com.eactive.eai.rms.common.acl.audit.adapter.out.file;

public class AuditPointsFileNotExistException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public AuditPointsFileNotExistException() {
		super();
	}

	public AuditPointsFileNotExistException(String message, Throwable cause, boolean enableSuppression,
			boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public AuditPointsFileNotExistException(String message, Throwable cause) {
		super(message, cause);
	}

	public AuditPointsFileNotExistException(String message) {
		super(message);
	}

	public AuditPointsFileNotExistException(Throwable cause) {
		super(cause);
	}

}
