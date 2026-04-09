package org.springframework.remoting;

public class RemoteConnectFailureException extends RemoteAccessException {

	private static final long serialVersionUID = 1L;

	public RemoteConnectFailureException(String message) {
		super(message);
	}

	public RemoteConnectFailureException(String message, Throwable cause) {
		super(message, cause);
	}
}
