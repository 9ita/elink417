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

	var url      = '<c:url value="/bap/transaction/transactionTraceMan.json" />';
	var url_view = '<c:url value="/bap/transaction/transactionTraceMan.view" />';
	
	var auth_check;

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
				new makeOptions("CODE","NAME").setObj($("select[name=searchBjobBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bjobBzwkDstcd).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=searchOsidInstiDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.osidInstiDstcd).rendering();
				setSearchable('searchBjobBzwkDstcd,searchOsidInstiDstcd');
				putSelectFromParam();
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
		check_auth();
	}

	function detail(){
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
	
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
      $("#grid").setGridParam({ url:url,postData: postData, datatype: "json" }).trigger("reloadGrid");
	}
	
	function check_auth(){
		
    	var postData = new Array();
    	postData.push({ name: "cmd", value:"TRANSACTION_CHECK_AUTH"});
    	$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				auth_check = args.result;
			},
			error:function(e){
				alert(e.responseText);
			}
		});
    }
	
	function decrypt(rqstRecvFileStorgDirName, bkupSndrcvFileName){
		
    	var postData = new Array();
    	postData.push({ name: "cmd"       		 	, value:"TRANSACTION_DECRYPT"});
    	postData.push({ name: "rqstRecvFileStorgDirName"   , value:rqstRecvFileStorgDirName});
    	postData.push({ name: "bkupSndrcvFileName"  , value:bkupSndrcvFileName});
       	$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				
				if ( args.result_decrypt != '' ) {
					alert( args.result_decrypt );
				}
				$("#grid").trigger("reloadGrid");
			},
			error:function(e){
				alert(e.responseText);
			}
		});
    }
	
	function resend(bjobDmndMsgID, bjobDmndSubMsgID, rqstRecvFileStorgDirName, sndRecvFileName, bkupSndrcvFileName){
		
       if ( confirm( "복호화 먼저 진행 하시겠습니까?" ) == true ) {
	    	decrypt(rqstRecvFileStorgDirName, bkupSndrcvFileName);
	    }
          
		if ( confirm( "해당 건을 재 전송 하시겠습니까?" ) != true ) return;
		
    	var postData = new Array();
    	postData.push({ name: "cmd"       		 , value:"TRANSACTION_RESEND"});
    	postData.push({ name: "bjobDmndMsgID"    , value:bjobDmndMsgID});
    	postData.push({ name: "bjobDmndSubMsgID" , value:bjobDmndSubMsgID});
    	postData.push({ name: "rqstRecvFileStorgDirName"   , value:rqstRecvFileStorgDirName});
    	postData.push({ name: "sndRecvFileName"  , value:sndRecvFileName});
       	$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				
				if ( args.result_resend != '' ) {
					alert( args.result_resend );
				}
				$("#grid").trigger("reloadGrid");
			},
			error:function(e){
				alert(e.responseText);
			}
		});
    }

$(document).ready(function() {	

	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['UUID',
		          'SUBUUID',
		          '전송로그ID',
		          '그룹사구분',
		          '프레임웍구분',
                  '파일명',
                  '일괄타입구분명',
                  '대외기관명',
                  '파일경로',
                  '백업파일명',
                  '상태',
                  '송수신구분',
                  '시작시간',
                  '종료시간',
                  '재전송'
                  ],
		colModel:[
		        { name : 'BJOBDMNDMSGID'         , align : 'left'   , hidden:true },
		        { name : 'BJOBDMNDSUBMSGID'      , align : 'left'   , hidden:true },
		        { name : 'FILETRSMTLOGID'        , align : 'left'   , hidden:true },
				{ name : 'GROUPCOCD'             , align:'center' 	, width:40   ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == 'B' ) {
					                 	return '은행';
	                                 } else if ( cellvalue == 'C' ) {
					                 	return '카드';
	                                 } else {
	                                  	return '미정';
	                                 }
	                              }
					},
				{ name : 'FRAMEWORKGB'           , align : 'center' , width:40  ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == 'AD' ) {
					                 	return 'AXWAY(대외)';
		                              } else if ( cellvalue == 'AN' ) {
						                 	return 'AXWAY(내부)';
		                              } else if ( cellvalue == 'ND' ) {
						                 	return 'NDM(대외)';
		                              } else if ( cellvalue == 'NN' ) {
						                 	return 'NDM(내부)';
		                              } else {
		                               	return cellvalue.trim();
		                              }
                          }
				},
				{ name : 'SNDRCVFILENAME'        , align : 'left'   , width:160   },
				{ name : 'BJOBBZWKNAME'          , align : 'left'   , width:80    },
				{ name : 'OSIDINSTINAME'         , align : 'left'   , width:80    },
				{ name : 'RQSTRECVFILESTORGDIRNAME', align : 'left' , hidden:true },
				{ name : 'BKUPSNDRCVFILENAME'    , align : 'left'   , hidden:true },
				{ name : 'THISSTGEPRCSSRSULTCD'  , align : 'center' , width:40  ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue == 'E' ) {
					                 	return '<span style="color:red">에러</span>';
	                                 } else if ( cellvalue == 'C' ) {
	 				                 	return '<span style="color:blue">전송성공</span>';
	                                 } else if ( cellvalue == 'P' ) {
	 				                 	return '<span style="color:green">진행중</span>';
	                                 } else {
	                                  	return cellvalue.trim();
	                                 }
	                              }
				},
				{ name : 'SNDRCV'             , align:'center' , width:40   ,
					  formatter: function (cellvalue) {
					                 if ( cellvalue.trim() == 'S' ) {
					                 	return '송신';
	                                 } else if ( cellvalue.trim() == 'R' ) {
					                 	return '수신';
	                                 } else {
	                                  	return '';
	                                 }
	                              }
					},
				{ name : 'FILETRSMTSTARTHMS'  , align:'center' , width:80 , formatter: timeStampFormat },
				{ name : 'FILETRSMTENDHMS'    , align:'center' , width:80 , formatter: timeStampFormat },
				{ name : 'RESEND'          	  , align:'center' , width:50 }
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
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var frameWorkGb = rowData['FRAMEWORKGB'];
			// 권한 이슈로 두 화면을 변경 조치
			if ( frameWorkGb == 'NDM(F)' ) {
	            var fileTrsmtLogId = rowData['FILETRSMTLOGID'];
	            var url2 = '<c:url value="/bap/transaction/transactionTraceMan.view" />';
	            url2 = url2 + '?cmd=DETAIL_NDM';
	            url2 = url2 + '&page='+$(this).getGridParam("page");
	            url2 = url2 + '&returnUrl='+getReturnUrl();
	            url2 = url2 + '&menuId='+'${param.menuId}';
				//검색값
	            url2 = url2 + '&'+getSearchUrl();
	            //key값
	            url2 = url2 + '&fileTrsmtLogID='+fileTrsmtLogId;
			} else {
	            var bjobDmndMsgID = rowData['BJOBDMNDMSGID'];
	            var bjobDmndSubMsgID = rowData['BJOBDMNDSUBMSGID'];
	            //alert('bjobDmndMsgID-->' + bjobDmndMsgID);
	            if ( bjobDmndMsgID.trim() == '' ) return;
	            <%--var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';--%>
				var url2 = '<c:url value="/bap/transaction/transactionTraceMan.view" />';
	            url2 = url2 + '?cmd=DETAIL';
	            url2 = url2 + '&page='+$(this).getGridParam("page");
	            url2 = url2 + '&returnUrl='+getReturnUrl();
	            url2 = url2 + '&menuId='+'${param.menuId}';
				//검색값
	            url2 = url2 + '&'+getSearchUrl();
	            //key값
	            url2 = url2 + '&bjobDmndMsgID='+bjobDmndMsgID;
	            url2 = url2 + "&bjobDmndSubMsgID=" + bjobDmndSubMsgID;
			}
            goNav(url2);
        },
		loadComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
       		if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},	        
        gridComplete: function(){
        	var ids = $(this).getDataIDs();
        	for(var i=0;i<ids.length;i++){
        		var cl = ids[i];
        		var rowData = $(this).getRowData(cl); 
        		var bjobDmndMsgID = rowData['BJOBDMNDMSGID'];
        		var bjobDmndSubMsgID = rowData['BJOBDMNDSUBMSGID'];
        		var fileTrsmtLogID = rowData['FILETRSMTLOGID'];
        		var rqstRecvFileStorgDirName = rowData['RQSTRECVFILESTORGDIRNAME'];
        		var sndRecvFileName = rowData['SNDRCVFILENAME'];
        		var bkupSndrcvFileName = rowData['BKUPSNDRCVFILENAME'];
        		var sndRcv = rowData['SNDRCV'];
              var frameWorkGb = rowData['FRAMEWORKGB'];
        		if ( auth_check ) {
                 if ( sndRcv == '송신' || fileTrsmtLogID.trim() != '' ) {
                    if (frameWorkGb == 'F/W' || frameWorkGb == 'NDM(F)') {
		        			var be = "<input style='height:22px;width:60px;' type='button' value='재전송' onclick=\"resend('"+bjobDmndMsgID+"','"+bjobDmndSubMsgID+"','"+rqstRecvFileStorgDirName+"','"+sndRecvFileName+"','"+bkupSndrcvFileName+"');\" />";
		        			$(this).setRowData(ids[i],{RESEND:be});
                    }
                 }
        		}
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

	$("#btn_error").click(function(){
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
		/* $("select[name=searchThisStgePrcssRsultCd]").val('E'); */
		var postData = getSearchForJqgrid("cmd","LIST_ERROR"); //jqgrid에서는 object 로 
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
               <%-- <img src="<c:url value="/img/btn_error.png"/>" alt="" id="btn_error" level="R" /> --%>   
				   <button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%=localeMessage.getString("transactionTrace.title")%></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;"><%=localeMessage.getString("transactionTrace.frameworkdst")%></th>
							<td style="width:200px;">
								<div class="select-style">	
									<select name="searchFrameWorkGb" value="${param.searchFrameWorkGb}">
										<option value="2">전체</option>
										<option value="1">F/W</option>
										<option value="3">NDM(F)</option>
										<option value="5">AXWAY(대외)</option>
										<option value="6">AXWAY(내부)</option>
										<option value="7">NDM(대외)</option>
										<option value="8">NDM(내부)</option>
									</select>
								</div><!-- end.select-style -->									
							</td>	
                     <th style="width:100px;"><%=localeMessage.getString("transactionTrace.bzwkdstName")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select name="searchBjobBzwkDstcd" value="${param.searchBjobBzwkDstcd}">
									</select>
								</div>
							</td>
							<th style="width:100px;"><%=localeMessage.getString("transactionTrace.jobType")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select name="searchSndRcv" value="${param.searchSndRcv}">
										<option value="A">전체</option>
										<option value="S">송신</option>
										<option value="R">수신</option>
									</select>
								</div>
							</td>
							<th style="width:100px;"><%=localeMessage.getString("transactionTrace.status")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select name="searchThisStgePrcssRsultCd" value="${param.searchThisStgePrcssRsultCd}">
										<option value="">전체</option>
										<option value="T">정상</option>
										<option value="E">에러</option>
										<option value="P">전송중</option>
									</select>
								</div>
							</td>							
						</tr>						
						<tr>							
							<th style="width:100px;"><%=localeMessage.getString("transactionTrace.filename")%></th>
							<td style="width:200px;">
								<input type="text" name="searchSndrcvFileName" value="${param.searchSndrcvFileName}">
							</td>
                     <th style="width:100px;"><%=localeMessage.getString("transactionTrace.osidInstiName")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select name="searchOsidInstiDstcd" value="${param.searchOsidInstiDstcd}">
									</select>
								</div>
							</td>							
							<th style="width:100px;"><%=localeMessage.getString("transactionTrace.tranPeriod")%></th>
							<td colspan="3">
								<input type="text" name="searchStartYYYYMMDD" id ="startDatepicker" maxlength="10" value="" size="10" style="width:80px;">
								<input type="text" name="searchStartHHMM" maxlength="8" value="" size="8" style="width:80px;"> ~
								<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" maxlength="10" value="" size="10" style="width:80px;">
								<input type="text" name="searchEndHHMM" maxlength="8" value="" size="8" style="width:80px;">
								<input type="hidden" name="searchStartTime" value="20170201000000">
								<input type="hidden" name="searchEndTime" value="20170201235959">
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