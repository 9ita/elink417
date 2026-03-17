package org.springframework.core;

import java.io.IOException;

// 2026.03.13 Spring 6 호환성: 구형 spring-orm-ibatis 브리지 jar가 참조하는 제거된 예외 클래스를 최소 구현으로 복원한다.
public class NestedIOException extends IOException {

	private static final long serialVersionUID = 1L;

	public NestedIOException(String msg) {
		super(msg);
	}

	public NestedIOException(String msg, Throwable cause) {
		super(msg, cause);
	}

	@Override
	public String getMessage() {
		return NestedExceptionUtils.buildMessage(super.getMessage(), getCause());
	}

	public Throwable getRootCause() {
		return NestedExceptionUtils.getRootCause(this);
	}

	public Throwable getMostSpecificCause() {
		return NestedExceptionUtils.getMostSpecificCause(this);
	}

	public boolean contains(Class<?> exType) {
		if (exType == null) {
			return false;
		}
		if (exType.isInstance(this)) {
			return true;
		}
		Throwable cause = getCause();
		while (cause != null) {
			if (exType.isInstance(cause)) {
				return true;
			}
			if (cause.getCause() == cause) {
				break;
			}
			cause = cause.getCause();
		}
		return false;
	}
}
