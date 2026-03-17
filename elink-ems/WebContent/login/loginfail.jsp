<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%-- <%@ page import="com.kbstar.wse.authentication.util.ErrorCode" %> --%>
<%
	String errcode = (String)session.getAttribute("errorCode");
	String errcause = (String)session.getAttribute("errorMessage");
	
	if(errcode != null) {
		session.removeAttribute("errorCode");
	}
	if(errcause != null) {
		session.removeAttribute("errorMessage");
	}
	
	String errMsg = "";
	String nextAction = "";
	
	if(errcode == null) {
		errMsg = "[시스템 오류] 관리자에게 문의 바랍니다.";		
	}
	else {
		errMsg = "[" + errcode + "] " + errcause;
	}
	nextAction = "window.location ='" + request.getContextPath() + "/LoginServlet?method=idpwForm'";
	/* if(errcode.equals(ErrorCode.ERR_AUTHENTICATION)) {
		nextAction = "window.location ='" + request.getContextPath() + "/LoginServlet?method=idpwForm'";
	} else if(errcode.equals(ErrorCode.ERR_PWD_INIT)) {
		nextAction = "window.location ='" + request.getContextPath() + "/LoginServlet?method=idpwForm&initType=yes'";
	} else if(errcode.equals(ErrorCode.ERR_SECURITY)) {
		nextAction = "window.location ='" + request.getContextPath() + "/LoginServlet?method=alternativeAuthentication'";
	} else if(errcode.equals(ErrorCode.ERR_TOKEN) || errcode.equals(ErrorCode.ERR_TIMEOUT_TOKEN)) {    
		nextAction = "window.location ='" + request.getContextPath() + "/LoginServlet?method=challenge'";
	} else {
		nextAction = "top.main.document.location='" + request.getContextPath() + "/LoginServlet?method=challenge'";
	} */	
%>


<HTML>
<HEAD>
<META http-equiv="Content-Type" content="text/html; charset=utf-8">
<META name="GENERATOR" content="IBM WebSphere Studio">
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet" type="text/css">
<TITLE>???? ¨??¨¡¨?</TITLE>
<script language="javascript">	
</script>
</HEAD>

<BODY>
<table width="100%" border="0" height="100%" cellpadding="0" cellspacing="0">
  <tr>
    <td align="center"> 
	<script language="javascript">	
		if(confirm('<%=errMsg%>')) {		
			<%= nextAction %>;
		}
	</script>
    </td>
  </tr>
</table>
</BODY>
</HTML>
