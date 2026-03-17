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

	var url      = '<c:url value="/bat/transaction/error/errorMonitorMan.json" />';
	var url_view = '<c:url value="/bat/transaction/message/messageMonitorMan.view" />';

	function init( callback ) {
		$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
		$("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});
		var searchStartYYYYMMDD = "${param.searchStartYYYYMMDD}";
	    var searchEndYYYYMMDD   = "${param.searchEndYYYYMMDD}";
	    var searchStartHHMM     = "${param.searchStartHHMM}";
	    var searchEndHHMM       = "${param.searchEndHHMM}";
        
	    if ( searchStartYYYYMMDD == null || searchStartYYYYMMDD == ''){
	    	$("input[name=searchStartYYYYMMDD]").val(getToday());
	    }
	    
	    if ( searchEndYYYYMMDD == null || searchEndYYYYMMDD == ''){
	    	$("input[name=searchEndYYYYMMDD]").val(getToday());
	    }
	    
	    if ( searchStartHHMM == null || searchStartHHMM == ''){
	    	$("input[name=searchStartHHMM]").val('000000');
	    }
	    
	    if ( searchEndHHMM == null || searchEndHHMM == ''){
	    	$("input[name=searchEndHHMM]").val('235959');
	    }
		
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=searchEaiBzwkDstcd]").searchable();
				setSearchable('searchEaiBzwkDstcd');
				putSelectFromParam();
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
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
	
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
	}
	
	function errorMsgFormat(cellValue) {
		if(cellValue.includes("\n") || cellValue.includes("\r")) {
			return cellValue.replaceAll("\n", "").replaceAll("\r", ""); 
		} else {
			return cellValue;
		}
	}

$(document).ready(function() {	

	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['UUID',
		          '<%=localeMessage.getString("batch.grid.biz")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
                  '<%=localeMessage.getString("batMonitor.errorSection")%>',
                  '<%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%>',
                  '<%=localeMessage.getString("batMonitor.errorTime")%>',
                  '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
                  '<%=localeMessage.getString("batAdapterMan.adptCd")%>',
                  '<%=localeMessage.getString("tranManDtPop.errMsg")%>'
                  ],
		colModel:[
		        { name : 'BJOBDMNDMSGID'    , align:'left'   ,hidden:true },
				{ name : 'WORKGRPCD'  		, align:'center' ,width:25    },
				{ name : 'INTFID'     		, align:'center' ,width:60    },
				{ name : 'INTFNAME'   		, align:'left'   ,width:100 	  },
				{ name : 'ERRGUBUN'   		, align:'center' ,width:50 ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '<span style="color:blue"><%=localeMessage.getString("batMonitor.afterSending")%></span>';
                                 } else if ( cellvalue == '2' ) {
				                 	return '<span style="color:red"><%=localeMessage.getString("batMonitor.beforeSending")%></span>';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				
				},
				{ name : 'SNDRCVKIND'  , align:'center' ,width:50  ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '<%=localeMessage.getString("batAdapterMan.send")%>';
                                 } else if ( cellvalue == '2' ) {
				                 	return '<%=localeMessage.getString("batAdapterMan.recv")%>';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				
				},
				{ name : 'ERRREGDATE'  , align:'center' ,width:70 , formatter: timeStampFormat },
				{ name : 'BATCHTYPE'  , align:'center' ,width:40  ,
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
	                                  	return cellvalue;
	                                 }
	                              }
				},
				{ name : 'ADPTRCDSTR'      , align:'center', width:50 },
				{ name : 'ERRMSG' , formatter : errorMsgFormat }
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
 		ondblClickRow: function(rowId) {
 			var rowData = $(this).getRowData(rowId); 
             var bjobDmndMsgID = rowData['BJOBDMNDMSGID'];
             //alert('bjobDmndMsgID-->' + bjobDmndMsgID);
             if ( bjobDmndMsgID.trim() == '' ) {
            	 return;
             }
             if(rowData['ERRGUBUN'].includes('이전')) {
            	 alert('송신이전 오류는 상세를 볼 수 없습니다.');
            	 return;
             }
             var url2 = url_view;
             url2 = url2 + '?cmd=DETAIL';
             url2 = url2 + '&page='+$(this).getGridParam("page");
             url2 = url2 + '&returnUrl='+getReturnUrl();
             url2 = url2 + '&menuId='+'${param.menuId}';
 			//검색값
             url2 = url2 + '&'+getSearchUrl();
             //key값
             url2 = url2 + '&bjobDmndMsgID='+bjobDmndMsgID;
             goNav(url2);
         },
		rowList : eval('[${rmsDefaultRowList}]'),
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
				<div class="title"><%=localeMessage.getString("batMonitor.errorMonitoring")%></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;"><%=localeMessage.getString("eaiMsg.bizCode")%></th>
							<td style="width:100px;">
								<div class="select-style" style="position: relative; width: 100%;">
									<select name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
									</select>
								</div>		
							</td>
							<th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td style="width:100px;">
								<div class="select-style">
									<select name="searchBatchType" value="${param.searchBatchType}">
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="FF">FILE2FILE</option>
										<option value="DD">DB2DB</option>
									</select>
								</div><!-- end.select-style -->		
							</td>							
							<th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%></th>
							<td style="width:80px;">
								<div class="select-style">
									<select name="searchSndRcvKind" value="${param.searchSndRcvKind}">
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="1"><%=localeMessage.getString("batAdapterMan.send")%></option>
										<option value="2"><%=localeMessage.getString("batAdapterMan.recv")%></option>
									</select>
								</div><!-- end.select-style -->		
							</td>
							<th style="width:100px;"><%=localeMessage.getString("tranManDtPop.errMsg")%></th>
							<td style="width:120px;"><input type="text" name="searchErrMsg" value="${param.searchErrMsg}"></td>	
						</tr>
						<tr>
						    <th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
							<td style="width:100px;"><input type="text" name="searchIntfId" value="${param.searchIntfId}"></td>
							<th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.ifName")%></th>
							<td style="width:100px;"><input type="text" name="searchIntfName" value="${param.searchIntfName}"></td>
							<th style="width:100px;"><%=localeMessage.getString("search.period")%></th>
							<td colspan="3">
								<input type="text" name="searchStartYYYYMMDD"  id="startDatepicker"maxlength="10" value="${param.searchStartYYYYMMDD}" size="10" style="width:100px;">
								<input type="text" name="searchStartHHMM" maxlength="8" value="${param.searchStartHHMM}" size="8" style="width:100px;"> ~
								<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" maxlength="10" value="${param.searchEndYYYYMMDD}" size="10" style="width:100px;">
								<input type="text" name="searchEndHHMM" maxlength="8" value="${param.searchEndHHMM}" size="8" style="width:100px;">
								<input type="hidden" name="searchStartTime" value="20170125000000" style="width:100px;">
								<input type="hidden" name="searchEndTime" value="20170125235959" style="width:100px;">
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