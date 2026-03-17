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
var url      = '<c:url value="/common/acl/iocm/iocmProcMan.json" />';
var url_view = '<c:url value="/common/acl/iocm/iocmProcMan.view" />';
var url_excel ='<c:url value="/common/acl/iocm/iocmProcMan.excel" />';
function init(){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'}, 
		success:function(json){
			new makeOptions("CODE","CODENAME").setObj($("select[name=searchChmnErrCd]")).setNoValueInclude(true)
				.setNoValue("", "<%= localeMessage.getString("combo.all")%>").setData(json.chmnErrcdRows).setFormat(codeName3OptionFormat).rendering();
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function dateFormater(cellvalue, options, rowObject){
	if (cellvalue==null|| cellvalue==undefined) return "";
	if (cellvalue.trim().length <8) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"-";
	display=display+cellvalue.substr(4,2)+"-";
	display=display+cellvalue.substr(6,2)+" ";
	display+= cellvalue.substr(8,2)+":";
	display+= cellvalue.substr(10,2)+".";
	display+= cellvalue.substr(12,2);
	return display;
}	
$(document).ready(function() {
	init();
	var day = new Date();
	$("input[name=searchStart],input[name=searchEnd]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$("input[name=searchStart],input[name=searchEnd]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$("input[name=searchStart]").val(getToday());
			$("input[name=searchEnd]").val(getToday());
		}
	});
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:[
					'<%= localeMessage.getString("iocmProc.apCode")%>',
					'<%= localeMessage.getString("iocmProc.cmPkgNo")%>',
					'<%= localeMessage.getString("iocmProc.cmKind")%>',
					'<%= localeMessage.getString("iocmProc.cmDate")%>',
					'<%= localeMessage.getString("iocmProc.applyYn")%>',
					'<%= localeMessage.getString("iocmProc.errDesc")%>'
                  ],
		colModel:[
				{ name : 'EAIBZWKDSTCD'   	, align:'center'	,sortable:false  },
				{ name : 'MODFIMGTPCKAGNO' 	, align:'center'  	},
				{ name : 'CHMNKNDDSTCD' 		, align:'center'  },
				{ name : 'CMDATE' 			, align:'center'  	,formatter: dateFormater},
				{ name : 'EAIAPLYYN' 		, align:'center'  },
				{ name : 'CHMNERRCD'  	, align:'center'  }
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
			var rowData = $(this).getRowData(rowId); 
            var eaiBzwkDstCd = rowData['EAIBZWKDSTCD'];
            var pkgNumber = rowData['MODFIMGTPCKAGNO'];
            
            var url2 = url_view;
            url2 += '?cmd=CM LIST POPUP';
           
            var args = new Object();
        	args['eaiBzwkDstCd'] = $.trim(eaiBzwkDstCd);
        	args['pkgNumber'] = $.trim(pkgNumber);
        	showModal(url2,args,600,500, function(arg){
        		var args = null;
        	    if(arg == null || arg == undefined ) {
        	    	//chrome
        	        args = this.dialogArguments;
        	        args.returnValue = this.returnValue;
        	    } else {
        	    	//ie
        	        args = arg;
        	    }
        	    if( !args || !args.returnValue ) return;
        	});
        },loadError: function (jqXHR, textStatus, errorThrown) {
        		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}
    	}		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var startDate = $("input[name=searchStart]").val().replace(/-/gi,"");
		var endDate = $("input[name=searchEnd]").val().replace(/-/gi,"");
		if(startDate>endDate){
			alert("<%= localeMessage.getString("iocmProc.alert")%>");
			return;
		}
		$("input[name=searchStartYYYYMMDD]").val(startDate);
		$("input[name=searchEndYYYYMMDD]").val(endDate);
		
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1"  }).trigger("reloadGrid");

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
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("iocmProc.title")%>');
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
				<div class="title">IO CM 처리현황 조회</span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:180px;">어플리케이션 코드</th>
								<td><input type="text" name="searchAppCode" value="${param.searchAppCode}"></td>
								<th style="width:180px;">CM 패키지 번호</th>
								<td><input type="text" name="searchCmPkgNo" value="${param.searchCmPkgNo}"></td>
							</tr>
							<tr>
								<th style="width:180px;">CM 종류</th>
								<td >
									<div class="select-style">
										<select name="searchChmnErrCd" value="${param.searchChmnErrCd}"></select>
									</div>
								</td>
								<th style="width:180px;">CM 적용일자</th>
								<td>
									<input type="text" name="searchStart" id="startDatepicker" value="" readonly="readonly" size="10" style="width:100px;"> 
									~<input type="text" name="searchEnd" id="endDatepicker" value="" size="10" readonly="readonly" style="width:100px;">
									<input type="hidden" name="searchStartYYYYMMDD" value="20200202">
									<input type="hidden" name="searchEndYYYYMMDD" value="20200202">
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

