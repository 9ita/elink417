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
var url      = '<c:url value="/onl/admin/sna/luInfoMan.json" />';
var url_view = '<c:url value="/onl/admin/sna/luInfoMan.view" />';
var url_excel= '<c:url value="/onl/admin/sna/luInfoMan.excel"/>';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGstatSevrName]")).setNoValueInclude(true).setNoValue("","전체").setData(json.groupRows).setFormat(codeOptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGroupName]")).setNoValueInclude(true).setNoValue("","전체").setFormat(codeOptionFormat).setData(json.adapterRows).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchLuGroupName]")).setNoValueInclude(true).setNoValue("","전체").setFormat(codeOptionFormat).setData(json.luGroupShortNameRows).rendering();
			//new makeOptions("CODE","NAME").setObj($("select[name=searchBzwkDstCd]")).setNoValueInclude(true).setNoValue("","전체").setFormat(codeName3OptionFormat).setData(json.bizRows).rendering();
			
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
	
	init();	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
//     gridPostData["searchAdptrGstatSevrName"] = '${param.searchAdptrGstatSevrName}';
//     gridPostData["searchAdptrGroupName"] = '${param.searchAdptrGroupName}';
//     gridPostData["searchLuGroupName"] = '${param.searchLuGroupName}';
//     gridPostData["searchBzwkDstCd"] = '${param.searchBzwkDstCd}';
//     gridPostData["searchPuName"] = '${param.searchPuName}';
//     gridPostData["searchLuName"] = '${param.searchLuName}';
    
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['NO',
                  '어댑터 기동 서버명',
                  '어댑터 그룹명',
                  'LU 그룹명',
                  '',
                  'PU명',
                  'LU명',
                  '<%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%>',
                  '어플리케이션 ID명',
                  '백업 LU'
                  
                  ],
		colModel:[
				{ name : 'ROWNO'      , align:'center'	,sortable:false ,width:20},
				{ name : 'ADPTRGSTATSEVRNAME'     	 , align:'left'   ,width:80 },
				{ name : 'ADPTRGROUPNAME'     		 , align:'left'   },
				{ name : 'LUGROUPNAMEVIEW'     		 , align:'left'   ,width:80 },
				{ name : 'LUGROUPNAME'       , align:'left'   , hidden:true  },
				{ name : 'PUNAME' 			 , align:'left'   ,width:80 },
				{ name : 'LUNAME'	 		 , align:'left'   ,width:80 },
				{ name : 'SNDRCVDSTNM'  	 , align:'left'   ,width:50 },
				{ name : 'UAPPLIDNAME'  	 , align:'left'   ,width:80 },
				{ name : 'BKUPLUYN'  		 , align:'left'   ,width:50 }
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
            var key1 = rowData['ADPTRGSTATSEVRNAME'];
            var key2 = rowData['ADPTRGROUPNAME'];
            var key3 = rowData['LUGROUPNAME'];
            var key4 = rowData['PUNAME'];
            var key5 = rowData['LUNAME'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&adptrGstatSevrName='+key1;
            url2 += '&adptrGroupName='+key2;
            url2 += '&luGroupName='+key3;
            url2 += '&puName='+encodeURIComponent(key4);
            url2 += '&luName='+key5;
            console.log(url2)
            goNav(url2);
        },loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		console.log(postData)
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
	
	$("#btn_delete").click(function(){
		var id = "grid";
		var params1 = new Array();
		var params2 = new Array();
		var params3 = new Array();
		var params4 = new Array();
		var params5 = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				var rowObject = $("#grid").getRowData(ids[i]);
				params1.push(rowObject['ADPTRGSTATSEVRNAME']);
				params2.push(rowObject['ADPTRGROUPNAME']);
				params3.push(rowObject['LUGROUPNAME']);
				params4.push(rowObject['PUNAME']);
				params5.push(rowObject['LUNAME']);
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
			postData.push({ name: "adptrGstatSevrName" , value:params1});
			postData.push({ name: "adptrGroupName" , value:params2});
			postData.push({ name: "luGroupName" , value:params3});
			postData.push({ name: "puName" , value:params4});
			postData.push({ name: "luName" , value:params5});
			
			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : postData,
				success : function(json) {
					alert(json.message);
					$("#btn_search").click();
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
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'LU 정보');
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
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />		
				</div>
				<div class="title">LU 정보 조회</div>
				<form id="ajaxForm"  onsubmit="return false;">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th  width="10%">어댑터 기동 서버명</th>
							<td  width="25%">
								<div>	
									<select name="searchAdptrGstatSevrName" value="${param.searchAdptrGstatSevrName}" style="width:100%;"> 
									</select>
								</div>
							</td>
							<th  width="10%">어댑터 그룹명</th>
							<td  width="25%">
								<div class="select-style">	
									<select name="searchAdptrGroupName" value="${param.searchAdptrGroupName}" style="width:100%;"></select>
								</div>
							</td>
							<th  width="10%">LU 그룹명</th>
							<td  width="20%">
								<div class="select-style">	
									<select name="searchLuGroupName" value="${param.searchLuGroupName}"> </select>
								</div>
							</td>
						</tr>
						<tr>
							<th>PU명</th>
							<td>
								<input type="text" name="searchPuName" value="${param.searchPuName}"> </select>
							</td>	
							<th>LU명</th>
							<td colspan="3">
								<input type="text" name="searchLuName" value="${param.searchLuName}"> </select>
							</td>	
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

