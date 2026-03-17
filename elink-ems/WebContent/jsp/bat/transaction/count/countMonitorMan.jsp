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

	var url      = '<c:url value="/bat/transaction/count/countMonitorMan.json" />';

	function init( callback ) {
		$("input[name=searchStartDate],input[name=searchEndDate]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
		if ("${param.searchStartYYYYMMDD}" == null || "${param.searchStartYYYYMMDD}" == '') {
			//$("input[name*=Cnt]").inputmask('decimal',{groupSeparator:',',digits:0,autoGroup:true,prefix:'',rightAlign:false,autoUnmask:true,removeMaskOnSubmit:true});
			$("input[name=searchStartDate]").val(getToday());
			$("input[name=searchEndDate]").val(getToday());
		} else {
			$("input[name=searchStartDate]").val("${param.searchStartYYYYMMDD}");
			$("input[name=searchEndDate]").val("${param.searchEndYYYYMMDD}");
		}
		detail();
	}

	function showDetail(searchErrorVal,searchSndRcvKind) {
		var url2 = '<c:url value="/bat/transaction/message/messageMonitorMan.view" />' + "?cmd=LIST";
		var startDate = $("input[name=searchStartDate]").val();
		var endDate = $("input[name=searchEndDate]").val();
		url2 = url2 + '&page='+'${param.page}';
    	url2 = url2 + '&returnUrl='+getReturnUrl();
    	url2 = url2 + '&menuId='+'${param.menuId}';
		//key값
    	url2 = url2 + '&searchStartYYYYMMDD='+startDate;
    	url2 = url2 + '&searchEndYYYYMMDD='+endDate;
    	url2 = url2 + '&searchErrorVal='+searchErrorVal;
    	url2 = url2 + '&searchSndRcvKind='+searchSndRcvKind;
    	url2 = url2 + '&parentReturnUrl='+getReturnUrl();
		url2 = url2 + '&'+getSearchUrlForReturn();
		goNav(url2);
	}
	
	function detail(){
		
		var startDate = $("input[name=searchStartDate]").val().replace(/-/gi,"");
		var endDate = $("input[name=searchEndDate]").val().replace(/-/gi,"");
		
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'LIST',
				searchStartDate : startDate,
				searchEndDate : endDate
			},
			success : function(json) {
				
				let allCount = json.allCountMap;
				let ffCount = json.ffCountMap;
				let ddCount = json.ddCountMap;
				let dfCount = json.dfCountMap;
				let fdCount = json.fdCountMap;
				
				$("input[name=all_sndStatusCnt0]").val(allCount.sendAll);
				$("input[name=all_rcvStatusCnt0]").val(allCount.recvAll);
				$("input[name=all_sndStatusCnt1]").val(allCount.sendClear);
				$("input[name=all_rcvStatusCnt1]").val(allCount.recvClear);
				$("input[name=all_sndStatusCnt2]").val(allCount.sendFail);
				$("input[name=all_rcvStatusCnt2]").val(allCount.recvFail);
				$("input[name=all_sndStatusCnt3]").val(allCount.sendStanding);
				$("input[name=all_rcvStatusCnt3]").val(allCount.recvStanding);
				
				$("input[name=ff_sndStatusCnt0]").val(ffCount.sendAll);
				$("input[name=ff_rcvStatusCnt0]").val(ffCount.recvAll);
				$("input[name=ff_sndStatusCnt1]").val(ffCount.sendClear);
				$("input[name=ff_rcvStatusCnt1]").val(ffCount.recvClear);
				$("input[name=ff_sndStatusCnt2]").val(ffCount.sendFail);
				$("input[name=ff_rcvStatusCnt2]").val(ffCount.recvFail);
				$("input[name=ff_sndStatusCnt3]").val(ffCount.sendStanding);
				$("input[name=ff_rcvStatusCnt3]").val(ffCount.recvStanding);
				
				$("input[name=dd_sndStatusCnt0]").val(ddCount.sendAll);
				$("input[name=dd_rcvStatusCnt0]").val(ddCount.recvAll);
				$("input[name=dd_sndStatusCnt1]").val(ddCount.sendClear);
				$("input[name=dd_rcvStatusCnt1]").val(ddCount.recvClear);
				$("input[name=dd_sndStatusCnt2]").val(ddCount.sendFail);
				$("input[name=dd_rcvStatusCnt2]").val(ddCount.recvFail);
				$("input[name=dd_sndStatusCnt3]").val(ddCount.sendStanding);
				$("input[name=dd_rcvStatusCnt3]").val(ddCount.recvStanding);
				
				$("input[name=fd_sndStatusCnt0]").val(fdCount.sendAll);
				$("input[name=fd_rcvStatusCnt0]").val(fdCount.recvAll);
				$("input[name=fd_sndStatusCnt1]").val(fdCount.sendClear);
				$("input[name=fd_rcvStatusCnt1]").val(fdCount.recvClear);
				$("input[name=fd_sndStatusCnt2]").val(fdCount.sendFail);
				$("input[name=fd_rcvStatusCnt2]").val(fdCount.recvFail);
				$("input[name=fd_sndStatusCnt3]").val(fdCount.sendStanding);
				$("input[name=fd_rcvStatusCnt3]").val(fdCount.recvStanding);
				
				$("input[name=df_sndStatusCnt0]").val(dfCount.sendAll);
				$("input[name=df_rcvStatusCnt0]").val(dfCount.recvAll);
				$("input[name=df_sndStatusCnt1]").val(dfCount.sendClear);
				$("input[name=df_rcvStatusCnt1]").val(dfCount.recvClear);
				$("input[name=df_sndStatusCnt2]").val(dfCount.sendFail);
				$("input[name=df_rcvStatusCnt2]").val(dfCount.recvFail);
				$("input[name=df_sndStatusCnt3]").val(dfCount.sendStanding);
				$("input[name=df_rcvStatusCnt3]").val(dfCount.recvStanding);
				
			},
			error : function(jqXHR, textStatus, errorThrown, e) {
				if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	} else {
		    		alert(e.responseText);
		    	}
			}
		});
		
	}

$(document).ready(function() {	

	init( detail);

	$("#btn_search").click(function(){
		detail();
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	$("input[name=sndStatusCnt0]").click(function() {
		showDetail('','');
	})
	$("input[name=rcvStatusCnt0]").click(function() {
		showDetail('','');
	})

	$("input[name=sndStatusCnt1]").click(function() {
		showDetail('C','1');
	})
	$("input[name=rcvStatusCnt1]").click(function() {
		showDetail('C','2');
	})
	
	$("input[name=sndStatusCnt2]").click(function() {
		showDetail('1','1');
	})
	$("input[name=rcvStatusCnt2]").click(function() {
		showDetail('1','2');
	})

	$("input[name=sndStatusCnt3]").click(function() {
		showDetail('N','1');
	})
	$("input[name=rcvStatusCnt3]").click(function() {
		showDetail('N','2');
	})
	
	buttonControl();
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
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
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
										
				</div>
				<div class="title">송수신 현황</div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("search.period")%></th>
							<td>
								<input type="text" name="searchStartDate" id="startDatepicker" maxlength="10" size="10" style="width:150px;"> ~
								<input type="text" name="searchEndDate" id="endDatepicker" maxlength="10" size="10" style="width:150px;">
							</td>
						</tr>
					</tbody>
				</table>
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="8" class="center">총 계</th>
						</tr>
						<tr>
							<th colspan="2" class="center">전 체</th>
							<th colspan="2" class="center">정 상</th>
							<th colspan="2" class="center">오 류</th>
							<th colspan="2" class="center">대 기</th>
						</tr>
						<tr>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
						</tr>
						<tr>
							<td><input type="number" name="all_sndStatusCnt0" readonly/></td>
							<td><input type="number" name="all_rcvStatusCnt0" readonly/></td>
							<td><input type="number" name="all_sndStatusCnt1" readonly/></td>
							<td><input type="number" name="all_rcvStatusCnt1" readonly/></td>
							<td><input type="number" name="all_sndStatusCnt2" readonly/></td>
							<td><input type="number" name="all_rcvStatusCnt2" readonly/></td>
							<td><input type="number" name="all_sndStatusCnt3" readonly/></td>
							<td><input type="number" name="all_rcvStatusCnt3" readonly/></td>
						</tr>
					</table>
					
					<br>
					<br>
					
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="8" class="center">File to File</th>
						</tr>
						<tr>
							<th colspan="2" class="center">전 체</th>
							<th colspan="2" class="center">정 상</th>
							<th colspan="2" class="center">오 류</th>
							<th colspan="2" class="center">대 기</th>
						</tr>
						<tr>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
						</tr>
						<tr>
							<td><input type="number" name="ff_sndStatusCnt0" readonly/></td>
							<td><input type="number" name="ff_rcvStatusCnt0" readonly/></td>
							<td><input type="number" name="ff_sndStatusCnt1" readonly/></td>
							<td><input type="number" name="ff_rcvStatusCnt1" readonly/></td>
							<td><input type="number" name="ff_sndStatusCnt2" readonly/></td>
							<td><input type="number" name="ff_rcvStatusCnt2" readonly/></td>
							<td><input type="number" name="ff_sndStatusCnt3" readonly/></td>
							<td><input type="number" name="ff_rcvStatusCnt3" readonly/></td>
						</tr>
					</table>
					
					<br>
					<br>
						
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="8" class="center">DB to DB</th>
						</tr>
						<tr>
							<th colspan="2" class="center">전 체</th>
							<th colspan="2" class="center">정 상</th>
							<th colspan="2" class="center">오 류</th>
							<th colspan="2" class="center">대 기</th>
						</tr>
						<tr>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
						</tr>
						<tr>
							<td><input type="number" name="dd_sndStatusCnt0" readonly/></td>
							<td><input type="number" name="dd_rcvStatusCnt0" readonly/></td>
							<td><input type="number" name="dd_sndStatusCnt1" readonly/></td>
							<td><input type="number" name="dd_rcvStatusCnt1" readonly/></td>
							<td><input type="number" name="dd_sndStatusCnt2" readonly/></td>
							<td><input type="number" name="dd_rcvStatusCnt2" readonly/></td>
							<td><input type="number" name="dd_sndStatusCnt3" readonly/></td>
							<td><input type="number" name="dd_rcvStatusCnt3" readonly/></td>
						</tr>
					</table>
					
					<br>
					<br>
					
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="8" class="center">File to DB</th>
						</tr>
						<tr>
							<th colspan="2" class="center">전 체</th>
							<th colspan="2" class="center">정 상</th>
							<th colspan="2" class="center">오 류</th>
							<th colspan="2" class="center">대 기</th>
						</tr>
						<tr>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
						</tr>
						<tr>
							<td><input type="number" name="fd_sndStatusCnt0" readonly/></td>
							<td><input type="number" name="fd_rcvStatusCnt0" readonly/></td>
							<td><input type="number" name="fd_sndStatusCnt1" readonly/></td>
							<td><input type="number" name="fd_rcvStatusCnt1" readonly/></td>
							<td><input type="number" name="fd_sndStatusCnt2" readonly/></td>
							<td><input type="number" name="fd_rcvStatusCnt2" readonly/></td>
							<td><input type="number" name="fd_sndStatusCnt3" readonly/></td>
							<td><input type="number" name="fd_rcvStatusCnt3" readonly/></td>
						</tr>
					</table>
					
					<br>
					<br>
					
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="8" class="center">DB to File</th>
						</tr>
						<tr>
							<th colspan="2" class="center">전 체</th>
							<th colspan="2" class="center">정 상</th>
							<th colspan="2" class="center">오 류</th>
							<th colspan="2" class="center">대 기</th>
						</tr>
						<tr>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popSend")%></th>
							<th class="center"><%=localeMessage.getString("batInterfaceMan.popRevc")%></th>
						</tr>
						<tr>
							<td><input type="number" name="df_sndStatusCnt0" readonly/></td>
							<td><input type="number" name="df_rcvStatusCnt0" readonly/></td>
							<td><input type="number" name="df_sndStatusCnt1" readonly/></td>
							<td><input type="number" name="df_rcvStatusCnt1" readonly/></td>
							<td><input type="number" name="df_sndStatusCnt2" readonly/></td>
							<td><input type="number" name="df_rcvStatusCnt2" readonly/></td>
							<td><input type="number" name="df_sndStatusCnt3" readonly/></td>
							<td><input type="number" name="df_rcvStatusCnt3" readonly/></td>
						</tr>
					</table>
					
				</form>
								
				<!-- <table id="grid" ></table>
				<div id="pager"></div>				 -->
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>