package com.eactive.eai.rms.onl.common.exception;

public class SysException extends Exception {

    private static final long serialVersionUID = 2457641603966592128L;

    /**
     * 시스템 Excpetion 생성
     */
    public SysException(String message, Exception e) {
        super(message, e);
    }

}
