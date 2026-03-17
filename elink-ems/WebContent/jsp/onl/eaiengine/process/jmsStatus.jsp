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
var url      = '<c:url value="/onl/eaiengine/process/jmsStatus.json" />';
var url_view = '<c:url value="/onl/eaiengine/process/jmsStatus.view" />';

var selectName = "searchEaiSevrInstncName";	// selectBox Name
function init( callback) {
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSevrInstncName]")).setNoValueInclude(true).setNoValue("", "전체").setData(json.instanceList).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchDepth]")).setNoValueInclude(true).setNoValue("", "전체").setData(json.ynTypeRows).rendering();
			
			$("select[name=searchEaiSevrInstncName]").val('${param.searchEaiSevrInstncName}');
			setSearchable(selectName);	// 콤보에 searchable 설정
			
			if (typeof callback === 'function') {
				callback(url);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}


function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
	postData["command"]="destination";
	$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
}

function dataFormater(cellvalue, options, rowObject){ 
	if (cellvalue==null|| cellvalue==undefined) return "";
	if (cellvalue.length < 4) return cellvalue;
	var display = "";
	
	display = cellvalue.replace(/(\d)(?=(?:\d{3})+(?!\d))/g,'$1,');
	
	return display;
}	

$(document).ready(function() {	
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	gridPostData["command"]="destination";
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['name',
				  '<%= localeMessage.getString("jmsStatus.instName") %>',
                  '<%= localeMessage.getString("jmsStatus.depth") %>',
                  'highMessageThreshold',
                  'sendAllowed',
                  'state',
                  'id'
                  ],
		colModel:[
				{ name : 'name'      			, align:'left'    ,width:170},
				{ name : 'process' 	  			, align:'center'  ,width:60},
				{ name : 'depth'   				, align:'center'  ,width:50 },
				{ name : 'highMessageThreshold' , align:'right'   ,width:50},
				{ name : 'sendAllowed'      	, align:'center'  ,width:50 },
				{ name : 'state'      			, align:'center'  ,width:50 },
				{ name : 'id'				 	, align:'left'    ,width:150}
				],
				
        jsonReader: {
             repeatitems:false
        },	          
       // pager : $('#pager'),
		//page : '${param.page}',
		rowNum : 10000,
	    autoheight: true,
	    height: "500",
		autowidth: true,
		viewrecords: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		loadComplete:function (d){
			
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},
		ondblClickRow: function(rowId) {
			
        },
        gridComplete : function(d) {
			var colModel = $(this).getGridParam("colModel");
			for (var i = 0; i < colModel.length; i++) {
				$(this).setColProp(colModel[i].name,{sortable : false});
			}

		},
        onCellSelect: function(rowId, index, contents, event){
        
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
	
	$("#btn_excel").click(function(event) {
		var url_excel = '<c:url value="/onl/eaiengine/process/jmsStatus.excel" />';
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //title : 서비스코드_거래처리seq
        var title = "<%=localeMessage.getString("jmsStatus.destinationInfo") %>";
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
		return false;     
	});
	
	buttonControl();
	init(list);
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
				<div class="title"><%= localeMessage.getString("jmsStatus.destinationInfo") %></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;">name</th>
							<td  colspan="3"><input type="text" name="searchName" value="${param.searchName}" style="width:100%"></td>
						</tr>
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("jmsStatus.instName") %></th>
							<td>
								<div class="select-style">
									<select  name="searchEaiSevrInstncName" value="${param.searchEaiSevrInstncName}" style="width:180px"></select>
								</div>	
							</td>
							<th style="width:180px;"><%= localeMessage.getString("jmsStatus.depth") %></th>
							<td>
								<div class="select-style">
									<select  name="searchDepth" value="${param.searchDepth}" style="width:100%"></select>
								</div>	
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>		
</html>

