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
var url      = '<c:url value="/onl/admin/sna/luhostMan.json" />';
var url_view = '<c:url value="/onl/admin/sna/luhostMan.view" />';
var url_excel= '<c:url value="/onl/admin/sna/luhostMan.excel"/>';

$(document).ready(function() {	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['NO',
                  'SNA 노드명',
                  'SNA 노드 IP 주소',
                  'SNA 노드 설명'
                  ],
		colModel:[
				{ name : 'ROWNO'     , align:'center'  ,width:10 },
				{ name : 'SNAADPTRSEVRNAME'       , align:'left' ,width:80 },
				{ name : 'SNAADPTRSEVRIPNAME'     , align:'left' ,width:80 },
				{ name : 'SNAADPTRSEVRCTNT' , align:'left'    }
				],
        jsonReader: {
             repeatitems:false
        },	         
        multiselect:true,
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
            var key = rowData['SNAADPTRSEVRNAME'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
            //key값
            url2 += '&snaAdptrSevrName='+key;
            goNav(url2);
        },loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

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
	
	$("#btn_delete").click(function(){
		var id = "grid";
		var params = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				var rowObject = $("#grid").getRowData(ids[i]);
				params.push(rowObject['SNAADPTRSEVRNAME']);
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("어댑터를 선택해 주세요");
			return false;
		}
		
		if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){  
			var postData = [];
			postData.push({ name: "cmd" , value:"DELETE_LIST"});
			postData.push({ name: "snaAdptrSevrName" , value:params});
			
			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : postData,
				success : function(json) {
					alert(json.message);
					var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
					$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
				},
				error : function(e) {
					alert("error"+e.responseText);
				}
			});
		}else{
			return false;
		}
		
	});
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'LU 호스트정보');
		return false;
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
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W" />	
				    <img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W"/>
					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" />
				</div>
				<div class="title">LU 호스트 조회</div>
				<form id="ajaxForm"  onsubmit="return false;">
				<table id="grid" ></table>
				<div id="pager"></div>			
				</form>	
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

