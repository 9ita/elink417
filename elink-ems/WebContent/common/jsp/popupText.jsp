<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
	String xmlData = (String)request.getAttribute("param");%>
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
</head>
<body>
<!-- <div class="right_box"> -->
<div>
<table class="table_row" >
<tr>
	<th>XML º¸±â</th>						
</tr>
<tr>
	<td>
	<textarea type="text" name="xmlData" rows="40"><%=xmlData %></textarea>
	</td>
</tr>	
</table>
</div>
</body>
</html>

