<%-- <%@ page import="com.kbstar.wse.authentication.business.LoginDTO" %>
<%
	LoginDTO loginDTO = (LoginDTO)session.getAttribute("loginDTO");
	String returnURL = (String) session.getAttribute("returnURL");
	String isRemoteReq = (String) session.getAttribute("isRemoteReq");	
	
	// invalidate in remoteAuthenServer case 
	if("Y".equals(isRemoteReq)) {
		session.invalidate();
	}

%>
<HTML>
<HEAD>
<script language="javascript" src="<%=request.getContextPath() %>/login/authentication.js"></script>

<script language="javascript">
function saveAndGo() {
	/*
	alert('isRemoteReq : <%=isRemoteReq%>');
	if("<%=isRemoteReq%>" == "Y") {
		alert('Session is Invalidated!!!');
	}
	alert('Saving SecureToken');
	*/
    successAuthentication('<%=loginDTO.getSecureToken()%>',  '<%=loginDTO.getSessionId()%>', '<%=loginDTO.getUserInfo()%>'	);	
	//alert('Saved SecureToken Successfully');
	top.location = '<%=returnURL%>';
}
</script>

</HEAD>
<BODY onLoad="saveAndGo()">
</BODY>
</HTML> --%>