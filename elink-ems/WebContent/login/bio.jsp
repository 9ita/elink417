<%-- <%@ page language="java" contentType="text/html" pageEncoding="utf-8"%>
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
<HTML>
<HEAD>
<META http-equiv="Content-Type" content="text/html; charset=utf-8">
<META name="GENERATOR" content="IBM WebSphere Studio">
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet" type="text/css">
<TITLE>생체인증</TITLE>
<script language="javascript" src="authentication.js">
</script>
<script language='javascript'>

function capture()
{
	var err
	// Check ID is not NULL
	if ( document.input.userId.value == '' )
	{
		alert('Please enter user id !');
		return(false);
	}
	try // Exception handling
	{
		// Open device. [AUTO_DETECT]
		// You must open device before capture.
		DEVICE_FDP02 = 1;
		DEVICE_FDU01 = 2;
 
		DEVICE_AUTO_DETECT = 255;
		var objDevice = document.objNBioBSP.Device;
		var objExtraction = document.objNBioBSP.Extraction;
		objDevice.Open(DEVICE_AUTO_DETECT);
		err = objDevice.ErrorCode; // Get error code
		if ( err != 0 ) // Device open failed
		{
			alert('Device open failed !');
			return(false);
		}
		// Enroll user's fingerprint.
		objExtraction.Capture();
		err = objExtraction.ErrorCode; // Get error code
		if ( err != 0 ) // Enroll failed
		{
			alert('Capture failed ! Error Number : [' + err + ']');
			objDevice.Close(DEVICE_AUTO_DETECT);
			return(false);
		}
		else // Capture success
		{
			// Get text encoded FIR data from NBioBSP module.
			document.input.userFinger.value = objExtraction.TextEncodeFIR;
			alert('Capture success !');
		}
		// Close device. [AUTO_DETECT]
		objDevice.Close(DEVICE_AUTO_DETECT);
		objExtraction = 0;
		objDevice = 0;
	} // end try
	catch(e)
	{
		alert(e.message);
 		return(false);
	}
	
	login();
}


function login(){
	var GTGBAtx = new ActiveXObject("GTGBClientAtx.GTBGClient");
	document.login.sessionKey.value = GTGBAtx.getCryptoSessionKey();
	document.login.parameters.value = GTGBAtx.makeBAMParameter(document.input.userId.value, document.input.userFinger.value);
	document.login.submit();

}

</script>

</HEAD>
<BODY>


<BODY onLoad="javascript:setupAuthenticathion('<%=challengeDTO.getAuthenMode() %>', '<%=util.isFirstAuthenType() %>')" topmargin="1">
<form name="input" action="<%=request.getContextPath() %>/LoginServlet?method=bioProcess" method=post target="_self">
	<INPUT type="hidden" name="challenge" value="<%=challengeDTO.getChallenge() %>" /> 
	<INPUT type="hidden" name="challengeToken" value="<%=challengeDTO.getSecureToken() %>" />
	<INPUT type="hidden" name="serverCryptoKey"	value="<%=challengeDTO.getServerCryptoKey() %>" />
	<input type="hidden" name="userFinger" value="">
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
            <td height="80" align="center"><table width="184" height="80" border="0" cellpadding="0" cellspacing="0" class="itemtext">
              <tr>
                <td>&nbsp;</td>
                <td align="center">&nbsp;</td>
              </tr>
              <tr>
                <td width="50" align="center">행번</td>
                <td align="center"><input name="userId" type="text" onMouseOver="this.style.backgroundColor='#EAF9E0'; this.style.color='#666666'" 
			onmouseout="this.style.backgroundColor='#FFFFFF'; this.style.color='#666666'" size="15" maxlength="15"></td>
              </tr>
            </table></td>
            </tr>
          
          <tr>
            <td height="10"><img src="./img/login_line.gif" width="294" height="10"></td>
            </tr>
          <tr>
            <td height="55" align="center"><a href="#" onFocus="this.blur()"><img src="./img/login_bt_bio.gif" width="184" height="36" border="0" onClick="capture()"></a></td>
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
        <td align="center"><span class="message">보안 세션이 종료되었습니다. 재 로그인 해 주십시오.</span></td>
      </tr>
    </table></td>
  </tr>
  <tr>
    <td height="45" align="center" background="./img/login_bg_bottom.gif" bgcolor="#FFFFFF"><img src="./img/login_copyright.gif" width="368" height="45"></td>
  </tr>
</table>
</body>
</form>

<%if(challengeDTO.getAuthenMode().equals("0")) { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=multiLoginProcess" method=post target="_self">
<% } else { %>
		<form name="login" action="<%=request.getContextPath() %>/LoginServlet?method=bioProcess" method=post target="_self">
<% } %>


<INPUT type="hidden" name="sessionKey" value="">
<INPUT type="hidden" name="parameters" value="">
</form>



<OBJECT classid="CLSID:F66B9251-67CA-4d78-90A3-28C2BFAE89BF"
height=0 width=0
id="objNBioBSP"
name="objNBioBSP">
</OBJECT>

</BODY>
</html>
 --%>