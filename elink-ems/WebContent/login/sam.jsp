<%@ page language="java" contentType="text/html; charset=utf-8"%>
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
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet"
	type="text/css">
<TITLE>비밀키기반 인증</TITLE>
<script language="javascript" src="authentication.js">
</script>
<script language="javascript">

function cryptoAuthorizationParameters(form) {
	var values = "";
	
	for(i = 0; i < form.elements.length; i++) {
		values += form.elements[i].name + "=";
		values += form.elements[i].value + "&";
	}
	
	return values;
}
</script>

</HEAD>
<%-- <BODY onLoad="javascript:setupAuthenticathion('<%=challengeDTO.getAuthenMode() %>', '<%=util.isFirstAuthenType() %>')" topmargin="1">
<form name="input" action="/WSE_ADMIN_BLOCKUSER/authentication.do?method=samLoginProcess" method=post target="_self">
	<INPUT type="hidden" name="challenge" value="<%=challengeDTO.getChallenge() %>" /> 
	<INPUT type="hidden" name="challengeToken" value="<%=challengeDTO.getSecureToken() %>" />
	<INPUT type="hidden" name="serverCryptoKey"	value="<%=challengeDTO.getServerCryptoKey() %>" />
	<table width="100%" height="100%" border="0" cellpadding="0" cellspacing="0">
  <tr>
    <td height="503" align="center" valign="bottom" background="./img/login_bg.gif"><table width="756" height="416" border="0" cellpadding="0" cellspacing="0">
      <tr>
        <td colspan="2"><img src="./img/login_top.gif" width="453" height="220" /></td>
        <td width="403" rowspan="2"><img src="./img/login_right.gif" width="303" height="416" /></td>
      </tr>
      <tr>
        <td width="159" height="196"><img src="./img/login_bottom.gif" width="159" height="196" /></td>
        <td width="294"><table width="100%" height="196" border="0" cellpadding="0" cellspacing="0" background="./img/login_pan_bg.gif" class="itemtext">
          <tr>
            <td height="101" align="center"><table width="243" height="80" border="0" cellpadding="0" cellspacing="0" class="itemtext">
              <tr>
                <td>행번</td>
                <td align="center"><input name="userId" type="text" onMouseOver="this.style.backgroundColor='#EAF9E0'; this.style.color='#666666'" 
			onmouseout="this.style.backgroundColor='#FFFFFF'; this.style.color='#666666'" size="15" maxlength="15"></td>
                <td align="center">&nbsp;</td>
              </tr>
              <tr>
                <td>출입카드번호</td>
                <td align="center"><input name="cardNumber" type="text" onMouseOver="this.style.backgroundColor='#EAF9E0'; this.style.color='#666666'" 
			onmouseout="this.style.backgroundColor='#FFFFFF'; this.style.color='#666666'" size="15" maxlength="15"></td>
                <td align="center"><a href="#" onFocus="this.blur()">
               
                <img src="./img/login_bt_pwcreate.gif" width="52" height="17" border="0" onClick="displayCard()"></a></td>
                
              </tr>

              <tr>
                <td>일회용 PW</td>
                <td align="center"><input name="id2" type="password" onMouseOver="this.style.backgroundColor='#EAF9E0'; this.style.color='#666666'" 
			onmouseout="this.style.backgroundColor='#FFFFFF'; this.style.color='#666666'" size="15" maxlength="15"></td>
                <td align="center">&nbsp;</td>
              </tr>
            </table></td>
            </tr>
          
          <tr>
            <td height="10"><img src="./img/login_line.gif" width="294" height="10"></td>
            </tr>
          <tr>
            <td height="55">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<a href="#" onFocus="this.blur()"><img src="./img/login_bt_login.gif" width="184" height="36" border="0" onClick="loginSAM()"></a></td>
            </tr>
          <tr>
            <td height="30">&nbsp;</td>
            </tr>
        </table></td>
      </tr>
    </table></td>
  </tr>
  <tr>
    <td align="center"><table width="700" height="40" border="0" cellpadding="0" cellspacing="0">
      <tr>
        <td align="center" class="message">보안 세션이 종료되었습니다. 재 로그인 해 주십시오.</td>
      </tr>
    </table></td>
  </tr>
  <tr>
    <td height="45" align="center" background="./img/login_bg_bottom.gif" bgcolor="#FFFFFF"><img src="./img/login_copyright.gif" width="368" height="45"></td>
  </tr>
</table>
</form>



<%if(challengeDTO.getAuthenMode().equals("0")) { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=multiLoginProcess" method=post target="_self">
<% } else { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=samProcess" method=post target="_self">
<% } %>

<INPUT type="hidden" name="sessionKey" value="">
<INPUT type="hidden" name="parameters" value="">
</form>

</BODY> --%>
</html>

