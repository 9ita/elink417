<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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

var url      = '<c:url value="/bat/admin/common/bizDistMan.json" />';
var url_view = '<c:url value="/bat/admin/common/bizDistMan.view" />';

var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
var devSvr		= <%=SystemUtil.isDevServer()%>;
var prdSvr		= <%=SystemUtil.isProdServer()%>;
var stgSvr		= <%=SystemUtil.isStagingServer()%>;
var svrType		= '';

var selectName = "searchInputDstCd,searchDiscardYn";	//

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchDiscardYn]")).setNoValueInclude(true).setNoValue("","전체").setData(json.ynRows).setFormat(codeName3OptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchInputDstCd]")).setNoValueInclude(true).setNoValue("","전체").setData(json.inputDstCdRows).setFormat(codeName3OptionFormat).rendering();
			putSelectFromParam();
			
			if(typeof callback === 'function') {
				callback(key);
			}			
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

$(document).ready(function() {	
	
	if(devSvr) {
		svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	init();	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("eaiMsg.bizCode") %>',
                  '<%= localeMessage.getString("unifbwk.search3") %>',
                  '<%= localeMessage.getString("unifbwk.applCd") %>',
                  '<%= localeMessage.getString("unifbwk.description") %>',
                  '<%= localeMessage.getString("unifbwk.trackAsisKey1") %>',
                  '<%= localeMessage.getString("unifbwk.trackAsisKey2") %>',
                  '<%= localeMessage.getString("unifbwk.rsempName") %>',
                  '<%= localeMessage.getString("unifbwk.rspblpsncntpctnt") %>',
                  '<%= localeMessage.getString("unifbwk.groupCoCd") %>'
                  
                  ],
		colModel:[
				{ name : 'EAIBZWKDSTCD'      , align:'center'  ,sortable:false ,width:80},
				{ name : 'BZWKDSTICNAME'     , align:'left'   },
				{ name : 'APPLCD'     		 , align:'center' ,width:80 },
				{ name : 'BZWKDSTICDESC'     , align:'left'   },
				{ name : 'TRACKASISKEY1NAME' , align:'left'   ,width:80 },
				{ name : 'TRACKASISKEY2NAME' , align:'left'   ,width:80 },
				{ name : 'RSEMPNAME'  		 , align:'center' ,width:50 },
				{ name : 'RSPBLPSNCNTPCTNT'  , align:'left'   ,width:80 },
				{ name : 'GROUPCOCD'  		 , align:'center' ,width:50 }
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
 		multiselect: true,
		multiboxonly: false,			
		rowList : eval('[${rmsDefaultRowList}]'),
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},			
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var key = rowData['EAIBZWKDSTCD'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&eaiBzwkDstcd='+key;
            goNav(url2);
        },loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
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
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	$("#btn_delete").click(function() {
		
		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("삭제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;			
		
		var eaiBzwkDstcdList = [];
		for (var i = 0; i <data.length; i++) {
			eaiBzwkDstcdList.push(data[i]["EAIBZWKDSTCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DELETE"
		});
		postData.push({
			name : "eaiBzwkDstcdList",
			value : eaiBzwkDstcdList
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert(data.length+"건의 업무코드가 삭제 되었습니다.");
				$("#btn_search").click();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	
	$("img[id=btn_clone_"+svrType+"]").click(function() {

		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("복사 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "복사하시겠습니까?" ) != true ) return;
		
		var eaiBzwkDstcdList = [];
		for (var i = 0; i <data.length; i++) {
			eaiBzwkDstcdList.push(data[i]["EAIBZWKDSTCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "eaiBzwkDstcdList",
			value : eaiBzwkDstcdList
		});
		postData.push({
			name : "svrType",
			value : svrType
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
 				if (args.result != "" && args.error == "") {
					alert("업무코드 "+data.length+"건이 복사되었습니다.");
				} else if (args.error != "") {
					if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
						alert("일부 업무코드가 이미 존재하여 복사되지 않었습니다.");
					} else {
						alert("오류가 발생하여 일부 업무코드가 복사되지 않았습니다. 오류 : "+args.error);
					}
				}
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
	});
	
	buttonControl();
	
	if(devSvr) {
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_prod");
		setBtnHide(roleString, "admin", "btn_clone_stg");
	} else if (stgSvr){
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, "admin", "btn_clone_prod");			
	} else if (prdSvr){
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, " ", "btn_clone_dev");
	} else {
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, "admin", "btn_clone_dev");
	}
	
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
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" />					 --%>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" />						 --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
					<button type="button" class="cssbtn" id="btn_new" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%= localeMessage.getString("unifbwk.title") %><span class="tooltip"><%= localeMessage.getString("unifbwk.tooltip") %></span></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:10%;"><%= localeMessage.getString("eaiMsg.bizCode") %></th>
							<td style="width:15%;">
								<input type="text" name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
							</td>
							<th style="width:10%;"><%= localeMessage.getString("unifbwk.search2") %></th>
							<td style="width:15%;">
								<input type="text" name="searchApplCd" value="${param.searchApplCd}">
							</td>
							<th style="width:10%;"><%= localeMessage.getString("unifbwk.search3") %></th>
							<td style="width:15%;">
								<input type="text" name="searchBzwkDsticName" value="${param.searchBzwkDsticName}">
							</td>
							</tr><tr>
							<th style="width:10%;"><%= localeMessage.getString("unifbwk.rsempName") %></th>
							<td>
								<input type="text" name="searchRsempName" value="${param.searchRsempName}">
							</td>
							<th style="width:10%;"><%= localeMessage.getString("unifbwk.rspblpsncntpctnt") %></th>
							<td>
								<input type="text" name="searchRspblpsncntpctnt" value="${param.searchRspblpsncntpctnt}">
							</td>
							<th style="width:10%;"></th>
							<td></td>
						</tr>
<%-- 						<tr>
							<th style="width:80px;"><%= localeMessage.getString("unifbwk.inputdstcd") %></th>
							<td><div class="select-style">	
									<select name="searchInputDstCd" value="${param.searchInputDstCd}"> 
									</select>
								</div></td>
							<th style="width:180px;"><%= localeMessage.getString("unifbwk.search4") %></th>
							<td colspan="3">
								<div class="select-style">	
									<select name="searchDiscardYn" value="${param.searchDiscardYn}"> 
									</select>
								</div>
							</td>	
						</tr> --%>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

