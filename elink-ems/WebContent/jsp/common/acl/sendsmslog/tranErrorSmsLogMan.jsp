<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
	
	int errCount = 0;
	if(request.getAttribute("errCount") != null ){
		errCount = Integer.parseInt((String)request.getAttribute("errCount"));
	}

%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/common/acl/sendsmslog/tranErrorSmsLogMan.json" />';
var url_view = '<c:url value="/common/acl/sendsmslog/tranErrorSmsLogMan.view" />';
var url_excel ='<c:url value="/common/acl/sendsmslog/tranErrorSmsLogMan.excel" />';

function dateFormater(cellvalue, options, rowObject){
	if (cellvalue==null|| cellvalue==undefined) return "";
	if (cellvalue.trim().length < 8) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"-";
	display=display+cellvalue.substr(4,2)+"-";
	display=display+cellvalue.substr(6,2)+"";
	console.log(display);
	return display;
}	

function detail(_page){
	var page = "${param.page}";
	if(_page == "1") page = "1";
	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	start = start + $("input[name=searchStartHHMM]").val();
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	end = end + $("input[name=searchEndHHMM]").val();
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	
	$("input[name=searchStartDate]").val(start);
	$("input[name=searchEndDate]").val(end);
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$("#grid").setGridParam({ postData: postData ,page : page }).trigger("reloadGrid");
}

$(document).ready(function() {
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});
	
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val(getToday());
		}
	});
	$("input[name=searchStartHHMM]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val("000000");
		}
	});
	$("input[name=searchEndHHMM]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val("235959");
		}
	});
	
	detail();
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:[
					'문자발송일시',
					'장애발생일',
					'서버구분코드',
					'발송메시지내용'
                  ],
		colModel:[
				{ name : 'SENDMSGYMD'   ,width:"20", align:'center'	,sortable:false ,formatter: timeStampFormat },
				{ name : 'ERRORLOGYMD' 	,width:"20", align:'center' ,formatter: dateFormater},
				{ name : 'EAISEVRDSTCD' ,width:"20", align:'center'},
				{ name : 'SENDMSG' 		,align:'left'  }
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
		rowList : eval('[${rmsDefaultRowList}]'),
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},		
		ondblClickRow: function(rowId) {
			
        },loadError: function (jqXHR, textStatus, errorThrown) {
        		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}
    	}		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		detail();

	});

	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'거래오류건수 문자발송로그');
		return false;
	});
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
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/>
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	
				</div>
				<div class="title">거래오류건수 문자발송로그</span></div>
				&nbsp;<span style="color:black;"> ※ 3분동안 <%=errCount%>건 이상일 경우 집계 문자 발송&nbsp;&nbsp; <b>[에러건수등록필수  > 모니터링 프라퍼티 : sms_error_count]</b></span>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:180px;">문자발송 일자</th>
								<td>
								<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
								<input type="text" name="searchStartHHMM" value="" size="8" style="width:80px; border:1px solid #ebebec;">
								~ 
								<input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:80px; border:1px solid #ebebec;">
								<input type="text" name="searchEndHHMM" value="" size="8" style="width:80px; border:1px solid #ebebec;">
								<input type="hidden" name="searchStartDate" value="" style="width:0px;">
								<input type="hidden" name="searchEndDate" value="" style="width:0px;">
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

