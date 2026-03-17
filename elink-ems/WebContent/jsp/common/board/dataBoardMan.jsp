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
var url      ='<c:url value="/common/board/dataBoardMan.json" />';
var url_view ='<c:url value="/common/board/dataBoardMan.view" />';

function unformatterFunction(cellvalue, options, rowObject) {
	return "";
}

function formatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue == "") {
		return "";
	} else {
		return "<img id='btn_start' src='<c:url value='/images/icon_item.png'/>' name='img_"
				+ rowId + "' title='"+cellvalue+"' />";
	}
}

$(document).ready(function() {	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : { cmd : 'LIST', 
			searchTitile: $('input[name=searchTitile]').val() ,
			searchAuthor: $('input[name=searchAuthor]').val()
					},
		colNames:['<%= localeMessage.getString("board.seqNo") %>',
                  '<%= localeMessage.getString("board.title") %>',
                  '<%= localeMessage.getString("board.filename") %>',
                  '<%= localeMessage.getString("board.author") %>',
                  '<%= localeMessage.getString("board.regDate") %>',
                  '<%= localeMessage.getString("board.readCnt") %>',
                  '<%= localeMessage.getString("board.rDate") %>',
			    	 "ID",
			    	 "PARENT"
                  ],
		colModel:[
				{ name : 'SEQNO'           , align:'center', width:'10',sortable:false },
				{ name : 'TITLE'       ,         align:'left'},
				{ name : 'FILENAME'      , align:'center',width:'10', 
					unformat : unformatterFunction,
					formatter : formatterFunction
				},
				{ name : 'AUTHORNAME'         , align:'center',width:'15'},
				{ name : 'REGDATE'       , align:'center',width:'15', formatter: gridDateFormat },
				{ name : 'READCNT'       , align:'center',width:'10'},
				{ name : 'RDATE'       , align:'center',width:'20', formatter: timeStampFormat },
	   	    	{name: "id"             ,hidden:true},
		    	{name: "parent"         ,hidden:true }
				],
		treeGrid: true,
	    treeGridModel: "adjacency",
	    ExpandColumn: "TITLE",
	    autowidth : true,
	    treeIcons: {leaf:'ui-icon-document-b'},			    		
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
            var msg = rowData['SEQNO'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&searchTitile='+$("input[name=searchTitile]").val();
          //검색값
            url2 += '&searchAuthor='+$("input[name=searchAuthor]").val();
            //key값
            url2 += '&seqNo='+msg;
            goNav(url2);
            
        },
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		
		}	        		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		$("#grid").setGridParam({ postData: { searchTitile: $('input[name=searchTitile]').val(),  searchAuthor: $('input[name=searchAuthor]').val()}, page:1 }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
		//검색값
        url2 += '&searchMsg=';
		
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
					<img src="<c:url value="/img/btn_new.png" />" alt="" id="btn_new" level="W" />
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%= localeMessage.getString("dataBoard.title") %><span class="tooltip"><%= localeMessage.getString("dataBoard.tooltip") %></span></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("board.title") %></th>
							<td><input type="text" name="searchTitile" value="${param.searchTitle}"></td>
							<th style="width:180px;"><%= localeMessage.getString("board.author") %></th>
							<td><input type="text" name="searchAuthor" value="${param.searchAuthor}"></td>
						</tr>
					</tbody>
				</table>
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>
</html>

