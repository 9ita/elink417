package com.eactive.eai.adapter.wca.servlet; 

import com.eactive.eai.common.dao.Keys;

/** 
* 1. 기능 : 테이블 정보
* 2. 처리 개요 : 
* 3. 주의사항 
*
* @author  : 
* @version : 
* @see : 
* @since   :
*/
public class TableInfoEx 
{ 
    // 삭제 레코드 구분자 
    public static final String 	DELETE_RECODE_ID           = "DEL";
    public static final String 	DELETE_RECODE_DELIMETER    = ";";
    
    // 테이블명 
    // 20080527 Start
    public static final String 	T_LU_HOST           = "" + Keys.TABLE_OWNER + "TSEAIAD13";    
    // 20080527 End
    
    // 20080612 Start
    public static final String 	T_LU_PROPS          = "" + Keys.TABLE_OWNER + "TSEAICM03";    
    // 20080612 End    
    
    public static final String 	T_LU_GROUP          = "" + Keys.TABLE_OWNER + "TSEAIAD05";
    public static final String 	T_LU_INFO           = "" + Keys.TABLE_OWNER + "TSEAIAD06";    
    public static final String 	T_ERROR_LOG         = "" + Keys.TABLE_OWNER + "TSEAIAD07";
    
    public static final String 	T_ADAPTER_GROUP     = "" + Keys.TABLE_OWNER + "TSEAIAD01";
    public static final String 	T_EAI_SVR           = "" + Keys.TABLE_OWNER + "TSEAISY02";
    
    // Softlink 프로퍼티 그룹 이름
    public static final String 	T_SOFTLINK_PROP_GRP_NAME    = "SNAAdapter{DEFAULT}";
    public static final String  T_SNAADPTER_PROP_GROUP_NAME = "SNAAdapter{DEFAULT}";
        
    // sort
    public static final String 	SORT_ASC         = "▲";
    public static final String 	SORT_DESC        = "▼";
}

