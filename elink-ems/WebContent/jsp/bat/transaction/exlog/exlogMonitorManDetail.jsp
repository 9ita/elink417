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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">

	var url      = '<c:url value="/bat/transaction/exlog/exlogMonitorMan.json" />';
	var url_view = '<c:url value="/bat/transaction/exlog/exlogMonitorMan.view" />';
	
	function formatNumber(num) {
		return num.toString().replace(/(\d)(?=(\d{3})+(?!\d))/g, "$1,")
	}
	
	function formatterFunction(cellvalue, options, rowObject) {
		var filePath = cellvalue.split('/');
		if (filePath.length == 1) {
			filePath = cellvalue.split('\\'); 
		}
        return filePath[filePath.length-1]; 
	}
	
	function gridRendering() {
		$('#grid').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [  '이벤트ID',
						  '메시지ID',
				          '거래구분',
		                  '노드ID',
		                  '업무구분',
		                  '결과코드',
		                  '결과메시지',
		                  '송신파일명',
		                  '수신파일명',
		                  '송신파일크기',
		                  '수신파일크기',
		                  '거래일시'
			             ],
			colModel : [ 
						{ name : 'EVENTID'    , align:'center'  ,width:40 ,formatter:'string'},
						{ name : 'MSGID'      , align:'center'  ,width:40 },
						{ name : 'DIRECTION'  , align:'center'  ,width:40  ,
							  formatter: function (cellvalue) {
							                 if ( cellvalue == 'inBound' ) {
							                 	return '송신';
			                                 } else if ( cellvalue == 'outBound' ) {
							                 	return '수신';
			                                 } else {
			                                  	return '';
			                                 }
			                              }
						},
						{ name : 'NODEID'  		  , align:'center' ,width:40 },
		 				{ name : 'RECORDID'   	  , align:'center' ,width:40 },
		 				{ name : 'CONDITION'   	  , align:'center' ,width:40 },
		 				{ name : 'RESULTMSG'   	  , align:'center' ,width:100 },
						{ name : 'SRCFILE' 	  	  , align:'left'   ,width:150, formatter : formatterFunction },
						{ name : 'TARGETFILE' 	  , align:'left'   ,width:150, formatter : formatterFunction },
						{ name : 'BYTESSENT' 	  , align:'right'  ,width:40 ,formatter:'integer'},
						{ name : 'BYTESWRITTEN'   , align:'right'  ,width:40 ,formatter:'integer'},
						{ name : 'DATETIME'   	  , align:'center' ,width:80 }
			             ],
			jsonReader : {
				root : "list",
				repeatitems : false
			},
			ondblClickRow: function(rowId) {
				var rowData = $(this).getRowData(rowId); 
	            var eventId = rowData['EVENTID'];
	            var dateTime = rowData['DATETIME'];
	            var url2 = url_view;
	            url2 = url2 + '?cmd=DETAIL';
	            url2 = url2 + '&page='+'${param.page}';
	            url2 = url2 + '&returnUrl='+getReturnUrl();
	            url2 = url2 + '&menuId='+'${param.menuId}';
				//검색값
	            url2 = url2 + '&'+getSearchUrl();
				url2 = url2 + '&'+getSearchUrlForReturn();
	            //key값
	            url2 = url2 + '&eventId='+eventId;
	            url2 = url2 + '&dateTime='+dateTime;

	            goNav(url2);
			},
			height : 300,
			autowidth : true,
			viewrecords : true
		});
		resizeJqGridWidth('grid', 'content_middle', '1000');
	}
	
	function init(key1,key2,callback) {
		if (typeof callback === 'function') {
			callback(key1,key2);
		}
	}

	function detail(key1,key2) {

		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				eventId  : key1,
				dateTime : key2
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;
				debugger;
				$("input,select").each(function(){
					var name = $(this).attr('name');
					if ( name != null ) {
						$(this).val(detail[name.toUpperCase()]);
						if ( name == "bytesSent" || name == "bytesWritten" )
							$(this).val(formatNumber(detail[name.toUpperCase()]));
					}
				});

				$("#grid")[0].addJSONData(data);
			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	
	$(document).ready(function() {
		
		var returnUrl = getReturnUrlForReturn();
		var key1 = "${param.eventId}";
		var key2 = "${param.dateTime}";

		$("input").each(function(){
			$(this).attr("readonly",true);
		});
		$("select").each(function(){
			$(this).attr("disabled",true);
			$(this).css({'background-color' : '#ffffff'});
		});
		
		gridRendering();

		init(key1,key2,detail);

		$("#btn_previous").click(function() {
			goNav(returnUrl);  //LIST로 이동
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
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title">NDM거래 모니터링 상세</div>
						
				<form id="ajaxForm">
					<table id="detail" class="table_row"  cellspacing="0"  >
						<tr>
							<th>이벤트ID</th><td><input type="text" name="eventId"/> </td>
							<th>메시지ID</th><td><input type="text" name="msgId"/> </td>
						</tr>
						<tr>
							<th>노드ID</th><td><input type="text" name="nodeId"/> </td>
							<th>거래구분</th>
							<td>
								<div class="select-style">
									<select name="direction" value="${param.direction}">
										<option value="inBound">송신</option>
										<option value="outBound">수신</option>
									</select>
								</div>
							</td>
						</tr>
						<tr>
							<th>거래처리명</th><td><input type="text" name="procName"/> </td>
							<th>거래처리번호</th><td><input type="text" name="procNumber"/> </td>
						</tr>
						<tr>
							<th>송신노드</th><td><input type="text" name="sndNode"/> </td>
							<th>수신노드</th><td><input type="text" name="rcvNode"/> </td>
						</tr>
						<tr>
							<th>승인노드</th><td><input type="text" name="submitNode"/> </td>
							<th>승인ID</th><td><input type="text" name="submiter"/> </td>
						</tr>
						<tr>
							<th>결과코드</th><td><input type="text" name="condition"/> </td>
							<th>결과메시지</th><td><input type="text" name="resultmsg"/> </td>
						</tr>
						<tr>
							<th>송신파일</th><td colspan="3"><input type="text" name="srcFile"/> </td>
						</tr>
						<tr>
							<th>수신파일</th><td colspan="3"><input type="text" name="targetFile"/> </td>
						</tr>
						<tr>
							<th>송신파일크기</th><td><input type="text" name="bytesSent"/> </td>
							<th>수신파일크기</th><td><input type="text" name="bytesWritten"/> </td>
						</tr>
						<tr>
							<th>거래시작일시</th><td><input type="text" name="startTime"/> </td>
							<th>거래종료일시</th><td><input type="text" name="stopTime"/> </td>
						</tr>												
					</table>
					</form>
					<!-- grid -->
					<table id="grid" ></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>