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

var url      = '<c:url value="/bat/admin/cron/cronMan.json" />';
var url_view = '<c:url value="/bat/admin/cron/cronMan.view" />';


$(document).ready(function() {	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	//gridPostData.searchSchedId = $("input[name=searchSchedId]").val();
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData: gridPostData,
		colNames:['<%= localeMessage.getString("cron.schedId") %>',
                  '<%= localeMessage.getString("cron.cronExp") %>',
                  '실행주기',
                  '<%= localeMessage.getString("cron.jobClassName") %>',
<%--              '<%= localeMessage.getString("cron.schedDstCd") %>', --%>
                  '스케쥴구분',
                  '<%= localeMessage.getString("cron.scanDirName") %>',
                  '<%= localeMessage.getString("cron.timerMsg") %>'
                  ],
		colModel:[
				{ name : 'SCHEDID', align:'center', sortable:false, width:50 },
				{ name : 'CRONEXP', align:'left', width:60 },
				{ name : 'CRONDESC', align:'left', width:100 },
				{ name : 'JOBCLASSNAME', align:'left', width:150 },
				{ name : 'SCHEDDSTCD', align:'center', width:80 ,
					  formatter: function (cellvalue) {
			                 if ( cellvalue == 'F' ) {
			                 	return '폴링';
                          } else if ( cellvalue == 'T' ) {
			                 	return '타이머';
                          } else {
                           	return cellvalue;
                          }
                       }
				},
				{ name : 'SCANDIRNAME', align:'left' },
				{ name : 'TIMERMSG', align:'left', width:80 }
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
				$(this).setColProp(colModel[i].name, {sortable : false});
			}
		},			
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var key = rowData['SCHEDID'];
            var schedDstCd = rowData['SCHEDDSTCD']=='폴링'?'F':'T';
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&schedId='+key;
            url2 += '&schedDstCd='+schedDstCd;
            goNav(url2);
        },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}	
    	}
        
	});
			
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		//postData.searchSchedId = $("input[name=searchSchedId]").val();
		$("#grid").setGridParam({postData:postData, page:"1"}).trigger("reloadGrid");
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
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
					<button type="button" class="cssbtn" id="btn_new" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%= localeMessage.getString("cron.title") %><span class="tooltip"><%= localeMessage.getString("cron.tooltip") %></span></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("cron.search") %></th>
							<td><input type="text" name="searchSchedId" value="${param.searchSchedId}"></td>
						</tr>
					</tbody>
				</table>
				
				<table id="grid" ></table>
				<div id="pager"></div>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>
</html>
