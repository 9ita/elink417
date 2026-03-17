<%@page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
	//마지막 로그인일시
	String LastLoginYms = "";

	if(session.getAttribute("LastLoginYms") != null){
		LastLoginYms = (String)session.getAttribute("LastLoginYms");
	}
	
	if(!"".equals(LastLoginYms.trim())){
		LastLoginYms = LastLoginYms.substring(0, 4)+"년 "+LastLoginYms.substring(4, 6)+"월 "+LastLoginYms.substring(6, 8)+"일 "
				+LastLoginYms.substring(8, 10)+"시 "+LastLoginYms.substring(10, 12)+"분 "+LastLoginYms.substring(12, 14)+"초";
	}

 	session.removeAttribute("LastLoginYms");
%>
<html>
<head>
	<META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8">
	<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
	<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">
	<title>Login Time</title>		
	<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/web_ui.css"/>"/>
<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/theme_${themeColor}.css"/>" />
<script language="javascript" src="<c:url value="/js/jquery-1.12.1.min.js"/>"></script>
<script language="javascript" src="<c:url value="/js/prefixfree.min.js"/>"></script> 
<script language="javascript" >
$(document).ready(function() {
	$("#btn_close").click(function(){
		window.close();
	});
});	
	
</script>	
</head>
<body>
<!-- <div class="right_box"> -->
<div>
<table class="search_condition">
<tr>
	<th>마지막 로그인일시</th>						
</tr>
<tr>
	<td>
	<div align="center">
		&nbsp;<br>
		<%=LastLoginYms %>
		&nbsp;<br>
		&nbsp;<br>
		<img src="<c:url value="/img/btn_close.png"/>" style="cursor:pointer;" alt="" id="btn_close" level="R" />
		&nbsp;<br>
		&nbsp;<br>
	</div>
	</td>
</tr>	

</table>
<!-- <div class="search_wrap">
</div> -->
</div>
<!-- 	</div>end right_box -->
	</body>
</html>

