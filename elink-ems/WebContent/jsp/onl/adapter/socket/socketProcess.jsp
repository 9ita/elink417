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
var url      = '<c:url value="/onl/adapter/socket/socketProcess.json" />';
var url_view = '<c:url value="/onl/adapter/socket/socketProcess.view" />';
var url_excel = '<c:url value="/onl/adapter/socket/socketProcess.excel" />';

var timer;

function init(callback) {
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'LIST_INIT_COMBO'
			},
			success : function(json) {
				new makeOptions("CODE", "NAME").setObj(
						$("select[name=searchRealTimeCd]")).setData(
						json.realTimeGroupRows).rendering();

				if (typeof callback === 'function') {
					callback();
				}
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	}
	
function fontFormatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue=="true"){
		return "<font color='#0000FF'>"+cellvalue+"</font>";
	}else if (cellvalue=="false"){
		return "<font color='#FF0000'>"+cellvalue+"</font>";
	}
}	
function unformatterFunction(cellvalue, options, rowObject) {
	return cellvalue;
}
function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
	$("#grid").setGridParam({ url:url,postData: postData ,datatype:'json'}).trigger("reloadGrid");
}

$(document).ready(function() {
	var mod = DOMPurify.sanitize(sessionStorage["mod"]);
	if (mod == undefined || mod == "")
		mod = "ALL";
	else
		sessionStorage["mod"] = "";

	$(
			"input:radio[name=searchType]:radio[value='"
					+ mod + "']").attr("checked", true);
				
	$('#grid').jqGrid({
		datatype : "local",
		mtype : 'POST',
		//url : url,
		//postData : gridPostData,
		colNames : [ 
		             '<%= localeMessage.getString("adapterStat.adapterGroup") %>',
		             '<%= localeMessage.getString("adapterStat.instanceName") %>',
		             '<%= localeMessage.getString("adapterStat.adapterName") %>',
		             '<%= localeMessage.getString("adapterStat.adapterDesc") %>',
		             'Max Connection',
		             '<%= localeMessage.getString("socket.currentConn") %>',
		             '<%= localeMessage.getString("socket.sendCnt") %>',
		             '<%= localeMessage.getString("socket.recvCnt") %>',
		             '<%= localeMessage.getString("socket.errCnt") %>',
		             '<%= localeMessage.getString("adapterStat.status") %>'
		              ],
		colModel : [ 
		             { name : 'AdptrBzwkGroupName' , align : 'left'   , width:'140'  },
		             { name : 'EaiSevrInstncName'  , align : 'left'   , width:'100', sortable : false  },
		             { name : 'AdptrBzwkName'      , align : 'left'   , width:'170'  },
		             { name : 'AdptrBzwkDesc'      , align : 'left'   , width:'200'   },
		             { name : 'MaxConnection'      , align : 'center'   , width:'95' ,formatter:'integer' },
		             { name : 'CurrentConnection'  , align : 'center'   , width:'60' ,formatter:'integer' },
		             { name : 'SendCount'          , align : 'center'   , width:'60' ,formatter:'integer' },
		             { name : 'RecvCount'          , align : 'center'   , width:'60' ,formatter:'integer' },
		             { name : 'ErrorCount'         , align : 'center'   , width:'60' ,formatter:'integer'},
		             { name : 'Status'             , align : 'center'   , width:'60' ,unformat : unformatterFunction, formatter : fontFormatterFunction}
		              ],
		jsonReader : {
			repeatitems : false
		},
		rowNum: 10000,
		height : '500',
		viewrecords : true,
		autowidth: true,
		gridview: true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var key  = rowData['EaiSevrInstncName'];
		    var key2  = rowData['AdptrBzwkGroupName'];
		    
		    
		    var url2 = '<c:url value="/onl/adapter/socket/socketConnection.view" />';
		    url2 += "?cmd=LIST";
		    url2 += "&searchEaiSevrInstncName="+key;
		    url2 += "&searchAdptrBzwkGroupName="+key2;
            url2 += '&menuId='+'${param.menuId}';
		    goNav(url2);
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}

		},			
	    loadComplete:function (d){
	    }
	    ,
        loadError: function (jqXHR, textStatus, errorThrown) {
        if(jqXHR.status == 401) {
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    '에러:  세션이 종료되었습니다. ');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	}
		
	});
	
	$("#btn_search").click(function(){
		list();
	});
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			list();
		}
	});
	
	
	$("input:radio[name=searchType]").change(function() {
		var searchType = $(this).val();

		if (searchType == "GRP")
			$("select[name=searchRealTimeCd]").show();
		else
			$("select[name=searchRealTimeCd]").hide();
	});
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'SOCKET_connection info');
		return false;
	});
	buttonControl();
// 	init(list);
	list();
	
});
 
</script>
</head>
<body>
	<div class="right_box">
		<div class="content_top">
			<ul>
			<li><a href=#>${rmsMenuPath}</a></li>
			</ul>						
		</div><!-- end content_top -->
	<div class="content_middle">
			<div class="search_wrap">
				<button type="button" class="cssbtn" id="btn_excel" level="W" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
				<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>		
<%-- 				<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
<%-- 				<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
			</div>
	<div class="title"><%= localeMessage.getString("socketProc.title") %></div>
	<form id="ajaxForm"  onsubmit="return false;">
		<table class="search_condition" cellspacing=0;>
			<tbody>
				<tr>
					<th style="width:180px;"><%= localeMessage.getString("socketProc.searchOpt") %></th>
					<td>
						<input type="radio" value="ALL" name="searchType" checked="checked"/><%= localeMessage.getString("socketProc.all") %>
						<input type="radio" value="ERR" name="searchType"/><%= localeMessage.getString("socketProc.error") %>
					</td>
				</tr>
				<tr>
					<th style="width:180px;"><%= localeMessage.getString("adapterStat.adapterGroup") %></th>
					<td><input type="text" name="searchAdapterGroup" value="${param.searchAdapterGroup}" style="width:100%"></td>
				</tr>
			</tbody>
		</table>
	</form>		
	<!-- grid -->
	<table id="grid"></table>
	<div id="pager"></div>
					
<!-- 	<div class="table_wrap col">
		<table width="100%" height="35px">
		</table>			
	</div> -->
	<!-- end content_middle -->
	</div>
	<!-- end right_box -->
</body>
	
</html>

