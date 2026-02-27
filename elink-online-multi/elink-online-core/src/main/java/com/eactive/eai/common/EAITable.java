package com.eactive.eai.common;

import java.util.HashSet;
import java.util.Set;

public interface EAITable 
{ 
    public static final String[] ADAPTER_TYPES      ={"SOC","EJB","HTT","JMS","IMQ","IMS", "SNA", "WTC", "WCA", "X25"};
    public static final String[] ADAPTER_TYPE_NAMES ={"SocketAdapter","EJBAdapter","HttpAdapter","JMSAdapter","MQAdapter","IMSAdapter", "SNAAdapter", "WTCAdapter", "WCAAdapter", "X25Adapter"};
    
    //migration
    //public static final String[] EXR_TYPES = {"IN", "OU"};
    public static final String[] EXR_TYPES = {"I", "O"};
    public static final String[] EXR_TYPE_NAMES = {"전문고유번호 추출", "응답메시지구분값 추출"};
    
    public static final String[] EXR_CLASS_TYPES = {"AK", "TR"};
    public static final String[] EXR_CLASS_TYPE_NAMES = {"ALT-KEY 추출", "추적관리필드 추출"};
    
    public static final String[] MSG_TYPES = {"ASC", "EBC", "JOB", "FML", "F32", "XML"};
    public static final String[] MSG_TYPE_NAMES = {"ASCII 전문", "EBCDIC 전문", "Java Object", "FML", "FML32", "XML"};
    
    public static final String ASCII_TYPE       = "ASC";
    public static final String EBCDIC_TYPE      = "EBC";
    public static final String JAVAOBJECT_TYPE  = "JOB";
    public static final String FML_TYPE         = "FML";
    public static final String FML32_TYPE       = "F32";
    public static final String XML_TYPE         = "XML";
//    public static final String UXML_TYPE         = "UXL";
    public static final String JSON_TYPE        = "JSN";
//    public static final String UJSON_TYPE         = "UJN";
    public static final String ISO8583_TYPE     = "I83";
//    public static final String ISO8583_H2H_TYPE     = "H2H";
    
    /**
     * EAIMessage의 상수
     */
    public static final String[] SVC_TIME_EXIST = {"0", "1"};  
    public static final String[] SVC_TIME_EXIST_VALUE = {"없음", "있음"};                             // 서비스시간유무
    public static final String[] SVC_SAME_TIME_TYPE = {"SYNC", "ASYN", "ACKO"};             // 서비스동시사용
    public static final String[] SVC_PROCESS_TYPE = {"SINGLE", "COMPLEX", "PCOMPLEX", "TIMER"};      // 서비스처리유형
    public static final String[] UNIT_TYPE = {"ONLINE", "BATCH", "FTP"};                    // 통합유형
    public static final String[] START_SVC_CLASSIFICATION = {"TIMER", "EXCEPTION"};         // 기동서비스구분
    public static final String[] SVC_WHOLE_COL_LOG = {"0", "1"};   
    public static final String[] SVC_WHOLE_COL_LOG_VALUE = {"사용안함", "사용함"};                          // 서비스전열로그여부                                                            
    public static final String[] STANDARD_MSG_USAGE = {"0", "1"};                           // 표준메시지사용구분
    public static final String[] STANDARD_MSG_USAGE_VALUE = {"사용안함", "사용함"};
    public static final String[] SERVER_LOG_LEVEL_TYPE = {"WARNING", "INFO", "DEBUG"};// 서버로그레벨
    public static final int[] SERVER_LOG_LEVEL = {0, 1, 2};
    public static final int[] SVC_LOG_LEVEL = {0, 1, 2, 3, 4};                              // 서비스로그레벨
    
    /**
     * ServiceMessage의 상수
     */
    public static final String[] PSV_ITF_TYPE 		         =	{"SYNC", "ASYN", "AKON"};	// 수동인터페이스유형		- PassiveInterfaceType	
    public static final String[] FAIL_OVER_CLS   		     = 	{"0", "1"};  
    public static final String[] FAIL_OVER_CLS_VALUE	     = 	{"사용안함", "사용함"};                 	// FailOver여부			- FailOverClassification
    public static final String[] CNV_EXIST_NOT               = 	{"0", "1"}; 
    public static final String[] CNV_EXIST_NOT_VALUE	     = 	{"없음", "있음"};   	       		// 변환유무          		- ConversionExistenceOrNot
    public static final String[] BS_RSP_CNV_EXIST_NOT 	     =	{"0", "1"}; 
    public static final String[] BS_RSP_CNV_EXIST_NOT_VALUE  =  {"없음", "있음"};                 	// 기본응답변환유무		- BasisResponseConversionExistenceOrNot
    public static final String[] ERR_RSP_CNV_EXIST_NOT       = 	{"0", "1"};   			// 오류응답변환유무	
    public static final String[] ERR_RSP_CNV_EXIST_NOT_VALUE =  {"없음", "있음"}; 
    public static final String[] RSPNS_DST_CD = {"0", "1"};  
    public static final String[] RSPNS_DST_CD_VALUE = {"오류", "정상"};                             // 정상응답(1), 오류응답(0) 여부

    public static final String ALL = "전체서버";
    /**
     * KESAMessage의 상수
     */
    public static final String[] C_HEAD_TYPE        ={"KJ", "KB", "KT"};
    
    /**
     * 플로우라우팅정보 레이어 구분
     */
    public static final String[] LAYER_DSTCD        = {"F", "O", "T"};

    /**
     * 어댑터 입출력 구분 코드
     */
    public static final String[] ADPTR_IO_DSTCD = {"I", "O"};
    public static final String[] ADPTR_IO_DSTCD_NAMES = {"INBOUND", "OUTBOUND"};
} 
