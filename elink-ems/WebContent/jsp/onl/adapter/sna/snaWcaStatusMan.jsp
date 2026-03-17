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
var url      = '<c:url value="/onl/adapter/sna/snaWcaStatusMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaWcaStatusMan.view" />';
var url_excel = '<c:url value="/onl/adapter/sna/snaWcaStatusMan.excel" />';

var timer;
var TIMER_ID				= null;
var TIMER_INTERVAL 	= 5000;

function formatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue == "03") {
		return "<img id='btn_stop' src='<c:url value='/images/bt/bt_end_sm.gif'/>' name='img_"+ rowId + "' />";
				
	} else if (cellvalue == "01") {
		return "<img id='btn_start' src='<c:url value='/images/bt/bt_boot_sm.gif'/>' name='img_"+ rowId + "' />";
				
	}
}

function fontFormatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue=='normal'){
		return "<font color='#0000FF'>"+cellvalue+"</font>";
	}else if (cellvalue=='abnormal'){
		return "<font color='#FF0000'>"+cellvalue+"</font>";
	}
}

//백업전환 버튼
function btnformatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	var LuNm = rowObject["LuNm"];
	
	if(LuNm != "" && LuNm != null){
		return "<img id='btn_"+cellvalue+"' src='<c:url value='/images/bt/bt_convert_sm.gif'/>' name='backupImg_"+ rowId + "' />";
	}else{
		return "";
	}
	
}

//백업전환
function textformatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	var LuNm = rowObject["LuNm"];
	
	if(LuNm != "" && LuNm != null){
		 if (cellvalue == "normal") {
			return "<font color='#0000FF'>정상</font>";
		} else{
			return "<font color='#FF0000'>백업</font>";
		}
	}else{
		return "";
	}
}



function unformatterFunction(cellvalue, options, rowObject) {
	return cellvalue;
}


function startStop(postData) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData,
		success : function(json) {
			alert(json.message);
			list();
		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}

function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
	$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
}

function refreshGrid(){
	timer = setInterval(function(){
		list();
	},5000);
	
}


/* 어댑터 구분
어댑터 상태 문자열 (normal/abnormal)
어댑터 기동 상태 문자열 (starging/stop)
어댑터 기동 상태 코드 (03/04)
백업 모드 상태 문자열 (backup/normal)
백업 모드 상태 코드 (02/02) */

$(document).ready(function() {	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url, 
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("snaWcaStatus.instance") %>',
                  '<%=localeMessage.getString("snaWcaStatus.adapterGroup") %>',
                  '<%=localeMessage.getString("snaWcaStatus.adapter") %>',
                  '<%=localeMessage.getString("snaWcaStatus.luNm") %>',
                  '<%=localeMessage.getString("snaWcaStatus.adapterGubun") %>',
                  '<%=localeMessage.getString("snaWcaStatus.state") %>',
                  '<%=localeMessage.getString("snaWcaStatus.startStop") %>',
                  '<%=localeMessage.getString("snaWcaStatus.luBackupModeText")%>', 
                  '<%=localeMessage.getString("snaWcaStatus.luBackupMode") %>',
                  ''
                  ],
		colModel:[
				{ name : 'EaiSvrInstNm'    , align:'center'   ,width:60 },
				{ name : 'AdapterGroup'    , align:'left'  	  ,width:90 },
				{ name : 'Adapter'  	   , align:'left'     ,width:150 },
				{ name : 'LuNm' 		   , align:'left'     },
				{ name : 'AdapterGubun'    , align:'center'   ,width:40 },
				{ name : 'State'           , align:'center'   ,width:40 ,unformat : unformatterFunction, formatter : fontFormatterFunction},
				{ name : 'StartStop'       , align:'center'   ,width:40 ,unformat : unformatterFunction, formatter : formatterFunction },
				{ name : 'LuBackupMode_txt'    , align:'center'   ,width:50 ,unformat : unformatterFunction, formatter : textformatterFunction},
				{ name : 'LuBackupMode'    , align:'center'   ,width:50 ,unformat : unformatterFunction, formatter : btnformatterFunction},
				{ name : 'AdapterGroupNm'  ,hidden:true}
				],
        jsonReader: {
             repeatitems:false
        },	         
// 		pager : $('#pager'),
// 		page : '${param.page}',
		rowNum : 10000,
	    //autoheight: true,
	    height : '600',
		autowidth: true,
		viewrecords: true,
		loadComplete:function (d){
			//$("#grid").tuiTableRowSpan("0");		 
			
			$("img[name*=img],img[name*=backupImg]").unbind("click");
			$("img[name*=img],img[name*=backupImg]").click(function() {
								
				var name = $(this).attr("name");
				var rowId = name.split("_")[1];
				
				var control =$(this).attr("id").split("_")[1];
				var data = $('#grid').jqGrid('getRowData', rowId);
				var msgStartStop = "";
				
				var postData = [];
				
				if(control == "start" || control == "stop"){
					msgStartStop = (control == "start"  ? "<%=localeMessage.getString("snaWcaStatus.alert1") %>" : "<%=localeMessage.getString("snaWcaStatus.alert2") %>" );
					postData.push({name:"cmd"              ,value:"TRANSACTION_STARTSTOP"});
					postData.push({name:"eaiInstanceName"  ,value:data["EaiSvrInstNm"]});
					postData.push({name:"adapterGroupNm"   ,value:data["AdapterGroupNm"]});
					postData.push({name:"adapterNm"        ,value:data["Adapter"]});
					postData.push({name:"adapterStartStop" ,value:(msgStartStop == "<%=localeMessage.getString("snaWcaStatus.alert1") %>" ? "START" : "STOP")});	
					
					if(confirm(data["AdapterGroupNm"]+" \n\n"+ msgStartStop+ "  <%=localeMessage.getString("snaWcaStatus.alert3") %>")){
						startStop(postData);
					}else{
						return false;
					}
					
				}else{
					msgStartStop = (control == "normal"  ? "true" : "false" );
					postData.push({name:"cmd"              ,value:"TRANSACTION_BACKUP"});
					postData.push({name:"eaiInstanceName"  ,value:data["EaiSvrInstNm"]});
					postData.push({name:"adapterGroupNm"   ,value:data["AdapterGroupNm"]});
					postData.push({name:"luGroupNm"        ,value:data["LuNm"]});
					postData.push({name:"backupMode"       ,value:msgStartStop});	
					
					if(confirm(data["AdapterGroupNm"]+"" + data["LuNm"] +"\n\n"+ "<%=localeMessage.getString("snaWcaStatus.alert4") %>")){
						startStop(postData);
					}else{
						return false;
					}
				}
				
			});	    	
			
		  
	    	
	    },
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    '에러:  세션이 종료되었습니다. ');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		}
	});
    
	$("#btn_search").click(function() {
		list();
	});
	
	$("input[name^=search]").keydown(function(key) {
		if (key.keyCode == 13) {
			list();
		}
	});

	
	//refresh 체크박스
	$("input:checkbox").on('click',function(){
		var refresh = $("#refresh").is(":checked");
		clearInterval(timer);
		
		if(refresh){ //refresh 설정
			refreshGrid();
		}
		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		var title = "<%=localeMessage.getString("snaWcaStatus.title") %>";
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
		return false;
	});
	
	buttonControl();
	
	
	// 5초마다 Refresh
// 	timer = setInterval(function(){
// 		list();
// 	},5000); 
//	 TIMER_ID = setTimeout("list()", TIMER_INTERVAL);	 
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
					<input type="checkbox" id="refresh" value="Y" />&nbsp;<b>Auto Refresh</b>
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W" />	
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%=localeMessage.getString("snaWcaStatus.title") %></div>
				<form id="ajaxForm"  onsubmit="return false;">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;">어댑터 그룹</th>
							<td  colspan="3"><input type="text" name="searchAdapterGroup" value="${param.searchAdapterGroup}" style="width:100%"></td>
							<th style="width:180px;">어댑터명</th>
							<td  colspan="3"><input type="text" name="searchAdapter" value="${param.searchAdapter}" style="width:100%"></td>
							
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

