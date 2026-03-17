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
var url      = '<c:url value="/onl/adapter/sna/snaTrackingMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaTrackingMan.view" />';
var url_excel = '<c:url value="/onl/adapter/sna/snaTrackingMan.excel" />';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchLogPrcssSerno]")).setNoValueInclude(true).setNoValue("","전체").setData(json.logPrcssSernoList).rendering();			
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

function getStartTime(){
	var now = new Date();
	var tm = right("0" + now.getHours(), 2);
	tm += right("0" + now.getMinutes(), 2);

	tm = (Math.floor(tm.substr(0, 2)) * 60) + Math.floor(right(tm, 2)) - 5;
	tm = right("0" + parseInt(tm/60), 2) + right("0" + tm%60, 2);
	return tm;	
}
function getEndTime(){
	var now = new Date();
	var tm = right("0" + now.getHours(), 2);
	tm += right("0" + now.getMinutes(), 2);
	return tm;
}

function detail(){
	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	start = start + $("input[name=searchStartHHMM]").val();
	
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	end = end + $("input[name=searchEndHHMM]").val();
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	
	//거래단계
	var params = "";
	/* $("input:checkbox[name=searchLogPrcssSerno]").each(function(){
		if(this.checked) params += (params==""?"":",")+this.value;
	}) */
	
	$("#grid").clearGridData();		// 이전 데이터 삭제.
	
	$("input[name=searchStartTime]").val(start);
	$("input[name=searchEndTime]").val(end);
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	//postData['searchLogPrcssSerno'] = params;
	
	console.log(postData)
	
	$("#grid").setGridParam({ url:url,postData: postData ,datatype:'json' }).trigger("reloadGrid");
}

function dateFormater(cellvalue, options, rowObject){ //20190513134307
	if (cellvalue.trim().length < 14) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"-";
	display=display+cellvalue.substr(4,2)+"-";
	display=display+cellvalue.substr(6,2)+" ";
	display=display+cellvalue.substr(8,2)+":";
	display=display+cellvalue.substr(10,2)+":";
	display=display+cellvalue.substr(12,2);
	return display;
}		

$(document).ready(function() {	
	
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm",{'autoUnmask':true});
	
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val(getToday());
		}
	});
	$("input[name=searchStartHHMM]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val("0000");
		}
	});
	$("input[name=searchEndHHMM]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val("2359");
		}
	});
	
	
	init();	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		/* mtype: 'POST',
		url: url,  */
		postData : gridPostData,
		colNames:[
				 '<%=localeMessage.getString("snaTracking.msgdpsThms") %>',
				 '<%=localeMessage.getString("snaTracking.adptrgstatsevrname") %>',
				 '<%=localeMessage.getString("snaTracking.adapterGroup") %>',
				 '<%=localeMessage.getString("snaTracking.luGroup") %>',
				 'LU',
				 '<%=localeMessage.getString("snaTracking.serno") %>',
				 'MODE',
				 'ERR',
				 'HOSTIP',
				 '<%=localeMessage.getString("snaTracking.logPrcssSerno") %>',
				 '<%=localeMessage.getString("snaTracking.frtimmsgdpsthms") %>'
                  ],
		colModel:[
				{ name : 'MSGDPSTHMS'         	, align:'center'   ,width:80 ,formatter: timeStampFormat },
				{ name : 'ADPTRGSTATSEVRNAME'   , align:'center'   ,width:60 },
				{ name : 'ADPTRGROUPNAME'       , align:'left'     ,width:100 },
				{ name : 'LUGROUPNAME'          , align:'center'   ,width:100 },
				{ name : 'LUNAME '         		, align:'left'     ,width:80 },
				{ name : 'EAISVCSERNO'          , align:'left'     ,width:200 },
				{ name : 'DATADSTCD'        	, align:'center'   ,width:50 },
				{ name : 'EAIERRCTNT'           , align:'center'   ,width:60 },
				{ name : 'EAISEVRIP'         	, align:'center'   ,width:60 },
				{ name : 'LOGPRCSSSERNO'        , align:'center'   ,width:60 },
				{ name : 'FRTIMMSGDPSTHMS'      , align:'left'     ,width:60 ,formatter: dateFormater }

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
		detail();
	});
	
	
	//검색조건 달력
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
        
		gridJsonToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("snaTracking.title")%>');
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
				<div class="title"><%=localeMessage.getString("snaTracking.title") %></div>
				<form id = "ajaxForm">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("snaTracking.serno") %></th>
							<td>
								<input type="text" name="searchUuid" value="${param.searchUuid}">
							</td>
							<th style="width:130px;"><%=localeMessage.getString("snaTracking.rcvMsgTm") %></th>
							<td>
								<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
								<input type="text" name="searchStartHHMM" value="" size="6" style="width:80px; border:1px solid #ebebec;">
								~
								<input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:80px; border:1px solid #ebebec;">
								<input type="text" name="searchEndHHMM" value="" size="6" style="width:80px; border:1px solid #ebebec;">
								<input type="hidden" name="searchStartTime" value="" style="width:0px;">
								<input type="hidden" name="searchEndTime" value="" style="width:0px;">
							</td>
						</tr>
						<tr>
							<th style="width:130px;"><%=localeMessage.getString("snaTracking.errorYn") %></th>
							<td>
								<input type="radio" name="searchErrorYn" value="N" id="transactionSeq100"><label for="sub2_2_1_1">정상</label>
								<input type="radio" name="searchErrorYn" value="Y" id="sub2_2_1_2"><label for="sub2_2_1_2">에러</label>
								<input type="radio" name="searchErrorYn" value="" id="sub2_2_1_2" checked="checked" ><label for="sub2_2_1_2">모두</label>
							</td>
							<th style="width:130px;"><%=localeMessage.getString("snaTracking.logPrcssSerno") %></th>
							<td>
							<select name="searchLogPrcssSerno" value="${param.searchLogPrcssSerno}" style="width: 100%;">									
									</select>
								<!-- <input type="checkbox" name="searchLogPrcssSerno" value="100" />&nbsp;100 
								&nbsp;&nbsp;<input type="checkbox" name="searchLogPrcssSerno" value="200"/>&nbsp;200
								&nbsp;&nbsp;<input type="checkbox" name="searchLogPrcssSerno" value="300"/>&nbsp;300
								&nbsp;&nbsp;<input type="checkbox" name="searchLogPrcssSerno" value="400"/>&nbsp;400 -->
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

