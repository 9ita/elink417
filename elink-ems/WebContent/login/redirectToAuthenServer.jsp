<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%
	//String authPath = (String)request.getAttribute("authPath");
	//String returnURL = (String)request.getAttribute("returnURL");
	String authPath = (String)session.getAttribute("authPath");
	String returnURL = (String)session.getAttribute("returnURL");

	session.invalidate();
%>

<HTML>
<HEAD>
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet"
	type="text/css">
<TITLE></TITLE>
<script language="javascript">
	function goLocation() {
		//alert("세션이 종료되었습니다.");
		//if(confirm("세션이 종료되었습니다." + "\nauthPath : <%=authPath%>" + "\nreturnURL: <%=returnURL%>"    )) {
		
		//alert('isRemoteReq : ' + document.goForm.isRemoteReq.value);
		//if(confirm("인증서버로 이동합니다." + "\nauthPath : " + document.goForm.action + "\nreturnURL: " + document.goForm.returnURL.value    )) {
			document.goForm.submit();
		//}
	}
</script>
</HEAD>

<BODY onLoad="javascript:goLocation();">
<form method="post" action="<%=authPath%>/index.jsp" name="goForm" target="_top">
<input type="hidden" name="returnURL"  value="<%=returnURL%>">	
<input type="hidden" name="isRemoteReq"  value="Y">	
</form>
</BODY>
</HTML>
