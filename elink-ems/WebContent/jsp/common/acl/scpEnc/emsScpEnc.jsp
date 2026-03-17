<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");

%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/common/acl/scpEnc/emsScpEnc.json" />';
var url_view = '<c:url value="/common/acl/scpEnc/emsScpEnc.view" />';

$(document).ready(function() {	
	
	$("#btn_search").click(function(){
		
		if($("input[name=formOrgText]").val().trim() == ""){
			return false;
		}
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'UPDATE_ENCODE' , orgText : $("#formOrgText").val(), module : $('select[name="module"]').val() },
			success:function(json){
				var result = "";
				result = json.resultTxt;
				if(result != ""){
					$("#formEncText").val(json.resultTxt);
				}
			},
			error:function(e){
				if (e.responseText != null) {
					try {
						alert(JSON.parse(e.responseText).errorMsg);	
					} catch (e) {
						alert(error);
					}
				}
			}
		})
		
		
	});
	
	$("input[name=formOrgText]").keydown(function(key){
		if (key.keyCode == 13){
			if($("input[name=formOrgText]").val().trim() != ""){
				$("#btn_search").click();
			}else{
				return false;
			}
		}
	});
	
	buttonControl();
	//init();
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
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">lock</i> <%= localeMessage.getString("button.encode") %></button>
					<!-- <button id="encode" >암호화</button> -->
<%-- 					<img src="<c:url value="/img/btn_encode.png"/>" alt="" id="btn_search" level="R" /> --%>
				</div>
				<div class="title"><%=localeMessage.getString("emsEnc.title")%></div>						
				
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:180px">Module</th>
						<td>
							<div class="select-style">
								<select name="module">
									<option value="scp">SCPDB</option>
									<option value="seed">SEED</option>
								</select>
							</div>
						</td>
					</tr>
					<tr>
						<th style="width:180px"><%=localeMessage.getString("emsEnc.input")%></th>
						<td><input type="text" name = "formOrgText" id="formOrgText"/></td>
					</tr>
					<tr>
						<th><%=localeMessage.getString("emsEnc.output")%></th>
						<td><textarea  name="formEncText" id="formEncText" style="width:100%;height:80px" readonly="readonly"></textarea></td>
					</tr>

				</table>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>	
</html>

