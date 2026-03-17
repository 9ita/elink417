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
var loutName = window.dialogArguments["loutName"];

var url ='<c:url value="/onl/admin/rule/transform2/transform2Man.json" />';
$(document).ready(function() {		

	$('input[name=searchLoutName]').val(loutName);

	
	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : '<c:url value="/onl/admin/rule/transform2/transform2Man.json" />',
		postData : { cmd : 'LIST_LAYOUT'
			       , searchEaiBzwkDstcd : $('input[name=searchEaiBzwkDstcd]').val()
			       , searchLoutName     : $('input[name=searchLoutName]').val()
			       , searchLoutDesc     : $('input[name=searchLoutDesc]').val()
			       
		},
		colNames:['<%=localeMessage.getString("tran2ManLay.bizClaCd")%>',
                  '<%=localeMessage.getString("tran2ManLay.bizClaNm")%>',
                  '<%=localeMessage.getString("tran2ManLay.msgLayCd")%>',
                  '<%=localeMessage.getString("tran2ManLay.msgLayDesc")%>',
                  '<%=localeMessage.getString("tran2ManLay.msgLayTpNm")%>'
                  ],
		colModel:[
				{ name : 'EAIBZWKDSTCD'  , align:'center' , width:'60'  , sortable:false  },
				{ name : 'BZWKDSTICNAME' , align:'left'   , width:'100' },
				{ name : 'LOUTNAME'      , align:'left'   , width:'160' },
				{ name : 'LOUTDESC'      , align:'left'},
				{ name : 'LOUTPTRNNAME'  , align:'center' , width:'70'  }
				],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		autoheight : true,
		height : $("#container").height(),
		autowidth : true,
		viewrecords : true,
		rowList : eval('[${rmsDefaultRowList}]'),
		loadComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});
			}
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
 	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
 	                    '에러:  세션이 종료되었습니다. ');
 	    		parent.location.href='<%=request.getContextPath()%>/';	
 	    	}
    	},		
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId);
			var key = rowData['LOUTNAME'];
			var loutDesc = rowData['LOUTDESC'];
			var retData=new Object() ;
			retData['key'] = key;
			retData['loutDesc'] = loutDesc;
			
			window.returnValue = retData;
			$("#btn_close").trigger("click");
        }	
		
	
	});
	
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST_LAYOUT"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1"  }).trigger("reloadGrid");
	});
	$("#btn_close").click(function(){
		window.close();
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	//buttonControl();
	
}); 
 
</script>
</head>
	<body>
			<div class="popup_box" id="title">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
					<button type="button" class="cssbtn" id="btn_close" level="R" ><i class="material-icons">cancel</i> <%= localeMessage.getString("button.close") %></button>
<%-- 					<img id="btn_search" src="<c:url value="/img/btn_search.png"/>" level="R"/> --%>
<%-- 					<img id="btn_close" src="<c:url value="/img/btn_close.png"/>"  level="R"/> --%>
				</div>
				<div class="title"><%=localeMessage.getString("tran2ManLay.title")%></div>
				
				<table class="search_condition" cellspacing="0">
					<tr>
						<th style="width:20%;"><%=localeMessage.getString("tran2ManLay.bizClaCd")%></th>
						<td style="width:30%;">
							<input type="text" name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
						</td>	
						<th style="width:20%;"><%=localeMessage.getString("tran2ManLay.msgLayCd")%></th>	
						<td style="width:30%;">
							<input type="text" name="searchLoutName" value="${param.searchLoutName}">
						</td>	
					</tr>
					<tr>
						<th><%=localeMessage.getString("tran2ManLay.msgLayDesc")%></th>
						<td colspan="3"><input type="text" name="searchLoutDesc" value="${param.searchLoutDesc}"></td>
					</tr>
				</table>				
				<!-- grid -->
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
	</body>
</html>