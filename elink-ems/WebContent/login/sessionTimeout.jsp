<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>

<HTML>
<HEAD>
<META http-equiv="Content-Style-Type" content="text/css">
<META HTTP-EQUIV="Content-Type" Pragma="no-cache" Cache-control="no-cache" CONTENT="text/html; charset=utf-8">
<LINK href="theme/Master.css" rel="stylesheet"
	type="text/css">
<TITLE></TITLE>
<script language="javascript">
	function goLocation() {
		
		var sServiceType = sessionStorage["serviceType"];
		var serviceChk = false;
		
		if(sServiceType != null)
		{
			serviceChk = true
		}
		

		if (top != document) {
			if(serviceChk)
			{
				top.window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp?serviceType="+sServiceType;
			}else{
				top.window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp";
			}
		}
		else {
			if(serviceChk)
			{
				window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp?serviceType="+sServiceType;
			}else{
				window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp";
			}
		}
		
		
	}
</script>
</HEAD>

<BODY onLoad="javascript:goLocation();">
</BODY>
</HTML>
