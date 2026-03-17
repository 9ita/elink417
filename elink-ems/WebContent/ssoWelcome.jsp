<%@page language="java" contentType="text/html; charset=utf-8"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceType"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@page import="com.eactive.eai.common.util.SystemUtil"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@include file="/jsp/common/include/localemessage.jsp"%>
<c:set var="themeColor" value="<%=System.getProperty(\"theme.color\")%>" scope="application" />
<!DOCTYPE html>
<html>
<head>
	<META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8">
	<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
	<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">
	<link rel="icon" href="<c:url value="/img/ic_eai_favi_${themeColor}.png"/>" type="image/ico" sizes="16x16" />
	<jsp:include page="/jsp/common/include/css.jsp" />
	<jsp:include page="/jsp/common/include/script.jsp" />
	<script>
	$(document).ready(function() {
		
		debugger;
	
		var ssotokenValue = "";
		var cookieList = [];
		
		cookieList = document.cookie.split("; ");
		
		for(var i = 0; i < cookieList.length; i++) {
			var cookieName = cookieList[i].split("=")[0];
			var cookieValue = cookieList[i].split("=")[1];
			
			if(cookieName=="ssotoken") {
				ssotokenValue = cookieValue;
			}
		}
		
		if(ssotokenValue == "") {
			
			alert("사용자 인증정보 오류입니다 : ssotoken is null");
			//window.history.back();
			
		} else {
			
			var loginForm = document.createElement("form");
			var tokenInput = document.createElement("input");
			
			loginForm.method = "POST";
			loginForm.action = '<c:url value="/ssoLogin.do"/>';
			
			tokenInput.name = "ssoToken";
			tokenInput.value = ssotokenValue;
			
			loginForm.appendChild(tokenInput);
			
			document.body.appendChild(loginForm);
			
			loginForm.submit();
			
		}
	});
	</script>
</head>
<body>
	토큰 수동입력
	<br>
	<form method="post" action='<c:url value="/ssoLogin.do"/>'>
		<input type="text" name="ssoToken"/>
	</form>
</body>
</html>