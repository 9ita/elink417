package com.eactive.eai.common.logger; 

/** 
* 1. 기능 : EAI에서 처리되는 모든 On-Line 거래를 데이터베이스에 로깅하기 위한
*           운영관리 logger 상수 클래스
* 2. 처리 개요 : 
* *     - 거래 logger에 필요한 상수를 정의한다.
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : 관련 기능을 참조
* @since   : 
*/
public interface Keys 
{ 
    /**
     * EAI 운영관리 Log 기본정보
     */
    public static final String EAI_LOGINFO  = "EAILogInfo";
    
    /**
     * EAI 운영관리 Log Connection Factory
     */
    public static final String LOG_CONNECTION_FACTORY = "log.connection.factory";
    /**
     * EAI 운영관리 Log Queue
     */
    public static final String LOG_QUEUE              = "log.queue";
    
    /**
     * EAI 운영관리 Log Listener initial count
     */
//    public static final String LOG_LISTENER_INITIAL_COUNT    = "log.listener.initial.count";
    /**
     * EAI 운영관리 Log Listener maximum count
     */
//    public static final String LOG_LISTENER_MAX_COUNT        = "log.listener.max.count";
    /**
     * EAI 운영관리 Log Listener 체크 주기
     */
//    public static final String LOG_LISTENER_CHECK_PERIOD     = "log.listener.check.period";
    
    
    /**
     * 거래로그 sequence
     */
    public static final int LOG_SEQ_1     = 100;
    public static final int LOG_SEQ_2     = 200;
    public static final int LOG_SEQ_3     = 300;
    public static final int LOG_SEQ_4     = 400;
    
    public static final int LOG_SEQ_9     = 900;
    
    /**
     * ALTKEY를 설정하기 위한 Property 키값
     */
    public static final String LOG_ALT_KEY1     = "LOG_ALT_KEY1";
    public static final String LOG_ALT_KEY2     = "LOG_ALT_KEY2";
    public static final String LOG_ALT_KEY3     = "LOG_ALT_KEY3";
    public static final String LOG_ALT_KEY4     = "LOG_ALT_KEY4";
    public static final String LOG_COMPANY_CODE = "LOG_COMPANY_CODE";
    public static final String LOG_MSG_LENGTH   = "LOG_MSG_LENGTH";
    
    /**
     * Outbound에서 정상|오류 메시지에 대한 구분
     */
    public static final String ERROR_MESSAGE     = "ERROR_MESSAGE";
    public static final String TRUE      = "TRUE";
    public static final String FALSE     = "FALSE";
    
    
} 
