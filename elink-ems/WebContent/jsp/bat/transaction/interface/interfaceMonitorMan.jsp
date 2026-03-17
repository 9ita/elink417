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

	var url      = '<c:url value="/bat/transaction/interface/interfaceMonitorMan.json" />';
	var url_view = '<c:url value="/bat/transaction/interface/interfaceMonitorMan.view" />';
	//var url_view = '<c:url value="/bat/transaction/message/messageMonitorMan.view" />';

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
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSevrInstncName]")).setNoValueInclude(true).setNoValue('','전체').setData(json.svrList).rendering();
				//$("select[name=searchEaiBzwkDstcd]").searchable();
				setSearchable('searchEaiBzwkDstcd');
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}
	
	function showDetail(intfId) {
		var url2 = '<c:url value="/bat/transaction/message/messageMonitorMan.view" />' + "?cmd=LIST";
		url2 = url2 + '&page='+'${param.page}';
    	url2 = url2 + '&returnUrl='+getReturnUrl();
    	url2 = url2 + '&menuId='+'${param.menuId}';
		//key값
    	url2 = url2 + '&parentReturnUrl='+getReturnUrl();
    	url2 = url2 + '&searchInterfaceID='+intfId;
    	url2 = url2 + '&'+getSearchUrl();
    	
		goNav(url2);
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
	    
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
	
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
	}

$(document).ready(function() {	

	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['UUID',
		          '<%=localeMessage.getString("eaiMsg.bizCode")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
                  '<%=localeMessage.getString("batMonitor.occurCnt")%>',
                  '<%=localeMessage.getString("eaiSvcDaily.errCnt")%>',
                  '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
                  '<%=localeMessage.getString("batMonitor.status")%>',
                  '<%=localeMessage.getString("common.startTime")%>',
                  '<%=localeMessage.getString("common.endTime")%>',
                  '<%=localeMessage.getString("batMonitor.batCnt")%>',
                  '<%=localeMessage.getString("batMonitor.compCnt")%>',
                  '<%=localeMessage.getString("batMonitor.fileSize")%>',
                  '<%=localeMessage.getString("batMonitor.fileCnt")%>',
                  '<%=localeMessage.getString("snaTracking.adptrgstatsevrname")%>'
                  ],
		colModel:[
		        { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
				{ name : 'WORKGRPCD'  , align:'center' ,width:40   },
				{ name : 'INTFID'     , align:'center' ,width:60   },
				{ name : 'INTFNAME'   , align:'left'   ,width:100  },
				{ name : 'MSGCNT'     , align:'right'  ,width:50   },
				{ name : 'ERRCNT'     , align:'right'  ,width:50   },
				{ name : 'BATCHTYPE'  , align:'center' ,width:50  ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == 'DD' ) {
				                 	return 'DB2DB';
                                 } else if ( cellvalue == 'DF' ) {
				                 	return 'DB2FILE';
                                 } else if ( cellvalue == 'FD' ) {
				                 	return 'FILE2DB';
                                 } else if ( cellvalue == 'FF' ) {
				                 	return 'FILE2FILE';
                                 } else {
                                  	return '';
                                 }
                              }
				
				},
				{ name : 'ERRYN'  , align:'center' ,width:40  ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == '1' ) {
					                 	return '<span style="color:red">에러</span>';
	                                 } else if ( cellvalue == '2' ) {
					                 	return '중지';
	                                 } else if ( cellvalue == 'C' ) {
					                 	return '<span style="color:blue">전송성공</span>';
	                                 } else if ( cellvalue == 'N' ) {
					                 	return '<span style="color:green">전송중</span>';
	                                 } else {
	                                  	return '';
	                                 }
	                              }
					
				},				
				{ name : 'SNDSTARTDATE'  , align:'center' ,width:80 , formatter: timeStampFormat },
				{ name : 'INTFIDENDDATE' , align:'center' ,width:80 , formatter: timeStampFormat },
				{ name : 'SNDLINECNT'         , align:'right', width:50 ,formatter:'integer'},
				{ name : 'RCVLINECNT'         , align:'right', width:50 ,formatter:'integer'},
				{ name : 'FILETRSMTSIZECTNT'  , align:'right', width:50 ,formatter:function(cellVal, options, rowObject){
									return cellVal == "" || cellVal == null ? "0" : cellVal;
								}},
				{ name : 'CHECKROWCNT'        , align:'right', width:50 ,formatter:'integer'},
				{ name : 'EAISEVRINSTNCNAME'  , align:'center', width:50 }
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
			var intfId    = rowData['INTFID'];
			showDetail(intfId);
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
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
	init( detail);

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
				<div class="title"><%=localeMessage.getString("screen.title")%></div>
				<form id="ajaxForm">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:80px;"><%=localeMessage.getString("eaiMsg.bizCode")%></th>
								<td style="width:100px;">
									<div style="position: relative; width: 100%;">
											<select name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
											</select>	
									</div>
								</td>
								<th style="width:80px;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
								<td style="width:100px;">
									<div class="select-style">
										<select name="searchBatchType" value="${param.searchBatchType}">
											<option value=""><%=localeMessage.getString("combo.all")%></option>
											<option value="FF">FILE2FILE</option>
											<option value="DD">DB2DB</option>
										</select>
									</div><!-- end.select-style -->		
								</td>
								<th style="width:80px;"><%=localeMessage.getString("batMonitor.status")%></th>
								<td style="width:80px;">
									<div class="select-style">
										<select name="searchErrorVal" value="${param.searchErrorVal}">
											<option value=""><%=localeMessage.getString("combo.all")%></option>
											<option value="1">에러</option>
											<option value="2">중지</option>
											<option value="C">정상</option>
											<option value="N">전송중</option>
										</select>
									</div><!-- end.select-style -->		
								</td>
								<th style="width:80px;"><%=localeMessage.getString("snaTracking.adptrgstatsevrname")%></th>
								<td style="width:80px;">
									<div class="select-style">
											<select name="searchEaiSevrInstncName" value="${param.searchEaiSevrInstncName}">
											</select>	
									</div>
								</td>
							</tr>
							<tr>
								<th style="width:80px;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
								<td style="width:80px;"><input type="text" name="searchInterfaceID" value="${param.searchInterfaceID}"></td>
								<th style="width:80px;"><%=localeMessage.getString("batInterfaceMan.ifName")%></th>
								<td style="width:80px;"><input type="text" name="searchInterfaceNm" value="${param.searchInterfaceNm}"></td>
								<th style="width:80px;"><%=localeMessage.getString("search.period")%></th>
								<td colspan="3">
									<input type="text" name="searchStartYYYYMMDD" id = "startDatepicker" maxlength="10" value="${param.searchStartYYYYMMDD}" size="10" style="width:80px;">
									<input type="text" name="searchStartHHMM" maxlength="8" value="${param.searchStartHHMM}" size="8" style="width:80px;"> ~
									<input type="text" name="searchEndYYYYMMDD" id = "endDatepicker" maxlength="10" value="${param.searchEndYYYYMMDD}" size="10" style="width:80px;">
									<input type="text" name="searchEndHHMM" maxlength="8" value="${param.searchEndHHMM}" size="8" style="width:80px;">
									<input type="hidden" name="searchStartTime" value="20170125000000" style="width:100px;">
									<input type="hidden" name="searchEndTime" value="20170125235959" style="width:100px;">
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