package com.eactive.eai.common.property; 

/** 
* 1. 기능 : Login 에서 사용하는 상수를 정의한 Interface
* 2. 처리 개요 : 
*     - Login에서 사용하는 상수를 정의한 Interface
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : 
* @since   :JDK v1.4.2
*/
public abstract class PropertyLoginKeys
{ 
	//로그인 및 로그아웃
	public static String LOGIN                = "LOGIN";
	public static String LOGIN_SERVICE_ID     = "LOGIN_SERVICE_ID";
	public static String LOGOUT_SERVICE_ID    = "LOGOUT_SERVICE_ID";
	public static String SKIP_SERVICE_ID      = "SKIP_SERVICE_ID";
	public static String LOGIN_VALIDATION_YN  = "LOGIN_VALIDATION_YN";
	public static String LOGIN_DUP_CHECK_YN   = "LOGIN_DUP_CHECK_YN";
	public static String UUID_VALIDATION_YN   = "UUID_VALIDATION_YN";
	public static String LOGIN_POLICY         = "LOGIN_POLICY";
	public static String LOGIN_POLLING_CHECK_YN = "LOGIN_POLLING_CHECK_YN";

	//메시지 및 코드
	public static String DUPLICATE_LOGIN_CODE  = "DUPLICATE_LOGIN_CODE";
	public static String DUPLICATE_LOGIN_MSG   = "DUPLICATE_LOGIN_MSG";
	public static String VALIDATION_LOGIN_CODE = "VALIDATION_LOGIN_CODE";
	public static String VALIDATION_LOGIN_MSG  = "VALIDATION_LOGIN_MSG";
	
	//결과추출항목
	public static String LOGIN_USER_NM        = "LOGIN_USER_NM";
	public static String LOGIN_BRN_CD         = "LOGIN_BRN_CD";  // 소속국
	public static String LOGIN_BRN_NM         = "LOGIN_BRN_NM";
	public static String LOGIN_ROFC_CD        = "LOGIN_ROFC_CD"; //소속청
	public static String LOGIN_TERMINAL_ID    = "LOGIN_TERMINAL_ID"; //터미널ID
    
	//로그인 로그
	public static String LOGIN_LOGGING_YN      = "LOGIN_LOGGING_YN";
	
	
	//thread 관련
	public static String LOGOUT_MAX_THREAD    = "LOGOUT_MAX_THREAD";
	public static String LOGOUT_MAX_QUEUE     = "LOGOUT_MAX_QUEUE";
	
	//개시거래
	public static String BEGIN                     = "BEGIN";
	public static String BEGIN_SERVICE_ID_ATM      = "BEGIN_SERVICE_ID_ATM";//자동화기기
	public static String BEGIN_SERVICE_ID_UNMANNED = "BEGIN_SERVICE_ID_UNMANNED";//공과금무인수납기
	
	//결과추출항목(표준전문)
	public static String BEGIN_BRN_CD         = "BEGIN_BRN_CD";  // 소속국
	public static String BEGIN_ROFC_CD        = "BEGIN_ROFC_CD"; //소속청

	public static String getCustomUserId(String userId, String uuid){
		String customUseriId = null;
		if (isLoginDupCheck()) {
			customUseriId = userId;
		} else {
			customUseriId = userId + "_" + uuid;
		}
		return customUseriId;
	}
	public static boolean isLoginDupCheck(){
		String dupCheckYn = PropManager.getInstance().getProperties(PropertyLoginKeys.LOGIN).getProperty(PropertyLoginKeys.LOGIN_DUP_CHECK_YN, "N");
		if ("Y".equalsIgnoreCase(dupCheckYn)){
			return true;
		}
		return false;
	}
	public static boolean isLoginValidation(){
		String loginValidationYn = PropManager.getInstance().getProperties(PropertyLoginKeys.LOGIN).getProperty(PropertyLoginKeys.LOGIN_VALIDATION_YN, "N");// 로그인 validation
		if ("Y".equalsIgnoreCase(loginValidationYn)){
			return true;
		}
		return false;
	}
	public static boolean isUuidValidation(){
		String uuidValidationYn = PropManager.getInstance().getProperties(PropertyLoginKeys.LOGIN).getProperty(PropertyLoginKeys.UUID_VALIDATION_YN, "N");// uuid validation
		if ("Y".equalsIgnoreCase(uuidValidationYn)){
			return true;
		}
		return false;
	}
	public static boolean isLoginPollingCheck(){
		String loginPollingCheckYn = PropManager.getInstance().getProperties(PropertyLoginKeys.LOGIN).getProperty(PropertyLoginKeys.LOGIN_POLLING_CHECK_YN, "N");// uuid validation
		if ("Y".equalsIgnoreCase(loginPollingCheckYn)){
			return true;
		}
		return false;
	}
	public static boolean isLoginLogging(){
		String loginLoggingYn = PropManager.getInstance().getProperties(PropertyLoginKeys.LOGIN).getProperty(PropertyLoginKeys.LOGIN_LOGGING_YN, "N");// uuid validation
		if ("Y".equalsIgnoreCase(loginLoggingYn)){
			return true;
		}
		return false;
	}

	
} 
