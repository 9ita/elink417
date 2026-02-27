package com.eactive.eai.common.server; 

public class Keys 
{ 
    public static final String DEFAULT_SERVER = "ALL";
    
    // 운영 서버 이름에 대한 Property Key
    public static final String SERVER_KEY = "inst.Name";
    public static final String SERVER_PORT = "inst.Port";
    
	// 운영 서버 이름에 대한 운영/DR(P),  개발(D), 스테이징(S)  Property Key
    // ==> P(운영/DR), D(개발), S(스테이징), T(테스트)

    public static final String EAI_SYSTEMMODE = "eai.systemmode";
    public static final String EAI_PRODUCT           = "P";
    public static final String EAI_DEVELOP           = "D";
    public static final String EAI_STAGING           = "S";
    public static final String EAI_TEST              = "T";
    public static final String EAI_LOCAL             = "L"; //mci 로컬거래때문에 생성됨
        
    // 엔진 성격에 따른 type MCI/FEP/EAI
    public static final String EAI_SYSTEM_TYPE = "eai.systemtype";
    
    public static final String EAI_SYSTEM_TYPE_MCI = "MCI";
    public static final String EAI_SYSTEM_TYPE_EAI = "EAI";
    public static final String EAI_SYSTEM_TYPE_FEP = "FEP";
    public static final String EAI_SYSTEM_TYPE_GW  = "GW";

    // 내부표준전문 - 채넬공통부여부 (정의하지 않은 경우에는 사용하지 않음)
//  public static final String USE_CHANNELCONNOM_HEADER = "use.channelheader";
  
  // EAI 개발 서버 PREFIX Key
//  public static final String EAI_DSVR = "EAI_DSVR";
  
  //EAI 스테이징 서버 PREFIX Key
//  public static final String EAI_TSVR = "EAI_SSVR";
  
  // EAI 운영 서버 PREFIX Key
//  public static final String EAI_PSVR = "EAI_PSVR";

} 
