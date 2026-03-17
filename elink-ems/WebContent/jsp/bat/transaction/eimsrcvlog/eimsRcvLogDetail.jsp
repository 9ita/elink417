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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">

	var isDetail = false;
	var lastsel2;
	var url = '<c:url value="/bat/transaction/eimsrcvlog/eimsRcvLog.json" />';

	function unformatterFunction(cellvalue, options, rowObject) {
		return "";
	}

	function formatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "<img id='btn_pop_delete' name='img_"+rowId+"' src=<c:url value='/images/bt/pop_delete.gif' /> />";
	}

	function detail(key1,key2) {
		
		if (!isDetail) return;
		
		key2 = key2.replace(/\-/gi,"").replace(/\:/gi,"").replace(/\ /gi,"");
		
		$.ajax({
			type:"POST",
			url:url,
			dataType:"json",
			data:{cmd : 'DETAIL', sn : key1 , regDate : key2},
			success:function(json){
				var data = json;
				var detail = json.detail;
				$("textarea").each(function(){
                    var name = $(this).attr('name');
                    if ( name != null ) {
                    	var txt = detail[name.toUpperCase()].replace(/\]/gi,"]\n");
                        $(this).val(txt);
                    }
                });
			},
			error : function(e) {			
				alert(e.responseText);
			}
		});
		
	}
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key1 = String("${param.searchSN}");
		var key2 = "${param.searchRegDate}";

		$("input").each(function(){
			$(this).attr("readonly",true);
		});
		$("select").each(function(){
			$(this).attr("disabled",true);
			$(this).css({'background-color' : '#ffffff'});
		});
		
		if (key1 != "" && key1 != "null" && key2 != "" && key2 != "null") {
			isDetail = true;
		}		
		
		detail(key1,key2);

		$("#btn_previous").click(function() {
			goNav(returnUrl);  //LIST로 이동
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
			<div class="content_middle" id="content_middle">
				<div class="search_wrap">
<!-- 				
					<img src="<c:url value="/img/btn_clone_bap.png"/>" alt="" id="btn_clone" level="R" status="DETAIL"/>
					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
-->					
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title">EIMS 수신인터페이스 정보</div>
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr><th style="width:150px;">EIMS 배치 수신데이터</th><td><textarea name="rcptncn" style="width:100%;height:400px"></textarea></td></tr>
					</table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>