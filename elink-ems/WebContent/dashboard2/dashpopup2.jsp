<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*,com.eactive.eai.rms.onl.common.util.*,com.eactive.eai.rms.common.datasource.*,com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="com.eactive.eai.rms.common.context.MonitoringContext"%>
<%//@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>

<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");

	request.setCharacterEncoding("utf-8");

	String logTime = (String)session.getAttribute("logTime");
	String domainType = (String)session.getAttribute("domainType");
	String errorType = (String)session.getAttribute("errorType");
	String commDiv = (String)session.getAttribute("commDiv");
	String nodeIndex = (String)session.getAttribute("nodeIndex");
	Vector<String[]> logList = (Vector<String[]>)session.getAttribute("logList");

	session.removeAttribute("logTime");
	session.removeAttribute("domainType");
	session.removeAttribute("errorType");
	session.removeAttribute("commDiv");
	session.removeAttribute("nodeIndex");
	session.removeAttribute("logList");
	List<DataSourceType> dsList = DataSourceTypeManager.getOnlineDataSourceTypes();

%>

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>▣ <%= localeMessage.getString("dashPop.eaiErrNotiStaPop") %> ▣</title>
	<meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
	<script type="text/javascript" src="<%=request.getContextPath()%>/js/jquery-1.7.2.min.js"></script>
	<script type="text/JavaScript"><!--
	function doSubmit() {
		var logTime = document.frm.logTime.value;
		if(logTime.length == 5) {
			document.frm.submit();
		}
		else {
			alert("시간을 입력하세요");
			document.frm.logTime.focus();
		}
	}

	window.document.onkeydown = function() {
		if(event.keyCode==116 || event.keyCode == 13) {
			event.keyCode=505; // key 차단
			doSubmit();
			return false;
		}
	};

	//-->

	var showStatus = false;

	function goMainMenu(guid) {

		var turl = "<%=request.getContextPath()%>" + "/top_04.do?mainPage=/monitoring/onl/transaction/tracking/trackingMan.view&menuId=0302001&serviceType=" + "<%=domainType%>";

		localStorage.setItem("guid", guid);

		try {
			if(parent.opener.parent.opener.mainFrame.hasChild) {
				alert("로그 팝업창 종료 후 검색해주세요.");
			} else {
				parent.opener.parent.opener.topFrame.location.href= turl;
			}

// 		parent.opener.parent.opener.mainFrame.location.href= surl;
		} catch(e) {

// 		alert(e);
			var tail = window.parent.name;
			tail = tail.substr(tail.length-1);
			var RMSOnline = window.open(url,'RMSOnline' + tail);
			RMSOnline.moveTo(0, 0);
			RMSOnline.resizeTo(screen.availWidth, screen.availHeight);

		}
	}


	function showDetailInfo(current, msg, type, adt){

		var elm = document.getElementById("tooltip");

		if ( showStatus == true ){
			elm.style.visibility = "hidden";
		} else {
			if(type =='DSG' || type =='GSG'){
				osidTel(current, type, adt);

			}else{

				var elml = current;
				elm.innerHTML=msg;
				elm.style.height = 40;
				elm.style.top = parseInt(elml.offsetTop + 100);
				elm.style.left = 200;
				elm.style.visibility = "visible";
			}

		}

		showStatus = !showStatus;
	}

	function osidTel(current, type, adt){
		var elm = document.getElementById("tooltip");
		var msg = "";

		$.ajax({
			type : "POST",
			url:'<%=request.getContextPath()%>/dashboard2/timeoutError.json',
			dataType:"json",
			data:{domainType: type, adt : adt},
			success:function(json){

				if (json.AdptrBzwkGroupName != null) {
					msg = "대외기관 : 어댑터(" + adt + "), 기관명("+ json.AdptrBzwkGroupDesc + "), 담당자("+ json.OsidInstiBzwkRsempName +"), 연락처("+ json.OsidInstiTelno +")<br>";
				} else {
					msg = "대외기관 어댑터("+adt+") 정보를 등록하십시오.<br>";
				}

				var elml = current;
				elm.innerHTML=msg;
				elm.style.height = 40;
				elm.style.top = parseInt(elml.offsetTop + 100);
				elm.style.left = 200;
				elm.style.visibility = "visible";

				showStatus = !showStatus;
			},
			error:function(e){
				alert(e.responseText);
			}
		});

	}



	</script>

	<style>

		html, body, *{margin:0; padding:0; font-family:"맑은고딕", Malgun Gothic, "돋움", dotum, sans-serif;}
		body {background-color:#2d3742;}

		/* 페이지 본문 */
		section {display:block; position: relative; margin-left:20px; width:1000px; clear:both;}


		header{position:relaitve; display:block; width: 1290px; height: 60px; margin-left:20px;}
		header .logo {display: block; float:left; position:relative; margin:15px 0 15px 0px;}
		header .logo li{display: inline-block;}
		header .logo li:first-child {width: 47px; text-indent:-999999999px; background:url(../images/dashboard2/logo-woori.png)no-repeat;}
		header .logo li:last-child {color:#fff; font-size:18px; }

		header .quickLink {display: block; float:left; position:relative; height:24px; padding:5px 8px 5px 0px; margin-top:13px;  left:215px;  font-size:13px; background-color:#9199a2; border-radius:1px;}
		header .quickLink span {color:#000; margin-left:30px;}
		header .quickLink select {width:70px; padding-left:7px; border:1px solid #9199a2;}
		header .quickLink select.gubun {width:110px; padding-left:7px; border:1px solid #9199a2;}

		/* .tableBoxBg01	{background: #000033 url(../image/box/tableBoxBg.jpg) repeat-y top left; margin-top:5px} */
		/* .tableBoxBg01	{margin:0; padding:0; font-family:"맑은고딕", Malgun Gothic, "돋움", dotum, sans-serif; background-color:#2d3742;} */


		/* 장애통보현황 */
		.smsTable {display:block; position:relative; float:left; width:1300px; padding-left:14px; margin:0px 0px 10px 20px; background-color:#000; border:1px solid #4e555f;}
		.titTable{display:block; width:272px; height:10px; margin:0 auto; margin-bottom:8px; font-size:14px; color:#fff; text-align:center; }
		.smsTable .tradeGroup {float:left; width:1270px; margin-bottom:14px; border-collapse:collapse; border-spacing:0;}
		/* .smsTable .tradeGroup thead tr th:first-child {width:35px;} */
		.smsTable .tradeGroup thead tr th {height:22px; margin-top:20px; font-size:14px; border-right:1px solid #000; background-color:#bac2ca;}
		.smsTable .tradeGroup thead tr th:last-child {border-right:1px solid #bac2ca;}
		.smsTable .tradeGroup tbody tr {border:1px solid #bac2ca;}
		.smsTable .tradeGroup tbody tr th {height:25px; font-size:13px; color:#fff; border-right:1px solid #bac2ca; background-color:#014a7e;}
		.smsTable .tradeGroup tbody tr td {padding:2px 2px;font-size:13px; color:#fff; border:1px solid #bac2ca; background-color:#001128;}
		/* .smsTable .tradeGroup tbody tr td:last-child {padding-left:10px;} */

	</style>

</head>

<!--
****************************************************************************
* body 코드 start
****************************************************************************
-->
<body>

<!------------------------------ 로고 영역 start ------------------------------>
<header>
	<ul class="logo">
		<li>logo</li>
		<li><%= localeMessage.getString("dashPop.eaiErrNotiSta") %></li>
	</ul>

	<!-- 입력 컨트롤 -->
	<form name="frm" method="post" action="<%=request.getContextPath()%>/dashboard2/popupError.do?cmd=new">
		<div class="quickLink">
			<span><%= localeMessage.getString("dashPop.time") %></span>&nbsp;<input name="logTime" type="text" size="5" maxlength="5" value="<%=logTime%>"/>
			<span><%= localeMessage.getString("dashPop.bizGrp") %></span>
			<select name="domainType">
				<% for(DataSourceType dataSourceType : dsList){  %>
				<option value="<%= dataSourceType.getName() %>" <%= dataSourceType.getName().equals(domainType) ? "selected" : ""%> ><%= dataSourceType.getText() %></option>
				<% } %>
			</select>
			<span>개설취급</span>
			<select name="commDiv">
				<option value="0" <%="0".equals(commDiv) ? "selected" : ""%>><%= localeMessage.getString("dashPop.all") %></option>
				<option value="1" <%="1".equals(commDiv) ? "selected" : ""%>>개설</option>
				<option value="2" <%="2".equals(commDiv) ? "selected" : ""%>>취급</option></select>
			<span>Was Instance</span> <input name="nodeIndex" type="text" size="8" maxlength="15" value="<%=nodeIndex%>"/>
			<span><%= localeMessage.getString("dashPop.div") %></span>
			<select name="errorType" class="gubun">
				<option value="ERROR"   <%="ERROR".equals(errorType) ?   "selected" : ""%> ><%= localeMessage.getString("dashPop.traErr") %></option>
				<option value="CONNECTION"   <%="CONNECTION".equals(errorType) ?   "selected" : ""%> ><%= localeMessage.getString("dashPop.connErr") %></option>
				<option value="TIMEOUT" <%="TIMEOUT".equals(errorType) ? "selected" : ""%> ><%= localeMessage.getString("dashPop.timeOut") %></option>
			</select>
			<span><input type="button" value="<%= localeMessage.getString("dashPop.sear") %>" onClick="javascript:doSubmit();" style="width:40pt"/></span>
		</div>

	</form>
</header>
<!-- top include Section end -->
<!------------------------------ 로고 영역 end ------------------------------>

<!-- <section>	 -->
<!-- 타이틀 -->

<!-- 테이블 시작-->
<div class="smsTable" id="smsTable">
	<h1 class="titTable"></h1>
	<table class="tradeGroup">
		<thead>
		<tr>
			<th width="35"><%= localeMessage.getString("dashPop.num") %></th>
			<th width="180">GUID</th>
			<th width="135"><%= localeMessage.getString("dashPop.ifSvcCd") %></th>
			<th width="120"><%= localeMessage.getString("dashPop.bizDiv") %></th>
			<th width="110"><%= localeMessage.getString("dashPop.errCo") %></th>
			<th width="310"><%= localeMessage.getString("dashPop.errMsg") %></th>
			<th width="65">Was Instance</th>
			<th width="65"><%= localeMessage.getString("dashPop.div") %></th>
			<th width="100"><%= localeMessage.getString("dashPop.time") %></th>
		</tr>
		</thead>
		<tbody>
		<%
			if (logList != null) {

				for (int i = 0; i < logList.size(); i++) {
					String[] row = (String[]) logList.get(i);
					String msg = "";
					String EAISvcName = row[1];
					String rspName = row[10];
					String rspTel = row[11];
					if ( "NSG".equals(domainType) || "ZSG".endsWith(domainType) ) {
						if (rspName != null)
							msg += "기동시스템 담당자 : " + rspName + "("+ rspTel +"), 기동시스템 어댑터명 : " + row[12];
						else
							msg += "기동시스템 ("+ EAISvcName.substring(EAISvcName.length() - 6,EAISvcName.length() - 3) + ") 정보를 등록하십시오. <br>";

					} else if ("DSG".equals(domainType) || "GSG".endsWith(domainType)) {
// 				msg += "대 외 기 관 : 어댑터(" + row[12] + "), 기관명("+ row[8] + "), 담당자("+ rspName +"), 연락처("+ rspTel +")<br>";
					} else {
						msg += "업무 담당자 : " + rspName + " (" + rspTel + ") <br>";
					}

					String original = row[6]; // yyyyMMddHHmmssSSS 형식
					java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyyMMddHHmmssSSS");
					java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

					java.util.Date date = inputFormat.parse(original);
					String formatted = outputFormat.format(date);
		%>

		<tr>
			<th><%=i + 1%></th>
			<td onclick="javascript:goMainMenu('<%=row[0]%>');" style="cursor:pointer" title="거래관리 > 로그관리 > 로그검색 이동"><%=row[0]%></td>
			<td><%=row[1]%></td><!-- IF서비스코드 -->
			<td align="center" onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');" ><%=row[2]%></td><!-- 업무구분 -->
			<td onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');"><%=row[3]%></td><!-- 에러코드 -->
			<td onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');"><%=row[4]%></td><!-- 에러메시지 -->
			<td align="center" onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');"><%=row[5]%></td><!-- Was Instance -->
			<td align="center" onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');"><%=row[7]%></td><!-- 구분 -->
			<td align="center" onclick="javascript:showDetailInfo(this,'<%=msg%>', '<%=domainType%>', '<%=row[12]%>');"><%=formatted%></td>
		</tr>
		<%
				}
			}
			if (logList == null || logList.size() == 0) {
		%>
		<tr height="25">
			<td colspan="9" align="center" ><%= localeMessage.getString("dashPop.msg") %></td>
		</tr>
		<%
			}
		%>
		</tbody>
	</table>

</div>
<div id="tooltip" style="position:absolute;visibility:hidden;border:1px solid black;font:bold 15px Tahoma;layer-background-color:lightyellow;background-color:lightyellow;padding:1px"></div>
<!-- </section> -->
</body>
<!--
****************************************************************************
* body 코드 end
****************************************************************************
-->
</html>