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
var url      = '<c:url value="/onl/admin/service/stdMessageMan.json" />';
var url_view = '<c:url value="/onl/admin/service/stdMessageMan.view" />';
var url_excel= '<c:url value="/onl/admin/service/stdMessageMan.excel" />';

function init(callback) {
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_COMBO'},
		success:function(json){
			//전문요청구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSendRecv]")).setNoValueInclude(true).setNoValue("", "<%= localeMessage.getString("combo.all")%>").setData(json.reqResList).setFormat(codeName3OptionFormat).rendering();
			//EAI내외부구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=searchEaiDirection]")).setNoValueInclude(true).setNoValue("", "<%= localeMessage.getString("combo.all")%>").setData(json.eaiStndtelgmwtinextnldstCdList).setFormat(codeName3OptionFormat).rendering();
			putSelectFromParam();
			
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
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$("#grid").setGridParam({ url:url, postData: postData, datatype:"json" }).trigger("reloadGrid");
} 

function gridRendering(){
	$('#grid').jqGrid({
		datatype:'local',
		mtype: 'POST',
		//url: url,
		//postData : { cmd : 'LIST', searchMsg: $('input[name=searchMsg]').val()},
		colNames:['<%= localeMessage.getString("stdMessage.bzwkSvcKeyName")%>',
                  '<%= localeMessage.getString("stdMessage.eaiSvcName")%>',
                  '<%= localeMessage.getString("stdMessage.eaiScvDesc") %>',
                  '<%= localeMessage.getString("stdMessage.eaiTranCode")%>',
                  '<%= localeMessage.getString("stdMessage.messageRequestCode")%>',
                  '<%= localeMessage.getString("stdMessage.eaiIOCifCode")%>'
                  ],
		colModel:[
				{ name : 'BZWKSVCKEYNAME'           	, align:'left' },
				{ name : 'EAISVCNAME'             		, align:'left' ,width:'110px' },
				{ name : 'EAISVCDESC'             		, align:'left' ,width:'160x' },
				{ name : 'EAITRANNAME'             		, align:'left' ,width:'120px' },
				{ name : 'EAISENDRECV'                  , align:'left' ,width:'60px' },
				{ name : 'EAIDIRECTION'                 , align:'left' ,width:'60px' }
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
		loadComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}

			//에러 행 색상 표시
			var rows = $(this).getDataIDs();
			for( var i= 0; i < rows.length; i++){
				var val = $("#grid").getCell(rows[i],'EAISVCDESC');
				if(val == '존재하지 않는 인터페이스입니다.'){
					$("#"+rows[i]).find("td").css("background-color","#FFCC99");
				}
			}

		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},			
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var key = rowData['BZWKSVCKEYNAME'];
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
			//검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&bzwkSvcKeyName='+key;
            goNav(url2);
            
        }		
	});
}

$(document).ready(function() {	
	gridRendering();
	init(detail);
	//resizeJqGridWidth('grid','content_middle','1000');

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
        url2 += '&bzwkSvcKeyName=';
		
        goNav(url2);
	});

	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	$("#btn_initialize").click(function(){

		var id = "grid";
		var chkArr = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;

		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				var rowObject = $("#grid").getRowData(ids[i]);
				chkArr.push(rowObject['BZWKSVCKEYNAME']);
				chkcnt++;
			}
		}

		if (chkcnt == 0) {
			if (!confirm("전체 초기화 하시겠습니까?")) {
				return;
			}
			$.ajax({
				type : "POST",
				url:url,
				dataType:"json",
				data:{cmd: 'INITIALIZES'},
				success:function(json){
					alert(json.message);
				},
				error:function(e){
					alert(e.responseText);
				}
			});
		} else {
			if (!confirm("선택한 " + chkcnt + "개를 초기화 하시겠습니까?")) {
				return;
			}
			var postData = [];
			postData.push({ name: "cmd" , value:"LIST_INITIALIZE"});
			postData.push({ name: "bzwkSvcKeyNameArray" , value : chkArr});
			$.ajax({
				type : "POST",
				url:url,
				dataType:"json",
				data:postData,
				success:function(json){
					alert(json.message);
				},
				error:function(e){
					alert(e.responseText);
				}
			});
		}
		
	});		

	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'내부표준메시지');
		return false;
	});
	
	$('#btn_clone').click(onclickBtnClone);
	
	buttonControl();
});

function onclickBtnClone() {
	var sel = $('#grid').jqGrid('getGridParam', 'selarrrow');
	if (sel.length == 0) {
		alert('먼저 복제할 데이터를 선택해주세요.');
		return;
	}
	var args = new Object();
	var url2 = '<c:url value="/onl/admin/service/comm.view" />'
	url2 += '?cmd=MAN POPUP CALENDAR';
	showModal(url2, args, 540, 150, function(arg){
		var args = null;
	    if(arg == null || arg == undefined ) {
	    	//chrome
	        args = this.dialogArguments;
	        args.returnValue = this.returnValue;
	    } else {
	    	//ie
	        args = arg;
	    }
	    if( !args || !args.returnValue ) return;
	    cloneToProd(args.returnValue, sel);
	});
}

function cloneToProd(ret, sel) {
	var params = ret;
	params['cmd'] = 'CLONETOPROD'; 
	var selectedList = [];
	$(sel).each(function(index, i) {
		var name = $('#grid').getCell(i, 'BZWKSVCKEYNAME');
		selectedList.push(name);
	});
	params['ListMsgName'] = selectedList.join('&');
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:params,
		success:function(json){
			alert(json.message);
			$("#btn_search").trigger('click');
		},
		error:function(xhr,status,error){
			if (xhr.responseText != null) {
				try {
					alert(JSON.parse(xhr.responseText).errorMsg);	
				} catch (e) {
					alert(error);
				}
			}
		}
	});
}
 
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
					<button type="button" class="cssbtn" id="btn_excel" level="W" status="DETAIL"><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_initialize" level="W"><i class="material-icons">restart_alt</i> <%= localeMessage.getString("button.reset") %></button>
					<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
					<%-- <img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone"  level="W" style="height:32px;"/> --%>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>"  id="btn_excel" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_initialize.png" />"alt="" id="btn_initialize" level="W"/> --%>
<%-- 					<img src="<c:url value="/img/btn_new.png" />"alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
				</div>
				<div class="title"><%= localeMessage.getString("stdMessage.title")%><span class="tooltip">기동, 수동 시스템의 비표준 메시지를 입력 받아 서비스 코드별 표준 메시지로 변환하기 위한 공통부 IF 서비스코드 (인터페이스ID+전문요청구분코드+내외부구분코드)</span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
						<tr>
							<th style="width:100px;"><%= localeMessage.getString("stdMessage.bzwkSvcKeyName") %></th>
							<td>
								<input type="text" name="searchBzwkSvcKeyName" value="${param.searchBzwkSvcKeyName}">
							</td>
							<th style="width:100px;"><%= localeMessage.getString("stdMessage.eaiSvcCode") %></th>
							<td>
								<input type="text" name="searchEaiSvcCode">
							</td>
							<th style="width:120px;"><%= localeMessage.getString("stdMessage.eaiScvDesc") %></th>
							<td>
								<input type="text" name="searchEaiSvcDesc">
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("stdMessage.messageRequestCode") %></th>
							<td>
								<div class="select-style">
									<select name="searchEaiSendRecv"></select>
								</div>
							</td>
							<th><%= localeMessage.getString("stdMessage.eaiIOCifCode") %></th>
							<td>
								<div class="select-style">
									<select name="searchEaiDirection"></select>
								</div>
							</td>
							<th></th>
							<td></td>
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

