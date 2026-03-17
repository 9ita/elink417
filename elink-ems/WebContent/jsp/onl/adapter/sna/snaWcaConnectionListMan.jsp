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
<jsp:include page="/jsp/common/include/css_custom.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/onl/adapter/sna/snaWcaConnectionListMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaWcaConnectionListMan.view" />';

function init() {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGstatSevrName]")).setData(json.groupRows).setFormat(codeOptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrGroupName]")).setFormat(codeOptionFormat).setData(json.adapterRows).rendering();
			//new makeOptions("CODE","NAME").setObj($("select[name=searchLuGroupName]")).setNoValueInclude(true).setNoValue("","전체").setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
			
			putSelectFromParam();
			
			$("select[name=searchAdptrGroupName]").change();
			
			if(typeof callback === 'function') {
				callback(key);
			}
						
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

function changeCombo(adptrGstatSevrName,adptrGroupName) {

	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_CHANGE_COMBO', adptrGstatSevrName : adptrGstatSevrName ,adptrGroupName : adptrGroupName},
		success:function(json){
			//lu그룹명
			$('select[name=searchLuGroupName]').attr('disabled', false);
			$("select[name=searchLuGroupName] option").remove();
			new makeOptions("CODE","NAME").setObj($("select[name=searchLuGroupName]")).setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
			
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}

function formatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue == "1") {
		return "<img id='btn_stop' src='<c:url value='/images/bt/bt_end_sm.gif'/>' name='img_"+ rowId + "' />";
				
	} else if (cellvalue == "0") { 
		return "<img id='btn_start' src='<c:url value='/images/bt/bt_boot_sm.gif'/>' name='img_"+ rowId + "' />";
				
	}
}

function unformatterFunction(cellvalue, options, rowObject) {
	return cellvalue;
}

function startStop(postData) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData,
		success : function(json) {
			list();
		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}

function fontFormatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue=='true'){
		return "<font color='#0000FF'>"+cellvalue+"</font>";
	}else if (cellvalue=='false'){
		return "<font color='#FF0000'>"+cellvalue+"</font>";
	}else{
		return "";
	}
}


$(document).ready(function() {	
	
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	
	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val(getToday());
		}
	});
	
	
	init();	
	
	//lu그룹명
	$('select[name=searchLuGroupName]').attr('disabled', true);
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		/* mtype: 'POST',
		url: url,  */
		postData : gridPostData,
		colNames:['WCA IP',
				 '<%=localeMessage.getString("snaWcaConnectionList.adapterName") %>',
				 '<%=localeMessage.getString("snaWcaConnectionList.codeRegDate") %>',
				 'WCA APP CODE',
				 '<%=localeMessage.getString("snaWcaConnectionList.compare") %>'
                  ],
		colModel:[
				{ name : 'wcaIp'                , align:'center'   ,width:18 },
				{ name : 'adapterName'         	, align:'left'     ,width:35 },
				{ name : 'codeRegDate'          , align:'center'   ,width:17 },
				{ name : 'appCode'              , align:'left'     },
				{ name : 'compare'              , align:'center'   ,width:15 ,unformat : unformatterFunction, formatter : fontFormatterFunction}
				],        jsonReader: {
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
		
		if($("select[name=searchLuGroupName]").val() == "" || $("select[name=searchLuGroupName]").val() == null){
			alert("<%=localeMessage.getString("snaWcaConnectionList.alert") %>");
			return false;
		}
		
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		postData["hostName"] = $("select[name=searchAdptrGstatSevrName]").val();
		postData["adptGrpNm"] = $("select[name=searchAdptrGroupName]").val();
		postData["luGrpNm"] = $("select[name=searchLuGroupName]").val();
		$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
	});
	
	
	
	buttonControl();
	
	//어댑터그룹명 선택시 lu그룹명 셋팅
	$("select[name=searchAdptrGstatSevrName],select[name=searchAdptrGroupName]").change(function(){ // lu그룹명 select 
		var adptrGstatSevrName = $("select[name=searchAdptrGstatSevrName]").val();
		var adptrGroupName = $("select[name=searchAdptrGroupName]").val();
		
		$("select[name=searchLuGroupName] option").remove();
		if(adptrGstatSevrName != "" && adptrGroupName != ""){
			changeCombo(adptrGstatSevrName,adptrGroupName)
		}
		
	});
	
	$("#btn_excel").click(function(event) {
		var url_excel = '<c:url value="/onl/adapter/sna/snaWcaConnectionListMan.excel" />';
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //title : 서비스코드_거래처리seq
        var title = "<%=localeMessage.getString("snaWcaConnectionList.title") %>";
		gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),title);
		return false;     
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
					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W" />	
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title"><%=localeMessage.getString("snaWcaConnectionList.title") %></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:150px;"><%=localeMessage.getString("snaWcaConnectionList.AdptrGstatSevrName") %></th>
							<td>
								<div>	
									<select name="searchAdptrGstatSevrName" value="${param.searchAdptrGstatSevrName}" style="width:100%;"></select>
								</div>
							</td>
							<th style="width:150px;"><%=localeMessage.getString("snaWcaConnectionList.AdptrGroupName") %></th>
							<td>
								<div class="select-style">	
									<select name="searchAdptrGroupName" value="${param.searchAdptrGroupName}" style="width:100%;"></select>
								</div>
							</td>
							<th style="width:150px;"><%=localeMessage.getString("snaWcaConnectionList.LuGroupName") %></th>
							<td>
								<div class="select-style">	
									<select name="searchLuGroupName" value="${param.searchLuGroupName}" style="width:100%;"> </select>
								</div>
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

