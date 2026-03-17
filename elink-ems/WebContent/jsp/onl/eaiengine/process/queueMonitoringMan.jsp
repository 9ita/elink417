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
var url      = '<c:url value="/onl/eaiengine/process/queueMonitoringMan.json" />';
var url_view = '<c:url value="/onl/eaiengine/process/queueMonitoringMan.view" />';
var url_excel = '<c:url value="/onl/eaiengine/process/queueMonitoringMan.excel" />';

var selectName = "searchEaiSevrInstncName";	// selectBox Name
function init( callback) {
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSevrInstncName]")).setNoValueInclude(true).setNoValue("", "전체").setData(json.instanceList).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchDepth]")).setNoValueInclude(true).setNoValue("", "전체").setData(json.ynTypeRows).rendering();
			
			$("select[name=searchEaiSevrInstncName]").val('${param.searchEaiSevrInstncName}');
			setSearchable(selectName);	// 콤보에 searchable 설정
			
			if (typeof callback === 'function') {
				callback(url);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}


function list(_page){
	var page = "${param.page}";
	if(_page == "1") page = "1";
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	
	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	start = start + $("input[name=searchStartHHMM]").val();
	
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	end = end + $("input[name=searchEndHHMM]").val();
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	
	$("input[name=searchStartHms]").val(start);
	$("input[name=searchStopHms]").val(end);
	postData["searchStartHms"] =start;
	postData["searchStopHms"] =end;
	
	$("#grid").setGridParam({ url:url, postData: postData ,page : page }).trigger("reloadGrid");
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
	
	 var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	
	 gridPostData["searchEaiSevrInstncName"] = '${param.searchEaiSevrInstncName}';
	 gridPostData["searchDepth"] = '${param.searchDepth}';
	 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['name',
				  '서버인스턴스명',
                  '등록일시',
                  '적재건수',
                  '최대 메세지 저장 건수',
                  '메세지 보내기내용',
                  '상태내용'
                  ],
		colModel:[
				{ name : 'QUENAME'      		, align:'left'    },
				{ name : 'EAISEVRINSTNCNAME' 	, align:'center'  ,width:60},
				{ name : 'QUEINFOREGDATE'   	, align:'center'  ,width:60 ,formatter: timeStampFormat },
				{ name : 'QUELOADCNT' 			, align:'center'  ,width:50},
				{ name : 'QUEMAXSAVECNT'      	, align:'right'   ,width:50},
				{ name : 'SENDALLOWED'      	, align:'center'  ,width:50},
				{ name : 'QUESTATE'				, align:'center'  ,width:50}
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
		loadComplete:function (d){
			
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},
		ondblClickRow: function(rowId) {
			
        },
        gridComplete : function(d) {
			var colModel = $(this).getGridParam("colModel");
			for (var i = 0; i < colModel.length; i++) {
				$(this).setColProp(colModel[i].name,{sortable : false});
			}

		},
        onCellSelect: function(rowId, index, contents, event){
        
       }
       
	});
	
	$("#btn_search").click(function(){
		list("1");
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			list();
		}
	});
	
	//검색조건 달력
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
	

	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'JMS 정보 모니터링');
		return false;
	});
	
	buttonControl();
	init(list);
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
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/>
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title">JMS 정보 모니터링</div>
				<form id = "ajaxForm">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;">name</th>
							<td colspan="5"><input type="text" name="searchName" value="${param.searchName}" style="width:100%"></td>
						</tr>
						<tr>
							<th style="width:180px;"><%= localeMessage.getString("jmsStatus.instName") %></th>
							<td>
								<div class="select-style">
									<select  name="searchEaiSevrInstncName" value="${param.searchEaiSevrInstncName}" style="width:180px"></select>
								</div>	
							</td>
							<th style="width:180px;"><%= localeMessage.getString("jmsStatus.depth") %></th>
							<td>
								<div class="select-style">
									<select  name="searchDepth" value="${param.searchDepth}" style="width:100%"></select>
								</div>	
							</td>
							<th style="width:180px;">등록일자</th>
							<td>
								<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:100px;"> 
								<input type="text" name="searchStartHHMM" value="" size="8" style="width:100px;">
								~<input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:100px;">
								<input type="text" name="searchEndHHMM" value="" size="8" style="width:100px;">
								<input type="hidden" name="searchStartHms" >
								<input type="hidden" name="searchStopHms" >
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

