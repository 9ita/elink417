<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
	request.setCharacterEncoding("UTF-8");
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script type="text/javascript">

$(document).ready(function() {
	$('#startDatepicker,#endDatepicker').inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$('#startDatepicker,#endDatepicker').val(getToday());
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url: '<c:url value="/onl/admin/rule/iocmRstMan.json"/>',
		postData : getSearchForJqgrid("cmd","LIST"),
		colNames : [ 
			'<%=localeMessage.getString("iocmRstMan.apCode")%>', 
			'<%=localeMessage.getString("iocmRstMan.pkgNumber")%>', 
			'<%=localeMessage.getString("iocmRstMan.cmDstCd")%>', 
			'<%=localeMessage.getString("iocmRstMan.cmDate")%>', 
			'<%=localeMessage.getString("iocmRstMan.aplyYn")%>', 
			'<%=localeMessage.getString("iocmRstMan.errCd")%>' 
		],
		colModel : [ 
			{ name: 'EAIBZWKDSTCD'		, align: 'center' }, 
			{ name: 'MODFIMGTPCKAGNO'	, align: 'center' }, 
			{ name: 'CHMNKNDDSTCD'		, align: 'center' }, 
			{ name: 'MODFIMGTMODFIYMS'	, align: 'center', formatter: timeStampFormat }, 
			{ name: 'EAIAPLYYN'			, align: 'center' }, 
			{ name: 'CHMNERRCD'			, align: 'center' } 
		],
		jsonReader : {
			root : "cmList",
			repeatitems : false
		},
		autowidth: true,
		viewrecords: true,
		height: '600',
		loadError: function(xhr,status,error){
			if (xhr.responseText != null) {
				try {
					alert(JSON.parse(xhr.responseText).errorMsg);	
				} catch (e) {
					alert(error);
				}
			}
	    },
	    ondblClickRow: function(rowId) {
	    	var rowData = $(this).getRowData(rowId);
	    	var url2 = '<c:url value="/onl/admin/rule/iocmRstMan.view"/>';
	    	var args = new Object();
	    	url2 += '?cmd=POPUP';
	    	args['apCode'] = jQuery.trim(rowData.EAIBZWKDSTCD);
	    	args['pkgNumber'] = jQuery.trim(rowData.MODFIMGTPCKAGNO);
	    	showModal(url2, args, 600, 400, null);
	    }
	});
	
	$('#btn_search').click(search);
});

function search() {
	$("#grid").setGridParam({ 
		postData: getSearchForJqgrid("cmd","LIST")
	}).trigger("reloadGrid");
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
		<div class="content_middle" id="content_middle">
			<div class="search_wrap">
				<img id="btn_search" src="<c:url value="/img/btn_search.png"/>" level="R" />
			</div>
			<div class="title"><%=localeMessage.getString("iocmRstMan.title")%><span class="tooltip"><%=localeMessage.getString("iocmRstMan.tooltip")%></span></div>
			<div class="contents">
				<table class="search_condition" cellspacing="0">
					<tbody>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("iocmRstMan.cmDate")%></th>
							<td>
								<input type="text" name="searchStartDate" id="startDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
								~
								<input type="text" name="searchEndDate" id="endDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
							</td>
							<th style="width:180px;"><%=localeMessage.getString("iocmRstMan.apCode")%></th>
							<td>
								<input type="text" name="searchApCode" />
							</td>
							<th style="width:180px;"><%=localeMessage.getString("iocmRstMan.pkgNumber")%></th>
							<td>
								<input type="text" name="searchPkgNumber" />
							</td>
						</tr>
						<tr>
					</tbody>
				</table>
				<table id="grid"></table>
			</div>
		</div>
	</div>
</body>
</html>