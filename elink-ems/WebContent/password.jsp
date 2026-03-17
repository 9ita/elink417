<%@ page language="java" contentType="text/html; charset=utf-8"%>

<%@page import="com.eactive.eai.rms.common.datasource.DataSourceType"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib uri="http://www.springframework.org/tags" prefix="spring"%>
 <%@ include file="/jsp/common/include/localemessage.jsp" %>
 <c:set var="themeColor" value="<%=System.getProperty(\"theme.color\")%>" scope="application" />
<%
    String resultMsg = (String)session.getAttribute("resultMsg");
    session.removeAttribute("resultMsg");
    
    if( resultMsg == null ) {
      resultMsg = "";
    }
 %>

<html>
	<head>
		<META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8">
		<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
		<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">
		<link rel="icon" href="<c:url value="/img/ic_eai_favi_${themeColor}.png"/>"    type="image/ico" sizes="16x16" />
		<title></title>
		<jsp:include page="/jsp/common/include/css.jsp"/>
		<jsp:include page="/jsp/common/include/script.jsp"/>
		<script type="text/javascript">
        if( self.name == 'mainFrame' || self.name == 'leftFrame' || self.name == 'topFrame') {
			parent.window.location.href='<c:url value="/"/>';
		}
		
			function changePwd(){
				if ($("input[name=userId]").val() == null || $("input[name=userId]").val().trim().length == 0 ){
					alert("<%= localeMessage.getString("login.checkid") %>");
					$("input[name=userId]").trigger("focus");
					return;
				}
				if ($("input[name=password]").val() == null || $("input[name=password]").val().trim().length == 0 ){
					alert("<%= localeMessage.getString("login.checkpwd1") %>");
					$("input[name=password]").trigger("focus");
					return;
				}
			   if ($("input[name=password]").val().trim().length == 0){
				   alert("<%= localeMessage.getString("login.checkpwd2") %>");
				   return ;
			   }
			   if ($("input[name=changePassword]").val().trim().length == 0){
				   alert("<%= localeMessage.getString("login.checkpwd3") %>");
				   return ;
			   }	   
			   if ($("input[name=confirmPassword]").val().trim() != $("input[name=changePassword]").val().trim()){
				   alert("<%= localeMessage.getString("login.checkpwd4") %>");
				   return ;
			   }
			   if ($("input[name=userId]").val().trim() == $("input[name=changePassword]").val().trim()){
				   alert("<%= localeMessage.getString("login.checkpwd5") %>");
				   return ;
			   }				   
			   $("form").attr("action","<c:url value="/changePassword.do"/>");
			  
			   $("form").submit();	
			}	 	
		
		$(document).ready(function() {	

			$("input[name=changePassword]").keydown(function(event){
				if ( event.which == 13 ) {
					changePwd();
				}
			});	
			$("input[name=confirmPassword]").keydown(function(event){
				if ( event.which == 13 ) {
					changePwd();
				}
			});				
			$("img[name=change]").click(function(){
				changePwd();
			});	
			
		});
		
		</script>
	</head>
	<body>
	<table width="100%" height="100%" >
	<tr>
	<td valign="middle" width="100%">
	<form name="form" action="<c:url value="/login.do"/>" method="post">
	<table width="100%" align="center" cellspacing="0" border="0" cellpadding="0">
		<tr>
			<td align="center" valign="middle" height="90px">
			  <img src='<c:url value="/images/logo/logo-epb.gif"/>' align="middle" /><!-- logo-eactive.gif -->
			  <hr width="400"/>
		  </td>
		</tr>
		<tr>
		  <td>
			<table align="center" width="350" height="67" align="center" cellspacing="0" border="0" cellpadding="0" style="background-size:100% auto;" background='<c:url value="/login/img/image/login_tbox.gif"/>'>
		    		<tr width="100%">
						<td width="150" align="right" style="font:bold 13px;"><%= localeMessage.getString("login.userId") %>&nbsp;&nbsp;</td>
						<td width="120"><input type="text" name="userId" value="" style="width: 120px;" /></td>
						<td width="80">&nbsp;</td>
		    		</tr>
		    		<tr width="100%" >
						<td width="150" align="right" style="font:bold 13px;"><%= localeMessage.getString("login.password") %>&nbsp;&nbsp;</td>
						<td width="120"><input type="password" name="password" value="" style="width: 120px; " /></td>
						<td width="80" rowspan="3"><img name="change" style=" width: 73px;margin:2px 0px 0px 12px" src='<c:url value="/images/login/login_butn_04.png"/>'/></td>
		    		</tr>

					<tr >
						<td align="right" style="font:bold 13px;"><%= localeMessage.getString("login.changePassword") %>&nbsp;&nbsp;</td>
						<td><input type="password" name="changePassword" value="" style="width: 120px;"/></td>
					</tr>
					<tr >
						<td align="right" style="font:bold 13px;"><%= localeMessage.getString("login.confirmPassword") %>&nbsp;&nbsp;</td>
						<td>
							<input type="password" name="confirmPassword" value="" style="width: 120px;"/>
						</td>
					</tr>					
					
					<% if( !resultMsg.equals("") ){  %>
					<tr>
						<td style="background: #FFFEC1; font: bold; color: red" colspan="3"><%=resultMsg %></td>
					</tr>
					<% } %>
	      		</table>
	      		<table align="center" width="350" height="67" align="center" cellspacing="0" border="0" cellpadding="0">
 					<tr >
						<td align="left" style="font:bold 13px ;color:red; ">비밀번호 조건<br>1.7자 이상<br>2.문자,숫자,특수문자 2가지조합이상<br>3.동일문자반복금지<br>4.연속문자금지 &nbsp;&nbsp;</td>
					</tr>
	      		</table>		  

		  </td>		  
		</tr>

	</table>
	</form>
	</td></tr></table>
	</body>	

</html>

