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

	var url      = '<c:url value="/bat/transaction/exlog/exlogMonitorMan.json" />';
	var url_view = '<c:url value="/bat/transaction/exlog/exlogMonitorMan.view" />';
	
	function formatterFunction(cellvalue, options, rowObject) {
		var filePath = cellvalue.split('/');
		if (filePath.length == 1) {
			filePath = cellvalue.split('\\'); 
		}
        return filePath[filePath.length-1]; 
	}
	
	function init( callback ) {
  		$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
 		$("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});
	
		var searchStartYYYYMMDD = "${param.searchStartYYYYMMDD}";
	    var searchEndYYYYMMDD   = "${param.searchEndYYYYMMDD}";
	    var searchStartHHMM     = "${param.searchStartHHMM}";
	    var searchEndHHMM       = "${param.searchEndHHMM}";
	    
	    if ( searchStartYYYYMMDD == null || searchStartYYYYMMDD == ''){
	    	$("input[name=searchStartYYYYMMDD]").val(getToday());
	    } else {
	    	$("input[name=searchStartYYYYMMDD]").val(searchStartYYYYMMDD);
	    }
	    
	    if ( searchEndYYYYMMDD == null || searchEndYYYYMMDD == ''){
	    	$("input[name=searchEndYYYYMMDD]").val(getToday());
	    } else {
	    	$("input[name=searchEndYYYYMMDD]").val(searchEndYYYYMMDD);
	    }
	    
	    if ( searchStartHHMM == null || searchStartHHMM == ''){
	    	$("input[name=searchStartHHMM]").val('000000');
	    } else {
	    	$("input[name=searchStartHHMM]").val(searchStartHHMM);
	    }
	    
	    if ( searchEndHHMM == null || searchEndHHMM == ''){
	    	$("input[name=searchEndHHMM]").val('235959');
	    } else {
	    	$("input[name=searchEndHHMM]").val(searchEndHHMM);
	    }
		
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{
				  cmd: 'LIST', 
				  searchStartTime : $("input[name=searchStartYYYYMMDD]").val()+$("input[name=searchStartHHMM]").val(), 
				  searchEndTime : $("input[name=searchEndYYYYMMDD]").val()+$("input[name=searchEndHHMM]").val(),
				  page : Number('${param.page}'),
				  rows : '${rmsDefaultRowNum}'
			},
			success:function(json){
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
	    
		// setting return parameters
		$.each(getSearchUrlForReturnArray(), function(key,params) {
			$("#ajaxForm input, #ajaxForm select").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				var key = params.split('=')[0];
				var value = params.split('=')[1];

				if ( name == key ) {
					if (tag == 'select') {
						$(tag+"[name="+name+"]").val(value).attr("selected","selected");
					} else if (tag == 'input' ) {
						$(tag+"[name="+name+"]").val(value);
					}
				}
			});
		});	
		
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val();
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val();
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);

 		var postData = getSearchForJqgrid("cmd","LIST");
		$("#grid").setGridParam({ url: url, postData: postData }).trigger("reloadGrid");
		
	}	
	
$(document).ready(function() {	

	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:[
				  '이벤트ID',
                  '거래처리명',
                  '거래처리번호',
                  '송신노드명',
                  '수신노드명',
                  '결과코드',
                  '결과메시지',
                  '송신파일명',
                  '수신파일명',
                  '거래일시'
                  ],
		colModel:[
				{ name : 'EVENTID'  		, align:'center' ,width:50 },
				{ name : 'PROCNAME'  		, align:'left'   ,width:70 },
				{ name : 'PROCNUMBER' 	    , align:'center' ,width:50 },
				{ name : 'SNDNODE' 		  	, align:'left'   ,width:60 },
				{ name : 'RCVNODE' 		  	, align:'left'   ,width:60 },
				{ name : 'COND_CODE'  		, align:'center' 	 ,width:40  ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == '0' ) {
					                 	return '정상';
	                                 } else {
	                                  	return '비정상';
	                                 }
	                              }
				},				
				{ name : 'MSG_SHORT_TXT' 	, align:'left'   ,width:100 },
				{ name : 'SRCFILE' 	  		, align:'left'   ,width:150, formatter : formatterFunction },
				{ name : 'TARGETFILE' 		, align:'left'   ,width:150, formatter : formatterFunction },
				{ name : 'DATETIME'     	, align:'center' ,width:70 }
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
		gridview: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var eventId = rowData['EVENTID'];
            var dateTime = rowData['DATETIME'];
            var url2 = url_view;
            url2 = url2 + '?cmd=DETAIL';
            url2 = url2 + '&page='+$(this).getGridParam("page");
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
			//검색값
    		url2 = url2 + '&'+getSearchUrl();			
            url2 = url2 + '&parentReturnUrl='+getReturnUrl();
            //key값
            url2 = url2 + '&eventId='+eventId;
            url2 = url2 + '&dateTime='+dateTime;

            goNav(url2);
        },
	    loadComplete:function (d){
	    	
	    	//에러 행 색상 표시
	    	var rows = $(this).getDataIDs();
	    	for( var i= 0; i < rows.length; i++){
	    		var val = $("#grid").getCell(rows[i],'COND_CODE');
	    		if(val != "정상"){
	    			$("#"+rows[i]).find("td").css("background-color","#FFCC99");
	    		}
	    	}
	    },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}	
    	}
	});
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val();
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val();
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
		
 	    if (start > end) {
	    	alert("조회기간 종료일시는 시작일시보다 커야합니다.");
	    	return;
	    }
		
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});

	init(detail);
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
			<div class="content_middle" id="content_middle">
				<div class="search_wrap">
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title">NDM거래 모니터링</div>
				<form id="ajaxForm">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:80px;">거래처리명</th>
								<td style="width:100px;"><input type="text" name="searchProcName" value="${param.searchProcName}"></td>
								<th style="width:80px;">거래처리번호</th>
								<td style="width:100px;"><input type="text" name="searchProcNumber" value="${param.searchProcNumber}"></td>
								<th style="width:80px;">송신노드</th>
								<td style="width:100px;"><input type="text" name="searchSndNode" value="${param.searchSndNode}"></td>
								<th style="width:80px;">수신노드</th>
								<td style="width:100px;"><input type="text" name="searchRcvNode" value="${param.searchRcvNode}"></td>
							</tr>
							<tr>
								<th style="width:80px;">송신파일</th>
								<td style="width:100px;"><input type="text" name="searchSndFile" value="${param.searchSndFile}"></td>
								<th style="width:80px;">수신파일</th>
								<td style="width:100px;"><input type="text" name="searchRcvFile" value="${param.searchRcvFile}"></td>
								<th style="width:80px;">결과코드</th>
								<td style="width:100px;">
									<div class="select-style">
										<select type="text" name="searchCondCode" value="${param.searchCondCode}">
											<option value=""><%=localeMessage.getString("combo.all")%></option>
											<option value="0">정상</option>
											<option value="1">비정상</option>
										</select>
									</div>
								</td>
								<th style="width:80px;"><%=localeMessage.getString("search.period")%></th>
								<td style="width:220px;">
									<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" maxlength="10" value="${param.searchStartYYYYMMDD}" size="10" style="width:80px;">
									<input type="text" name="searchStartHHMM" maxlength="8" value="${param.searchStartHHMM}" size="8" style="width:80px;"> ~
									<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" maxlength="10" value="${param.searchEndYYYYMMDD}" size="10" style="width:80px;">
									<input type="text" name="searchEndHHMM" maxlength="8" value="${param.searchEndHHMM}" size="8" style="width:80px;">
									<input type="hidden" name="searchStartTime" value="${param.searchStartTime}" style="width:100px;">
									<input type="hidden" name="searchEndTime" value="${param.searchEndTime}" style="width:100px;">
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