<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*"%><!--
	MCI 모니터링 상의 타임아웃 조회 페이지에서 간략한 대외기관 정보 및 연락처를 조회가능하도록
	GUID를 통해  EAI 대외 및 공동망 서버에서 로그를 조회하여 화면에 뿌려주는 역할을 하는 JSP 
	Author : SH. CHAE
 -->
<%
 String imgSrc = request.getContextPath() + "/jsp/ServerConnect.gif";
 String mciGuid = request.getParameter("guid");
%>

<head>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<title> 대외기관 정보 조회 </title>

<script language="JavaScript" type="text/JavaScript">
	
	var xmlhttp 	= false ;  //ajax request 
		
	function getInfo(guid) {
		
		var hostIp      = window.location.hostname;
	    var hostPort    = "30711";
	    var url         = "http://"+hostIp+":"+hostPort + "/monitoring/jsp/detailOsidInstInfoMore.jsp?guid=" + escape(guid);
	    
	    try {
	    	xmlhttp = new XMLHttpRequest();
	    } catch ( trymicrosoft ) {
	    	try {
			    xmlhttp = new ActiveXObject("Msxml2.XMLHTTP");
			} catch ( othermicrosoft ) {
				try {
					xmlhttp = new ActiveXObject("Microsoft.XMLHTTP");
				} catch ( failed ) {
					xmlhttp = false ;
				}
			}
		}

	    if (!xmlhttp)
	    	alert("Error initializeing XMLHttpRequest!");

	    xmlhttp.open("GET", url, true);
	    xmlhttp.onreadystatechange = response;
	    xmlhttp.send(null);
	    
	}
	
	function response() {
		if(xmlhttp.readyState == 4) 
	    {
	    	if(xmlhttp.status == 200) 
	        {
	        	// 데이터 존재
	            var resText = xmlhttp.responseText;
	            //alert(resText);
	            document.getElementById('dataTable').innerHTML = resText;
	        }
	        else
	        {
	        	alert("EAI 기관 정보 조회 페이지 요청시 에러가 발생하였습니다!!!! \n EAI 담당자에게 문의하여주시기 바랍니다.");
	            // 데이터 없음
	            //document.getElementById('dataTable').innerHTML = "";
	        }
	    }
	}
	
	function showDetailInfo(current, e) {
		elm = document.getElementById("showInfo");
		
		if ( elm.style.visibility != "hidden" ) {
			elm.style.visibility = "hidden";
		}
		else { 
			elm.style.visibility = "visible";
		}
	}
</script>

<style>

.tableBoxBg01	{background: #000033 url(../image/box/tableBoxBg.jpg) repeat-y top left; margin-top:5px; margin-left:5px;}

.obstacleBox{ width:100%; height: 154px; margin-top:5px}


.main_control {
  color            : #ccc;
  font             : bold 14px Tahoma;
}

.main_table {
  border           : solid;
  border-color     : #000000;
  border-width     : 0px 0px 0px 0px;
  background-color : #000033;
  text-align       : center;
  table-layout     : fixed;
  color            : #000000;
  font             : bold 12px Tahoma;
}
.main_head {
  background-color : #CCCCCC;
  font             : bold 12px Tahoma;
}
.main_body {
  background-color : #FFFFFF;
  font             : 12px Tahoma;
}
</style>
</head>

<body class="tableBoxBg01" onload="javascript:getInfo('<%=mciGuid %>');">
<div>
	<div id="dataTable">
		<table cellspacing="1" cellpadding="0" border="0" class="main_table">
		<tr  class="tableBoxBg01">
			<td height="120" width="535" align="center" valign="middle">
				</br>
				<img src="<%=imgSrc%>"></img> 
			</td>
		</tr>
	</div>
</div>
</body>
</html>

