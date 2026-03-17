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

	var url      = '<c:url value="/bat/transaction/message/messageMonitorMan.json" />';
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

 	    if ('${param.parentReturnUrl}' != '') {
 	    	$("#btn_previous").show();
 	    } else {
 	    	$("#btn_previous").hide();
 	    }
 	    
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=searchEaiSevrInstncName]")).setNoValueInclude(true).setNoValue('','전체').setData(json.svrList).rendering();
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
      $("#grid").setGridParam({ url:url,postData: postData,datatype:"json" }).trigger("reloadGrid");
	}

$(document).ready(function() {	

	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['UUID',
		          '<%=localeMessage.getString("batch.grid.biz")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
                  '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
                  '<%=localeMessage.getString("batMonitor.status")%>',
                  '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
                  '<%=localeMessage.getString("common.startTime")%>',
                  '<%=localeMessage.getString("common.endTime")%>',
                  '<%=localeMessage.getString("batMonitor.startType")%>',
                  '<%=localeMessage.getString("batMonitor.batCnt")%>',
                  '<%=localeMessage.getString("batMonitor.compCnt")%>',
                  '<%=localeMessage.getString("batMonitor.fileSize")%>',
                  '<%=localeMessage.getString("batMonitor.fileCnt")%>',
                  '<%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%>',
                  '<%=localeMessage.getString("snaTracking.adptrgstatsevrname")%>'
                  ],
		colModel:[
		        { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
				{ name : 'WORKGRPCD'  , align:'center' ,width:25   },
				{ name : 'INTFID'     , align:'center' ,width:60   },
				{ name : 'INTFNAME'   , align:'left'   ,width:100   },
				{ name : 'ERRYN'  , align:'center' ,width:40  ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '<span style="color:red"><%=localeMessage.getString("batMonitor.error")%></span>';
                                 } else if ( cellvalue == '2' ) {
				                 	return '<%=localeMessage.getString("batMonitor.suspended")%>';
                                 } else if ( cellvalue == 'C' ) {
				                 	return '<span style="color:blue"><%=localeMessage.getString("batMonitor.success")%></span>';
                                 } else if ( cellvalue == 'N' ) {
				                 	return '<span style="color:green"><%=localeMessage.getString("batMonitor.sending")%></span>';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				
				},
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
                                 } else if ( cellvalue == 'DN' ) {
									 return 'DB2DB-대용량';
								 } else {
                                  	return cellvalue;
                                 }
                              }
				
				},
				{ name : 'SNDSTARTDATE'  , align:'center' ,width:'80' , formatter: timeStampFormat },
				{ name : 'INTFIDENDDATE' , align:'center' ,width:'80' , formatter: timeStampFormat },
				{ name : 'SCHEKIND'       , align:'center',width:40 ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == 'T' ) {
				                 	return 'timer';
                                 } else if ( cellvalue == 'F' ) {
				                 	return 'polling';
                                 } else if ( cellvalue == 'E' ) {
				                 	return 'event';
                                 } else if ( cellvalue == 'U' ) {
				                 	return '화면조작';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				},
				{ name : 'SNDLINECNT'         , align:'right', width:50 ,formatter:'integer'},
				{ name : 'RCVLINECNT'         , align:'right', width:50 ,formatter:'integer'},
				{ name : 'FILETRSMTSIZECTNT'  , align:'right', width:50 ,formatter:function(cellVal, options, rowObject){
									return cellVal == "" || cellVal == null ? "0" : cellVal;
								}},
            { name : 'CHECKROWCNT'        , align:'right', width:50 ,formatter:'integer', hidden: true},
				{ name : 'SNDRCVKIND'  , align:'center' ,width:50  ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == '1' ) {
					                 	return '<%=localeMessage.getString("batAdapterMan.send")%>';
	                                 } else if ( cellvalue == '2' ) {
					                 	return '<%=localeMessage.getString("batAdapterMan.recv")%>';
	                                 } else {
	                                  	return '';
	                                 }
                                 },
               hidden: true
            },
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
            var bjobDmndMsgID = rowData['BJOBDMNDMSGID'];
            var url2 = url_view;
            url2 = url2 + '?cmd=DETAIL';
            url2 = url2 + '&page='+$(this).getGridParam("page");
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
			//검색값
            url2 = url2 + '&'+getSearchUrl();
            url2 = url2 + '&parentReturnUrl='+'${param.parentReturnUrl}';
            //key값
            url2 = url2 + '&bjobDmndMsgID='+bjobDmndMsgID;
            goNav(url2);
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
	
	$("#btn_previous").click(function() {
		/* var returnUrl = getReturnUrlForReturn(); */
		var returnUrl = '${param.parentReturnUrl}';
		returnUrl = returnUrl + '?cmd='+'LIST';
		returnUrl = returnUrl + '&page='+'${param.page}';
		returnUrl = returnUrl + '&menuId='+'${param.menuId}';
		returnUrl = returnUrl + '&sortName='+'${param.sortName}';
		returnUrl = returnUrl + '&sortOrder='+'${param.sortOrder}';
		returnUrl = returnUrl + '&searchInterfaceID=';
		returnUrl = returnUrl + '&'+getSearchUrlForReturn();

		goNav(returnUrl);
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
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="LIST"/> --%>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="LIST" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
            <div class="title">인터페이스 실행 로그</div>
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
											<option value="FD">FILE2DB</option>
											<option value="DF">DB2FILE</option>
											<option value="DN">DB2DB-대용량</option>
										</select>
									</div><!-- end.select-style -->		
								</td>
								<th style="width:80px;"><%=localeMessage.getString("batMonitor.status")%></th>
								<td style="width:80px;">
									<div class="select-style">
										<select name="searchErrorVal" value="${param.searchErrorVal}">
											<option value=""><%=localeMessage.getString("combo.all")%></option>
											<option value="1"><%=localeMessage.getString("batMonitor.error")%></option>
											<option value="2"><%=localeMessage.getString("batMonitor.suspended")%></option>
											<option value="C"><%=localeMessage.getString("batMonitor.success")%></option>
											<option value="N"><%=localeMessage.getString("batMonitor.sending")%></option>
										</select>
									</div><!-- end.select-style -->		
								</td>
								<th style="width:80px;"><%=localeMessage.getString("batMonitor.startType")%></th>
								<td style="width:80px;">
									<div class="select-style">
											<select name="searchScheKind" value="${param.searchScheKind}">
												<option value=""><%=localeMessage.getString("combo.all")%></option>
												<option value="T">timer</option>
												<option value="F">polling</option>
												<option value="E">event</option>
												<option value="U">화면조작</option>
											</select>
									</div>
								</td>
								<!-- <th style="width:80px;">송수신구분</th>
								<td style="width:80px;">
									<div class="select-style">
											<select name="searchSndRcvKind" value="${param.searchSndRcvKind}">
												<option value="">전체</option>
												<option value="1">송신측</option>
												<option value="2">수신측</option>
											</select>
									</div>
								</td> -->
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
								<th style="width:80px;"><%=localeMessage.getString("batMonitor.succCnt")%></th>
								<td>
									<div class="select-style">
										<select name="searchMoreThanZero" value="${param.searchMoreThanZero}">
											<option value="0">0건 이상</option>
											<option value="1">1건 이상</option>
										</select>
									</div>
								</td>
								<th style="width:80px;"><%=localeMessage.getString("search.period")%></th>
								<td colspan="3">
									<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" maxlength="10" value="${param.searchStartYYYYMMDD}" size="10" style="width:80px;">
									<input type="text" name="searchStartHHMM" maxlength="8" value="${param.searchStartHHMM}" size="8" style="width:80px;"> ~
									<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" maxlength="10" value="${param.searchEndYYYYMMDD}" size="10" style="width:80px;">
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