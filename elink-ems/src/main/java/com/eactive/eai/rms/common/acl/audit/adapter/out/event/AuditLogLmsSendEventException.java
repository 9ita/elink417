package com.eactive.eai.rms.common.acl.audit.adapter.out.event;

public class AuditLogLmsSendEventException extends RuntimeException {

    public AuditLogLmsSendEventException() {
        super();
    }

    public AuditLogLmsSendEventException(String message) {
        super(message);
    }

    public AuditLogLmsSendEventException(String message, Throwable cause) {
        super(message, cause);
    }

    public AuditLogLmsSendEventException(Throwable cause) {
        super(cause);
    }

    protected AuditLogLmsSendEventException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
