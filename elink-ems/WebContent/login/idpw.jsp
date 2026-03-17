<%-- <!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.kbstar.wse.agent.model.ChallengeRecvMsg" %>
<%@ page import="com.kbstar.wse.agent.message.HttpUserResponseUtil" %>
<%
	response.setHeader("Pragma","no-cache"); 
	response.setHeader("Cache-Control","no-cache"); 
	String initType = (String)session.getAttribute("initType");
	ChallengeRecvMsg challengeDTO = (ChallengeRecvMsg)session.getAttribute("challengeDTO");
	if (challengeDTO == null) {
		response.sendRedirect(request.getContextPath() + "/LoginServlet?method=preChallenge");
		return;
	}
	HttpUserResponseUtil util = new HttpUserResponseUtil(request);
%> 
<html>
<HEAD>
<META http-equiv="Content-Type" content="text/html; charset=utf-8">
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/MCI.css" rel="stylesheet" type="text/css">
<title>KB 통합권한관리 시스템</title>
<script language="javascript" src="authentication.js"></script>
<script language="javascript">
function pwdUpdate(){
	var w = 360;
	var h = 498;
	
	leftPosition = (screen.width)?(screen.width-w)/2 : 100;
	topPosition = (screen.height)?(screen.height-h)/2 : 100;
	window.open('<%=request.getContextPath()%>/LoginServlet?method=idpwUpdate','', 'width='+w+',height='+h+',scrollbars=no, toolbar=no, top='+topPosition+', left='+leftPosition+',noresize');
	
}

function cryptoAuthorizationParameters(form) {
	var values = "";
	
	for(i = 0; i < form.elements.length; i++) {
		values += form.elements[i].name + "=";
		values += form.elements[i].value + "&";
	}
	
	return values;
}
</script>
</head>
<BODY onLoad="javascript:setupAuthenticathion('<%=challengeDTO.getAuthenMode() %>', '<%=util.isFirstAuthenType() %>')" 
oncontextmenu="return false" codragstart="return false" onselectstart="return false" background="img/image/login_bg.jpg">
<form name="input" action="<%=request.getContextPath() %>/LoginServlet?method=idpwProcess" method=post target="_self">
<center>
  <div style="padding-top:111px;"> 
    <table width="554" border="0" align="center" cellpadding="0" cellspacing="0">
      <tr> 
        <td height="27" align="right" valign="top"><img src="img/image/image_top.gif" width="223" height="12"></td>
      </tr>
      <tr> 
        <td width="554" height="273" valign="top" background="img/image/login_box_bg_02.jpg"> 
          <div style="padding-top:145px;padding-right:50px;"> 
            <table width="189" height="47" border="0" align="right" cellpadding="0" cellspacing="0">
              <tr> 
                <td width="32" height="25" align="left"><img src="img/image/login_img_id.gif" width="22" height="13"></td>
                <td colspan="3" align="left"> 
                  <input name="userId" type="text" class="inputBox" style="width:153px;height:18;" maxlength="15">
                </td>
              </tr>
              <tr> 
                <td align="left"><img src="img/image/login_butn_05.gif" width="26" height="13"></td>
                <td colspan="3"> 
                  <input name="userPassword" type="password" class="inputBox"style="width:153px;height:18;" maxlength="15">
                </td>
              </tr>
              <tr> 
                <td height="30" align="right">&nbsp;</td>
                <td><a href="javascript:loginIDPW()" onFocus="this.blur()"><img src="img/image/login_butn_03.gif" width="63" height="20" border="0"></a></td>
                <td>&nbsp;</td>
                <td><a href="javascript:pwdUpdate()" onFocus="this.blur()"><img src="img/image/login_butn_04.gif" width="90" height="20" border="0"></a></td>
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
<INPUT type="hidden" name="challenge" value="<%=challengeDTO.getChallenge() %>" /> 
<INPUT type="hidden" name="challengeToken" value="<%=challengeDTO.getSecureToken() %>" />
<INPUT type="hidden" name="serverCryptoKey"	value="<%=challengeDTO.getServerCryptoKey() %>" />
</form>

<%if(challengeDTO.getAuthenMode().equals("0")) { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=multiLoginProcess" method=post target="_self">
<% } else { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=idpwProcess" method=post target="_self">
<% } %>

<INPUT type="hidden" name="sessionKey" value="">
<INPUT type="hidden" name="parameters" value="">
</form>
<script>
	// 2008.01.14 김태련 - 패스워드 초기화 에러 났을 경우 1회만 자동으로 패스워드 초기화 화면을 보여준다.
	// 							- 다시 pwd 등록 버튼을 눌렀을 경우에도 초기화 화면을 볼수는 없다.
	if("<%=initType %>" == "yes"){
		pwdUpdate();
	}
</script>

</body>
</html>
 --%>