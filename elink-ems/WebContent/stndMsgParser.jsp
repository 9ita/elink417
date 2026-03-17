<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" contentType="text/html;charset=utf-8"%>
<%@ page import="com.ext.eai.common.stdmessage.*,com.ext.eai.common.stdmessage.*"%>
<%
	String action = request.getParameter("Convert");
	String stdmessagetext = "";
	String fixeddata = "";
	String xmldata = "";
	String jsondata = "";
	String errorMsg = "";
	
	HashMap ResultMap =new HashMap();
	
	if("Convert".equals(action)) {
		try {
	stdmessagetext = request.getParameter("stdmessagetext");
	//KBMessage kbMsg = KBMessageUtil.convert(stdmessagetext.getBytes(), false);
	STDMessageParser parser = STDMessageParserFactory.createPaserFactory(STDMessageParserType.ASC.toString());
	STDMessage kbMsg = parser.convert(stdmessagetext.getBytes());
	fixeddata = kbMsg.toString();
	//xmldata = kbMsg.toXMLString();
	//jsondata = kbMsg.toJSONString();
	
	ResultMap.put("stdmessagetext",stdmessagetext);
	ResultMap.put("fixeddata",fixeddata);
	ResultMap.put("xmldata", xmldata);
	ResultMap.put("jsondata", jsondata);
	
		}
		catch(Exception e) {
	errorMsg = e.getMessage();
	ResultMap.put("errorMsg", errorMsg);
		}
		
	}
%>
<html>
<head>
<jsp:include page="/jsp/common/include/css.jsp"/>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<script language="javascript" src="<c:url value="/common/js/common.js" />"></script>
 <jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/> 
<title></title>
  <script>
var $ = jQuery.noConflict();
var url = '<c:url value="/stndMsgParser.jsp" />';

$(document).ready(function() {	
	
	$("#btn_submit").click(function(){
		var postData = new Array();
		var stdmessagetext = $("textarea[name=stdmessagetext]").val();
		
		if(stdmessagetext != null && stdmessagetext != "" ){
			document.frm.action= url;
			document.frm.submit();	
		}else{
			alert("전문이 입력되지 않았습니다. ");
			return false;
		}
		
	});
	
	//초기화
	$("#btn_initialize").click(function(){
		if(confirm("데이터를 초기화 하시겠습니까? ")){
			$("textarea").each(function(){
				 $(this).val('');
			});
		}
	});

});
 </script>
  <body>
       <div class="right_box">
			<div class="content_top">
				<ul class="path">
					<li><a href="#">${rmsMenuPath}</a></li>					
				</ul>					
			</div><!-- end content_top -->
		<form name="frm" method="post" onsubmit="return false;">
		<input type="hidden" name="Convert" value="Convert" >
			<div class="content_middle">
				<div class="search_wrap">
					 <img id="btn_submit" src="<c:url value="/img/btn_operate.png"/>" alt=""  level="W" />
					<%--  <img id="btn_initialize" src="<c:url value="/img/btn_initialize.png"/>" alt="" level="W" /> --%>
				</div>
				<div class="title">KBMessage Parser</div>						
				
				<%if(ResultMap.get("errorMsg") !=null) {%>
				<table class="table_row" cellspacing="0" >
					<tr>
						<th style="width:120px">Parser error</th>
						<td><textarea  name="errorMsg" style="width:100%;height:80px"><%=ResultMap.get("errorMsg")%></textarea></td>
					</tr>
				</table>
				<%} %>
				
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:120px">KBMessage 전문</th>
						<td><textarea  name="stdmessagetext" style="width:100%;height:140px"><%=(ResultMap.get("stdmessagetext")==null?"":ResultMap.get("stdmessagetext"))%></textarea></td>
					</tr>
					<tr>
						<th>전문파싱</th>
						<td><textarea  name="fixeddata"  style="width:100%;height:140px" readonly><%=(ResultMap.get("fixeddata")==null?"":ResultMap.get("fixeddata"))%></textarea></td>
					</tr>
					<tr>
						<th>XML 전문</th>
						<td><textarea  name="xmldata" style="width:100%;height:140px" readonly><%=(ResultMap.get("xmldata")==null?"":ResultMap.get("xmldata"))%></textarea></td>
					</tr>
					<tr>
						<th>JSON 전문</th>
						<td><textarea  name="jsondata"  style="width:100%;height:140px" readonly><%=(ResultMap.get("jsondata")==null?"":ResultMap.get("jsondata"))%></textarea></td>
					</tr>
				</table>
			
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</form>
	</body>
</html>