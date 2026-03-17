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
var url      = '<c:url value="/onl/adapter/sna/snaProcessStatusMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaProcessStatusMan.view" />';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchHostNm]")).setData(json.snaHostRows).setFormat(codeOptionFormat).rendering();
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

//백업전환
function btnformatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue == "normal") {
		return "<img id='btn_stop' src='<c:url value='/images/bt/bt_convert_sm.gif'/>' name='backupImg_"+ rowId + "' />";
				
	} else{
		return "";
	}
}

function startStop(postData) {
	
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData,
		success : function(json) {
			alert(json.result);
			list();
		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}

function list(){
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
}

$(document).ready(function() {	
	
	init();	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		/* mtype: 'POST',
		url: url,  */
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("snaProcessStatus.hostNm") %>',
				'<%=localeMessage.getString("snaProcessStatus.taskCode") %>',
				'<%=localeMessage.getString("snaProcessStatus.luGroup") %>',
				'<%=localeMessage.getString("snaProcessStatus.luGroupState") %>',
				'<%=localeMessage.getString("snaProcessStatus.numLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.backupLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.upLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.usefulLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.resLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.sendLu") %>',
				'<%=localeMessage.getString("snaProcessStatus.wcaSession") %>',
				'<%=localeMessage.getString("snaProcessStatus.sendCnt") %>',
				'<%=localeMessage.getString("snaProcessStatus.resCnt") %>',
				'<%=localeMessage.getString("snaProcessStatus.timeOut") %>',
				'<%=localeMessage.getString("snaProcessStatus.sendFailCnt") %>',
				'<%=localeMessage.getString("snaProcessStatus.resFailCnt") %>',
				'<%=localeMessage.getString("snaProcessStatus.queueWaitCnt") %>',
				'<%=localeMessage.getString("snaProcessStatus.queueWaitMaxCnt") %>'
                  ],
		colModel:[
				{ name : 'hostNm'           , align:'center'   ,width:70 },
				{ name : 'taskCode'         , align:'left'      },
				{ name : 'luGroup'          , align:'left'     ,width:128 },
				{ name : 'luGroupState'     , align:'center'   ,width:70 },
				{ name : 'numLu'            , align:'center'   ,width:50 },
				{ name : 'backupLu'         , align:'center'   ,width:70 },
				{ name : 'upLu'             , align:'center'   ,width:50 },
				{ name : 'usefulLu'         , align:'center'   ,width:50 },
				{ name : 'resLu'            , align:'center'   ,width:50 },
				{ name : 'sendLu'           , align:'center'   ,width:50 },
				{ name : 'wcaSession'       , align:'center'   ,width:50 },
				{ name : 'sendCnt'          , align:'center'   ,width:50 },
				{ name : 'resCnt'           , align:'center'   ,width:50 },
				{ name : 'timeOut'          , align:'center'   ,width:60 },
				{ name : 'sendFailCnt'      , align:'center'   ,width:50 },
				{ name : 'resFailCnt'       , align:'center'   ,width:50 },
				{ name : 'queueWaitCnt'     , align:'center'   ,width:50},
				{ name : 'queueWaitMaxCnt'  , align:'center'   ,width:70 }
				],
        jsonReader: {
             repeatitems:false
        },	         
		PAGER : $('#PAGER'),
		PAGE : '${PARAM.PAGE}',
		rowNum : 10000,
	    //autoheight: true,
	    height : '580',
		autowidth: true,
		viewrecords: true,
		loadComplete:function (d){
	    	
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
		list();
	});
	
	$("#btn_start,#btn_stop,#btn_init").click(function(){
		var name = $(this).attr("id");
		var snaStatusCmd = name.split("_")[1];
		var hostName = $("select[name=searchHostNm]").val();
		
		console.log("cmd : "+snaStatusCmd+" hostName : "+hostName);
		
		var postData = [];
		postData.push({ name: "cmd" , value:"LIST_STAT_CHANGE"});
		postData.push({ name: "hostName" , value:hostName});
		
		if (snaStatusCmd == "init")
		{
			if(confirm("<%=localeMessage.getString("snaProcessStatus.alert1") %> " + hostName + " <%=localeMessage.getString("snaProcessStatus.alert2") %>")){
				postData.push({ name: "snaStatusCmd" , value:"INIT"});
				startStop(postData);
			}else{
				return false;
			}
			
		}
		else if ( snaStatusCmd == "start")
		{
			if(confirm("<%=localeMessage.getString("snaProcessStatus.alert1") %> " + hostName + "<%=localeMessage.getString("snaProcessStatus.alert3") %>")){
				postData.push({ name: "snaStatusCmd" , value:"BACKUP_START"});
				startStop(postData);
			}else{
				return false;
			}
		}
		else if ( snaStatusCmd == "stop")
		{
			if(confirm("<%=localeMessage.getString("snaProcessStatus.alert1") %> " + hostName + "<%=localeMessage.getString("snaProcessStatus.alert4") %>")){
				postData.push({ name: "snaStatusCmd" , value:"BACKUP_END"});
				startStop(postData);
			}else{
				return false;
			}
		}
		
		
		
	});
		
	$("#btn_excel").click(function(event) {
		var url_excel = '<c:url value="/onl/adapter/sna/snaProcessStatusMan.excel" />';
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //title : 서비스코드_거래처리seq
        var title = "<%=localeMessage.getString("snaProcessStatus.title") %>";
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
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
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%=localeMessage.getString("snaProcessStatus.title") %></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("snaProcessStatus.hostNm") %></th>
							<td>
								<div>	
									<select name="searchHostNm" value="${param.searchHostNm}" style="width:100%;"> 
									</select>
								</div>
							</td>
							<td>
								<img id="btn_start" src='<c:url value='/images/bt/bt_LUboot_sm.gif'/>' />
								<img id="btn_stop" src='<c:url value='/images/bt/bt_LUclose_sm.gif'/>' />
								<img id="btn_init" src='<c:url value='/images/bt/bt_initialize_sm.gif'/>' />
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

