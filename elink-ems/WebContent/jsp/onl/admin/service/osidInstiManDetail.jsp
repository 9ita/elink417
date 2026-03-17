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
var url      = '<c:url value="/onl/admin/service/osidInstiMan.json" />';
var url_view = '<c:url value="/onl/admin/service/osidInstiMan.view" />';

var selectName = "bzwkDstcd";	// selectBox Name

var isDetail = false;
function init(key,callback){
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_DETAIL_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=eaiBzwkDstcd]")).setFormat(codeName3OptionFormat).setData(json.bizRows).rendering();
			
			if(key == "") setSearchable(selectName);	// 콤보에 searchable 설정
			
			if (typeof callback === 'function') {
				callback(key);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function unformatterFunction(cellvalue, options, rowObject) {
	return "";
}

function formatterFunction(cellvalue, options, rowObject) {
	var rowId = options["gid"] + "_" + options["rowId"];
	if (cellvalue=="03"){
		return "<img id='btn_stop' src='<c:url value='/images/bt/bt_end_sm.gif'/>' name='img"+rowId+"' />";
	}else if (cellvalue=="01"){
		return "<img id='btn_start' src='<c:url value='/images/bt/bt_boot_sm.gif'/>' name='img"+rowId+"' />";
	}
	return "";
}

function fontFormatterFunction(cellvalue, options, rowObject) {
	var rowId = options["gid"] + "_" + options["rowId"];
	if (cellvalue == "true") {
		return "<font color='#0000FF'>" + cellvalue + "</font>";
	} else if (cellvalue == "false") {
		return "<font color='#FF0000'>" + cellvalue + "</font>";
	}
}

function startStop(postData) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData, 
		success : function(response) {
			$("#grid2").setGridParam({
				postData : {
				cmd : postData.cmd,
				adptrBzwkGroupName : postData.adptrBzwkGroupName
				}
			}).trigger("reloadGrid");
		},
		error : function(e) {
			alert(e.responseText);
		}
	});
}

function gridRendering(key){
	var gridPostData = getSearchForJqgrid("cmd","DETAIL_RSEMP"); //jqgrid에서는 object 로
	var postData = {};
	postData["cmd"]="DETAIL_RSEMP";
	postData["adptrBzwkGroupName"]=key;
	$('#grid1').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : postData,
		colNames:['<%=localeMessage.getString("osidInsti.kbBzkDepartment")%>',
	              '<%=localeMessage.getString("osidInsti.kbBzkPerson")%>',
	              '<%=localeMessage.getString("osidInsti.instiPerson")%>',
	              '<%=localeMessage.getString("osidInsti.instiTel")%>'
	              ],
		colModel:[
				{ name : 'KBBZWKDVSNNAME'	, align:'left'	,sortable:false },
				{ name : 'KBBZWKRSEMPNAME'			, align:'left'  },
				{ name : 'OSIDINSTIBZWKRSEMPNAME'		, align:'left'  },
				{ name : 'OSIDINSTITELNO'		, align:'left'  }
				],
	    jsonReader: {
	         repeatitems:false
	    },
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: 50,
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
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}
	});
	
	//어댑터 세부 상태 정보
	var postData2 = {};
	postData2["cmd"]="DETAIL_ADPTSTUS";
	postData2["adptrBzwkGroupName"]=key;
	$('#grid2').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : url,
		postData : postData2,
		colNames : [ 
			'<%= localeMessage.getString("osidInsti.instanceName") %>',
			'<%= localeMessage.getString("osidInsti.adapterGroup") %>[TX]',
			'<%= localeMessage.getString("osidInsti.adapterName") %>',
			'<%= localeMessage.getString("osidInsti.adapterDesc") %>',
			'<%= localeMessage.getString("osidInsti.adapterDv") %>',
			'<%= localeMessage.getString("osidInsti.status") %>',
			'<%= localeMessage.getString("osidInsti.startStat") %>',
			'<%= localeMessage.getString("osidInsti.startup") %>'
			],
		colModel : [	
			{ name : 'EaiSevrInstncName',	align : 'left',	 	sortable : false },
			{ name : 'AdptrBzwkGroupName',	align : 'left', 	 },
			{ name : 'AdptrBzwkName', 		align : 'left', 	},
			{ name : 'AdptrBzwkDesc', 		align : 'left', 	},
			{ name : 'AdptrType', 			align : 'center', 	},
			{ name : 'Status', 				align : 'center', 	unformat : unformatterFunction, formatter : fontFormatterFunction },
			{ name : 'Starting', 			align : 'center', 	},
			{ name : 'StartStop', 			align : 'center', 	unformat : unformatterFunction, formatter : formatterFunction }
			],
		jsonReader : {
			repeatitems : false
		},
	    autowidth: true,
		rowNum : 10000,
		height : '130',
		width : '100%',
		viewrecords : true,
		gridview : true,
		loadComplete : function(d) {
			$("img[name*=imggrid2_]").unbind("click");

			$("img[name*=imggrid2_]").click(function() {
				
				alert('click');
				var name = $(this).attr("name");
				var rowId = name.split("_")[1];
				var control = $(this).attr("id").split("_")[1];
				var data = $('#grid2').jqGrid('getRowData',rowId);
				var postData = [
				    { name: "cmd", value: "TRANSACTION_STARTSTOP" },
				    { name: "eaiSevrInstncName", value: data["EaiSevrInstncName"] },
				    { name: "control", value: control },
				    { name: "adapterGroupName", value: data["AdptrBzwkGroupName"] },
				    { name: "adapterName", value: data["AdptrBzwkName"] }
				];

				var msgStartStop = control == "start" ? "<%= localeMessage.getString("osidInsti.start") %>": "<%= localeMessage.getString("osidInsti.close") %>";

                var resultConfirm = confirm(
                							replaceMsg("<%= localeMessage.getString("common.confirmMsg1") %>",
                							data["AdptrBzwkGroupName"],data["AdptrBzwkName"], msgStartStop)
                							); 		

				if (resultConfirm != true)
					return;
				startStop(postData);
			});

		},
		gridComplete : function(d) {
			var colModel = $(this).getGridParam("colModel");
			for (var i = 0; i < colModel.length; i++) {
				$(this).setColProp( colModel[i].name, {sortable : false} );
			}

		},
		loadError : function(xhr, status,
				error) {
			alert(error);
		}
	});
	
	//어댑터 연결 상태 정보
	var postData3 = {};
	postData3["cmd"]="DETAIL_ADPTCONN";
	postData3["adptrBzwkGroupName"]=key;
	$('#grid3').jqGrid({
		datatype : "json",
		mtype : 'POST',
		url : url,
		postData : postData3,
		colNames : [ 
		             '<%= localeMessage.getString("osidInsti.adapterName") %>',
		             'INBOUND',
		             'CLIENT',
		             'SYNC',
		             'L.IP/PORT',
		             'R.IP/PORT',
		             '<%= localeMessage.getString("osidInsti.sendCnt") %>',
		             '<%= localeMessage.getString("osidInsti.recvCnt") %>',
		             '<%= localeMessage.getString("osidInsti.firstConnDt") %>',
		             '<%= localeMessage.getString("osidInsti.lastIoDt") %>',
		             'session'
		              ],
		colModel : [ 
		             { name : 'AdptrBzwkName'      , align : 'left'   , width:'200'  },
		             { name : 'BoundUsage'         , align : 'center'   , width:'60' },
		             { name : 'SocketType'         , align : 'center'   , width:'60' },
		             { name : 'AckSupport'         , align : 'center'   , width:'60' },
		             { name : 'LocalAddress'       , align : 'center'   , width:'60' },
		             { name : 'RemoteAddress'      , align : 'center'   , width:'60' },
		             { name : 'WrittenMessages'    , align : 'center'   , width:'60' },
		             { name : 'ReadMessages'       , align : 'center'   , width:'60' },
		             { name : 'CreationTime'       , align : 'center'   , width:'60' },
		             { name : 'LastIoTime'         , align : 'center'   , width:'60' },
		             { name : 'Session'            , hidden:true }
		              ],
		jsonReader : {
			repeatitems : false
		},
		rowNum: 10000,
		autoheight : true,
		height : '180',
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}

		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	}	
	});
}
function detail(key){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL', adptrBzwkGroupName : key},
		success:function(json){
			var data = json;
			$("#ajaxForm input,#ajaxForm textarea,#ajaxForm select").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
			});

			$('input,select').attr('disabled','disabled');
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}
	 
$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.adptrBzwkGroupName}";
	gridRendering(key);
	init(key,detail);
	
	$("#btn_stusRefresh").click(function(){
		$("#grid2").setGridParam({ cmd : "DETAIL_ADPTSTUS" ,adptrBzwkGroupName : key }).trigger("reloadGrid");
	});
	$("#btn_connRefresh").click(function(){
		$("#grid3").setGridParam({ cmd : "DETAIL_ADPTCONN" ,adptrBzwkGroupName : key }).trigger("reloadGrid");
	});	
	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});
	
	buttonControl(isDetail);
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
			<div class="content_middle">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
				</div>
				<div class="title"><%=localeMessage.getString("osidInsti.detailTitle")%></div>	
				<!-- 대외기관 정보 -->
				<form id="ajaxForm">
					<div class="table_row_title">[ <%=localeMessage.getString("osidInsti.osidinstiInfo")%> ]</div>
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:20%;"><%=localeMessage.getString("osidInsti.adapterGroup")%></th>
							<td colspan=3>
								<input type="text"  name="adptrBzwkGroupName"/>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("osidInsti.adapterDesc")%></th>
							<td>
								<input type="text" name="instiName" />
							</td>
							<th><%=localeMessage.getString("osidInsti.eaiBzwkDstcd")%></th>
							<td>
								<div class="select-style"><select name="eaiBzwkDstcd"></select></div>
							</td>
						</tr>
					</table>
					 <!-- 대외기관 담당자 정보 -->
					<div class="table_row_title">[ <%=localeMessage.getString("osidInsti.osidinstibzwkrsempInfo")%>]</div>
					<table id="grid1" ></table>
					
					<!-- 어뎁터 세부 상태 정보 -->
					<div class="table_row_title">
						<table><tr><td class="table_row_title">[ <%=localeMessage.getString("osidInsti.adptStusInfo")%> ] </td>
						<td>&nbsp;</td>
						<td>
						<img id="btn_stusRefresh" src="<c:url value="/img/icon_initialize.png" />" class="btn_img" style="padding-top: 5px;"/>
						</td></tr></table>		
					</div>
					<table id="grid2" ></table>
					
					<!-- 어뎁터 연결 상태 정보 -->
					<div class="table_row_title">
						<table><tr><td class="table_row_title">[ <%=localeMessage.getString("osidInsti.adptConnInfo")%> ] </td>
						<td>&nbsp;</td>
						<td>
						<img id="btn_connRefresh" src="<c:url value="/img/icon_initialize.png" />" class="btn_img" style="padding-top: 5px;" />
						</td></tr></table>		
					</div>
					<table id="grid3" ></table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

