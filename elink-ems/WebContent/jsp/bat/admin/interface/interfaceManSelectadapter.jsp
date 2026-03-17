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

	var url      = '<c:url value="/bat/admin/interface/interfaceMan.json" />';
	var url_view = '<c:url value="/bat/admin/interface/interfaceMan.view" />';
	var workGrpCd= window.dialogArguments["workGrpCd"];
	var adptrKind= window.dialogArguments["adptrKind"];
	var sndRcvKind= window.dialogArguments["sndRcvKind"];
	alert( 'adptrKind-->' + adptrKind);

	function init( callback ) {
		$("input[name=searchSndRcvKind]").val(sndRcvKind);
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				/* new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setData(json.bizList)
					.setFormat(codeNameOptionFormat).rendering(); */
				new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true)
					.setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=workGrpCd]").searchable();
				setSearchable("searchEaiBzwkDstcd");
				$("input[name=searchAdptrKind]").val(adptrKind);
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}

	function detail(){
		var postData = getSearchForJqgrid("cmd","LIST_ADAPTER"); //jqgrid에서는 object 로
		$("#grid").setGridParam({ url:url, postData: postData }).trigger("reloadGrid");
		$("select[name=searchEaiBzwkDstcd]").val(workGrpCd).attr("selected","selected");
	}

$(document).ready(function() {	

	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:[
				  '<%=localeMessage.getString("batInterfaceMan.bzwkName")%>',
				  '<%=localeMessage.getString("batInterfaceMan.popAdptrName")%>',
	              'Seq',
	              '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
	              '<%=localeMessage.getString("batInterfaceMan.popAdptrName")%>',
	              '<%=localeMessage.getString("batInterfaceMan.popAdptrDesc")%>',
	              '<%=localeMessage.getString("batInterfaceMan.popAdptrType")%>',
	              '<%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%>'
	    ],
		colModel:[
				{ name : 'BZWKDSTICNAME'   , align:'center'},
				{ name : 'ADPTRCD' , align:'left'  },
				{ name : 'ADPTRCDSEQ' , align:'center'  },
				{ name : 'INTFID' , align:'left'  },
				{ name : 'SQLNAME' , align:'left'  },
				{ name : 'SQLNAMEDESC' , align:'left'  },
				{ name : 'ADPTRKIND' , align:'center' ,
							formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return 'DB';
                                 } else if ( cellvalue == '2' ) {
				                 	return 'FILE';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				 },
				{ name : 'SNDRCVKIND' , align:'center' ,
											formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '송신';
                                 } else if ( cellvalue == '2' ) {
				                 	return '수신';
                                 } else {
                                  	return cellvalue;
                                 } }
				 }
		],
                  
        jsonReader: {
            repeatitems:false
        },	          
		pager : $('#pager'),
		
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId);
			var rtn = new Array(); 
			rtn.push(rowData['ADPTRCD']); 
			rtn.push(rowData['ADPTRCDSEQ']);
			window.returnValue = rtn;
		    window.close();
        }		
	});
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		detail();
		//var postData = getSearchForJqgrid("cmd","LIST_ADAPTER"); //jqgrid에서는 object 로 
		//$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	
	$("#btn_close").click(function(){
		window.close();
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
	init( detail);

});
 
</script>
</head>
	<body>
		<div class="right_box">
			<div class="content_top">
<!-- 				<ul class="path"> -->
<%-- 					<li><a href="#">${rmsMenuPath}</a></li>					 --%>
<!-- 				</ul>					 -->
			</div><!-- end content_top -->
			<div class="content_middle" id="content_middle">
				<div class="search_wrap">
<%-- 					<img id="btn_search" src="<c:url value="/img/btn_search.png"/>" level="R"/> --%>
<%-- 					<img id="btn_close" src="<c:url value="/img/btn_close.png"/>" level="R"/> --%>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%=localeMessage.getString("batInterfaceMan.popTitle")%></div>
				<div class="table_cmt"><%=localeMessage.getString("batInterfaceMan.popCmt")%></div>	
				<table class="search_condition" cellspacing="0">
					<tr>
						<th style="width:20%;"><%=localeMessage.getString("batInterfaceMan.bzwkName")%></th>
						<td style="width:30%;">
							<div class="select-style">
								<select name="searchEaiBzwkDstcd" style="width:100%"></select>
							</div>	
						</td>
						<th style="width:20%;"><%=localeMessage.getString("batInterfaceMan.popAdptrName")%></th>
						<td>
							<input type="text" name="searchAdptrName" value="${param.searchAdptrName}">
							<input type="hidden" name="searchAdptrKind" >
							<%-- <input type="hidden" name="searchSndRcvKind" value="${sndRcvKind}" > --%>							
							<input type="hidden" name="searchSndRcvKind" >							
						</td>
					</tr>
				</table>				
				<!-- grid -->
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>