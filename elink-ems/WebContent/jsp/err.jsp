<%@ page contentType="text/html;charset=utf-8" language="java"%>
<%@ page pageEncoding="utf-8"%>
<%@page import="org.springframework.web.context.support.WebApplicationContextUtils"%>
<%@page import="org.springframework.web.context.WebApplicationContext"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*,com.eactive.eai.rms.common.util.*,com.eactive.eai.rms.common.datasource.*,com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="com.eactive.eai.rms.common.context.MonitoringContext"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService"%>
<%@ page import="com.eactive.eai.rms.onl.tracking.vo.MemStaticsVo"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.controller.MobileMonitorController"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.MobileMonitorService"%>

<!DOCTYPE html>
<html lang="ko">
<head>
  <title>EAI 에러현황</title>
  <meta charset="utf-8">
  <meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no' />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/css/bootstrap.min.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/keen-dashboards.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/style_m_itsm.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/css/style_for_mobilecheckList.css" />

  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
  
  <style>
  #strongfont{
  	color:rgb(240,44,140);
  }
  
  #bluefont{
  	color:blue;
  }
  </style>
 
  <script>
  var showStatus = false;
	function showDetailInfo2(info) {
		location.href = info;
	}
  </script>
  
  <script>
	$(document).ready(function(){
	var URL = "";
		$("td").click(function(){
			URL = $(this).attr('goUrl');
			console.log("URL:"+URL);
			location.href = URL;
		});
	});
  </script>
</head>

<body class="application">
  <div class="navbar navbar-inverse navbar-fixed-top" role="navigation">
    <div class="container-fluid">
      <div class="navbar-header">
        <button type="button" class="navbar-toggle" data-toggle="collapse" data-target=".navbar-collapse">
          <span class="sr-only">Toggle navigation</span>
          <span class="icon-bar"></span>
          <span class="icon-bar"></span>
          <span class="icon-bar"></span>
        </button>
        <a class="navbar-brand"  href="./panel.sp">EAI 에러내역</a>
      </div>
      <div class="navbar-collapse collapse">
        <ul class="nav navbar-nav navbar-left">
          <li><a href="./panel.sp">메인화면</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=NSG">내부</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=DSG">대외</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=GSG">공동</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ASG">오픈</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ZSG">DMZ</a></li>
          <li><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ISG">일괄</a></li>
        </ul>
      </div>
    </div>
  </div>
    <div class="row">
      <div class="col-sm-12 col-md-12">
        <div class="chart-wrapper2">
          <div class="chart-stage">		
						<table border="0" cellpadding="0" cellspacing="0" class="table uncompleted">
							<thead>
								<tr>
									<th> EAI 실시간 에러 상황</th>	
								</tr>
							</thead>
							<tbody>	
<%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	MobileMonitorService mobileMonitorService = (MobileMonitorService)wac.getBean("mobileMonitorService");

	MobileMonitorController mmC = new MobileMonitorController();
	String systemType = mmC.returnFilterString(request.getParameter("systemType"));

	
	if(systemType == null || systemType.equals("")) systemType = "NSG";
	
	String logTime = CommonUtil.getThisTime();
%>

<%

	Vector logList = null;
	HashMap bzwkGrpList = null;
	HashMap adptInfoList = null;
	
	//TIMEOUT:타임아웃, SYSTEM:업무에러, CONNECTION:통신에러
	String errType = mmC.returnFilterString(request.getParameter("errType"));
	 if("ISG".equals(systemType)){ 	
		 logList = mobileMonitorService.getBatchLogList(systemType, logTime ,errType);
	 }else{
		 logList = mobileMonitorService.getLogList(systemType, logTime, errType, "");
	 }
	
	String nowTime = CommonUtil.getToday("");
    String flagTime = CommonUtil.getDiffSecDate(nowTime,-60,"yyyyMMddHHmmss")+"000";
  
   if(!"ISG".equals(systemType)){ 	
	if (logList != null) {
 		String msg = "";
		String adtName = "";
		String errFlag = "";
		String fontColor = "";
		String groupCd = "";
		for (int i = 0; i < logList.size(); i++) {
			if (i >= MAX_ROWS)
				break;
			String[] row = (String[]) logList.get(i);
			
			if(row[13].equals("KC0")){
				groupCd = "카드";
			}else{
				groupCd = "은행";
			}
			
			errFlag = row[14];
			
			if("타입아웃".equals(row[14])){
	        	fontColor = "blue";
	        }else{
	        	fontColor = "red";
	        }
			
%>
    	<div style="position:absolute;visibility:hidden;border:1px solid black;font:bold 15px Tahoma;layer-background-color:lightyellow;background-color:lightyellow;padding:1px"></div>
			    <tr height="25">
			        <% 
			        //최근1분 이내 에러는 진하게 표시
			        if( Double.parseDouble(row[6]) > Double.parseDouble(flagTime)){
			       	%>
			        	<td id="showDetail" goUrl="/mobile/chk/systemMon.sp?routeURL=eaierrDetail.jsp^guid=<%=row[0]%>!apcd=<%=row[11].trim()%>!systemType=<%=systemType%>"><strong><font color=<%=fontColor%>>
			        	<%
			        		String errMsg = "[" + (i+1) + "]";
			        	    errMsg = errMsg + errFlag;
			        		out.print(errMsg);
			        	%></font>
			        	<%
			        		String errMsg2 = "(" + groupCd + ")";
			        		//서비스코드+서비스코드명
			        		errMsg2 = errMsg2 + row[1] + ":" + row[12];
			        		out.print(errMsg2);
			        	%></strong></br>
			        	<i><font color=gray>
			        	<%
			        		String errMsg3 = CommonUtil.getSimpleFormatTime(row[6]);
			        		out.print(errMsg3 + " || " + chunkErrorMsg(row[4]));
			        	%>
			        	</td>
			        <% 
			        }else{
			        %>
				       <td id="showDetail" goUrl="/mobile/chk/systemMon.sp?routeURL=eaierrDetail.jsp^guid=<%=row[0]%>!apcd=<%=row[11].trim()%>!systemType=<%=systemType%>"><font color=<%=fontColor%>>
			        	<%
			        		String errMsg = "[" + (i+1) + "]";
			        		errMsg = errMsg + errFlag;
			        		out.print(errMsg);
			        	%></font>
			        	<%
				        	String errMsg2 = "(" + groupCd + ")";
			        		//서비스코드+서비스코드명
			        		errMsg2 = errMsg2 + row[1] + ":" + row[12];
			        		out.print(errMsg2);
			        	%></br>
			        	<i><font color=gray>
			        	<%
			        		String errMsg3 = CommonUtil.getSimpleFormatTime(row[6]);
			        		out.print(errMsg3 + " || " + chunkErrorMsg(row[4]));
			        	%>
			        	</td>
				       
					
				        <!--번호
			            <td class="center_style" class="main_head"><%=i + 1%></td>  
				        EAI서비스코드
			            <td class="center_style" ><%=row[1]%></td>  
				       	업무구문명
			            <td class="center_style" > <%=chunkBizMsg(row[2])%></td>  
				               에러메세지 
			            <td class="left_style" > <%=chunkErrorMsg(row[4])%></td>  
				               노드명 
			            <td class="center_style" ><%=row[5]%></td>
				      	구분
			            <td class="center_style" ><%=(timeOutError.indexOf(row[3]) > 0) ? "타임아웃" : "에러"%></td>      
				               서비스코드 명 
			            <td class="center_style" ><%=row[12]%></td> 
				               시간 
			            <td class="center_style" ><%=CommonUtil.getSimpleFormatTime(row[6])%></td>  
				                상세정보 링크
			            <td class="center_style" ><a href="/mobile/chk/systemMon.sp?routeURL=eaierrDetail.jsp^guid=<%=row[0]%>!apcd=<%=row[11]%>!systemType=<%=systemType%>"></a></td>-->
		         	<%
		         	}
		         	%>

		        </tr>
<%
		}
	}
} else {
	
	if (logList != null) {
		String msg = "";
		String errFlag = "";
		String fontColor = "";
		
		for (int i = 0; i < logList.size(); i++) {
			if (i >= MAX_ROWS)
				break;
			String[] row = (String[]) logList.get(i);
			
			if("S".equals(row[4])){
	        	errFlag = "송신에러";
	        	fontColor = "red";
	        }else{
	        	errFlag = "수신에러";
	        	fontColor = "red";
	        }
			
%>
   	<div style="position:absolute;visibility:hidden;border:1px solid black;font:bold 15px Tahoma;layer-background-color:lightyellow;background-color:lightyellow;padding:1px"></div>
			    <tr height="25">
	       <% 
	        //최근1분 이내 에러는 진하게 표시
	        if( Double.parseDouble(row[5]) > Double.parseDouble(flagTime)){
	       	%>
			       	<td id="showDetail"><strong><font color=<%=fontColor%>>
					<%
		        		String errMsg = "[" + (i+1) + "]";
		        		errMsg = errMsg + errFlag;
		        		out.print(errMsg);
		        	%></font>
		        	<%
		        	String errMsg2 = "(" + row[0] + ")";
		        	//(배치작업업무구분코드) 대외기관구분코드 + 어플리케이션 코드 + 송수신파일명
	        		errMsg2 = errMsg2 + row[1]+ "/ " + row[3]+ ":" + row[2];
	        		out.print(errMsg2);
		        	%></strong></br>
		        	<i><font color=gray>
		        	<%
		        		String errMsg3 = CommonUtil.getSimpleFormatTime(row[5]);
		        		out.print(errMsg3 + " || " + chunkBatErrorMsg(row[6]));
		        	%>
			    </td>
	     	<% 
	        }else{
	        %>
 					<td id="showDetail"><font color=<%=fontColor%>>
					<%
					String errMsg = "[" + (i+1) + "]";
	        		errMsg = errMsg + errFlag;
	        		out.print(errMsg);
		        	%></font>
		        	<%
		        	String errMsg2 = "(" + row[0] + ")";
	        		//(배치작업업무구분코드) 대외기관구분코드 + 어플리케이션 코드 + 송수신파일명
	        		errMsg2 = errMsg2 + row[1]+ "/ " + row[3]+ ":" + row[2];
	        		out.print(errMsg2);
		        	%></br>
		        	<i><font color=gray>
		        	<%
		        		String errMsg3 = CommonUtil.getSimpleFormatTime(row[5]);
		        		out.print(errMsg3 + " || " + chunkBatErrorMsg(row[6]));
		        	%>
			    </td>
	    	<%
         	}
         	%>
		   </tr>

<%		 }
	}
}
		%>

<%!
	String timeOutError =  "'RECEAIOSA777','RECEAIOHP003','RECEAIOSP004','RECEAIOTC913','RECEAIOSA010','RECEAIOEP010','RECEAIOHP010','RECEAIOSP010','RECEAIOTP010'";
	String bizError = "'RECEAICEU104','RECEAICKE301','RECEAIIRP040','RECEAIOEP020','RECEAIOEP030','RECEAIOHP020','RECEAIOHP022','RECEAIOHP030','RECEAIOMP002','RECEAIOMP006','RECEAIOSA020','RECEAIOSP020','RECEAIOSP030','RECEAIOTP002','RECEAIOTP006','RECEAICBE001','RECEAICBE010','RECEAICBX001','RECEAICME001','RECEAICMK001','RECEAIFBR002','RECEAIIRA001','RECEAIIRP050','RECEAIIRP060','RECEAIIRP062'";
	private int MAX_ROWS = 20;
	//에러내용 길이
	private int MAX_ERRORMSG_SIZE = 80;
	//AP코드 한글명 길이
	private int MAX_BIZMSG_SIZE = 15 ;
	
	private String chunkBizMsg(String bizMsg) {
		if (bizMsg != null && bizMsg.length() > MAX_BIZMSG_SIZE) {
			return bizMsg.substring(0, MAX_BIZMSG_SIZE);
		} else {
			return bizMsg;
		}
	}
	
	private String chunkErrorMsg(String errMsg) {
		errMsg = errMsg.replace("에러코드:", "");
		errMsg = errMsg.replace("EAI 서비스코드:", "");
		int pos = errMsg.indexOf("]");
		if(pos > 0){
			errMsg = errMsg.substring(pos+1);
			int pos2 = errMsg.indexOf("]");
			if(pos2 > 0){
				errMsg = errMsg.substring(pos2+1);
			}
		}
		if (errMsg != null && errMsg.length() > MAX_ERRORMSG_SIZE) {
			return errMsg.substring(1, MAX_ERRORMSG_SIZE);
		} else {
			return errMsg.substring(1,errMsg.length());
		}
	}
	
	private String chunkBatErrorMsg(String errMsg) {
// 		errMsg = errMsg.replace("에러코드:", "");
// 		errMsg = errMsg.replace("EAI 서비스코드:", "");
// 		int pos = errMsg.indexOf("]");
// 		if(pos > 0){
// 			errMsg = errMsg.substring(pos+1);
// 			int pos2 = errMsg.indexOf("]");
// 			if(pos2 > 0){
// 				errMsg = errMsg.substring(pos2+1);
// 			}
// 		}
		if (errMsg != null && errMsg.length() > MAX_ERRORMSG_SIZE) {
			return errMsg.substring(1, MAX_ERRORMSG_SIZE);
		} else {
			return errMsg.substring(1,errMsg.length());
		}
	}
	
	
	
	private String getSevrDstcd( String tgt ) {
		String sevrDstcd = "";
		if ("내부".equals(tgt)) {
			sevrDstcd = "1";
		} else if ("대외".equals(tgt)) {
			sevrDstcd = "2";
		} else if ("공동".equals(tgt)) {
			sevrDstcd = "3";
		}
		return sevrDstcd ;    	
	}
	
	
	
	

%>
	</body>
</html>