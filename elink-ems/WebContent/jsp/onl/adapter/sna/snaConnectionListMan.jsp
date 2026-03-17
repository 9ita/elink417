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
var url      = '<c:url value="/onl/adapter/sna/snaConnectionListMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaConnectionListMan.view" />';
var url_excel = '<c:url value="/onl/adapter/sna/snaConnectionListMan.excel" />';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGstatSevrName]")).setData(json.groupRows).setFormat(codeOptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGroupName]")).setFormat(codeOptionFormat).setData(json.adapterRows).rendering();
			//new makeOptions("CODE","NAME").setObj($("select[name=searchLuGroupName]")).setNoValueInclude(true).setNoValue("","전체").setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
			
			putSelectFromParam();
			
			$("select[name=searchAdptrGroupName]").change();
			
			if(typeof callback === 'function') {
				callback(key);
			}
						
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

function changeCombo(adptrGstatSevrName,adptrGroupName) {

	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_CHANGE_COMBO', adptrGstatSevrName : adptrGstatSevrName ,adptrGroupName : adptrGroupName},
		success:function(json){
			//lu그룹명
			$('select[name=searchLuGroupName]').attr('disabled', false);
			$("select[name=searchLuGroupName] option").remove();
			new makeOptions("CODE","NAME").setObj($("select[name=searchLuGroupName]")).setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
			
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

function formatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue == "1") {
		return "<img id='btn_stop' src='<c:url value='/images/bt/bt_end_sm.gif'/>' name='img_"+ rowId + "' />";
				
	} else if (cellvalue == "0") { 
		return "<img id='btn_start' src='<c:url value='/images/bt/bt_boot_sm.gif'/>' name='img_"+ rowId + "' />";
				
	}
}

function unformatterFunction(cellvalue, options, rowObject) {
	return "";
}

function startStop(postData) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData,
		success : function(json) {
			list();
		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}


$(document).ready(function() {	
	
	init();	
	
	//lu그룹명
	$('select[name=searchLuGroupName]').attr('disabled', true);
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		/* mtype: 'POST',
		url: url,  */
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("snaConnectionList.taskCode") %>',
				  '<%=localeMessage.getString("snaConnectionList.luGroup") %> ',
				  '<%=localeMessage.getString("snaConnectionList.luName") %>',
				  '<%=localeMessage.getString("snaConnectionList.luMode") %>',
				  '<%=localeMessage.getString("snaConnectionList.luState") %>',
				  '<%=localeMessage.getString("snaConnectionList.luDetailSta") %> ',
				  '<%=localeMessage.getString("snaConnectionList.tranState") %>',
				  '<%=localeMessage.getString("snaConnectionList.backupLu") %>',
				  '<%=localeMessage.getString("snaConnectionList.appId") %>',
				  '<%=localeMessage.getString("snaConnectionList.sessionCnt") %>',
				  '<%=localeMessage.getString("snaConnectionList.sendCnt") %>',
				  '<%=localeMessage.getString("snaConnectionList.receiveCnt") %>',
				  '<%=localeMessage.getString("snaConnectionList.timeOut") %>',
				  '<%=localeMessage.getString("snaConnectionList.sendFailCnt") %> ',
				  '<%=localeMessage.getString("snaConnectionList.receiveFailCnt") %>',
				  '<%=localeMessage.getString("snaConnectionList.sessionInitTime") %>',
				  '<%=localeMessage.getString("snaConnectionList.startStop") %> '
                  ],
		colModel:[
				{ name : 'taskCode'                 , align:'left'   },
				{ name : 'luGroup'                  , align:'left'    	 ,width:120 },
				{ name : 'luName'                   , align:'left'     	 ,width:70 },
				{ name : 'luMode'                   , align:'center'   	 ,width:70 },
				{ name : 'luState'                  , align:'center'     ,width:70 },
				{ name : 'luDetailState'         	, align:'center'     ,width:70 },
				{ name : 'tranState'                , align:'center'   	 ,width:70 },
				{ name : 'backupLu'               	, align:'center'     ,width:70 },
				{ name : 'appId'               		, align:'center'     ,width:70 },
				{ name : 'sessionCnt'               , align:'center'   	 ,width:70 },
				{ name : 'sendCnt'               	, align:'center'     ,width:50 },
				{ name : 'receiveCnt'               , align:'center'     ,width:50 },
				{ name : 'timeOut'               	, align:'center'   	 ,width:50 },
				{ name : 'sendFailCnt'              , align:'center'     ,width:50 },
				{ name : 'receiveFailCnt'         	, align:'center'     ,width:50 },
				{ name : 'sessionInitTime'          , align:'center'   	 ,width:90 },
				{ name : 'startStop'                , align:'center'     ,width:50 ,unformat : unformatterFunction, formatter : formatterFunction }
				],
        jsonReader: {
             repeatitems:false
        },	         
// 		pager : $('#pager'),
// 		page : '${param.page}',
		rowNum : 10000,
	    //autoheight: true,
	    height : '550',
		autowidth: true,
		viewrecords: true,
		loadComplete:function (d){
			
			$("img[name*=img]").unbind("click");
			$("img[name*=img]").click(function() {
								
				var name = $(this).attr("name");
				var rowId = name.split("_")[1];
				
				var control =$(this).attr("id").split("_")[1];
				var data = $('#grid').jqGrid('getRowData', rowId);
				var adapterGroupNm   = $("select[name=searchAdptrGroupName]").val();
				var msgStartStop = "";
				var txtStartStop = "";
				
				var postData = [];
				
				msgStartStop = (control == "start"  ? "START_LU" : "STOP_LU" );
				txtStartStop = (control == "start"  ? "<%=localeMessage.getString("snaConnectionList.start")%>" : "<%=localeMessage.getString("snaConnectionList.stop")%>" );
				
				postData.push({name:"cmd"            ,value:"TRANSACTION_CHANGE"});
				postData.push({name:"hostName"   	 ,value: $("select[name=searchAdptrGstatSevrName]").val()});
				postData.push({name:"adptGrpNm"   	 ,value:adapterGroupNm});
				postData.push({name:"luGrpNm"        ,value:data["luGroup"]});
				postData.push({name:"luNm" 		 	 ,value:data["luName"]});
				postData.push({name:"type" 			 ,value:msgStartStop});
				
				if(confirm(adapterGroupNm + "" + data["luGroup"]+"" + data["luName"]+""+" \n\n"+ txtStartStop+ " <%=localeMessage.getString("snaConnectionList.alert3")%>")){
					startStop(postData);
				}else{
					return false;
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
		
		},			
		ondblClickRow: function(rowId) {
		}
			
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		postData["hostName"] = $("select[name=searchAdptrGstatSevrName]").val();
		postData["adptGrpNm"] = $("select[name=searchAdptrGroupName]").val();
		postData["luGrpNm"] = $("select[name=searchLuGroupName]").val();
		$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
	});
	
	
	
	buttonControl();
	
	//어댑터그룹명 선택시 lu그룹명 셋팅
	$("select[name=searchAdptrGstatSevrName],select[name=searchAdptrGroupName]").change(function(){ // lu그룹명 select 
		var adptrGstatSevrName = $("select[name=searchAdptrGstatSevrName]").val();
		var adptrGroupName = $("select[name=searchAdptrGroupName]").val();
		
		$("select[name=searchLuGroupName] option").remove();
		if(adptrGstatSevrName != "" && adptrGroupName != ""){
			changeCombo(adptrGstatSevrName,adptrGroupName)
		}
		
	});
	
	$("#btn_start_group,#btn_stop_group").click(function(){
		
		var control =$(this).attr("id").split("_")[1];
		var adapterGroupNm   = $("select[name=searchAdptrGroupName]").val();
		var luGroup = $("select[name=searchLuGroupName]").val();
		var msgStartStop = "";
		var txtStartStop = "";
		
		if(luGroup == null || luGroup == ""){
			alert("<%=localeMessage.getString("snaConnectionList.alert2")%>");
			return false;
		}
		
		var postData = [];
		
		msgStartStop = (control == "start"  ? "START_GROUP" : "STOP_GROUP" );
		txtStartStop = (control == "start"  ? "<%=localeMessage.getString("snaConnectionList.start")%>" : "<%=localeMessage.getString("snaConnectionList.stop")%>" );
		
		postData.push({name:"cmd"            ,value:"TRANSACTION_CHANGE"});
		postData.push({name:"hostName"   	 ,value: $("select[name=searchAdptrGstatSevrName]").val()});
		postData.push({name:"adptGrpNm"   	 ,value:adapterGroupNm});
		postData.push({name:"luGrpNm"        ,value:luGroup});
		postData.push({name:"type" 			 ,value:msgStartStop});
		
		console.log(postData);
		
		if(confirm(adapterGroupNm + "" + luGroup+"" +"<%=localeMessage.getString("snaConnectionList.alert")%> "+ txtStartStop+ " <%=localeMessage.getString("snaConnectionList.alert1")%>")){
			startStop(postData);
		}else{
			return false;
		}
		
	});
	
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //title : 서비스코드_거래처리seq
        var title = "<%=localeMessage.getString("snaConnectionList.title") %>";
        gridJsonToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
		return false;     
	});
	
	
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
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%=localeMessage.getString("snaConnectionList.title") %></div>
				<form id="ajaxForm"  onsubmit="return false;">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("snaConnectionList.adptrGstatSevrName") %></th>
							<td>
								<div>	
									<select name="searchAdptrGstatSevrName" value="${param.searchAdptrGstatSevrName}" style="width:100%;"></select>
								</div>
							</td>
							<th style="width:180px;"><%=localeMessage.getString("snaConnectionList.adptrGroupName") %></th>
							<td>
								<div class="select-style">	
									<select name="searchAdptrGroupName" value="${param.searchAdptrGroupName}" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("snaConnectionList.luGroupName") %></th>
							<td>
								<div class="select-style">	
									<select name="searchLuGroupName" value="${param.searchLuGroupName}" style="width:100%;"> </select>
								</div>
							</td>
							<th style="width:180px;"><%=localeMessage.getString("snaConnectionList.startStop")%></th>
							<td>
								<img id="btn_start_group" src='<c:url value='/images/bt/bt_boot_sm.gif'/>' />
								<img id="btn_stop_group" src='<c:url value='/images/bt/bt_end_sm.gif'/>' />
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

