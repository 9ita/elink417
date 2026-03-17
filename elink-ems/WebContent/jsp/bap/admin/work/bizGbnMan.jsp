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
function init(callback,url){
	$.ajax({  
		type : "POST",
		url: '<c:url value="/bap/admin/work/bizGbnMan.json" />',
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			putSelectFromParam();
			if(typeof callback === 'function') {
				callback();
    		}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function formatter (cellvalue, options, rowObject){
}	
function list(){
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: '<c:url value="/bap/admin/work/bizGbnMan.json" />',
		postData : gridPostData,
		colNames:[
              '일괄타입구분코드',
                  '일괄타입구분명',
                  '사용여부'
                  ],
		colModel:[
				{ name : 'BJOBBZWKDSTCD'     , align:'left'	,sortable:false  },
				{ name : 'BJOBBZWKNAME'      , align:'left'  },
				{ name : 'THISMSGUSEYN'      , align:'center', width:50 ,
				          formatter: function (cellvalue) {
				              if ( cellvalue == '1' ) {
				                  return '사용';
                              } else {
                                  return '<span style="color:red">사용안함</span>';
                              }
                          }
				 }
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
            var bjobBzwkDstcd = rowData['BJOBBZWKDSTCD'].trim();
            var url = '<c:url value="/bap/admin/work/bizGbnMan.view" />';
            url = url + '?cmd=DETAIL';
            url = url + '&page='+$(this).getGridParam("page");
            url = url + '&returnUrl='+getReturnUrl();
            url = url + '&menuId='+'${param.menuId}';
            url = url + '&bjobBzwkDstcd='+bjobBzwkDstcd;
		    //검색값
		    url = url + '&'+getSearchUrl();
            goNav(url);
        }
	});
}

$(document).ready(function() {	

	// 일괄전송전문관리 모든 TAB의 조회조건을 특정 업무구분코드로 동기화한다. 
	<% String sessionAttr = (String)session.getAttribute("searchBjobBzwkName"); %>
	var sessionAttr = "<%= sessionAttr %>";
	if (sessionAttr != "null" && sessionAttr != "") {
		$("input[name=searchbjobBzwkName]").val(sessionAttr); 
	}  
	
	resizeJqGridWidth('grid','title','1000');
	init(list);
	var url = '<c:url value="/bap/admin/work/bizGbnMan.json" />';
	$("#btn_search").click(function(){
/*  		var url = '<c:url value="/bap/admin/work/bizGbnMan.json" />';
 		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_SESSION"
		});
		postData.push({
			name : "searchbjobBzwkName",
			value : $("input[name=searchbjobBzwkName]").val()
		});
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
			},
			error:function(e){
				alert(e.responseText);
			}
		}); */
		
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({url:url, postData: postData, page:"1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url = '<c:url value="/bap/admin/work/bizGbnMan.view"/>';
		url = url + '?cmd=DETAIL';
		url = url + '&page='+$("#grid").getGridParam("page");
		url = url + '&returnUrl='+getReturnUrl();
        url = url + '&menuId='+'${param.menuId}';
		//검색값
        url = url + '&'+getSearchUrl();

        goNav(url);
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
					<!-- 신규 -->
					<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<!-- 검색 -->
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
            <div class="title">일괄타입구분 관리<span class="tooltip">일괄 전송 파일을 송수신 업무 구분 코드를 관리 하는 화면입니다</span></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
                     <th style="width:180px;">일괄타입구분코드</th>
							<td><input type="text" name="searchbjobBzwkDstcd" value="${param.searchbjobBzwkDstcd}"></td>
                     <th style="width:180px;">일괄타입구분명</th>
							<td><input type="text" name="searchbjobBzwkName" value="${param.searchbjobBzwkName}"></td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>	
				
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

