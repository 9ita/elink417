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
<style type="text/css">
.img_pointer { cursor:pointer; }
.ui-common-table { width: 100% !important; }
.ui-jqgrid .ui-jqgrid-hbox { padding-right: 0px !important; }
</style>
<script type="text/javascript">
var eaiBzwkDstCd = window.dialogArguments['eaiBzwkDstCd'];
var url	= '<c:url value="/onl/admin/rule/layoutMan.json"/>';
$(document).ready(function() {
	$('#title_suffix').html(eaiBzwkDstCd);
	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : url,
		postData : { cmd: 'LIST_CM', 'eaiBzwkDstCd': eaiBzwkDstCd },
		colNames : [ 'CM패키지번호', 'CM패키지명', '작성자', 'CM예정일'],
		colModel : [ 
			{ name: 'CMID', align: 'center' },
			{ name: 'TITLE', align: 'left' },
			{ name: 'USERID', align: 'center' },
			{ name: 'CMDAY', align: 'center' }],
		jsonReader : {
	    	root : "cmList",
			repeatitems : false
		},
		height : "300",
		autowidth : true,
		rowNum : 10000,
		multiselect: true,
		multiboxonly: true,
		beforeSelectRow: function(rowId, e) {
			$(this).jqGrid('resetSelection');
		},
		loadComplete: function(data) {
			$(':checkbox#cb_grid').prop('disabled', true);
		},
		loadError: function(xhr,status,error){
			if (xhr.responseText != null) {
				try {
					alert(JSON.parse(xhr.responseText).errorMsg);
				} catch (e) {
					alert(error);
				}
			}
			window.close();
	    }
	});
	$('#btn_cmsave').click(onclickBtnCmSave);
	$("#btn_close").click(function(){
		window.close();
	});
});

function onclickBtnCmSave() {
	var sel = $('#grid').jqGrid('getGridParam', 'selarrrow');
	if (sel.length == 0) {
		alert('하나의 CM패키지를 선택 해주세요.');
		return;
	}
	if (!confirm('CM 적용하시겠습니까?')) {
		return;
	}
	var cmId = "";
	$(sel).each(function(index, i) {
		cmId = $('#grid').getCell(i, 'CMID');
		return false;
	});
	var value = {
		'CmId': cmId
	}
	window.returnValue = value;
	window.close();
}

</script>
</head>
	<body>
		<div class="popup_box">
			<div class="search_wrap">
				<img src="<c:url value="/img/btn_operate.png"/>" alt="" id="btn_cmsave" level="R" status="DETAIL,NEW" />
				<img src="<c:url value="/img/btn_close.png"/>" alt="" id="btn_close" level="R" status="DETAIL,NEW"/>	
			</div>
			<div class="title">업무구분코드 : <span id="title_suffix"></span></div>
			<form id="ajaxForm">
				<table id="grid"></table>
			</form>
		</div><!-- end.popup_box -->
	</body>
</html>