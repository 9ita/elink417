<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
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
var url      = '<c:url value="/onl/admin/service/jmsQueueMan.json" />';
var url_view = '<c:url value="/onl/admin/service/jmsQueueMan.view" />';

var selectName = "bzwkDstcd";	// selectBox Name

var isDetail = false;

function onlyNumber(event)
{
	event = event || window.event;

	var keyCode = (event.which) ? event.which : event.keyCode;

	if( (keyCode >= 48 && keyCode <= 57) || (keyCode >= 96 && keyCode <= 105)
			|| keyCode == 8 || keyCode == 46 || keyCode == 37 || keyCode == 39
			|| keyCode == 16 || keyCode == 36)
	{
		return;
	}
	else
	{
		return false;
	}
}

function removeChar(event)
{
	event = event || window.event;

	var keyCode = (event.which) ? event.which : event.keyCode;

	if( keyCode == 8 || keyCode == 46 || keyCode == 37 || keyCode == 39)
	{
		return;
	}
	else
	{
		event.target.value = event.target.value.replace(/[^0-9]/g, '');
	}
}

function init(key,callback){
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_DETAIL_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=sevrInstncName]")).setData(json.instanceRows).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=bzwkDstcd]")).setFormat(codeName3OptionFormat).setData(json.bizRows).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=queUseYn]")).setFormat(codeName3OptionFormat).setData(json.useYnRows).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=queUsagDstcd]")).setFormat(codeName3OptionFormat).setData(json.sendReceiveStsRows).rendering();
			$("input[name=queBzwkCtnt]").val(json.bizRows[0].NAME);
			if(key == "") setSearchable(selectName);	// 콤보에 searchable 설정
			
			if (typeof callback === 'function') {
				callback(key);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(key){
	if (!isDetail)return;
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL', nonSynczTranQueName : key ,sevrInstncName : "${param.sevrInstncName}" },
		success:function(json){
			var data = json;
			
			$("input[name=nonSynczTranQueName]").attr('readonly',true);
			$("select[name=sevrInstncName]").prop('disabled',true);
			
			$("#ajaxForm input,#ajaxForm textarea,#ajaxForm select").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
			});
			
			setSearchable(selectName);	// 콤보에 searchable 설정
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
	function isValid(){
		if ($('input[name=nonSynczTranQueName]').val()==""){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd1")%>");
			$('input[name=nonSynczTranQueName]').focus();
			return false;
		}
		if ($('select[name=sevrInstncName]').val()=="" || isNull($('select[name=sevrInstncName]').val())){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd2")%>");
			$('input[name=sevrInstncName]').focus();
			return false;
		}
		if ($('input[name=queBzwkCtnt]').val()==""){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd3")%>");
			$('input[name=queBzwkCtnt]').focus();
			return false;
		}
		if ($('select[name=queUseYn]').val()=="" || isNull($('select[name=queUseYn]').val())){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd4")%>");
			$('input[name=queUseYn]').focus();
			return false;
		}
		if ($('select[name=queUsagDstcd]').val()=="" || isNull($('select[name=queUsagDstcd]').val())){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd5")%>");
			$('input[name=queUsagDstcd]').focus();
			return false;
		}
		if ($('select[name=bzwkDstcd]').val()=="" || isNull($('select[name=bzwkDstcd]').val())){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd6")%>");
			$('input[name=bzwkDstcd]').focus();
			return false;
		}
		if ($('input[name=queBzwkDtalsCtnt]').val()==""){
			alert("<%=localeMessage.getString("jmsQueueDetail.checkRequierd7")%>");
			$('input[name=queBzwkDtalsCtnt]').focus();
			return false;
		}
		
		return true;
	}
$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.nonSynczTranQueName}";

	if (key != "" && key !="null"){
		isDetail = true;
	}
	else
	{
		$('input[name=nonSynczTranQueName]').focus();
	}
	
	init(key,detail);
	
	// 큐설명을 업무구분코드이름으로 가져오는 것을 주석 처리
	/* $("#bzwkDstcd").change(function(){
		$("input[name=queBzwkCtnt]").val($("#bzwkDstcd option:selected").text().split(']')[1].trim());
	}); */
	
	$("#btn_modify").click(function(){
		if (!isValid())return;
		
		var disabled = $('#ajaxForm').find(':input:disabled').removeAttr('disabled');
		var postData = $('#ajaxForm').serializeArray();
		disabled.attr('disabled','disabled');
		if (isDetail){
			postData.push({ name: "cmd" , value:"UPDATE"});
		}else{
			postData.push({ name: "cmd" , value:"INSERT"});
		}
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("<%=localeMessage.getString("common.saveMsg")%>");
				goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	$("#btn_delete").click(function(){
		var disabled = $('#ajaxForm').find(':input:disabled').removeAttr('disabled');
		var postData = $('#ajaxForm').serializeArray();
		disabled.attr('disabled','disabled');
		postData.push({ name: "cmd" , value:"DELETE"});
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("<%=localeMessage.getString("common.deleteMsg")%>");
				goNav(returnUrl);//LIST로 이동

			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});	
	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});
	

	buttonControl(isDetail);
	titleControl(isDetail);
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
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i> <%= localeMessage.getString("button.delete") %></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> <%= localeMessage.getString("button.modify") %></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
				</div>
				<div class="title"><%=localeMessage.getString("jmsQueueDetail.title")%></div>	
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:15%; min-width:120px;"><%=localeMessage.getString("jmsQueueDetail.nonSynczTranQueName")%></th>
							<td>
								<input type="text"  name="nonSynczTranQueName"/>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueueDetail.sevrInstncName")%></th>
							<td>
								<div class="select-style"><select name="sevrInstncName"></select></div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueueDetail.bzwkDstcd")%></th>
							<td>
								<div class="select-style"><select name="bzwkDstcd" id ="bzwkDstcd"></select></div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueue.quebzwkctnt")%></th>
							<td>
								<input type="text" name="queBzwkCtnt" />
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueueDetail.queUseYn")%></th>
							<td>
								<div class="select-style"><select name="queUseYn"></select></div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueueDetail.queUsagDstcd")%></th>
							<td>
								<div class="select-style"><select name="queUsagDstcd"></select></div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueue.quebzwkdtalsctnt")%></th>
							<td>
								<input type="text"  name="queBzwkDtalsCtnt"/>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("jmsQueueDetail.queCriticalValue")%></th>
							<td>
								<input type="text"  name="eaiQueCrtcnmvlVal" onkeydown="return onlyNumber(event)" onkeyup="return removeChar(event)"/>
							</td>
						</tr>
					</table>
				</form>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

