<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ page language="java" contentType="application/vnd.ms-excel; charset=utf-8"%>

<%
	
	String file_name="SQL Result";
	String excelName = new String(file_name.getBytes(),"utf-8")+".xls";
	response.setContentType("application/vnd.ms-excel");
	response.setHeader("Content-Disposition", "attachment; filename="+excelName);
	response.setHeader("Content-Description", "SQL Result Data");
	response.setHeader("pragma", "no-cache");
	request.setCharacterEncoding("utf-8");
	response.setCharacterEncoding("utf-8");
	String result = request.getParameter("resultData"); 
 
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<script language="javascript" src="<c:url value="/common/js/common.js" />"></script>
 <jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/> 
<script language="javascript" >
</script>
</head>
	<body>
		<table border=1>
			<%=result %>
		</table>
	</body>
</html>


