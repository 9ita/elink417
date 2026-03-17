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
var ifId = window.dialogArguments["ifId"];

var url ='<c:url value="/onl/transaction/extnl/interfaceMan.json" />';


function ioFormatter(cellvalue,options,rowObject){
	var serviceType = sessionStorage["serviceType"];
	if(cellvalue == "I"){
		return "<%=localeMessage.getString("interfaceManPopup.in")%>";
	}else{
		return "<%=localeMessage.getString("interfaceManPopup.out")%>";
	}
}
$(document).ready(function() {	
	debugger;
	$('input[name=ifId]').val(ifId);

	$('#grid').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : url,
		postData : {cmd : "IFID_POP" ,ifId : ifId },
		colNames : [ '<%=localeMessage.getString("interfaceManPopup.bzwkdstcd")%>',
					'<%=localeMessage.getString("interfaceManPopup.ifSvcCode")%>',
					'<%=localeMessage.getString("interfaceManPopup.ifIdDesc")%>',
					'<%=localeMessage.getString("interfaceManPopup.ifId")%>',
					'<%=localeMessage.getString("interfaceManPopup.inoutDiv")%>',
					'<%=localeMessage.getString("interfaceManPopup.telgmSndDivision")%>',
					'<%=localeMessage.getString("interfaceManPopup.svrDstcd")%>',
					'<%=localeMessage.getString("interfaceManPopup.svrDstcd")%>'
		              ],
		colModel : [ { name : 'EAIBZWKDSTCD'            , align : 'center' , width:'80'	,sortable:false},
		             { name : 'EAISVCNAME'              , align : 'left'   , width:'100'},
		             { name : 'EAISVCDESC'              , align : 'left'   , width:'120'},
		             { name : 'EAITRANNAME'             , align : 'left'   , width:'100'},
		             { name : 'IO'                      , align : 'center' , width:'60' , formatter:ioFormatter },
		             { name : 'SPLIZDMNDDSTCD'          , align : 'center' , width:'60' , edittype:'select',editoptions:{value:"S:요청;R:응답"}, formatter:"select"},
		             { name : 'EAISEVRDSTCD'            , align : 'center'  ,width:'60' },
		             { name : 'EAISEVRDSTCD1'            , hidden : true   }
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
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},		
		ondblClickRow: function(rowId) {
			let rowData = $(this).getRowData(rowId);
			let key = rowData['EAISVCNAME'];
			let retData = new Object() ;
			retData['key'] = key;
			window.returnValue = retData;
			$("#btn_close").trigger("click");
        }	
		
	
	});
	
	resizeJqGridWidth('grid','title','880');

	$("#btn_search").click(function(){
	   
	   var _eaiSvcName = $('input[name=searchEaiSvcName]').val();


		$("#grid").setGridParam({ postData:{cmd:"LIST_POP",eaiSvcName:_eaiSvcName} ,page : "1" }).trigger("reloadGrid");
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
		<div class="popup_box">
			<div class="search_wrap">
				<%--<button type="button" class="cssbtn" id="btn_search" level="W"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>--%>
				<button type="button" class="cssbtn" id="btn_close" level="R"><i class="material-icons">cancel</i> <%= localeMessage.getString("button.close") %></button>
 				<%--<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="W" />
 				<img src="<c:url value="/img/btn_close.png"/>" alt="" id="btn_close" level="R" />	--%>
			</div>
			<div class="title"><%=localeMessage.getString("interfaceManPopup.title")%></div>
			<table class="search_condition" cellspacing=0; style="display: none;">
				<tbody>
					<tr>
						<th style="width:180px;"><%=localeMessage.getString("interfaceManPopup.ifId")%></th>
						<td><input type="text" name="ifId" value=""></td>
					</tr>
				</tbody>
			</table>
			<table id="grid" ></table>
			<div id="pager"></div>
			
		</div><!-- end.popup_box -->
	</body>
</html>