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
$(document).ready(function() {
	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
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
		height : "250",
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
	    }
	});
	// ComboBox 세팅
	initSelBzwkDstcd();
	$('#btn_search').click(onclickBtnSearch);
	$('#btn_cmsave').click(onclickBtnCmSave);
	$("#btn_close").click(function(){
		window.close();
	});
});

function initSelBzwkDstcd() {
	$.ajax({  
		type: "POST",
		dataType:"json",
		url: '<c:url value="/onl/transaction/online/transactionStatus.json"/>',
		data: { 'cmd': 'LIST_CODE' },
		success:function(json){
			if (json.codeList == null || json.codeList.length == 0) {
				return;
			}
			for (var i=0; i<json.codeList.length; i++) {
				var item = json.codeList[i];
				$('#selBzwkDstcd').append('<option value="'+ item.EAIBZWKDSTCD +'">['+ item.EAIBZWKDSTCD + '] '+ item.BZWKDSTICNAME +'</option>');
			}
		},
		error:function(xhr,status,error){
			if (xhr.responseText != null) {
				try {
					alert(JSON.parse(xhr.responseText).errorMsg);
				} catch (e) {
					alert(error);
				}
			}
		}
	});
}

function onclickBtnSearch() {
	if ($('#selBzwkDstcd').val() == '') {
		alert('업무구분코드를 선택하세요');
		return;
	}
	var params = {};
	params['cmd'] = 'LIST_CM';
	params['eaiBzwkDstCd'] = $('#selBzwkDstcd').val();
	$("#grid").setGridParam({ 
		'postData': params,
		'url': '<c:url value="/onl/admin/rule/layoutMan.json"/>'
	}).trigger("reloadGrid");
}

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
	sel.each(function(index, i) {
		cmId = $('#grid').getCell(sel[i], 'CMID');
		return false;
	});
	window.returnValue = cmId;
	window.close();
}

</script>
</head>
	<body>
		<div class="popup_box">
			<div class="search_wrap">
				<img src="<c:url value="/img/btn_operate.png"/>" alt="" id="btn_cmsave" level="R" status="DETAIL,NEW" />
				<img src="<c:url value="/img/btn_close.png"/>" id="btn_close" level="R" status="DETAIL,NEW"/>	
			</div>
			<div class="title">KB IT 관리 외 업무구분코드 변경관리 화면</div>
			<form id="ajaxForm">
				<table class="table_row" cellspacing="0">
					<tbody>
						<tr>
							<th style="width:20%;">업무구분코드</th>
							<td>
								<select id="selBzwkDstcd" style="width:306px;">
									<option value="">선택하지 않음</option>
								</select>
								&nbsp;&nbsp;
								<img id="btn_search" src="<c:url value="/images/bt/bt_search.gif"/>" alt="검색">
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid"></table>
			</form>
		</div><!-- end.popup_box -->
	</body>
</html>