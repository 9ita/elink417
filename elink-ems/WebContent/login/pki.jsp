<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%-- <%@ page import="com.kbstar.wse.agent.model.ChallengeRecvMsg" %>
<%@ page import="com.kbstar.wse.agent.message.HttpUserResponseUtil" %> --%>
<%
	response.setHeader("Pragma","no-cache"); 
	response.setHeader("Cache-Control","no-cache");
	/* ChallengeRecvMsg challengeDTO = (ChallengeRecvMsg)session.getAttribute("challengeDTO");
	if (challengeDTO == null) {
		response.sendRedirect(request.getContextPath() + "/LoginServlet?method=preChallenge");
		return;
	}
	HttpUserResponseUtil util = new HttpUserResponseUtil(request); */
%> 
<HTML>
<HEAD>
<META http-equiv="Content-Type" content="text/html; charset=utf-8">
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/MCI.css" rel="stylesheet" type="text/css">
<TITLE>PKI기반 인증</TITLE>
<script language="javascript" src="authentication.js">
</script>
<script language="javascript">
	var clickCount = "0";

	function onlyOneClick(){
		document.all.only.disabled = true;
		if(clickCount == "0"){
			clickCount = "1"
			authenticatePAM();
			if(clickCount == "0"){
				document.all.only.disabled = false;
			}
		} 
	}
</script>

</HEAD>
<%
	// 인증모드가 없을때 component에러로 던지기 위해 null 일때도 다중인증으로 우선 컴포넌트로 보낸다..
 	String mode = "1";
 	/* if(challengeDTO.getAuthenMode() == null){
 		mode = "1";
 	}else if(challengeDTO.getAuthenMode().equals("0")){
 		mode = "0";
 	} */
%>
<BODY onLoad="javascript:setupAuthenticathion('', '<%//=util.isFirstAuthenType() %>')" topmargin="1"
oncontextmenu="return false" codragstart="return false" onselectstart="return false" 
background="img/image/login_bg.jpg">
<center>
  <div style="padding-top:111px;"> 
    <table width="554" border="0" align="center" cellpadding="0" cellspacing="0">
      <tr> 
        <td height="27" align="right" valign="top"><img src="img/image/image_top.gif" width="223" height="12"></td>
      </tr>
      <tr> 
        <td width="554" height="262" valign="top" background="img/image/login_box_bg_02.jpg"> 
          <div style="padding-top:158px;padding-right:49px;"> 
            <table border="0" align="right" cellpadding="0" cellspacing="0">
              <tr> 
                <td align="center" id="only"><img src="img/image/login_butn_02.gif" width="190" height="47" border="0" onClick="javascript:onlyOneClick()" style="cursor: hand"> 
                </td>
              </tr>
            </table>
          </div>
        </td>
      </tr>
      <tr> 
        <td align="center"><img src="img/image/login_img_copyright.gif" width="304" height="8"></td>
      </tr>
    </table>
  </div>
</center>
<form name="input" action="/login/LoginServlet?method=pkiProcess" method=post target="_self">
	<INPUT type="hidden" name="challenge" value="<%//=challengeDTO.getChallenge() %>" /> 
	<INPUT type="hidden" name="challengeToken" value="<%//=challengeDTO.getSecureToken() %>" />
	<INPUT type="hidden" name="serverCryptoKey"	value="<%//=challengeDTO.getServerCryptoKey() %>" />
</form>
<%if(mode.equals("0")) { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=multiLoginProcess" method=post target="_self">
<% } else { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=pkiProcess" method=post target="_self">
<% } %>
<INPUT type="hidden" name="sessionKey" value="">
<INPUT type="hidden" name="parameters" value="">
</form>

</BODY>
</HTML>
