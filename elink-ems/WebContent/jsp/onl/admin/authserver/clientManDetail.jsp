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
var url      = '<c:url value="/onl/admin/authserver/clientMan.json" />';
var url_view = '<c:url value="/onl/admin/authserver/clientMan.view" />';

var isDetail = false;
function isValid(){
	if($('input[name=clientName]').val() == ""){
		alert("CLIENT명을 입력하여 주십시요.");
		$('input[name=clientName]').focus();
		return false;
	}
	if($('input[name=clientId]').val() == ""){
		alert("CLIENT 아이디를 입력하여 주십시요.");
		$('input[name=clientId]').focus();
		return false;
	}
	if($('input[name=clientSecret]').val() == ""){
		alert("CLIENT 시크릿을 입력하여 주십시요.");
		$('input[name=clientSecret]').focus();
		return false;
	}
	if($('input[name=scope]').val() == ""){
		alert("SCOPE를 입력하여 주십시요.");
		$('input[name=scope]').focus();
		return false;
	}
	if($('input[name=grantTypes]').val() == ""){
		alert("GRANT 타입을 입력하여 주십시요.");
		$('input[name=grantTypes]').focus();
		return false;
	}
	
	if($('input[name=accessTokenValiditySeconds]').val() != ""){
		if (isNaN(parseInt($('input[name=accessTokenValiditySeconds]').val()))){
			alert("Token 유효기간을 숫자로 입력하여 주십시요.");
			$('input[name=accessTokenValiditySeconds]').select();
			return false;
		}
	}
	if($('input[name=refreshTokenValiditySeconds]').val() != ""){
		if (isNaN(parseInt($('input[name=refreshTokenValiditySeconds]').val()))){
			alert("리프레시 Token 유효기간을 숫자로 입력하여 주십시요.");
			$('input[name=refreshTokenValiditySeconds]').select();
			return false;
		}
	}
	
	return true;
}

function detail(key){
	if (!isDetail)return;
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL', clientId : key},
		success:function(json){
			var data = json;
			$("#btn_gen_id").hide();
			$('input[name=clientId]').css('width', '100%');
			$('input[name=clientId]').attr('readonly', true);
			$("#btn_clientId_byte").hide();
			$("#btn_gen_secret").hide();
			$('input[name=clientSecret]').css('width', '100%');
			//$('input[name=clientSecret]').attr('readonly', true);
			$("#btn_clientSecret_byte").hide();
			

			$("#ajaxForm input[type!=checkbox],#ajaxForm select,#ajaxForm textarea").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
			});

			// 구분자(,) 포함 strings --> checkbox checked
			var grantTypes = $('input[name=grantTypes]').val();
			if (grantTypes != "") {
				var grantTypeArr = grantTypes.split(",");
		        var $checkboxes = $("input[name=grantTypes_]");
		        $checkboxes.each(function(idx, element) {
		            if(grantTypeArr.indexOf(element.value) != -1) {
		                element.setAttribute("checked", "checked");
		            } else {
		                element.removeAttribute("checked");
		            }
		        });
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}

function init(key,callback){
	detail(key);
}

$(document).ready(function() {
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.clientId}";
	if (key != "" && key !="null"){
		isDetail = true;
	}
	init(key,detail);
	
	$("#btn_modify").click(function(){
		// checkbox checked --> 구분자(,) 포함 strings
        var selected = new Array();
        $("input[name=grantTypes_]:checked").each(function () {
            selected.push(this.value);
        });
        if (selected.length > 0) {
        	$('input[name=grantTypes]').val(selected.join(","));
        }
		
		if (!isValid()){
			return;
		}
		var postData = $('#ajaxForm').serializeArray();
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
				alert("저장 되었습니다.");
				goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});

	$("#btn_delete").click(function(){
		if(confirm("삭제하시겠습니까?")){
			var postData = $('#ajaxForm').serializeArray();
			postData.push({ name: "cmd" , value:"DELETE"});
			$.ajax({
				type : "POST",
				url:url,
				data:postData,
				success:function(args){
					if(args.status=="error"){
						alert("동기화중 오류입니다.\n확인하여 주십시요.\n" + args.message);
					}else{
						alert("삭제 되었습니다.");
						goNav(returnUrl);//LIST로 이동
					}
				},
				error:function(e){
					alert(e.responseText);
				}
			});
		}
	});
	
	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});
	
	$("#btn_gen_id").click(function(){
		//$('input[name=clientId]').val(generateString(32));
		$('input[name=clientId]').val(generateString( $("#btn_clientId_byte").val() ));
	});
	
	$("#btn_gen_secret").click(function(){
		//$('input[name=clientSecret]').val(generateString(128));
		$('input[name=clientSecret]').val(generateString( $("#btn_clientSecret_byte").val() ));
	});

	buttonControl(isDetail);
	titleControl(isDetail);
});

const characters ='ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
function generateString(length) {
    let result = '';
    const charactersLength = characters.length;
    for ( let i = 0; i < length; i++ ) {
        result += characters.charAt(Math.floor(Math.random() * charactersLength));
    }
    return result;
}
 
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
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" /> --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
				</div>
				<div class="title" id="title" >${rmsMenuName}</div>
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("clntManDtl.clntNm") %> <small>(*)</small></th><td><input type="text" name="clientName"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.clntId") %> <small>(*)</small></th>
							<td>
								<!--  <input type="text" name="clientId" readonly="readonly" style="width: calc(100% - 62px);"/>	-->
								<input type="text" name="clientId" style="width: calc(100% - 142px);"/>
								<select name="clientId_byte" id="btn_clientId_byte" style="width: 76px;">
									<option value="32" selected="selected">32 byte</option>
									<option value="64">64 byte</option>
									<option value="128">128 byte</option>
									<option value="256">256 byte</option>
								</select>								
								<img src="<c:url value="/img/btn_pop_input.png"/>" id="btn_gen_id"/>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.clntScrt") %>(API Key) <small>(*)</small></th>
							<td>
								<!--  <input type="text" name="clientSecret" readonly="readonly" style="width: calc(100% - 62px);"/>	-->
								<input type="text" name="clientSecret" style="width: calc(100% - 142px);"/>
								<select name="clientSecret_byte" id="btn_clientSecret_byte" style="width: 76px;">
									<option value="32">32 byte</option>
									<option value="64">64 byte</option>
									<option value="128" selected="selected">128 byte</option>
									<option value="256">256 byte</option>
								</select>	
								<img src="<c:url value="/img/btn_pop_input.png"/>" id="btn_gen_secret"/>
							</td>
						</tr>
						<tr>
							<th>SCOPE(<%= localeMessage.getString("clntManDtl.sprt") %> ,) <small>(*)</small></th><td><input type="text" name="scope"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.grntTp") %>(<%= localeMessage.getString("clntManDtl.sprt") %> ,) <small>(*)</small></th>
							<td>
								<input type="checkbox" name="grantTypes_" value="client_credentials"> client_credentials
<%--								<input type="checkbox" name="grantTypes_" value="authorization_code"> authorization_code--%>
<%--								<input type="checkbox" name="grantTypes_" value="password"> password--%>
								<input type="checkbox" name="grantTypes_" value="refresh_token"> refresh_token
								<input type="checkbox" name="grantTypes_" value="api_key"> api_key
							</td>
								<input type="hidden" name="grantTypes"/>
							</td>
						</tr>
						<tr>
							<th>REDIRECT URI</th><td><input type="text" name="redirectUri"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.athrt") %>(<%= localeMessage.getString("clntManDtl.sprt") %> ,)</th><td><input type="text" name="authorities"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.rsrc") %>(<%= localeMessage.getString("clntManDtl.sprt") %> ,)</th><td><input type="text" name="resourceIds"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.tknExprtnDt") %></th><td><input type="text" name="accessTokenValiditySeconds"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.rfrshTknExprtnDt") %></th><td><input type="text" name="refreshTokenValiditySeconds"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.atmtcApprvlScp") %>(<%= localeMessage.getString("clntManDtl.sprt") %> ,)</th><td><input type="text" name="autoApprove"/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("clntManDtl.allwIp") %>(<%= localeMessage.getString("clntManDtl.sprt") %> ,)</th><td><input type="text" name="allowedIps"/></td>
						</tr>
						<tr>
							<th>Security Key</th><td><textarea name="securityKey" rows="3" style="width:100%;"></textarea></td>
						</tr>
					</table>
				</form>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->
	</body>
</html>