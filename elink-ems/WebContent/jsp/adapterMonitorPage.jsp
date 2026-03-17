<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>

<script type="text/javascript" src="<%=request.getContextPath()%>/js/jquery-1.7.2.min.js"></script>
<script language="JavaScript" type="text/JavaScript">
	
	var xmlhttp 	= false ;  //ajax request 
	var hostIp      = window.location.hostname;
	var hostPort    = "30711";
	var urlBase 	= "http://"+hostIp+":"+hostPort +"<%=request.getContextPath()%>/jsp/adapterProcController.jsp" ;
	var ing = 0;
	var end = 100;
	
	var reqAjaxIn   = null ;
	var reqAjaxOut  = null ;
	var reqAjaxComm = null ;
	var reqAjaxOpen = null ;
			
	function init() {
		var reqAjax = null ;
	    try {
	    	reqAjax = new XMLHttpRequest();
	    } catch ( trymicrosoft ) {
	    	try {
			    reqAjax = new ActiveXObject("Msxml2.XMLHTTP");
			} catch ( othermicrosoft ) {
				try {
					reqAjax = new ActiveXObject("Microsoft.XMLHTTP");
				} catch ( failed ) {
					reqAjax = false ;
				}
			}
		}

	    if (!reqAjax)
	    	alert("Error initializeing XMLHttpRequest!");

	    //requsetInfo();
	    return reqAjax;
	}
	
	function requsetInfo(instType) {
//		var reqUrl = urlBase + "?instType=INST2";
//		var reqAjaxObject = getAjaxObject("INST2");
//	    reqAjaxObject.open("GET", reqUrl, true);
//	    reqAjaxObject.onreadystatechange = responseIn;
//	    reqAjaxObject.send(null);
	    
//	    reqAjaxObject = null;
	    
//	    reqUrl = urlBase + "?instType=INST4";
//	    reqAjaxObject = getAjaxObject("INST4");
//	    reqAjaxObject.open("GET", reqUrl, true);
//	    reqAjaxObject.onreadystatechange = responseOut;
//	    reqAjaxObject.send(null);
	    
//	    reqAjaxObject = null;

		var reqUrl = urlBase + "?instType=" + instType;
		
		var reqAjaxObject = getAjaxObject(instType);
	    reqAjaxObject.open("GET", reqUrl, true);
	    if ( instType == "NSG" )
	    	reqAjaxObject.onreadystatechange = responseIn;
	    else if ( instType == "DSG" )
	    	reqAjaxObject.onreadystatechange = responseOut;
	    else if ( instType == "GSG" )
	    	reqAjaxObject.onreadystatechange = responseComm;
	    else if ( instType == "ASG" )
	    	reqAjaxObject.onreadystatechange = responseOpen;
	    
	    reqAjaxObject.send(null);
	    
	    reqAjaxObject = null;
	}
	
	function getAjaxObject(type) {
		if ( type == "NSG" )
			return reqAjaxIn;
		if ( type == "DSG" )
			return reqAjaxOut;
		if ( type == "GSG" )
			return reqAjaxComm;
		if ( type == "ASG" )
			return reqAjaxOpen;
	}
	
	function responseIn() {
		var resText = getAjaxData("NSG");
		if ( resText != null )
        	document.getElementById('nao_status_tab').innerHTML = resText;
        resText = null;
	}
	
	function responseOut() {
		var resText = getAjaxData("DSG");
		if ( resText != null )
        	document.getElementById('dao_status_tab').innerHTML = resText;
        resText = null;
        
	}
	
	function responseComm() {
		var resText = getAjaxData("GSG");
		if ( resText != null )
        	document.getElementById('kao_status_tab').innerHTML = resText;
        resText = null;
	}
	
	function responseOpen() {
		var resText = getAjaxData("ASG");
		if ( resText != null )
        	document.getElementById('aao_status_tab').innerHTML = resText;
        resText = null;
	}
	
	function getAjaxData(type) {
		var xmlhttp = getAjaxObject(type);
		
		if(xmlhttp.readyState == 4) 
	    {
	    	if(xmlhttp.status == 200) 
	        {
	        	// 데이터 존재
	            var resText = xmlhttp.responseText;
	            //document.getElementById('nao_status_tab').innerHTML = resText;
	        }
	        else
	        {
	        	alert("EAI 기관 정보 조회 페이지 요청시 에러가 발생하였습니다!!!! \n EAI 담당자에게 문의하여주시기 바랍니다.");
	            // 데이터 없음
	            //document.getElementById('dataTable').innerHTML = "";
	        }
	    }
	    
	    return resText;
	 }
	
	function go(){
	 document.all.Prog_bar_1.style.width = (ing+1)/end*100+"%";
	  //ing+1 하는이유는 (ing+1)/end*100  =0 이되면 에러가 나기 때문
	  ing++;
	  if ( ing < end ) {
	  	setTimeout("go();", 100);
	  } else {
	  	ing = 1;
	  	setTimeout("go();", 100);
	  }
	}
	
</script>

<html>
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
.main_innertable {
  border           : solid;
  border-color     : #000000;
  border-width     : 0px 0px 0px 0px;
  background-color : #FFFFFF;
  text-align       : left;
  table-layout     : fixed;
  color            : #000000;
  font             : bold 12px Tahoma;
}
.adapter_innertable {
  border           : solid;
  border-color     : #123456;
  border-width     : 0px 0px 0px 0px;
  background-color : #FFFFFF;
  text-align       : center;
  color            : #000000;
  font             : bold 12px Tahoma;
}
.main_head {
  background-color : #CCCCCC;
  font             : bold 12px Tahoma;
}
.main_body {
  background-color : #000033;
  text-align       : left;
  font             : 12px Tahoma;
}

.main_body2 {
  background-color : #FFFFFF;
  text-align       : left;
  font             : 12px Tahoma;
}

</style>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<title>EAI ADAPTER INFOMATION PAGE</title>
</head>
<body class="tableBoxBg01" onload="javascript:init();">
	<div id="mainPanel" >
	<table height="100%" width="100%" cellspacing="1" cellpadding="0" border="0" class="main_table">
		<tr class="main_head">
			<th height="30px" width="10%"> <%= localeMessage.getString("adptMoniPage.sevrName") %> </th>
			<th width="90%"> <%= localeMessage.getString("adptMoniPage.adptrInfoCtnt") %> </th>
		</tr>
		<tr class="prog_bar">
			 <td align="center" bgcolor="#EEEEEE"><%= localeMessage.getString("adptMoniPage.DataCollect") %> </td>
			    <td bgcolor="#ffffff"><table id ="Prog_bar_1" align="left" width="100%"  height="10" border="0" cellpadding="0" cellspacing="0" bgcolor="#428EA1">
			    <tr>
			  	<td width="60%" style="filter:progid:DXImageTransform.Microsoft.Gradient(startColorStr='#32788A', endColorStr='#5DB4CA', gradientType='1')"></td>
			  	<td width="40%" style="filter:progid:DXImageTransform.Microsoft.Gradient(startColorStr='#5DB4CA', endColorStr='#32788A', gradientType='1')"></td>
			</tr>
			</table>
		</tr>
		<tr class="main_innertable">
			<td height="100px" align="center" class="main_head" > <%= localeMessage.getString("adptMoniPage.intn") %> </td>
			<td> <div id="nao_status_tab" >
			</div>
			</td>
		</tr>
		<tr class="main_innertable">
			<td height="100px" align="center" class="main_head" > <%= localeMessage.getString("adptMoniPage.extn") %> </td>
			<td> <div id="dao_status_tab" >
			</div>
			</td>
		</tr>
		<tr class="main_innertable">
			<td height="100px" align="center" class="main_head" > <%= localeMessage.getString("adptMoniPage.jtNetwk") %> </td>
			<td> <div id="kao_status_tab" >
			</div>
			</td>
		</tr>
			<tr class="main_innertable">
			<td height="100px" align="center" class="main_head" > <%= localeMessage.getString("adptMoniPage.openBk") %> </td>
			<td> <div id="aao_status_tab" >
			</div>
			</td>
		</tr>
	</table>
	</div>
	<script>
		reqAjaxIn   = init();
		reqAjaxOut  = init();
		reqAjaxComm = init();
		reqAjaxOpen = init();
		setInterval("requsetInfo('NSG');", 10000);	//내부
		setInterval("requsetInfo('DSG');", 10000);	//대외
		setInterval("requsetInfo('GSG');", 10000);	//공동망
		setInterval("requsetInfo('ASG');", 10000);	//오픈
		//setTimeout("go();",10);
	</script>
	<%--
	int start = 0;
	int end   = 100;
	for( int i = start ; i < end ; i ++ ) {
 		out.println("<script>go("+i+","+end+")</script>");

	 //상태진행바의 진행 로직을 실행하는부분
	Thread.sleep(20);
 	//로직 끝

 	out.flush() ;
	}
	--%>
</body >
</html>