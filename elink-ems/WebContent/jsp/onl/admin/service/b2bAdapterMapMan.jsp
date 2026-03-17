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
var url      = '<c:url value="/onl/admin/service/b2bAdapterMapMan.json" />';
var url_view = '<c:url value="/onl/admin/service/b2bAdapterMapMan.view" />';
var url_excel= '<c:url value="/onl/admin/service/b2bAdapterMapMan.excel" />';


$(document).ready(function() {	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:[
					'<%= localeMessage.getString("b2bAdapterMap.eaiSvrInst")%>',
					'<%= localeMessage.getString("b2bAdapterMap.eaiSvcCd")%>',
					'<%= localeMessage.getString("b2bAdapterMap.instiCd")%>',
					'<%= localeMessage.getString("b2bAdapterMap.detailBizDstName")%>',
					'<%= localeMessage.getString("b2bAdapterMap.adptBzwkGrp")%>',
					'<%= localeMessage.getString("b2bAdapterMap.adptBzwkName")%>'
                  ],
		colModel:[
				{ name : 'EAISEVRINSTNCNAME'        , align:'left'	,sortable:false  },
				{ name : 'EAISVCNAME'               , align:'left'  },
				{ name : 'EXTNLINSTIIDNFINAME'      , align:'left'  },
				{ name : 'DMNDDTALSBZWKDSTICNAME'   , align:'left'  },
				{ name : 'PSVSYSADPTRBZWKGROUPNAME' , align:'left'  },
				{ name : 'ADPTRBZWKNAME'            , align:'left'  }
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
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var key = rowData['EAISEVRINSTNCNAME'];
            var key2 = rowData['EAISVCNAME'];
            var key3 = rowData['EXTNLINSTIIDNFINAME'];
            var key4 = rowData['DMNDDTALSBZWKDSTICNAME'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&eaiSevrInstncName='+key;
            url2 += '&eaiSvcName='+key2;
            url2 += '&extnlInstiIdnfiName='+key3;
            url2 += '&dmndDtalsBzwkDsticName='+key4;
            goNav(url2);
        },loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'b2bAdapterMapping');
		return false;
	});
	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
		//검색값
        url2 += '&'+getSearchUrl();

        goNav(url2);
	});
	
	$("input[name*=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	$("#btn_initialize").click(function(){
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'INITIALIZES'},
			success:function(json){
				alert(json.message);
			},
			error:function(e){
				alert(e.responseText);
			}
		});		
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
					<button type="button" class="cssbtn" id="btn_initialize" level="W"><i class="material-icons">restart_alt</i> <%= localeMessage.getString("button.reset") %></button>
					<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
<%-- 					<img src="<c:url value="/img/btn_initialize.png"/>" alt="" id="btn_initialize" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	 --%>
				</div>
				<div class="title"><%= localeMessage.getString("b2bAdapterMap.title")%><span class="tooltip"><%= localeMessage.getString("b2bAdapterMap.tooltip")%></span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:180px;"><%= localeMessage.getString("b2bAdapterMap.eaiSvrInst")%></th>
								<td>
									<input type="text" name="searchEaiSevrInstncName" value="${param.searchEaiSevrInstncName}">
								</td>		
								<th style="width:180px;"><%= localeMessage.getString("b2bAdapterMap.eaiSvcCd")%></th>
								<td>
									<input type="text" name="searchEaiSvcName" value="${param.searchEaiSvcName}">
								</td>		
							</tr>	
							<tr>	
								<th style="width:180px;"><%= localeMessage.getString("b2bAdapterMap.adptBzwkGrp")%></th>
								<td>
									<input type="text" name="searchAdptBzwkGrp" value="${param.searchAdptBzwkGrp}">
								</td>					
								<th style="width:180px;"><%= localeMessage.getString("b2bAdapterMap.adptBzwkName")%></th>
								<td>
									<input type="text" name="searchAdptBzwkName" value="${param.searchAdptBzwkName}">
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

