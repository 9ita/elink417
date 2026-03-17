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
var url = '<c:url value="/onl/transaction/tracking/trackingMan.json" />';

// var gridPopupData = window.dialogArguments["gridPopupData"];
// var msgDpstYMS = window.dialogArguments["msgDpstYMS"];
// var eaiBzwkDstcd = window.dialogArguments["eaiBzwkDstcd"];
// var logPrcssSerno = window.dialogArguments["logPrcssSerno"];

let gridObj;

$(document).ready(function() {	
	
	// console.log("eaiSvcSerno :"+ eaiSvcSerno);
	gridObj = $('#grid').jqGrid({
		//업무데이터 변경 GRID
		colNames : ['순서',
			'이름',
			'설명',
			'값',
			'길이'
		],
		colModel : [
			{ name : 'rownum', align : 'center', width:'30', editable : true, editoptions : {readonly : true} },
			{ name : 'name', align : 'left', width:'110', editable : true, editoptions : {readonly : true} },
			{ name : 'desc', align : 'left', width:'110', editable : true, editoptions : {readonly : true} },
			{ name : 'value', align : 'left', editable : true, editoptions : {readonly : true} },
			{ name : 'len', align : 'center', width:'30', editable : true, editoptions : {readonly : true} }
		],
		jsonReader : {
			repeatitems : false,
			root : "bizGridRows"
		},
		rowNum: 10000,
		height : "600px",
		autowidth : true,
		viewrecords : true,
		ondblClickRow: function(rowId) {
			lastsel4=rowId;
			$('#grid4').editRow(rowId,false);
		},
		onSelectRow: function(rowId,status){
			$('#grid4').restoreRow((lastsel4)?lastsel4:rowId);
		},
	});

	$("#btn_close").click(function(){
		window.close();
	});
	
	buttonControl();

	$("#grid")[0].addJSONData(opener.gridPopupData)

});

</script>
</head>
	<body>

	<div class="popup_box">
		<div class="search_wrap">
			<button type="button" class="cssbtn" id="btn_close"><i class="material-icons">cancel</i> <%= localeMessage.getString("button.close") %></button>
		</div>
		<div class="title">업무데이터</div>
		<table id="grid" ></table>
		<div id="pager"></div>
	</div><!-- end content_middle -->
	
	</body>
</html>

