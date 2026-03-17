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
var url      = '<c:url value="/onl/admin/service/jmsQueueMonitorMan.json" />';
var url_view = '<c:url value="/onl/admin/service/jmsQueueMonitorMan.view" />';
var url_excel= '<c:url value="/onl/admin/service/jmsQueueMonitorMan.excel" />';

function init(key,callback){
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			console.log(json);
			new makeOptions("CODE","NAME").setObj($("select[name=searchBox]")).setNoValueInclude(true)
			.setNoValue("","<%=localeMessage.getString("combo.all")%>").setFormat("this.data[index][this.code]").setData(json.boxCnt).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchInst]")).setNoValueInclude(true)
				.setNoValue("","<%=localeMessage.getString("combo.all")%>").setFormat("this.data[index][this.code]").setData(json.instCnt).rendering();
			
			if (typeof callback === 'function') {
				callback(key);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$("#grid").setGridParam({ url:url, postData: postData, datatype:"json" }).trigger("reloadGrid");
} 
$(document).ready(function() {	
	init(detail);
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("jmsQueueMonitor.dsticCd")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.bzwkdstcd")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.detailBzwkCtnt")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.eaiSvr")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.sendQue")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.recvQue")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.sendErrQue")%>',
                  '<%=localeMessage.getString("jmsQueueMonitor.recvErrQue")%>'
                 ],
		colModel:[
				{ name : 'EAIBZWKDSTCD'	       , align:'center' , width:'50' ,sortable:false  },
				{ name : 'BZWKDSTICNAME'       , align:'left'   , width:'100'},
				{ name : 'EAIQUEBZWKCTNT'      , align:'left'   },
				{ name : 'EAISEVRINSTNCNAME'   , align:'center' , width:'100'},
				{ name : 'SENDQUEUECOUNT'      , align:'center' , width:'100'},
				{ name : 'RECEIVEQUEUECOUNT'   , align:'center' , width:'100'},
				{ name : 'SENDERRORQUEUECOUNT' , align:'center' , width:'100'},
				{ name : 'RECEIVEERRORCOUNT'   , align:'left'   , width:'100'}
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
		loadComplete:function (d){
		//	$("#grid").tuiTableRowSpan("0");
			
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},		
		ondblClickRow: function(rowId) {
			/* var rowData = $(this).getRowData(rowId); 
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&nonSynczTranQueName='+rowData['NONSYNCZTRANQUENAME'];
            url2 += '&sevrInstncName='+rowData['SEVRINSTNCNAME'];
            goNav(url2); */
        }		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%=localeMessage.getString("jmsQueueMonitor.title")%>');
		return false;
	});
	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
		$("#grid").setGridParam({ postData: postData,  page : "1" }).trigger("reloadGrid");
	});
	
	//검색값  enter시  조회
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
					<button type="button" class="cssbtn" id="btn_excel" level="W"><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	 --%>
				</div>
				<div class="title"><%=localeMessage.getString("jmsQueueMonitor.title")%><span class="tooltip"><%=localeMessage.getString("jmsQueueMonitor.tooltip")%></span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:10%; min-width:100px;"><%=localeMessage.getString("jmsQueueMonitor.bzwkdstcd")%></th>
								<td>
									<input type="text" name="searchEaiBzwkdstcd" value="${param.searchEaiBzwkdstcd}">
								</td>	
								<th style="width:10%; min-width:100px;"><%=localeMessage.getString("jmsQueueMonitor.detailBzwkCtnt")%></th>
								<td>
									<input type="text" name="searchEaiQueBzwkCtnt" value="${param.searchEaiQueBzwkCtnt}">
								</td>	
								<th style="width:10%; min-width:100px;"><%=localeMessage.getString("jmsQueueMonitor.dstic")%></th>
								<td><div class="select-style">
									<select name="searchDstic" value="${param.searchDstic}">
										<option value="1"><%=localeMessage.getString("combo.all")%></option>
										<option value="0"><%=localeMessage.getString("jmsQueueMonitor.error")%></option>
									</select>
								</div></td>
							</tr>
							<tr>
								<th><%=localeMessage.getString("jmsQueueMonitor.queName")%></th>
								<td>
									<input type="text" name="searchQueName" value="${param.searchQueName}">
								</td>	
								<th><%=localeMessage.getString("jmsQueueMonitor.box")%></th>
								<td><div class="select-style"><select name="searchBox" value="${param.searchBox}"></select></div></td>
								
								<th><%=localeMessage.getString("jmsQueueMonitor.inst")%></th>
								<td><div class="select-style"><select name="searchInst" value="${param.searchInst}"></select></div></td>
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

