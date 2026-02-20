/**
 * 
 */
package com.ext.eai.common.stdmessage;

import com.eactive.eai.common.property.PropManager;

//. 기능 : STD 표준전문에서 사용하는 상수를 정의
public class STDMessageErrorKeys {
    private static final String STDMESSAGE_ERROR_CODE ="STDMESSAGE_ERROR_CODE";
    private static final String SUCCESS_CODE          ="SUCCESS_CODE";
    private static final String SUCCESS_MSG           ="SUCCESS_MSG";    
    private static final String SYSTEM_ERROR_CODE     ="SYSTEM_ERROR_CODE";
    private static final String SYSTEM_ERROR_MSG      ="SYSTEM_ERROR_MSG";
    private static final String TIMEOUT_ERROR_CODE    ="TIMEOUT_ERROR_CODE";
    private static final String TIMEOUT_ERROR_MSG     ="TIMEOUT_ERROR_MSG";
    private static final String BIZ_ERROR_CODE        ="BIZ_ERROR_CODE";
    private static final String BIZ_ERROR_MSG         ="BIZ_ERROR_MSG";
    private static final String DUP_LOGIN_ERROR_CODE  ="DUP_LOGIN_ERROR_CODE";
    private static final String DUP_LOGIN_ERROR_MSG   ="DUP_LOGIN_ERROR_MSG";
    private static final String NOT_LOGIN_ERROR_CODE  ="NOT_LOGIN_ERROR_CODE";
    private static final String NOT_LOGIN_ERROR_MSG   ="NOT_LOGIN_ERROR_MSG";
    private static final String APPROVE_ERROR_CODE    ="APPROVE_ERROR_CODE";
    private static final String APPROVE_ERROR_MSG     ="APPROVE_ERROR_MSG";
    private static final String APPROVE_NOT_FOUND_ERROR_CODE    ="APPROVE_NOT_FOUND_ERROR_CODE";
    private static final String APPROVE_NOT_FOUND_ERROR_MSG     ="APPROVE_NOT_FOUND_ERROR_MSG";
    private static final String UUID_MISMATCH_ERROR_CODE  ="UUID_MISMATCH_ERROR_CODE";
    private static final String UUID_MISMATCH_ERROR_MSG   ="UUID_MISMATCH_ERROR_MSG";
    private static final String VALID_VALUE_ERROR_CODE  ="VALID_VALUE_ERROR_CODE";
    private static final String VALID_VALUE_ERROR_MSG   ="VALID_VALUE_ERROR_MSG";
    private static final String INTERFACE_VALUE_ERROR_CODE  ="INTERFACE_VALUE_ERROR_CODE";
    private static final String INTERFACE_VALUE_ERROR_MSG   ="INTERFACE_VALUE_ERROR_MSG";
    private static final String TRANSFORM_ERROR_CODE        ="TRANSFORM_ERROR_CODE";
    private static final String TRANSFORM_ERROR_MSG         ="TRANSFORM_ERROR_MSG";
    private static final String EXTRACTOR_ERROR_CODE        ="EXTRACTOR_ERROR_CODE";
    private static final String EXTRACTOR_ERROR_MSG         ="EXTRACTOR_ERROR_MSG";
    
    private static final String BLOCKED_ERROR_CODE        ="BLOCKED_ERROR_CODE";
    private static final String BLOCKED_ERROR_MSG         ="BLOCKED_ERROR_MSG";
    private static final String INFLOW_BLOCKED_ERROR_CODE        ="INFLOW_BLOCKED_ERROR_CODE";
    private static final String INFLOW_BLOCKED_ERROR_MSG         ="INFLOW_BLOCKED_ERROR_MSG";

    //사이트별 에러코드
    public static String SUCCESS_CODE_VALUE             ;//성공코드
    public static String SUCCESS_MSG_VALUE              ;//성공메시지    
    public static String SYSTEM_ERROR_CODE_VALUE        ;//시스템 에러코드
    public static String SYSTEM_ERROR_MSG_VALUE         ;//시스템 에러메시지
//    public static String BIZ_ERROR_CODE_VALUE           ;//업무 에러코드 => 변환오류 , 추적키오류로 변경
//    public static String BIZ_ERROR_MSG_VALUE            ;//업무 에러메시지 => 변환오류 , 추적키오류로 변경
    public static String TRANSFORM_ERROR_CODE_VALUE   ;//변환 에러코드
    public static String TRANSFORM_ERROR_MSG_VALUE    ;//변환 에러메시지
    public static String TIMEOUT_ERROR_CODE_VALUE       ;//타임아웃 에러코드
    public static String TIMEOUT_ERROR_MSG_VALUE        ;//타임아웃 에러메시지
    public static String DUP_LOGIN_ERROR_CODE_VALUE     ;//중복로그인 에러코드
    public static String DUP_LOGIN_ERROR_MSG_VALUE      ;//중복로그인 에러메시지
    public static String NOT_LOGIN_ERROR_CODE_VALUE     ;//미로그인 에러코드
    public static String NOT_LOGIN_ERROR_MSG_VALUE      ;//미로그인 에러메시지
    public static String APPROVE_ERROR_CODE_VALUE       ;//책임자승인 에러코드
    public static String APPROVE_ERROR_MSG_VALUE        ;//책임자승인 에러메시지
    public static String APPROVE_NOT_FOUND_ERROR_CODE_VALUE ;//책임자 승인자가 존재하지 않는 에러코드
    public static String APPROVE_NOT_FOUND_ERROR_MSG_VALUE  ;//책임자 승인자가 존재하지 않는 에러메시지
    public static String UUID_MISMATCH_ERROR_CODE_VALUE ;//UUID가 같지 않은 에러코드
    public static String UUID_MISMATCH_ERROR_MSG_VALUE  ;//UUID가 같지 않은  에러메시지
    public static String VALID_VALUE_ERROR_CODE_VALUE   ;//유효값 에러코드
    public static String VALID_VALUE_ERROR_MSG_VALUE    ;//유효값 에러메시지

    public static String INTERFACE_VALUE_ERROR_CODE_VALUE   ;//인터페이스 유효값 에러코드
    public static String INTERFACE_VALUE_ERROR_MSG_VALUE    ;//인터페이스 유효값 에러메시지

    public static String EXTRACTOR_ERROR_CODE_VALUE   ;//추적키 에러코드
    public static String EXTRACTOR_ERROR_MSG_VALUE    ;//추적키 에러메시지
    
	public static String BLOCKED_ERROR_CODE_VALUE; // 거래통제 에러코드
	public static String BLOCKED_ERROR_MSG_VALUE; // 거래통제 에러메시지
	public static String INFLOW_BLOCKED_ERROR_CODE_VALUE; // 유량제어 에러코드
	public static String INFLOW_BLOCKED_ERROR_MSG_VALUE; // 유량제어 에러메시지

    //기존 오류코드는 900400 과 900401만 사용했음
    static {
    	PropManager manager =  PropManager.getInstance();
        SUCCESS_CODE_VALUE          = manager.getProperty(STDMESSAGE_ERROR_CODE,SUCCESS_CODE,"0000");
        SUCCESS_MSG_VALUE           = manager.getProperty(STDMESSAGE_ERROR_CODE,SUCCESS_MSG,"정상 처리되었습니다.");    	
        SYSTEM_ERROR_CODE_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,SYSTEM_ERROR_CODE,"9400");
        SYSTEM_ERROR_MSG_VALUE      = manager.getProperty(STDMESSAGE_ERROR_CODE,SYSTEM_ERROR_MSG,"시스템오류가 발생하였습니다.");
		TIMEOUT_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,TIMEOUT_ERROR_CODE,"9400");
		TIMEOUT_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,TIMEOUT_ERROR_MSG,"타임아웃오류가 발생하였습니다.");
//		BIZ_ERROR_CODE_VALUE        = manager.getProperty(STDMESSAGE_ERROR_CODE,BIZ_ERROR_CODE,"900402");
//		BIZ_ERROR_MSG_VALUE         = manager.getProperty(STDMESSAGE_ERROR_CODE,BIZ_ERROR_MSG,"업무오류가 발생하였습니다.");
        TRANSFORM_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,TRANSFORM_ERROR_CODE,"9400");
        TRANSFORM_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,TRANSFORM_ERROR_MSG,"변환 오류가 발생하였습니다.");
		DUP_LOGIN_ERROR_CODE_VALUE  = manager.getProperty(STDMESSAGE_ERROR_CODE,DUP_LOGIN_ERROR_CODE,"9400");
		DUP_LOGIN_ERROR_MSG_VALUE   = manager.getProperty(STDMESSAGE_ERROR_CODE,DUP_LOGIN_ERROR_MSG,"중복로그인오류가 발생하였습니다.");
		NOT_LOGIN_ERROR_CODE_VALUE  = manager.getProperty(STDMESSAGE_ERROR_CODE,NOT_LOGIN_ERROR_CODE,"9400");
		NOT_LOGIN_ERROR_MSG_VALUE   = manager.getProperty(STDMESSAGE_ERROR_CODE,NOT_LOGIN_ERROR_MSG,"미로그인오류가 발생하였습니다.");
		APPROVE_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,APPROVE_ERROR_CODE,"9400");
		APPROVE_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,APPROVE_ERROR_MSG,"책임자가 시간내 승인을 하지 않았습니다.");
		APPROVE_NOT_FOUND_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,APPROVE_NOT_FOUND_ERROR_CODE,"9400");
		APPROVE_NOT_FOUND_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,APPROVE_NOT_FOUND_ERROR_MSG,"책임자가 승인자가 존재하지 않습니다.");
		UUID_MISMATCH_ERROR_CODE_VALUE  = manager.getProperty(STDMESSAGE_ERROR_CODE,UUID_MISMATCH_ERROR_CODE,"9400");
		UUID_MISMATCH_ERROR_MSG_VALUE   = manager.getProperty(STDMESSAGE_ERROR_CODE,UUID_MISMATCH_ERROR_MSG,"MCI 세션ID가 같지않은 오류가 발생하였습니다.");
		VALID_VALUE_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,VALID_VALUE_ERROR_CODE,"9400");
		VALID_VALUE_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,VALID_VALUE_ERROR_MSG,"유효값 오류가 발생하였습니다.");
        INTERFACE_VALUE_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,INTERFACE_VALUE_ERROR_CODE,"9400");
        INTERFACE_VALUE_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,INTERFACE_VALUE_ERROR_MSG,"인터페이스 식별 오류가 발생하였습니다.");
        EXTRACTOR_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,EXTRACTOR_ERROR_CODE,"9400");
        EXTRACTOR_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,EXTRACTOR_ERROR_MSG,"추적키 오류가 발생하였습니다.");
        BLOCKED_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,BLOCKED_ERROR_CODE,"9202");
        BLOCKED_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,BLOCKED_ERROR_MSG,"거래 차단이 설정되었습니다.");
        INFLOW_BLOCKED_ERROR_CODE_VALUE    = manager.getProperty(STDMESSAGE_ERROR_CODE,INFLOW_BLOCKED_ERROR_CODE,"9201");
        INFLOW_BLOCKED_ERROR_MSG_VALUE     = manager.getProperty(STDMESSAGE_ERROR_CODE,INFLOW_BLOCKED_ERROR_MSG,"허용된 동시 거래량을 초과하였습니다.");
    }

    private STDMessageErrorKeys() {
    	
    }
}
