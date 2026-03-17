package com.eactive.eai.rms.common.login;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import com.eactive.eai.rms.common.util.CommonConstants;

/**
 * 공통 상수를 정의하는 클래스입니다.
 */
public class SessionManager {

    /** The Constant contextHolder. */
    private static final ThreadLocal<LoginVo> contextHolder = new ThreadLocal<LoginVo>();
	
    /**
     * Sets the data source type.
     * 
     * @param dataSourceType
     *            the new data source type
     */
    public static void setLoginVo(LoginVo loginVo) {
    	contextHolder.set(loginVo);
    }

    /**
     * Gets the data source type.
     * 
     * @return the data source type
     */
    public static LoginVo getLoginVo() {
        return (LoginVo) contextHolder.get();
    }

    /**
     * Clear data source type.
     */
    public static void clearLoginVo() {
        contextHolder.remove();
    }
    
	/**
	 * 세션에서 사용자 객체를 얻어오는 메소드.
	 * 
	 * @param session
	 * @return
	 */
	public static LoginVo getLoginVo(HttpServletRequest request)  {
		return (LoginVo) request.getSession().getAttribute(CommonConstants.LOGIN);
	}

	/**
	 * 세션에서 사용자 아이디(행번)를 가져오는 메소드
	 * 
	 * @param request
	 * @return
	 */
	public static String getUserId(HttpServletRequest request) {
		LoginVo login = (LoginVo) request.getSession().getAttribute(CommonConstants.LOGIN);
		
		// 외부에 제공되는 서블릿(ITSM 임계치 관련 등)의 경우 로그인 정보가 없다.
		if( login == null )
		    return "" ;
		
		return login.getUserId();

	}

	/**
	 * 세션에서 사용자 명을 가져오는 메소드
	 * 
	 * @param request
	 * @return
	 */
	public static String getUserName(HttpServletRequest request) {
		LoginVo login = (LoginVo) request.getSession().getAttribute(CommonConstants.LOGIN);
		
		// 외부에 제공되는 서블릿(ITSM 임계치 관련 등)의 경우 로그인 정보가 없다.
		if( login == null )
		    return "" ;
		
		return login.getUserName();
	}

	/**
	 * 세션에서 RoleID를 얻어오는 메소드
	 * 
	 * @param request
	 * @return
	 */
	public static List<String> getRoleId(HttpServletRequest request) {
		LoginVo login = (LoginVo)request.getSession().getAttribute(CommonConstants.LOGIN);
		return login.getRoleList(); 
	}
	/**
	 * 세션에서 RoleID를 얻어오는 메소드
	 * 
	 * @param request
	 * @return
	 */
	public static String getRoleIdString(HttpServletRequest request) {
		LoginVo login = (LoginVo)request.getSession().getAttribute(CommonConstants.LOGIN);
		
		if (login == null) {
            return null;
        }
		
		List<String> roleList = login.getRoleList(); 

		String roles = "";
        for(String role : roleList){
        	roles = roles +","+role;
        }
        return roles;
	}	

	/**
	 * 세션에서 부서명을 가져오는 메소드
	 * 
	 * @param request
	 * @return
	 */
	public static String getDvsnName(HttpServletRequest request) {
		LoginVo login = (LoginVo) request.getSession().getAttribute(CommonConstants.LOGIN);
		
		// 외부에 제공되는 서블릿(ITSM 임계치 관련 등)의 경우 로그인 정보가 없다.
		if( login == null )
		    return "" ;
		
		return login.getDepartment();		
	}
	/**
	 * 
	 * 세션에 저장 되어 있는 서비스 타입의 키 값을 가져 온다.
	 * 
	 * @param request
	 * @return service key {@link ServiceType#getKey()}
	 */
	public static String getServiceTypeKey(HttpServletRequest request) {
		return request.getParameter("serviceType");
	}	
	

}