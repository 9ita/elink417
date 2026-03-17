<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>

<script language="javascript" >
var url      = '<c:url value="/onl/admin/common/adapterInstMan.json" />';
var url_view = '<c:url value="/onl/admin/common/adapterInstMan.view" />';

$(document).ready(function() {
	
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'POPUP_LIST',
			engineUrl : '${param.engineUrl}',
			adptGrp : decodeURIComponent('${param.adptGrp}'),
			adptName : decodeURIComponent('${param.adptName}')
		},
		success : function(result) {
			$("#root").append(result);
		},
		error : function(jqXHR, textStatus, errorThrown, e) {
			$("#root").append(jqXHR.responseText);
		}
	});
	
});

</script>
</head>
	<body>		
		<div id="root"></div>
	</body>	
</html>

