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
var url      = '<c:url value="/onl/admin/service/osidInstiMan.json" />';
var url_view = '<c:url value="/onl/admin/service/osidInstiMan.view" />';
var url_excel= '<c:url value="/onl/admin/service/osidInstiMan.excel" />';
$(document).ready(function() {	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("osidInsti.adapterGroup")%>',
                  '<%=localeMessage.getString("osidInsti.adapterName")%>',
                  '<%=localeMessage.getString("osidInsti.adapterDesc")%>',
                  'IP',
                  '<%=localeMessage.getString("osidInsti.portNum")%>',
                  '<%=localeMessage.getString("osidInsti.eaiBzwkDstcd")%>',
                  '<%=localeMessage.getString("osidInsti.bzwkctnt")%>'
                  ],
		colModel:[
				{ name : 'ADPTRBZWKGROUPNAME'	, align:'left'	,sortable:false },
				{ name : 'PRPTYGROUPNAME'		, align:'left'  },
				{ name : 'INSTINAME'			, align:'left'  },
				{ name : 'IPNUM'				, align:'left' },
				{ name : 'PORTNUM'				, align:'left' },
				{ name : 'EAIBZWKDSTCD'			, align:'center' ,width : '50px;'	  },
				{ name : 'EAIBZWKHANGLNAME'		, align:'left'  }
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
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},			
		loadComplete:function (d){
			//$("#grid").tuiTableRowSpan("0");
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},		
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&adptrBzwkGroupName='+rowData['ADPTRBZWKGROUPNAME'];
            goNav(url2);
        }		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');
	$("#btn_excel").click(function(event) {
	  event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%=localeMessage.getString("osidInsti.title")%>');
		return false;
	});
	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	 
	//검색값  enter시  조회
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
					<button type="button" class="cssbtn" id="btn_excel" level="W"><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	 --%>
				</div>
				<div class="title"><%=localeMessage.getString("osidInsti.title")%><span class="tooltip"> </span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:180px;"><%=localeMessage.getString("osidInsti.adapterGroup")%></th>
								<td>
									<input type="text" name="searchAdptrBzwkGroupName" value="${param.searchAdptrBzwkGroupName}">
								</td>	
								<th style="width:180px;"><%=localeMessage.getString("osidInsti.adapterDesc")%></th>
								<td>
									<input type="text" name="searchInstiName" value="${param.searchInstiName}">
								</td>
							</tr>
							<tr>						
								<th style="width:180px;"><%=localeMessage.getString("osidInsti.portNum")%></th>
								<td>
									<input type="text" name="searchPortNum" value="${param.searchPortNum}">
								</td>
								<th style="width:180px;">IP</th>
								<td>
									<input type="text" name="searchIp" value="${param.searchIp}">
								</td>
							</tr> 
						</tbody>
					</table>
				</form>
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

