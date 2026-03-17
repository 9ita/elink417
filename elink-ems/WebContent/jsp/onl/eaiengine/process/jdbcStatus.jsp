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
var url      = '<c:url value="/onl/eaiengine/process/eaiEngineStatus.json" />';
var url_view = '<c:url value="/onl/eaiengine/process/eaiEngineStatus.view" />';

function init() {
	list();
	
}

function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
	postData["command"]="jdbc";
	$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
}



$(document).ready(function() {	
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	gridPostData["command"]="jdbc";
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("jdbcStatus.instName") %>',
                  '<%= localeMessage.getString("jdbcStatus.poolName") %>',
                  'waiting.thread',
                  'close.count',
                  'active',
                  'max.size',
                  'create.count',
                  'current.size'
                  ],
		colModel:[
				{ name : 'process' 	  		, align:'center'  ,width:50 },
				{ name : 'name'       		, align:'center'  ,width:100},
				{ name : 'waiting.thread'   , align:'center'  ,width:50 },
				{ name : 'close.count'      , align:'center'  ,width:50 },
				{ name : 'active'      		, align:'center'  ,width:50 },
				{ name : 'max.size'         , align:'center'  ,width:50 },
				{ name : 'create.count'     , align:'center'  ,width:50 },
				{ name : 'current.size'     , align:'center'  ,width:50 }
				],
				
        jsonReader: {
             repeatitems:false
        },	          
        //pager : $('#pager'),
		//page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		rowList : 100,
		loadComplete:function (d){
			
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},
		gridComplete : function(d) {
			var colModel = $(this).getGridParam("colModel");
			for (var i = 0; i < colModel.length; i++) {
				$(this).setColProp(colModel[i].name,{sortable : false});
			}
		},
		ondblClickRow: function(rowId) {
			
        },
        onCellSelect: function(rowId, index, contents, event){
        
       }
       
	});
	

	$("#btn_search").click(function(){
		list("1");
		
	});
	
	$("#btn_excel").click(function(event) {
		var url_excel = '<c:url value="/onl/eaiengine/process/eaiEngineStatus.excel" />';
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //title : 서비스코드_거래처리seq
        var title = "<%=localeMessage.getString("jdbcStatus.title") %>";
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
		return false;     
	});
	
	buttonControl();
	init();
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
			<div class="content_middle">
				<div class="search_wrap">
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W" />	
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%= localeMessage.getString("jdbcStatus.title") %></div>
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>		
</html>

