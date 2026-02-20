package com.eactive.eai.adapter.wca.servlet; 

/** 
* 1. 기능 : JSP 및 서블릿에서 사용되는 경로정보 
* 2. 처리 개요 : 
* 3. 주의사항 
*
* @author  : 
* @version : 
* @see : 
* @since   :
*/
public class PathInfoEx 
{     
    public static final String 	CSS_FILE    = "/common/css/common.css";
    public static final String 	IMAGE_PATH  = "/common/image";
    public static final String 	JS_PATH     = "/common/js"; 
    
    // 20080527 Start 
    public static final String P_LU_HOST_SERVLET  = "/LUHostServletEx.do";    
    public static final String P_LU_HOST_LIST     = "/management/sna/luhost_list_ex.jsp";
    public static final String P_LU_HOST_INSERT   = "/management/sna/luhost_insert_ex.jsp";
    public static final String P_LU_HOST_UPDATE   = "/management/sna/luhost_update_ex.jsp";
    // 20080527 End
    
    public static final String P_LU_GROUP_SERVLET  = "/LUGroupServletEx.do";    
    public static final String P_LU_GROUP_LIST     = "/management/sna/lugroup_list_ex.jsp";
    public static final String P_LU_GROUP_INSERT   = "/management/sna/lugroup_insert_ex.jsp";
    public static final String P_LU_GROUP_UPDATE   = "/management/sna/lugroup_update_ex.jsp";
    
    public static final String P_LU_INFO_SERVLET   = "/LUInfoServletEx.do";    
    public static final String P_LU_INFO_LIST      = "/management/sna/luinfo_list_ex.jsp";
    public static final String P_LU_INFO_INSERT    = "/management/sna/luinfo_insert_ex.jsp";
    public static final String P_LU_INFO_UPDATE    = "/management/sna/luinfo_update_ex.jsp";
    
    public static final String P_LU_REGISTER_SERVLET   = "/LURegisterServlet.do";    
    public static final String P_LU_REGISTER       = "/management/sna/lu_register.jsp";
    
    public static final String P_ERROR             = "/common/errors/errorDisplay.jsp";
}
