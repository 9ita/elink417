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
var url      = '<c:url value="/onl/adapter/socket/socketLogContents.json" />';
var url_view = '<c:url value="/onl/adapter/socket/socketLogContents.view" />';
var url_excel= '<c:url value="/onl/adapter/socket/socketLogContents.excel"/>';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
		
			new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSevrInstncName]")).setData(json.instanceList).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchLogLevel]")).setData(json.logLevelRows).setFormat(nameOptionFormat).rendering();
			
			putSelectFromParam();
			
			if(typeof callback === 'function') {
				callback(key);
			}
						
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
// 	postData["logType"] = $("input[name=logType]:checked").val();
// 	postData["searchText"] = $("input[name=searchText]").val();
	$("#grid").setGridParam({ url:url,postData: postData ,datatype:'json'}).trigger("reloadGrid");
}


$(document).ready(function() {	
	
	init();	
	
//     var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		/*url: url,  */
// 		postData : gridPostData,
		colNames:['<%=localeMessage.getString("socketLog.logCtnt") %>'
                  ],
		colModel:[
				{ name : 'logContent'          , align:'left' }
				
				],
        jsonReader: {
             repeatitems:false
        },	         
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : 10000,
	    //autoheight: true,
	    height : '550',
		autowidth: true,
		viewrecords: true,
		loadComplete:function (d){
	    	
	    },
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    'error: session is closed');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},			
		ondblClickRow: function(rowId) {
		}
			
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		list();
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			list();
		}
	});
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridJsonToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),"<%=localeMessage.getString("socketLog.title") %>");
		return false;
	});	
	
	buttonControl();
	list();
	
	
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
					<button type="button" class="cssbtn" id="btn_excel" level="W" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>		
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>"  id="btn_excel"  level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
				</div>
				<div class="title"><%=localeMessage.getString("socketLog.title") %></div>
				<form id="ajaxForm"  onsubmit="return false;">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("socketLog.serverInstNm") %></th>
							<td>
								<div class="select-style">
									<select  name="searchEaiSevrInstncName" value="${param.searchEaiSevrInstncName}" style="width:100%"></select>
								</div>	
							</td>
							<th style="width:130px;"><%=localeMessage.getString("socketLog.loglevel") %></th>
							<td>
								<div class="select-style">	
									<select name="searchLogLevel" value="${param.searchLogLevel}" style="width:100%;"> 
									</select>
								</div>
							</td>
							<th style="width:130px;"><%=localeMessage.getString("socketLog.condition") %></th>
							<td>
								<div>	
									<input type="text" name="searchText" />
								</div>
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

