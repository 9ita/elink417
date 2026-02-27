package com.eactive.eai.common.exception;

public interface ExceptionHandleService {
    /**
     * 1. 기능 :  Exception 발생 시 약속된 메시지 코드를 반환하기 위한 메서드
     * 2. 처리 개요 : Exception 내 메시지가 메시지 코드 체계인지를 판단해서 메시지 체계이면 Excepiton의 메시지를 반환하고,
     *       그렇지 않다면 파라미터에 새로 정의한 메시지 코드를 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    cause   발생한 오류
     * @param    code    새로 정의할 메시지 코드
     * @return   메시지 코드
     **/
    public String getErrorCode(Throwable cause, String code);


    /**
     * 1. 기능 :  Error 코드 및 텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    errorCode   에러 코드
     * @param    errorText   에러 텍스트
     * @return   에러코드와 텍스트
     **/
    public String make(String errorCode, String errorText);

    /**
     * 1. 기능 :  Error 코드 및 텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    errorCode   에러 코드
     * @param    causeErrorCode   최초 발생한 오류 코드
     * @param    errorText   에러 텍스트
     * @return   에러코드와 텍스트
     **/
    public String make(String errorCode, String causeErrorCode, String errorText);

    /**
     * 1. 기능 :  Error 코드에 대한  텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    errorCode   에러 코드
     * @param    args   에러 텍스트에 셋팅할 인수 리스트
     * @return   에러코드와 텍스트
     **/
    public String make(String errorCode, String[] args);


    /**
     * 1. 기능 :  Error 코드에 대한  텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    errorCode   에러 코드
     * @param    causeErrorCode   최초 발생한 오류 코드
     * @param    args   에러 텍스트에 셋팅할 인수 리스트
     * @return   에러코드와 텍스트
     **/
    public String make(String errorCode, String causeErrorCode, String[] args);

    /**
     * 1. 기능 :  Error 코드에 대한  텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    cause   발생한 오류
     * @param    errorCode   에러 코드
     * @param    args   에러 텍스트에 셋팅할 인수 리스트
     * @return   에러코드와 텍스트
     **/
    public String make(Throwable cause, String errorCode, String[] args);


    /**
     * 1. 기능 :  Error 코드에 대한  텍스트를 정의된 포맷으로 만드는 메서드
     * 2. 처리 개요 : Error 코드 및 텍스트를 정의된 포맷으로 만들어 반환한다.
     *     -
     * 3. 주의사항
     *
     * @param    cause   발생한 오류
     * @param    errorCode   에러 코드
     * @return   에러코드와 텍스트
     **/
    public String make(Throwable cause, String errorCode);


    public String formatErrorCode( String code );

    public String makeExceptionCause(Throwable cause);

}
