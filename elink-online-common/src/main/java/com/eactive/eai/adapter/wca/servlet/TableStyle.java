package com.eactive.eai.adapter.wca.servlet; 

/** 
* 1. 기능 : 테이블 style 정보
* 2. 처리 개요 : 
* 3. 주의사항 
*
* @author  : 
* @see : 
* @version : 
* @since   :
*/
public class TableStyle
{ 
    /**
     * 한 화면에 보여줄수 있는 데이타수
     */
    public static final int DISP_ROWS_COUNT   = 10;
    /**
     * 한 화면에 보여줄수 있는  페이지수
     */
    public static final int DISP_PAGES_COUNT  = 10;
    
    /**
     * 테이블 마우스 over시 style 지정
     */
    public static final String S_TR_MOUSE_OVER = "onmouseover=\"this.style.background='#F6F6F6'\" onmouseout=\"this.style.background='#FFFFFF'\" style=\"cursor:hand\"";
    public static final String S_TR_DEFAULT_MOUSE_OVER = "onmouseover=\"this.style.background='#F6F6F6'\" onmouseout=\"this.style.background='#FFFFFF'\"";
} 
