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
var url      = '<c:url value="/onl/admin/authserver/scopeMan.json" />';
var url_view = '<c:url value="/onl/admin/authserver/scopeMan.view" />';

$(document).ready(function() {
	var gridPostData = getSearchForJqgrid("cmd","LIST");
//    gridPostData["serviceType"]='FEP';
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("scpMan.scpNm") %>',
                  '<%= localeMessage.getString("scpMan.scpId") %>',
                  '<%= localeMessage.getString("scpMan.desc") %>'
                  ],
		colModel:[
				{ name : 'SCOPENAME', align:'left', sortable:false },
				{ name : 'SCOPEID', align:'left', sortable:false },
				{ name : 'DESCRIPTION', align:'left', sortable:false }
				],
        jsonReader: {
             repeatitems:false
        },
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId);
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page=' + $(this).getGridParam("page");
            url2 += '&returnUrl=' + getReturnUrl();
            url2 += '&menuId=' + '${param.menuId}';
			//검색값
            url2 += '&' + getSearchUrl();
            //key값
            url2 += '&scopeId=' + rowData['SCOPEID'];
            goNav(url2);
        }
	});
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1"  }).trigger("reloadGrid");

	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 += '?cmd=DETAIL';
		url2 += '&page=' + $("#grid").getGridParam("page");
		url2 += '&returnUrl=' + getReturnUrl();
        url2 += '&menuId=' + '${param.menuId}';
		//검색값
        url2 += '&' + getSearchUrl();
        goNav(url2);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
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
					<button type="button" class="cssbtn" id="btn_new"><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" /> --%>

				</div>
				<div class="title"><%= localeMessage.getString("scpMan.title") %></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("scpMan.scpNm") %></th>
							<td><input type="text" name="searchScopeName" value="${param.searchScopeName}"></td>
							<th style="width:180px;"><%= localeMessage.getString("scpMan.scpId") %></th>
							<td><input type="text" name="searchScopeId" value="${param.searchScopeId}"></td>
						</tr>
					</tbody>
				</table>
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->
	</body>
</html>