/**
 * 
 */
package com.ext.eai.common.stdmessage;

/** 
* 1. 기능 : STD 표준전문에서 사용하는 상수를 정의
* 2. 처리 개요 : STD 표준전문에서 사용하는 상수를 정의  
* 3. 주의사항 : 
*
* @author  : 
* @version : v 1.0.0
* @see : 
* @since   : 
*  : 
*/
public interface STDMessageKeys {
	
    // 내외부 구분코드
    public static final String DIRECTION_IN              = "2"; // for 우리은행
    public static final String DIRECTION_INA             = "A";
    public static final String DIRECTION_EX              = "1"; // for 우리은행
    
	//원거래복원여부
    public static final String RECOVER_YN_NO             = "0";
    public static final String RECOVER_YN_YES            = "1";
    
    // 전문요청구분코드
    public static final String SEND_RECV_CD_SEND         = "S";
    public static final String SEND_RECV_CD_RECV         = "R";
    
    //거래처리구분코드
    public static final String SYNC_ASYNC_CD_SYNC        = "S";
    public static final String SYNC_ASYNC_CD_ASYNC       = "A";
    
    
    public static final String CNTERDSTCD_MAIN           = "1";
    public static final String CNTERDSTCD_DR             = "2";
    
    public static final String OPERATION_ENV_PRODUCT     = "O";
    public static final String OPERATION_ENV_TESTSTAGE   = "S";
    public static final String OPERATION_ENV_TEST        = "T";
    public static final String OPERATION_ENV_DEV         = "D";
    public static final String OPERATION_ENV_DR          = "R";
    public static final String OPERATION_ENV_LOCAL       = "L";//로컬
    public static final String OPERATION_ENV_SIM         = "E";//시뮬레이터
    
    public static final String OUTPUT_TYPE_DEF           = "00";
    public static final String OUTPUT_TYPE_OK            = "01";
    public static final String OUTPUT_TYPE_ERR           = "02";
    
    //응답결과구분코드 
    public static final String RESPONSE_TYPE_CODE_N     = "0";//정상(normal)
    public static final String RESPONSE_TYPE_CODE_E     = "1";//오류(error)
    public static final String RESPONSE_TYPE_CODE_C     = "1";//대상시스템연결오류(connect fail)
    public static final String RESPONSE_TYPE_CODE_T     = "1";//타임아웃(timeout)
    public static final String RESPONSE_TYPE_CODE_F     = "1";//시스템오류(fatal)
    
    
    
    //사이트별 에러코드
//    public static final String ERROR_CODE_VALUE          = "900400";//일반
//    public static final String TIMEOUT_CODE_VALUE        = "900401";//타임아웃
    public static final String ERROR_CODE_VALUE          = "9000400";//일반
    public static final String TIMEOUT_CODE_VALUE        = "9000401";//타임아웃
    
    // Push 구분자 코드
    public static final String PUSH_DVSN_CD_S        = "S";// Single
    public static final String PUSH_DVSN_CD_R        = "R";// 청단위
    public static final String PUSH_DVSN_CD_B        = "B";// 국단위
    public static final String PUSH_DVSN_CD_A        = "A";// 전체
    
    
}
