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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">
var url      = '<c:url value="/onl/admin/sna/luhostMan.json" />';
var url_view = '<c:url value="/onl/admin/sna/luhostMan.view" />';

	var isDetail = false;
	
	function isValid() {
		
		var snaAdptrSevrIpName = $('input[name=snaAdptrSevrIpName]').val();
		if ( snaAdptrSevrIpName == "") {
			alert("어댑터 그룹명 입력해 주세요");
			$('input[name=snaAdptrSevrIpName]').focus();
			return false;
		}
		
		var snaAdptrSevrCtnt = $('input[name=snaAdptrSevrCtnt]').val();
		if ( snaAdptrSevrCtnt == "") {
			alert("LU 그룹명 입력해 주세요");
			$('input[name=snaAdptrSevrCtnt]').focus();
			return false;
		}

		return true;
	}
	
	
	function detail(key) {
		if (!isDetail)
			return;
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				snaAdptrSevrName : key
			},
			success : function(json) {
				var data = json;
				
				$("input[name=snaAdptrSevrName]").attr('readonly', true);
				
				$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
					var name = $(this).attr("name");
					var tag  = $(this).prop("tagName").toLowerCase();
					$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
				});

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	

	$(document).ready(function() {
		
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.snaAdptrSevrName}";
		
		if (key != "" && key != "null") {
			isDetail = true;
		}

		detail(key);
		
		$("#btn_modify").click(function() {
			
			if (!isValid()){
				return;
			}
			//공통부만 form으로 구성
			var postData = $('#ajaxForm').serializeArray();
			
			if (isDetail) {
				postData.push({
					name : "cmd",
					value : "UPDATE"
				});
			} else {
				postData.push({
					name : "cmd",
					value : "INSERT"
				});
			}
			
			  $.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(json) {
					if(json.message == "success"){
						alert("<%= localeMessage.getString("common.saveMsg") %>");
						goNav(returnUrl);//LIST로 이동
					}else{
						alert(json.message);
					}
				},
				error : function(e) {
					alert("error"+e.responseText);
				}
			});  
		});
		
		$("#btn_delete").click(function() {
			
			if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){  
				var postData = $('#ajaxForm').serializeArray();
				
				postData.push({
					name : "cmd",
					value : "DELETE"
				});
				
				console.log(postData)
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(json) {
						if(json.message == "success"){
							alert("<%= localeMessage.getString("common.deleteMsg") %>");
							goNav(returnUrl);//LIST로 이동
						}else{
							alert(json.message);
						}
	
					},
					error : function(e) {
						alert(e.responseText);
					}
				});
			}else{
				return false;
			}	
		});
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});

		buttonControl(isDetail);
		titleControl();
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
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				
					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	
				</div>
				<div class="title">LU 그룹</div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:10%;">어댑터 기동 서버명</th>
							<td>
								<input type="text"  name="snaAdptrSevrName" />
							</td>
						</tr>
						<tr>
							<th>어댑터 기동 서버IP</th>
							<td>
								<input type="text"  name="snaAdptrSevrIpName" />
							</td>
						</tr>
						<tr>
							<th>어댑터 기동 서버 설명</th>
							<td>
								<textarea name="snaAdptrSevrCtnt" id="snaAdptrSevrCtnt" style="height:50px;"></textarea>
							</td>
						</tr>
					</table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>