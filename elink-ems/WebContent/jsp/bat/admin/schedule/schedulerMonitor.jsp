<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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
<script>

var url      = '<c:url value="/bat/admin/schedule/schedulerMonitor.json" />';
var url_view = '<c:url value="/bat/admin/schedule/schedulerMonitor.view" />';

function longTimeToString(longTime) {
	if(longTime == 0) {
		return '';
	}
	let date = new Date(longTime);
	date.setHours(date.getHours()+9);
	return date.toISOString().replace('T', ' ').substring(0, 19);
}

function zeroToN_oneToY(cellvalue) {
	if (cellvalue == '0') {
		return 'N'
	} else if (cellvalue == '1') {
		return 'Y'
	} else {
		return '';
	}
}

function init(isAsync, callback) {
	
	$.ajax({
		url: url,
		data: {
			cmd: 'LIST_INIT_COMBO'
		},
		type: "POST",
		dataType: "json",
		success: function(response) {
			response.bizList.forEach(item => {
				let $option = $(document.createElement('option')).val(item.BIZCODE).text(item.BIZNAME);
				$("#workGrdCdList").append($option);
			});

         if(typeof callback === 'function') {
            callback();
         }
		},
		error: function(e) {
			alert(e.responseText);
		},
		async: isAsync
	});
}

function detail(){
   var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
   $("#grid").setGridParam({ url:url, postData: postData, datatype:"json" }).trigger("reloadGrid");
}

$(document).ready(function() {

	var postData = getSearchForJqgrid("cmd","LIST");

	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
		url: url,
		postData : postData,
		colNames:[
			'업무그룹',
			'<%=localeMessage.getString("batInterfaceMan.ifId")%>',
			'인터페이스설명',
			'사용여부',
            '스케쥴ID',
            '시작시각',
            '종료시각',
            '반복간격',
            '메모리등록여부',
            '이전실행시각',
            '다음실행시각',
            '트리거상태',
            '중복실행방지',
            'JobDataMap데이터유지',
            'Trigger미등록시에도 Scheduler에 존재여부'
		],
		colModel:[
			{ name : 'workGroupCode'  		, align:'center' ,width:80   },
			{ name : 'interfaceId'  		, align:'center' ,width:150  },
			{ name : 'interfaceDescription'	, align:'left',  width: 500  },
			{ name : 'interfaceUseYn'		, align:'center' ,width:80, formatter: zeroToN_oneToY },
			{ name : 'scheduleId'			, align:'center'   },
			{ name : 'dailyStartTime'		, align:'center', width:80   },
			{ name : 'dailyEndTime'			, align:'center', width:80   },
			{ name : 'intervalTime'			, align:'center', width:80   },
			{ name : 'onMemory'				, align:'center', width:120  },
			{ name : 'triggerPreviousFireTime', align:'center',formatter : longTimeToString },
			{ name : 'triggerNextFireTime'	, align:'center',  formatter : longTimeToString },
			{ name : 'triggerState'			, align:'center'   },
			{ name : 'concurrentExectionDisallowed', align:'left', hidden: true   },
			{ name : 'persistJobDataAfterExecution', align:'left', hidden: true   },
			{ name : 'durable'				, align:'left', hidden: true   }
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
 		multiselect: false,
		multiboxonly: false,		
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			
        },
		loadComplete: function () {
			var rows = $(this).getDataIDs();
			for (var i = 0; i < rows.length; i++) {
				var useYnVal = $("#grid").getCell(rows[i], 'interfaceUseYn');
				var onMemoryVal = $("#grid").getCell(rows[i], 'onMemory');
				var $row = $("#" + rows[i]);
				if (useYnVal == 'N') {
					$row.find("td:nth-child(4)").css("background-color", "#888888");
				}
				if (onMemoryVal == 'false') {
					$row.find("td:nth-child(9)").css("background-color", "#888888");
				}
			}
		},
		loadError: function (jqXHR, textStatus, errorThrown) {
			if(jqXHR.status == 400) {
				alert(jqXHR.responseText);
			}
      		if(jqXHR.status == 401) {
				var location ='<%=request.getContextPath()%>/';
				comloadError(jqXHR, textStatus, errorThrown ,location);
			}	
    	}
	});
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd", "LIST"); 
		$("#grid").setGridParam({ postData: postData, page : "1" }).trigger("reloadGrid");
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});

   let initAsync = false;
   init(initAsync, detail);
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title">스케쥴러 메모리 모니터링
					<span class="tooltip">
						배치엔진 스케쥴러 메모리에 등록되어 있는 인터페이스 정보를 열람할 수 있습니다. <br>
						<br>
						[트리거상태 설명] <br>
						BLOCKED: 실행 차단 상태. 연결 Job이 StatefulJob이며 현재 실행중인 경우 차단상태에 도달<br>
						COMPLETE: 이전 실행 Job이 완료되었으며 더 이상 실행할 Job이 없을 때<br>
						ERROR: Job생성 및 실행시의 오류 상태. ERROR State는 더 이상 Job실행을 시도하지 않음<br>
						NONE: Trigger 존재하지 않음<br>
						NORMAL: 정상 상태<br>
						PAUSED: Trigger 일시중지됨<br>
					</span>
				</div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;">업무그룹</th>
							<td style="width:10%;">
								<input type="text" list="workGrdCdList" name="searchWorkGroupCode" value="${param.searchWorkGroupCode}" autocomplete="off" />
								<datalist id="workGrdCdList"></datalist>
							</td>
							
							<th style="width:100px;">인터페이스 ID</th>
							<td><input type="text" name="searchInterfaceId" value="${param.searchInterfaceId}" /></td>
							
							<th style="width:100px;">스케쥴 ID</th>
							<td><input type="text" name="searchBjobMsgScheId" value="${param.searchBjobMsgScheId}"></td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>