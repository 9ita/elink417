<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" contentType="text/html;charset=UTF-8"%>

<%@ page import="com.eactive.eai.adapter.Keys"%>
<%@ page import="com.eactive.eai.adapter.ElinkAdapter"%>
<%@ page import="com.eactive.eai.adapter.ElinkAdapterFactory"%>
<%@ page import="com.eactive.eai.adapter.wca.data.WCAHeader"%>
<%@ page import="com.eactive.eai.adapter.wca.util.CodeCvrt"%>
<%@ page import="com.eactive.eai.adapter.wca.util.MyLog"%>
<%@ page import="com.eactive.eai.adapter.wca.util.MyUtil"%>
<%@ page import="com.eactive.eai.common.property.PropManager"%>
<%@ page import="com.eactive.eai.common.util.StringUtil"%>
<%@ page import="java.util.Properties"%>
<%@ page import="com.eactive.eai.adapter.wca.test.Virtual"%>


<%
		try
        {
             // String sTestCode = "SA-P-6";			// Pooled LU - Response 모드
		    // String sTestCode = "SA-P-7";			// Pooled LU - Non Response 모드
		    // String sTestCode = "SA-P-9";			// Dedicated LU - Response 모드
		    //String sTestCode = "SA-P-12";		// Dedicate LU - 대량 거래 (조회 거래)
			 String sTestCode = "SA-P-16";		// Pooled LU - BID  (텔레뱅킹 데이터)
            
            Virtual vterm = new Virtual();
           // vterm.testmain(sTestCode);        
        }
        catch(Exception e)
        {
            //logger.error("callService>", e);
            //e.printStackTrace();
             throw new Exception(e);
        }
%>


<%
out.println("aaa");
%>
<html>
    <head>
        <title>
            웹 애플리케이션 페이지
        </title>
    </head>
    <body>
        <p>
            새 웹 애플리케이션 페이지
        </p>
    </body>
</html>
