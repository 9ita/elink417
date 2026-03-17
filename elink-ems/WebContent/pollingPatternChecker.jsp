<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*, 
java.util.*,
java.text.DateFormat,
java.text.SimpleDateFormat,
java.util.regex.Matcher,
java.util.regex.Pattern
" %>
<%!

public boolean testPattern(String data, String pattern) {
	boolean match = false;
	
	match = data.matches(pattern);
	
	return match;
}

public String getPollingRequestFormatted(String message) {
	String str[] = message.split("%d");
	String endMsg = "";
	for(int i=0; i<str.length; i++){
		if(i<1){
			endMsg = str[i];
		}else{
			String newMsg = "%d"+str[i];
			Matcher matcher = Pattern.compile("%d\\{([a-zA-Z \\-]+)\\}").matcher(newMsg);
			if (matcher.find()) {
				String datePattern = matcher.group(1);
				DateFormat dateFormat = new SimpleDateFormat(datePattern);
				endMsg = endMsg + newMsg.replaceAll("%d\\{([a-zA-Z \\-]+)\\}", dateFormat.format(System.currentTimeMillis()));
			}
		}
	}
	return endMsg;
}
%>


<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>

<%
	request.setCharacterEncoding("utf-8");
	String filter = request.getParameter("filter");
	
	String pollingRequest = request.getParameter("pollingRequest");
	String pollingRequestPattern = request.getParameter("pollingRequestPattern");
	String pollingReplacement = request.getParameter("pollingReplacement");
	String pollingResponsePattern=request.getParameter("pollingResponsePattern");
	String run=request.getParameter("run");
	
	if (run == null) run = "";
	
	String errorMessage = "";
	
	boolean checkReq= false;
	boolean checkRes = false;
	String reqData = "";
	String resData = "";
	String checkReqColor = "black";
	String checkResColor = "black";
	
	if (!"".equals(run) ){
		reqData = getPollingRequestFormatted(pollingRequest);
		System.out.println("pollingRequest=" + pollingRequest);
		System.out.println("reqData=" + reqData);
		checkReq= reqData.matches(pollingRequestPattern);
		if(checkReq) {
			checkReqColor = "blue";
		}
		else {
			checkReqColor = "red";
		}
		resData = reqData.replaceAll(pollingRequestPattern, pollingReplacement);
		System.out.println("pollingReplacement=" + pollingReplacement);
		System.out.println("resData=" + resData);
		checkRes = resData.matches(pollingResponsePattern);
		
		if(checkRes) {
			checkResColor = "blue";
		}
		else {
			checkResColor = "red";
		}
		
		System.out.println("pollingResponsePattern=" + pollingResponsePattern);
	}else{
		pollingRequest		    = "HDRREQPOLL%d{MMddHHmmss}";
		pollingRequestPattern   = "(HDR)?(REQPOLL)([0-9]{10})";
		pollingReplacement      = "$1RESPOLL$3";
		pollingResponsePattern  = "(HDR)?(RESPOLL)([0-9]{10})";	
	}
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<script language="javascript" src="<c:url value="/common/js/common.js" />"></script>
 <jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/> 
<script language="javascript" >
var $ = jQuery.noConflict();
var url = '<c:url value="/pollingPatternChecker.jsp" />';

$(document).ready(function() {		
	$("#btn_submit").click(function(){
		var pollingRequestPattern = $("input[name=pollingRequestPattern]").val();
		if(pollingRequestPattern == "" || pollingRequestPattern == null){
			alert("pollingRequestPattern not entered.");
			return;
		}
		document.forms.polling.run.value = "1";
		document.forms.polling.action= url;
		document.forms.polling.submit();		
	});
	
}); 

 
</script>
</head>
	<body>
<div class="right_box">
	<div class="content_top">
		<ul class="path">
			<li><a href="#">${rmsMenuPath}</a></li>
		</ul>					
	</div><!-- end content_top -->
	<div class="content_middle">
		<div class="search_wrap">
			<button type="button" class="cssbtn" id="btn_submit" level="W"><i class="material-icons">expand_circle_down</i> <%= localeMessage.getString("button.operate") %></button>
<%-- 			<img id="btn_submit" src="<c:url value="/img/btn_operate.png"/>" level="W" style="cursor:hand;"/>			 --%>
		</div>
		<div class="title">PollingPattern Checker</div>
		<table class="table_row" align="center">
			<form method="post" name="polling">
			<input type=hidden name="run" value="<%=run%>">
				<tr>
					<th align="right"  width="200px">
						pollingRequest						 
				    </th>	
					<td align="left"  >
						<input type="text" name="pollingRequest" value="<%=pollingRequest%>">
				    </td>				    
				</tr>
				<tr>
					<th align="right"  width="200px">
						 - [Sample Request Message]
				    </th>	
					<td align="left"  >
						<input type="text" name="reqData" value="[<%= reqData %>]">
				    </td>				    
				</tr>
				<tr>
					<th align="right"  width="200px">
						pollingRequestPattern 
				    </th>	
					<td align="left">
						<input type="text" name="pollingRequestPattern" value="<%=pollingRequestPattern%>">
				    </td>
				</tr>
				 <% if (!"".equals(run) ){ %>
				<tr>
					<th align="right"  width="200px">
						 - pollingRequestPattern Check
				    </th>	
					<td align="left"  >
						<%= "<font color='" + checkReqColor +"'>" +  checkReq +"</font>" %>
				    </td>
				</tr>
				<% } %>
				<tr>
					<th align="right"  width="200px">
						pollingReplacement 
				    </th>	
					<td align="left"  >
						<input type="text" name="pollingReplacement" value="<%=pollingReplacement%>">
				    </td>
				</tr>
				<tr>
					<th align="right"  width="200px">
						pollingResponsePattern 
				    </th>	
					<td align="left"  >
						<input type="text" name="pollingResponsePattern" value="<%=pollingResponsePattern%>">
				    </td>
				</tr>
				<% if (!"".equals(run) ){ %>
				<tr>
					<th align="right"  width="200px">
						 - pollingResponsePattern  Check
				    </th>	
					<td align="left"  >
						<%= "<font color='" + checkResColor +"'>" +  checkRes +"</font>" %>
				    </td>
				</tr>
				<% } %>
				<tr>
					<th align="right"  width="200px">
						 - [Sample Response Message] 
				    </th>	
					<td align="left"  >
						<input type="text" name="resData" value="[<%= resData %>]">
				    </td>
				</tr>
				<tr>
					<th align="right"  width="200px">
						[Date Pattern] 
				    </th>	
					<td align="left"  >
						%d{MMddHHmmss}<br>
						yyyy : year(4)<br>
						MM : Month(2)<br>
						dd : day(2)<br>
						HH : 24 Hours<br>
						mm : Minutes<br>
						ss : Secs<br>
						SSS : Mili-Secs<br>
				    </td>
				</tr>				
				</form>
				</table>	
			</div><!-- end content_middle -->
		</div><!-- end right_box -->
	<!-- button -->
	
	</body>
</html>


