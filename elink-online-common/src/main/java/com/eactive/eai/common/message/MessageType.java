package com.eactive.eai.common.message; 

/** 
* 업무메시지의 타입에 대한 상수를 정의
*/
public interface MessageType { 
    //  ASCII
    public static final String ASC = "ASC";
    
    //  EBCDIC
    public static final String EBC = "EBC";
    
    //  Java Value Object
    public static final String JOB = "JOB";
    
    //  Tuxedo FML
    public static final String FML = "FML";
    
    //  Tuxedo FML32
    public static final String F32 = "F32";
    
    //  XML
    public static final String XML = "XML";    
    public static final String XML_ENCODE = "euc-kr";
//    public static final String UXML = "UXL";
//    public static final String UXML_ENCODE = "utf-8";
    //  EUC-KR JSON
    public static final String JSON = "JSN";    
    public static final String JSON_ENCODE = "euc-kr";
    //  UTF-8 JSON
//    public static final String UJSON = "UJN";    
//    public static final String UJSON_ENCODE = "utf-8";
} 

