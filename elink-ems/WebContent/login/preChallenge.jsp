<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>

<%
	String challenge = (String)request.getAttribute("challenge");
	String serverCryptoKey = (String)request.getAttribute("serverCryptoKey");
	String returnURL = (String)session.getAttribute("returnURL");
	String isRemoteReq = (String)session.getAttribute("isRemoteReq");	
	String loginType = (String)request.getAttribute("loginType");
	
%>

<HTML>
<HEAD>
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet"
	type="text/css">
<TITLE></TITLE>
<script language="javascript">
function preResponse(){
	var GTGBAtx = null;
	try {
		GTGBAtx = new ActiveXObject("GTGBClientAtx.GTBGClient");	
		GTGBAtx.setServerPublicKey(document.input.serverCryptoKey.value);
		document.login.sessionKey.value = GTGBAtx.getCryptoSessionKey();
		document.login.parameters.value = GTGBAtx.makePreParameter(document.input.challenge.value);
		document.login.userInfo.value = GTGBAtx.getUserInfo();
		document.login.submit();
	}
	catch (e) {
		//alert("보안 Client가 설치되어 있지 않습니다.");
		top.location = 'login/install.html';
	}
}
</script>
</HEAD>

<BODY onLoad="preResponse()" oncontextmenu="return false" codragstart="return false" onselectstart="return false">
<%
	if( returnURL == null || "".equals(returnURL) ) {
%>
<table width="100%" height="100%" border="0" cellpadding="0" cellspacing="0">
  <tr>
    <td height="100" align="center" background="login/img/cert_ing_top_bg.gif"><img src="login/img/cert_ing_top.gif" width="654" height="100" border="0"></td>
  </tr>
  <tr>
    <td align="center" valign="middle">
   	 <img src="login/img/image/loading_login.gif">
   </td>
  </tr>
  <tr>
    <td height="45" bgcolor="#E2E3C5"><img src="login/img/cert_ing_copyright.gif" width="389" height="45"></td>
  </tr>
</table>
<%
	}
%>

<form name="input" action="<%=request.getContextPath() %>/LoginServlet?method=checkAuthentication" method=post target="_self">
	<INPUT type="hidden" name="challenge" value="<%=challenge %>" /> 
	<INPUT type="hidden" name="serverCryptoKey"	value="<%=serverCryptoKey %>" />
</form>
<% 
if(loginType.equals("P") || loginType.equals("S") || loginType.equals("B") || loginType.equals("L")){
%>
<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=checkAuthentication" method=post target="_self">
<%
} else if(loginType.equals("I") || loginType.equals("T")) {
%>
<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=challenge" method=post target="_self">
<%
}
%>
<INPUT type="hidden" name="sessionKey" value="">
<INPUT type="hidden" name="parameters" value="">
<INPUT type="hidden" name="userInfo" value="">
<INPUT type="hidden" name="returnURL" value="<%=returnURL%>">
<INPUT type="hidden" name="isRemoteReq" value="<%=isRemoteReq%>">
</form>
</BODY>
</HTML>
