package org.springframework.remoting;

public class RemoteAccessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RemoteAccessException(String message) {
		super(message);
	}

	public RemoteAccessException(String message, Throwable cause) {
		super(message, cause);
	}
}
