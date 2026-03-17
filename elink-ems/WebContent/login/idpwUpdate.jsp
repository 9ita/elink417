<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%
	response.setHeader("Pragma","no-cache"); 
	response.setHeader("Cache-Control","no-cache"); 
	String errorMsg = (String)session.getAttribute("ErrorMsg");
	String updateType = (String)session.getAttribute("updateType");
	
	if(errorMsg != null) {
		session.removeAttribute("ErrorMsg");
	}
	if(updateType != null) {
		session.removeAttribute("updateType");
	}
	
%> 
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<HTML>
<HEAD>
<META http-equiv="Content-Type" content="text/html; charset=utf-8">
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="./theme/MCI.css" rel="stylesheet" type="text/css">
<TITLE>패스워드 변경</TITLE>
<SCRIPT language="javascript">
<jsp:include page ="checkPage.js" />
</SCRIPT>
<SCRIPT language="javascript">
var message ="<%=errorMsg%>";
var updateType = "<%=updateType%>";
function errorCheck()
{
	if( updateType == "YES"){	
		alert("패스워드 변경되었습니다.")
		self.close();	
	}else if(updateType == "BLOCK"){
		alert(message)
		self.close();
	}else if(message.length > 1 || updateType =="NO"){
		alert(message);	
	}
}

function updateSubmit(){
    var GTGBAtx = new ActiveXObject("GTGBClientAtx.GTBGClient");
	var id = document.block.userId.value;
	var info = document.block.jumin.value + document.block.jumin2.value;
	var pwd = document.block.userPwd.value;
	var newPwd =  document.block.newPwd.value
	var newPwd2 =  document.block.newPwd2.value
	
	if(id == null || id.length < 1){
		alert("사용자 아이디를 입력해주세요.");
		document.block.userId.value ="";
	}else if(info.length!= 13){
		alert("주민등록번호를 확인해 주세요.");	
		document.block.jumin.value ="";
		document.block.jumin2.value="";
	}else if(pwd.length < 6){
		alert("기존 패스워드를 확인해 주세요.");
		document.block.userPwd.value = "";
	}else if(!newPWDCheck(newPwd, newPwd2, id)){
		document.block.newPwd.value ="";
		document.block.newPwd2.value ="";
	}else{
		//주민등록번호 암호화.		
		var info2 = GTGBAtx.encryptRawPub(opener.document.input.serverCryptoKey.value, info);
		document.block.juminInfo.value = info2;
		document.block.submit();
	}
}
function cancel(){
	alert("패스워드 변경하지 않았습니다.");
	self.close();
}
</SCRIPT>
</HEAD>
<BODY bgcolor="#FFFFFF" text="#000000" leftmargin="0" topmargin="0" onLoad="winresizing(360);errorCheck()">
<form name="block" action="<%=request.getContextPath() %>/LoginServlet"> 
<table width="360"  border="0" cellspacing="0" cellpadding="0">
  <tr> 
    <td height="41" background="img/image/pop_img_tbg.gif"> 
      <div style="padding-left:10px;"><!--img src="img/image/d0_tit53.gif" width="211" height="18"-->
      <span class="fontwhitepop">패스워드 변경</span>
      </div>
    </td>
  </tr>
  <tr> 
    <td align="center"> 
      <div style="padding-top:20px;"> 
        <table width="340" border="0" cellpadding="0" cellspacing="1" class="tbln1">
          <tr> 
            <td width="110" height="27" align="center" class="tbln2">사용자아이디</td>
            <td class="tbln3" style="padding-left:10px;"> 
              <input type="text" name="userId" value="" size="16" style="width:100;height:18" class="inputBox">
            </td>
          </tr>
          <tr> 
            <td width="110" height="27" align="center" class="tbln2" >주민등록번호</td>
            <td class="tbln3" style="padding-left:10px;"> 
              <input type="text" name="jumin" value="" size="7" maxlength="6" style="width:50;height:18" class="inputBox">
              - 
              <input type="password" name="jumin2" value="" size="7" maxlength="7" style="width:60;height:18" class="inputBox">
            </td>
          </tr>
          <tr> 
            <td width="110" height="27" align="center" class="tbln2">기존패스워드</td>
            <td class="tbln3" style="padding-left:10px;"> 
              <input type="password" name="userPwd" value="" size="16" style="width:100;height:18" class="inputBox">
            </td>
          </tr>
          <tr> 
            <td width="110" height="27" align="center" class="tbln2">변경패스워드</td>
            <td class="tbln3" style="padding-left:10px;"> 
              <input type="password" name="newPwd" value="" size="16" style="width:100;height:18" class="inputBox">
            </td>
          </tr>
          <tr> 
            <td width="110" height="27" align="center" class="tbln2" >변경패스워드</td>
            <td class="tbln3" style="padding-left:10px;"> 
              <input type="password" name="newPwd2" value="" size="16" style="width:100;height:18" class="inputBox">
              [확인]</td>
          </tr>
        </table>
        <br>
        <table width="360" border="0" cellspacing="0" cellpadding="0">
          <tr> 
            <td height="42" align="center"><a href="javascript:updateSubmit();"><img src="img/image/butn_save.gif" width="51" height="22" border="0"></a></td>
          </tr>
          <tr> 
            <td height="10" align="center"></td>
          </tr>
        </table>
        <table width="340" height="182"  border="0" cellpadding="0" cellspacing="0" background="img/image/box_middle_02.gif">
          <tr> 
            <td width="9" height="10" align="left" valign="top" background="img/image/box_left_middle.gif"><img src="img/image/box_left_top.gif" width="9" height="10"></td>
            <td rowspan="3" align="center"> 
              <table width="90%"  border="0" cellspacing="0" cellpadding="0">
                <tr> 
                  <td height="25" align="left"><img src="img/image/icon_arrow_01.gif" align="absmiddle"><span class="fontbrown">패스워드 
                    정책 공지사항 </span></td>
                </tr>
                <tr> 
                  <td align="left">1.최소 6자리이상 입력<br>
                    2.첫글자는 문자로 시작<br>
                    3.특수 문자 입력 불가능<br>
                    4.숫자 문자 혼합하여 사용<br>
                    5.ID와 동일한 패스워드 사용 금지<br>
                    6.연속된 문자열 사용금지<br>
                    (ex. aaa, abc, cba)</td>
                </tr>
                <tr> 
                  <td height="20"></td>
                </tr>
              </table>
            </td>
            <td width="9" align="right" valign="top" background="img/image/box_right_middle.gif"><img src="img/image/box_right_top.gif" width="9" height="10"></td>
          </tr>
          <tr> 
            <td height="69" align="left" background="img/image/box_left_middle.gif"></td>
            <td align="right" background="img/image/box_right_middle.gif"></td>
          </tr>
          <tr> 
            <td height="10" align="left" valign="bottom" background="img/image/box_left_middle.gif"><img src="img/image/box_left_bottom.gif" width="9" height="10"></td>
            <td height="10" align="right" valign="bottom" background="img/image/box_right_middle.gif"><img src="img/image/box_right_bottom.gif" width="9" height="10"></td>
          </tr>
        </table>
        <table width="360" border="0" cellspacing="0" cellpadding="0">
          <tr> 
            <td height="20" align="center"></td>
          </tr>
        </table>
      </div>
    </td>
  </tr>
  <tr> 
    <td height="1" bgcolor="#bfb3a2"></td>
  </tr>
  <tr> 
    <td height="26" align="right" bgcolor="#f2ede6"> 
      <div style="padding-right:18px;"><a href="javascript:self.close()"><img src="img/image/butn_close.gif" width="40" height="12" border="0"></a></div>
    </td>
  </tr>
</table>
<input type="hidden" name="method" value="idpwUpdateProcess">
<input type="hidden" name="initType" value="no">
<input type="hidden" name="juminInfo" value="">
</FORM>
</BODY>
</HTML>
