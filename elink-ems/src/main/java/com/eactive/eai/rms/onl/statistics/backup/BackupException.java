package com.eactive.eai.rms.onl.statistics.backup;

public class BackupException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BackupException() {
        super();
    }

    public BackupException(String message, Throwable cause) {
        super(message, cause);
    }

    public BackupException(String message) {
        super(message);
    }

    public BackupException(Throwable cause) {
        super(cause);
    }

}
