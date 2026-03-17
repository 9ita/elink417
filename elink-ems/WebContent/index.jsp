<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:set var="themeColor" value="<%=System.getProperty(\"theme.color\")%>" scope="application" />

<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>

<%
	request.setCharacterEncoding("utf-8");
	
	//IQMS 업무개선 프로젝트 관련 소스 변경
	String flagKey = request.getParameter("flagKey");
	session.setAttribute("flagKey", flagKey); 
	
	
	String returnURL = request.getParameter("returnURL");

	if (returnURL == null) {
		returnURL = "";
	}

	String isRemoteReq = request.getParameter("isRemoteReq");
	if (isRemoteReq == null) {
		isRemoteReq = "";
	}
	String initMethod = request.getParameter("initMethod");

	if (initMethod == null || "".equals(initMethod)) {
		initMethod = "preChallenge";
	}

	String title = request.getParameter("title");
	if (title == null || "".equals(title)) {
		title = "KB국민은행";
	}

	// returnURL = "http://172.17.26.245/WSE_ADMIN/servlet?a=111&b=222&c=만세&d=333";
	//System.out.println("######################encode(returnURL) in index.jsp : " +  java.net.URLEncoder.encode(returnURL, "utf-8"));
%>
<html>
	<head>
		<!--META HTTP-EQUIV="Content-Type" Pragma="no-cache" Cache-control="no-cache" CONTENT="text/html; charset=utf-8"-->
		<META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8">
		<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
		<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">
		<title><%=title%></title>
		<script type="text/javascript">
// 			if (top != document) {
// 				alert(document.location.href)
// 			    top.location.href=document.location.href;
// 			}
		sessionStorage["serviceType"]= '<%=DataSourceTypeManager.getOnlineDataSourceTypes().get(0).getName()%>';
		if (top != document) {
			top.window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp";
		}
		else {
			window.location.href="<%=request.getContextPath()%>/login/sso/business.jsp";
		}
		</script>
	</head>

</html>

