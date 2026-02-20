package com.eactive.eai.common; 

public interface EAIKeys 
{ 
    /*
    거래 요구(0200),
    재요구(0201)
    응답(0210)

    취소(0420)
    취소응답(0430)

    통신망 관리 전문(0800)
    집계(8000) 
    */
    
    public static final String TR_REQ = "0200";         // 거래요구     
    public static final String TR_RE_REQ = "0201";      // 재요구
    public static final String TR_RES = "0210";         // 응답
    
    public static final String TR_CANCEL_REQ = "0420";  // 취소
    public static final String TR_CANCEL_RES = "0430";  // 취소응답
    
    //-----------------------------------------------------------
    // 2006.01.04 추가됨
    //-----------------------------------------------------------
    public static final String TR_NET_REQ = "0800";  // 통신망전문
    public static final String TR_NET_RES = "0810";  // 통신망전문응답
    
    public static final String TR_SYSTEMINFO_REQ = "0700";  // 시스템정보
    public static final String TR_SYSTEMINFO_RES = "0710";  // 시스템정보응답
    //-----------------------------------------------------------
    
    public static final String NET_MGR = "0800";        // 통신망관리 전문 
    public static final String TR_STAT = "8000";        // 집계
    
    public static final String CALL_MODE_KEY = "mode";        // Process Call Type Key
    public static final String CALL_MODE_WARMUP = "warmup";        // Warmup Call Value
    public static final String CALL_COMP_KEY = "compensation_type";        // 보상거래호출 Key
    public static final String CALL_COMP_VALUE = "compensation_service";        // 보상거래호출 Value
    
    public static final String CALL_COMP_SVC_SEQ = "compensation_seq";          //보상거래 호출 서비스 처리 번호
    
    public static final String BID_SEQ 			= "bid_seq";          //비드메시지 호출 서비스 처리를 위한 seq
    public static final String BID_IS_PUBLISH 	= "bid_is_publish";          //비드메시지 호출 서비스 처리를 위한 seq
    
    public static final String PCOMP_CON_FACTORY = "com.eactive.eai.common.ConnectionFactory";
    public static final String PCOMP_RES_QUEUE = "com.eactive.eai.pcomp.PCompResQueue";
    public static final String PCOMP_OUT_RES_QUEUE = "com.eactive.eai.pcomp.PCompOutResQueue";
    
    public static final int    INTERFACE_EXT_SIZE = 2; //FDASFEP00010028R1  <== S1, S2, R1, R2
} 
