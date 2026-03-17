package com.eactive.eai.rms.onl.statistics.backup;

public class DuplicateBackupException extends RuntimeException {

    public DuplicateBackupException() {
        super();
    }

    public DuplicateBackupException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateBackupException(String message) {
        super(message);
    }

    public DuplicateBackupException(Throwable cause) {
        super(cause);
    }

    private static final long serialVersionUID = 1L;

}
