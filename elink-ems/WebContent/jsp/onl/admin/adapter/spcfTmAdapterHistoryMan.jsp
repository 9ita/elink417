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
var url      ='<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.json" />';
var url_view ='<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.view" />';
var url_excel='<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.excel" />';
function init(callback){
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrMngDstCd]")).setData(json.adptrTypeRows).setNoValueInclude(true).setFormat(codeName3OptionFormat).rendering();
				//$("select[name=eaiBzwkDstcd]").searchable();
				putSelectFromParam();
				setSearchable('searchEaibzwkdstcd');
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
	
}

function dateFormater(cellvalue, options, rowObject){ //20190513134307
	if (cellvalue==null|| cellvalue==undefined) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"년 ";
	display=display+cellvalue.substr(4,2)+"월 ";
	display=display+cellvalue.substr(6,2)+"일 ";
	display=display+cellvalue.substr(8,2)+":";
	display=display+cellvalue.substr(10,2)+":";
	display=display+cellvalue.substr(12,2);
	return display;
}	


function list(_page)
{   
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	
	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	start = start + $("input[name=searchStartHHMM]").val();
	
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	end = end + $("input[name=searchEndHHMM]").val();
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	
	$("input[name=searchAdptrStartHms]").val(start);
	$("input[name=searchAdptrStopHms]").val(end);
	postData["searchAdptrStartHms"] =start;
	postData["searchAdptrStopHms"] =end;
	
	$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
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
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		postData : gridPostData,
		colNames:['<%=localeMessage.getString("spcfAdtrHistory.adptrbzwkgroupname") %>',
				  '<%=localeMessage.getString("spcfAdtrHistory.adptreventhms") %>',
				  '<%=localeMessage.getString("spcfAdtrHistory.adptreventhms") %>',
                  '<%=localeMessage.getString("spcfAdtrHistory.adptrmngdstcd") %>',
                  '<%=localeMessage.getString("spcfAdtrHistory.adptrstartstop") %>',
                  '<%=localeMessage.getString("spcfAdtrHistory.adptrevtstatus") %>',
                  '<%=localeMessage.getString("spcfAdtrHistory.lastamnuserid") %>'
                  ],
		colModel:[
				{ name : 'ADPTRBZWKGROUPNAME'  , align:'left'   },
				{ name : 'ADPTREVENTHMS_VIEW'  , align:'center'  ,width:100,formatter: dateFormater},
				{ name : 'ADPTREVENTHMS' 	   , hidden:true},
				{ name : 'ADPTRMNGDSTCD'       , align:'center'  ,width:50},
				{ name : 'ADPTRSTARTSTOP'      , align:'center'  ,width:50},
				{ name : 'ADPTREVTSTATUS'      , align:'center'  ,width:50},
				{ name : 'LASTAMNUSERID'       , align:'center'  ,width:50}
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
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    '에러:  세션이 종료되었습니다. ');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	},
		gridComplete : function(d) {
			var colModel = $(this).getGridParam("colModel");
			for (var i = 0; i < colModel.length; i++) {
				$(this).setColProp(colModel[i].name,{sortable : false});
			}
		},
		ondblClickRow: function(rowId) {
			 var rowData = $(this).getRowData(rowId); 
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
        	url2 += '&sortName='+$("#grid").getGridParam("sortname");
        	url2 += '&sortOrder='+$("#grid").getGridParam("sortorder");            
			//검색값
            url2 += '&'+getSearchUrl();
            
            //key값
            url2 += '&adptrBzwkGroupName='+rowData['ADPTRBZWKGROUPNAME'];
            url2 += '&adptrEventHms='+rowData['ADPTREVENTHMS'];
            goNav(url2);  
        },
        onCellSelect: function(rowId, index, contents, event){
        
       }
       
	});
	

	$("#btn_search").click(function(){
		$('#gridDetail').jqGrid('clearGridData');
		list("1");
	});
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("spcfAdtrHistory.title")%>');
		return false;
	});
	$("#btn_new").click(function(){
		var url2 = '<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.view"/>';
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
        url2 += '&sortName='+$("#grid").getGridParam("sortname");
        url2 += '&sortOrder='+$("#grid").getGridParam("sortorder");
		//검색값
        url2 += '&'+getSearchUrl();
		
        goNav(url2);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
		
	$("input[name=searchStartYYYYMMDD]").keyup(function(e){
		$("input[name=searchEndYYYYMMDD]").val($(this).val());
	})
	
	
	//검색조건 달력
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
	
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
					<button type="button" class="cssbtn" id="btn_excel" level="R" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="R"/> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
				</div>
				<div class="title"><%=localeMessage.getString("spcfAdtrHistory.title") %></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistory.searchAdprGrp") %></th>
								<td colspan="3">
									<input type="text" name="searchAdptrBzwkGroupName" value="${param.searchAdptrBzwkGroupName}">
								</td>
							</tr>
						
							<tr>
								<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistory.searchevtTime") %></th>
								<td colspan="3">
									<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:100px;"> 
									<input type="text" name="searchStartHHMM" value="" size="8" style="width:100px;">
									~<input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:100px;">
									<input type="text" name="searchEndHHMM" value="" size="8" style="width:100px;">
									<input type="hidden" name="searchAdptrStartHms" >
									<input type="hidden" name="searchAdptrStopHms" >
								</td> 
							</tr>
							<tr>
								<th style="width:80px;"><%=localeMessage.getString("spcfAdtrHistory.searchmngCd") %></th>
								<td colspan="3"><div style="position: relative; width: 100%;">
											<select name="searchAdptrMngDstCd" value="${param.searchAdptrMngDstCd} }">
											</select>
									</div></td>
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

