<%@page import="org.apache.http.HttpRequest"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"%>

<%!

    /************************************************************
     *  Web-Agent 환경 설정   (** 수정)
     ************************************************************/
     // 172.17.190.198 kbpkiapc.kbstar.com
	private static final String AUTH_URL = "http://kbpkiapc.kbstar.com:9080";     // 인증서버 주소
	private static final String agentId = System.getProperty("eai.agentid");      // 보안담당자에게 전달 받은 서비스ID
	private static final String requestData = "id,name";                           // 세션에 제공되는 데이터(계정,이름)

  
    /************************************************************
     *  Agent Page
     ************************************************************/
    private static final String BUSINESS_PAGE = "business.jsp";     // SSO 에이전트 호출 시작 페이지
    private static final String ERROR_PAGE = "error.jsp";           // SSO 인증 실패시 호출 되는 페이지(에러 출력용)
    private static final String NETWORK_ERROR_PAGE = "notice.jsp";  // SSO 네트워크 통신 실패 시 기존 업무 로그인 페이지 또는 에러 화면으로 리다이렉션
    private static final String EXCEPTION_PAGE = "notice.jsp";      // SSO 네트워크 통신 실패 시 기존 업무 로그인 페이지 또는 에러 화면으로 리다이렉션


    /************************************************************
     *  HttpClient Timeout 설정
     ************************************************************/
    private static final int connectionTimeout = 5000;	    		// 서버 응답 시간 한도 설정


    /************************************************************
     *  호출 URL
     ************************************************************/
    private static final String SSO_API_VERSION = "/v1";
    private static final String SSO_API = AUTH_URL + "/api" + SSO_API_VERSION + "/sso";
    private static final String CHECK_SERVER_URL = SSO_API + "/checkserver";
    private static final String TOKEN_AUTHORIZATION_URL = AUTH_URL + "/sso/validateTicket";
    private static final String AUTH_LOGIN_PAGE = AUTH_URL + "/sso/signin";

    /************************************************************
     *  결과 코드
     ************************************************************/
    private static final String RESULT_CODE_SUCCESS = "S200.000";
%>

