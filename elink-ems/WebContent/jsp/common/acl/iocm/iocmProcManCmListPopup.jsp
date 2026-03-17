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
var pkgNumber = window.dialogArguments['pkgNumber'];
var url  = '<c:url value="/common/acl/iocm/iocmProcMan.json" />';
$(document).ready(function() {
	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : url,
		postData : { cmd: 'LIST_CM', 'eaiBzwkDstCd': eaiBzwkDstCd ,'pkgNumber': pkgNumber},
		colNames : [ 
					'<%= localeMessage.getString("iocmProc.apCode")%>',
					'<%= localeMessage.getString("iocmProc.cmPkgNo")%>',
					'<%= localeMessage.getString("iocmProc.cmFileList")%>',
					],
		colModel : [ 
			{ name: 'APCODE', align: 'center' },
			{ name: 'PKGNUMBER', align: 'center' },
			{ name: 'FILENAME', align: 'center' }
		],
		jsonReader : {
	    	root : "cmFileList",
			repeatitems : false
		},
		height : "300",
		autowidth : true,
		multiboxonly: true,
		loadComplete: function(data) {
			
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
	$("#btn_close").click(function(){
		window.close();
	});
});


</script>
</head>
	<body>
		<div class="popup_box">
			<div class="search_wrap">
				<img src="<c:url value="/img/btn_close.png"/>" alt="" id="btn_close" level="R" status="DETAIL,NEW"/>	
			</div>
			<div class="title">CM LIST FILES </div>
			<form id="ajaxForm">
				<table id="grid"></table>
			</form>
		</div><!-- end.popup_box -->
	</body>
</html>