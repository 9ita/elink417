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
var isDetail = false;

function init(url){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			debugger;
			new makeOptions("CODE","NAME").setObj($("select[name=flovrSevrName]")).setNoValueInclude(true).setNoValue(' ','전체').setData(json.serverRows).rendering();
			detail(url);
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(url){
	var key ="${param.eaiSevrInstncName}";
	if (key != "" && key !="null"){
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'DETAIL'
			    , eaiSevrInstncName : key
			    },
			success:function(json){
				$("input[name=eaiSevrInstncName]").attr('readonly',true);
				$("input,select").each(function(){
					var name = $(this).attr('name').toUpperCase();
					$(this).val(json[name]);
				});
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}
}
function isValid(){
	if($('input[name=eaiSevrInstncName]').val() == ""){
		alert("<%= localeMessage.getString("serverDetail.checkRequired1") %>");
		return false;
	}else if($('select[name=flovrSevrName]').val() == ""){
		alert("<%= localeMessage.getString("serverDetail.checkRequired2") %>");
		return false;
	}else if($('select[name=eaiSevrIp]').val() == ""){
		alert("<%= localeMessage.getString("serverDetail.checkRequired3") %>");
		return false;
	}else if($('input[name=sevrLsnPortName]').val() == ""){
		alert("<%= localeMessage.getString("serverDetail.checkRequired4") %>");
		return false;
	}else if($('select[name=hostName]').val() == ""){
		alert("<%= localeMessage.getString("serverDetail.checkRequired5") %>");
		return false;
	}
	
	return true;
}
$(document).ready(function() {	
	var returnUrl = '${param.returnUrl}';
	returnUrl = returnUrl + '?cmd='+'LIST';
	returnUrl = returnUrl + '&page='+'${param.pages}';
	returnUrl = returnUrl + '&menuId='+'${param.menuId}';
	//검색 조건
	
	var url ='<c:url value="/bat/admin/common/serverMan.json" />';
	var key ="${param.eaiSevrInstncName}";
	
	if (key != "" && key != "null") {
		isDetail = true;
	}
	
	titleControl(key);
	buttonControl(key);
		
	init(url);

	$("#btn_modify").click(function(){
		if (!isValid()) return;
		
		if (isDetail) {
			if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;
		} else {
			if ( confirm( '<%=localeMessage.getString("common.checkInsert")%>' ) != true ) return;
		}
		
		var postData = $('#ajaxForm').serializeArray();
		if (key != "" && key !="null"){
			postData.push({ name: "cmd" , value:"UPDATE"});
		}else{
			postData.push({ name: "cmd" , value:"INSERT"});
		}
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("<%= localeMessage.getString("common.saveMsg") %>");
				goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	$("#btn_delete").click(function(){
		
		if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({ name: "cmd" , value:"DELETE"});
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("삭제 되었습니다.");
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
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>  --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />	 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>  --%>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i><%=localeMessage.getString("button.modify")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button><!-- 이전화면 -->
				</div>
				<div class="title"><%=localeMessage.getString("batch.server")%><span class="tooltip">배치 서버 정보를 수정,삭제 합니다. 배치 서버 간 동기화를 위한 중요한 자료이므로 주의를 요합니다.</span></div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:20%;"><%= localeMessage.getString("server.instncName") %></th>
							<td><input type="text" name="eaiSevrInstncName"/> </td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("server.flovrsevrName") %></th>
							<td>
								<div class="select-style">
									<select name="flovrSevrName"/>
								</div>	
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("server.ip") %></th>
							<td><input type="text" name="eaiSevrIp"/> </td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("server.port") %></th>
							<td><input type="text" name="sevrLsnPortName"/> </td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("server.hostname") %></th>
							<td><input type="text" name="hostName"/> </td>
						</tr>
					</table>
				</form>
								
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>