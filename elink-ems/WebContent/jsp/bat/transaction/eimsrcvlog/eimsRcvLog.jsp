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

    var url1     = '<c:url value="/bat/transaction/interface/interfaceMonitorMan.json" />';
    var url      = '<c:url value="/bat/transaction/eimsrcvlog/eimsRcvLog.json" />';    
    var url_view = '<c:url value="/bat/transaction/eimsrcvlog/eimsRcvLog.view" />';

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
			url:url1,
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
	
	function showDetail(sn,regDate) {
		var url2 = '<c:url value="/bat/transaction/eimsrcvlog/eimsRcvLogDetail.view" />' + "?cmd=DETAIL";
		url2 = url2 + '&page='+'${param.page}';
    	url2 = url2 + '&returnUrl='+getReturnUrl();
    	url2 = url2 + '&menuId='+'${param.menuId}';
		//key값
    	url2 = url2 + '&parentReturnUrl='+getReturnUrl();
    	url2 = url2 + '&searchSN='+sn;		
    	url2 = url2 + '&searchRegDate='+regDate;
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
//		url: url,
//		postData : gridPostData,
		colNames:['SN',
		          '업무그룹',
                  '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
                  '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
                  '수신일시',
                  '수신사용자ID'                  
                  ],
		colModel:[
		        { name : 'SN'         , align:'left'   , hidden:true },
				{ name : 'APPCD'      , align:'center' ,width:40   },
				{ name : 'INTFID'     , align:'center' ,width:60   },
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
				{ name : 'REGDATE'    , align:'center' ,width:80 , formatter: timeStampFormat },
				{ name : 'REGUSERID'  , align:'center' ,width:80  }				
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
			var sn      = String(rowData['SN']);
			var regDate = rowData['REGDATE'];			
			showDetail(sn,regDate);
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
	init(detail);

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
				<div class="title">EIMS 배치 인터페이스 수신 로그</div>
				<form id="ajaxForm">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:80px;"><%=localeMessage.getString("eaiMsg.bizCodeName")%></th>
								<td style="width:200px;">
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
<!-- 											<option value="DF">DB2FILE</option>  -->
											<option value="DD">DB2DB</option>
<!-- 											<option value="FD">FILE2DB</option>  -->
										</select>
									</div><!-- end.select-style -->		
								</td>
                                <th style="width:80px;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
								<td style="width:200px;"><input type="text" name="searchInterfaceID" value="${param.searchInterfaceID}"></td>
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