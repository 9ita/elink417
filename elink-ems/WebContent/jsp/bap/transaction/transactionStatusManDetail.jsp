<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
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
<%-- <script language="javascript" src="<c:url value="/js/jquery.mask.min.js"/>"></script> --%>
<script language="javascript" >

	var url = '<c:url value="/bap/transaction/transactionStatusMan.json" />';
	var url_view = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
   var detailList;
   var stageList;
   var fileList;
	
	function statusFormat (cellvalue){
		if ( cellvalue == 'T' ){
			return '<%=localeMessage.getString("transactionStatus.nomal")%>';
		}else if ( cellvalue == 'Q' ) {
			return '<%=localeMessage.getString("transactionStatus.standBy")%>';
		}else if ( cellvalue == 'C' ) {
			return '<%=localeMessage.getString("transactionStatus.CustomerStop")%>';
		}else if ( cellvalue == 'N' ) {
			return '<%=localeMessage.getString("transactionStatus.noFile")%>';
		}else if ( cellvalue == 'S' ) {
			return '<span style="color:blue"><%=localeMessage.getString("transactionStatus.start")%></span>';
		}else if ( cellvalue == 'E' ) {
			return '<span style="color:red"><%=localeMessage.getString("transactionStatus.errEnd")%></span>';
		}
		return "";
	}

	function getSubLayerName (cellvalue){
		if ( cellvalue == 'UI' ){
			return '<%=localeMessage.getString("transactionStatus.manUi")%>';
		}else if ( cellvalue == 'FE' ) {
			return '<%=localeMessage.getString("transactionStatus.fileEvent")%>';
		}else if ( cellvalue == 'SS' ) {
			return '<%=localeMessage.getString("transactionStatus.socketSvr")%>';
		}else if ( cellvalue == 'SQ' ) {
			return '<%=localeMessage.getString("transactionStatus.scheStandby")%>';
		}else if ( cellvalue == 'SP' ) {
			return '<%=localeMessage.getString("transactionStatus.scheProg")%>';
		}else if ( cellvalue == 'FC' ) {
			return '<%=localeMessage.getString("transactionStatus.flowCont")%>';
		}else if ( cellvalue == 'ST' ) {
			return '<%=localeMessage.getString("transactionStatus.fcStart")%>';
		}else if ( cellvalue == 'FI' ) {
			return '<%=localeMessage.getString("transactionStatus.fcfileChange")%>';
		}else if ( cellvalue == 'DS' ) {
			return '<%=localeMessage.getString("transactionStatus.fcDataSendRecv")%>';
		}else if ( cellvalue == 'MI' ) {
			return '<%=localeMessage.getString("transactionStatus.missNumInfo")%>';
		}else if ( cellvalue == 'MS' ) {
			return '<%=localeMessage.getString("transactionStatus.missNumSendRecv")%>';
		}else if ( cellvalue == 'UE' ) {
			return '<%=localeMessage.getString("transactionStatus.fcUnitJobEnd")%>';
		}else if ( cellvalue == 'AE' ) {
			return '<%=localeMessage.getString("transactionStatus.fcAllJobEnd")%>';
		}else if ( cellvalue == 'EX' ) {
			return '<%=localeMessage.getString("transactionStatus.fcException")%>';
		}else if ( cellvalue == 'LT' ) {
			return '<%=localeMessage.getString("transactionStatus.fcSysStatus")%>';
		}else if ( cellvalue == 'SE' ) {
			return '<%=localeMessage.getString("transactionStatus.fcSysErrNoti")%>';
		}else if ( cellvalue == 'SR' ) {
			return '<%=localeMessage.getString("transactionStatus.fcSysErrReco")%>';
		}else if ( cellvalue == 'CK' ) {
			return '<%=localeMessage.getString("transactionStatus.deMandTest")%>';
		}
		
		return "";
	}
	function rspnCode(key,rspnCd){
		//응답코드값 받아오기
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_DETAIL_COMBO', key : key},
			success:function(json){
				var rspnCdList = json.rspnCdRows;
				if(rspnCdList.length>0){			
					var name = "";
					for(var i=0; i<rspnCdList.length; i++){
						if(rspnCdList[i]['CODE']==rspnCd){
							name = rspnCdList[i]['NAME'];
							break;
						}
					}
					if(name!=""){
						$("input[name=rspnsCdValCtnt]").val(rspnCd+" ("+name+")");
					}
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}
	function detail(key1, key2){
      
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
         data:{cmd: 'DETAIL', bjobDmndMsgID : key1, bjobDmndSubMsgID : key2, page : '${param.page}', rows : '${rmsDefaultRowNum}' },
			success:function(json){
				detailList = json.detail;
            stageList = json.stage;
            fileList = json.file;
				$("#detailForm input, #detailForm select").each(function(){
					var name = $(this).attr("name");
					$(this).val(detailList[0][name.toUpperCase()]);
				});

            $("#gridFile")[0].addJSONData(fileList);
            $("#gridStage")[0].addJSONData(stageList);

             var postData = getSearchForJqgrid("cmd","DETAIL");
            postData["bjobDmndMsgID"] = key1;
            postData["bjobDmndSubMsgID"] = key2;
            $("#gridStage").setGridParam({ url:url, postData:postData }).trigger("reloadGrid");
				
				if (detailList[0]["bjobTranDstcdName".toUpperCase()] == null) {
					$("#btn_msg_detail").hide();
					$("input[name=bjobTranDstcdName]").attr("style","width:200px");
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	
	}

$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	
	//전송현황 거래로그상세 화면에서 관리자권한이 없으면 기관정보 상세 popup 버튼 노출 안됨
	var arrRoleID = roleString.split(",");
	var flagRoleID = false;
	for(var i = 0; i < arrRoleID.length; i++)
	{
		if(arrRoleID[i] == "admin") {
			flagRoleID = true;
			break;
		}
	}
	if (flagRoleID) {
		$("#osidInstWithDetail").css("display","");
	} else {
		$("#osidInstWithoutDetail").css("display","");
	}
	
	var key1 ="${param.bjobDmndMsgID}";
	var key2 ="${param.bjobDmndSubMsgID}";

	$("input[name*=HMS]").inputmask("9999-99-99 99:99:99.999",{'autoUnmask':true});
	$("select").attr('disabled',true);
	$("select").css({'background-color' : '#ffffff'});
	$("input[name*=Size]").inputmask('decimal',{groupSeparator:',',digits:0,autoGroup:true,prefix:'',rightAlign:false,autoUnmask:true,removeMaskOnSubmit:true});
	
	$(".tab_content").hide();
    $(".tab_content:first").show();
	
	$("ul.tabs li").click(function () {
        $("ul.tabs li").removeClass("active").css("color", "#333");
        $(this).addClass("active").css("color", "darkred");
        $(".tab_content").hide();
        var activeTab = $(this).attr("rel");
        $("#" + activeTab).show();
        resizeJqGridWidth('gridFile','tabFile','1000');
        resizeJqGridWidth('gridStage','tabStage','1000');
    });	
	
	$('#gridFile').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.fileName")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
		             '<%=localeMessage.getString("transactionStatus.fileSize")%>',
		             '<%=localeMessage.getString("transactionStatus.fileStatus")%>',
		             '<%=localeMessage.getString("transactionStatus.fileStartTime")%>',
		             '<%=localeMessage.getString("transactionStatus.fileEndTime")%>',
<%-- 		             '<%=localeMessage.getString("transactionStatus.jobDiv")%>',
		             '<%=localeMessage.getString("transactionStatus.tranDiv")%>', --%>
		             '<%=localeMessage.getString("transactionStatus.fileRoot")%>',
		             '<%=localeMessage.getString("transactionStatus.saveFileName")%>',
		             '<%=localeMessage.getString("transactionStatus.errOccDesc")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'            , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'       	 , align : 'left'   , hidden:true },
		             { name : 'SNDRCVFILENAME'           , align : 'left'  , width:'150' },
                   	 { name : 'BJOBMSGDSTCD'             , align : 'left'   , width:'120' },
		             { name : 'SNDRCVFILESIZE'           , align : 'right'  , width:'50' , formatter: 'integer' },
		             { name : 'THISSTGEPRCSSRSULTCD'     , align : 'center' , width:'50'  , formatter: statusFormat },
		             { name : 'FILETRSMTSTARTHMS'        , align : 'center' , width:'80', formatter: timeStampFormat },
		             { name : 'FILETRSMTENDHMS'          , align : 'center' , width:'80', formatter: timeStampFormat },
/* 		             { name : 'BJOBMSGDSTICNAME'         , align : 'left'  , width:'50' },
		             { name : 'BJOBTRANDSTCDNAME'        , align : 'left'  , width:'50' }, */
		             { name : 'RQSTRECVFILESTORGDIRNAME' , align : 'left' , width:'150' },
		             { name : 'SNDRCVFILENAME'           , align : 'left' , width:'150' },
		             { name : 'EAIOBSTCLOCCURCAUSCTNT'   , align : 'left' }
		              ],
		jsonReader : {
			root : "file",
			repeatitems : false
		},
		//autoheight : true,
		height : 100, //$("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			$("#fileForm input, #fileForm select, #fileForm textarea").each(function(){
				var name = $(this).attr("name");
             $(this).val(fileList[rowId-1][name.toUpperCase()]);
			});
		},
	    loadComplete:function (json){
	    	resizeJqGridWidth('gridFile','tabFile','1000');
	    },
	    loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}
    	}	
	});

	$('#gridStage').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.progStage")%>',
		             '<%=localeMessage.getString("transactionStatus.flowRule")%>',
		             '<%=localeMessage.getString("transactionStatus.flowStage")%>',
		             '<%=localeMessage.getString("transactionStatus.flowStageDesc")%>',
		             '<%=localeMessage.getString("transactionStatus.nodecasNo")%>',
		             '<%=localeMessage.getString("transactionStatus.flowType")%>',
		             '<%=localeMessage.getString("transactionStatus.telgmCode")%>',
		             '<%=localeMessage.getString("transactionStatus.rspnsCode")%>',
		             '<%=localeMessage.getString("transactionStatus.stageStus")%>',
		             '<%=localeMessage.getString("transactionStatus.stageStartTime")%>',
		             '<%=localeMessage.getString("transactionStatus.stageEndTime")%>',
		             '<%=localeMessage.getString("transactionStatus.jobDiv")%>',
		             '<%=localeMessage.getString("transactionStatus.tranDiv")%>',
		             '<%=localeMessage.getString("transactionStatus.fileName")%>',
		             '<%=localeMessage.getString("transactionStatus.errOccDesc")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'         , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'      , align : 'left'   , hidden:true },
		             { name : 'PRCSSSTGEDSTCD'        , align : 'left'   , width:'100' , formatter: getSubLayerName}, // 처리단계
		             { name : 'BJOBRULECD'            , align : 'center' , width:'80' }, // 흐름규칙코드
		             { name : 'BJOBSTGECD'            , align : 'right'  , width:'80' }, // 흐름단계코드
		             { name : 'BJOBSTGEFLXBLCNDNDESC' , align : 'center' , width:'160'}, // 흐름단계설명
		             { name : 'BJOBNODECASNO'         , align : 'center' , width:'100'}, // 단계수행번호
		             { name : 'BJOBSTGEPTRNNAME'      , align : 'center' , width:'70'}, // 흐름유형
		             { name : 'TELGMPERTYPCDVALCTNT'  , align : 'center' , width:'70' }, // 전문코드
		             { name : 'RSPNSCDVALCTNT'        , align : 'center' , width:'70' }, // 응답코드
		             { name : 'THISSTGEPRCSSRSULTCD'  , align : 'center' , width:'70'  , formatter: statusFormat }, // 단계상태
		             { name : 'THISSTGESTARTHMS'      , align : 'center' , width:'120' , formatter: timeStampFormat }, // 단계시작시간
		             { name : 'THISSTGEENDHMS'        , align : 'center' , width:'120' , formatter: timeStampFormat }, // 단계종료시각
		             { name : 'BJOBMSGDSTICNAME'      , align : 'center' , width:'70' }, // 작업구분
		             { name : 'BJOBTRANDSTCDNAME'     , align : 'center' , width:'70' }, // 거래구분
		             { name : 'SNDRCVFILENAME'        , align : 'left'   , width:'100' }, // 거래파일명
		             { name : 'EAIOBSTCLOCCURCAUSCTNT', align : 'left'   , width:'100' }  // 장애발생내용
		              ],
		jsonReader : {
			root : "stage",
			repeatitems : false
		},
		pager : $('#pagerStage'),
      page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		//autoheight : true,
      height : 100, //$("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			$("#stageForm input, #stageForm select, #stageForm textarea").each(function(){
				var name = $(this).attr("name");
				$(this).val(stageList[rowId-1][name.toUpperCase()]);
			});
			rspnCode($("input[name=flowRuleCd]").val(),$("input[name=rspnsCdValCtnt]").val());
		},
	    loadComplete:function (json){
			stageList = json.stage;
	    	resizeJqGridWidth('gridStage','tabStage','1000');
	    },
	    loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		},
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    }
  		}	
	});

	resizeJqGridWidth('gridFile','tabFile','1000');
	resizeJqGridWidthHeight('gridStage','tabStage','1000', '100');
	// resizeJqGridWidth('gridStage','tabStage','1000');

	// resizeJqGridWidthHeight('gridFile','tabFile','1000', '1000');
	// resizeJqGridWidthHeight('gridStage','tabStage','1000', '0');
	
	$("#btn_previous").click(function(){
      returnUrl+='&activeTab='+"${param.activeTab}"
		goNav(returnUrl); //LIST로 이동
	});
	
	$("#btn_inst_detail").click(function() {
		var bjobBzwkDstcd = $("input[name=bjobBzwkDstcd]").val().trim();
		var osidInstiDstcd = $("input[name=osidInstiDstcd]").val().trim();
		
		var args = new Object();
    	args['check'] = "";
    
	    var url = '<c:url value="/bap/admin/work/systemInstMan.view" />';
	    url = url + "?cmd=DETAIL";
        url = url + '&bjobBzwkDstcd='+bjobBzwkDstcd;
        url = url + '&osidInstiDstcd='+osidInstiDstcd;	    
        url = url + '&popup='+true;	    
       var ret = showModal(url,args,1300,760, function(arg){
	    	var args = null;
		    if(arg == null || arg == undefined ) {//chrome
		        args = this.dialogArguments;
		    } else {//ie
		        args = arg;
		    }
          
		    if( !args || !args.returnValue ) return;
	    },"scroll:yes;");
	});

	$("#btn_msg_detail").click(function() {
		var bjobMsgDstcd = $("input[name=bjobMsgDstcd]").val().trim();
      var args = new Object();
       args['check'] = "";
    
       var url = '<c:url value="/bap/admin/work/messageProcMan.view" />';
       url = url + "?cmd=DETAIL";
        url = url + '&bjobMsgDstcd='+bjobMsgDstcd;
        url = url + '&popup='+true;       
       var ret = showModal(url,args,1300,760, function(arg){
          var args = null;
          if(arg == null || arg == undefined ) {//chrome
              args = this.dialogArguments;
          } else {//ie
              args = arg;
          }
          
          if( !args || !args.returnValue ) return;
       },"scroll:yes;");
	});

	buttonControl();
	detail(key1,key2);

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
			<div class="content_middle" id="title">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style=""><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>

				</div>
				<div class="title"><%=localeMessage.getString("transactionStatus.tranlogDetail")%></div>						

				<!-- detail -->
				<form id="detailForm">
				<%-- <div class="container">
					<div class="left full" >
						<p class="comment" >▣ <%=localeMessage.getString("transactionStatus.tranlogDetail")%></p>
					</div>
				</div> --%>
				<table class="table_row" cellspacing="0">
					<tr>
						<th>UUID</th>
                  <td><input type="text" readonly="readonly" name="bjobDmndMsgID" style="width:100%"/></td>
                  <th><%=localeMessage.getString("transactionStatus.osidInst")%></th>
						<td hidden="hidden"><input type="text" name="osidInstiDstcd"/>
						<td id="osidInstWithDetail" style="display:none;">
							<input type="text" readonly="readonly" name="osidInstiName" style="width:70%"/>
							<img id="btn_inst_detail" level="R" status="DETAIL" src="<c:url value="/img/btn_pop_detail.png"/>" class="btn_img" />
						</td>
						<td id="osidInstWithoutDetail" style="display:none;">
							<input type="text" readonly="readonly" name="osidInstiName" style="width:100%"/>
						</td>
                  <th><%=localeMessage.getString("transactionStatus.osidInst")%>IP</th>
                  <td><input type="text" readonly="readonly" name="lnkgIPInfoName" style="width:100%"/></td>
                  <th><%=localeMessage.getString("transactionStatus.osidInst")%>PORT</th>
						<td><input type="text" readonly="readonly" name="lnkgPORTInfoName" style="width:100%"/></td>
                  <th> <%=localeMessage.getString("transactionStatus.retryCnt")%></th>
                  <td><input type="text" readonly="readonly" name="telgmReTralCnt" style="width:100%"/></td>
					</tr>
					<tr>
						<th>SUB_UUID</th>
                  <td><input type="text" readonly="readonly" name="bjobDmndSubMsgID" style="width:100%"/></td>
                  <th><%=localeMessage.getString("transactionStatus.bzwkdName")%></th>
						<td><input type="text" readonly="readonly" name="bjobBzwkDstcd" style="width:100%"/></td>
						<th><%=localeMessage.getString("transactionStatus.flowRule")%></th>
						<td><input type="text" readonly="readonly" name="flowRuleCd" style="width:100%"/></td>
                  <td hidden="hidden"><input type="text" readonly="readonly" name="bjobMsgDstcd" style="width:100%"/></td>
                   <th><%=localeMessage.getString("transactionStatus.msgDsticName")%></th>
                  <td><input type="text" readonly="readonly" name="bjobMsgDsticName" style="width:100%"/></td>
                  <th><%=localeMessage.getString("transactionStatus.tranDstcdName")%></th>
                  <td><input type="text" readonly="readonly" name="bjobTranDstcdName" style="width:70%"/>
                  <img id="btn_msg_detail" level="R" status="DETAIL" src="<c:url value="/img/btn_pop_detail.png"/>" class="btn_img" /></td>
					</tr>
					<tr>
						<th><%=localeMessage.getString("transactionStatus.jobType")%>작업유형</th>
						<td><select name="bjobPtrnDstcd" style="width:100%">
						        <option value="AR"><%=localeMessage.getString("transactionStatus.ackRecv")%></option>
								<option value="AS"><%=localeMessage.getString("transactionStatus.ackSend")%></option>
								<option value="RR"><%=localeMessage.getString("transactionStatus.reqRecv")%></option>
								<option value="RS"><%=localeMessage.getString("transactionStatus.reqSend")%></option>
							</select></td>
						<th><%=localeMessage.getString("transactionStatus.jobStus")%></th>
						<td><select name="tranPrcssDstcd" style="width:100%">
						        <option value=""></option>
						        <option value="Q"><%=localeMessage.getString("transactionStatus.standBy")%></option>
								<option value="S"><%=localeMessage.getString("transactionStatus.start")%></option>
								<option value="T"><%=localeMessage.getString("transactionStatus.opt4")%></option>
								<option value="E"><%=localeMessage.getString("transactionStatus.errEnd")%></option>
								<option value="C"><%=localeMessage.getString("transactionStatus.CustomerStop")%></option>
								<option value="N"><%=localeMessage.getString("transactionStatus.noFile")%></option>
							</select></td>
						<th><%=localeMessage.getString("transactionStatus.msgSndrId")%></th>
						<td><input type="text" readonly="readonly" name="msgSndrID" style="width:100%"/></td>
						<th><%=localeMessage.getString("transactionStatus.msgCreatTime")%></th>
						<td><input type="text" readonly="readonly" name="bjobDmndMsgCretnHMS" style="width:100%"/></td>
						<th><%=localeMessage.getString("transactionStatus.tranProgTime")%></th>
						<td><input type="text" readonly="readonly" name="tranStartHMS" style="width:100%"/></td>						
					</tr>													
				</table>
				</form>
				<div id="container-1" >
					<ul class="tabs">
						<li class="active" rel="tabFile">▣ <%=localeMessage.getString("transactionStatus.tranFileInfo")%> </li>
						<li rel="tabStage">▣ <%=localeMessage.getString("transactionStatus.tranProgList")%></li>
					</ul>
					<div class="tab_container" style="margin-bottom:0px;">
						<div id="tabFile" class="tab_content">
							<form id="fileForm">
                        <table id="gridFile"></table>
								<table class="table_row" id="table_row_file" cellspacing="0" style="margin-top:10px; width:100%">
									<tr>
										<%-- <th style="width:10%"><%=localeMessage.getString("transactionStatus.tranDiv")%></th> --%>
                              <th style="width:10%"><%=localeMessage.getString("transactionStatus.msgDivCode")%></th>
                              <td><input type="text" readonly="readonly" name="bjobMsgDstcd" style="width:100%"/></td>
										<th style="width:10%"><%=localeMessage.getString("transactionStatus.fileSize")%></th>
										<td><input type="text" readonly="readonly" name="sndrcvFileSize" style="width:100%"/></td>
									</tr>
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.fileName")%></th>
										<td><input type="text" readonly="readonly" name="sndrcvFileName" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.saveFileName")%></th>
										<td><input type="text" readonly="readonly" name="bkupSndrcvFileName" style="width:100%"/></td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.fileRoot")%></th>
                              <td><input type="text" readonly="readonly" name="rqstRecvFileStorgDirName" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.fileProgHMS")%></th>
										<td><input type="text" readonly="readonly" name="fileTrsmtStartHMS" style="width:100%"/></td>
                           </tr>   
                           <tr>         
										<th><%=localeMessage.getString("transactionStatus.fileSendStus")%></th>
										<td>
											<select name="thisStgePrcssRsultCd" style="width:100%">
												<option value=""></option>
										        <option value="Q"><%=localeMessage.getString("transactionStatus.standBy")%></option>
												<option value="S"><%=localeMessage.getString("transactionStatus.start")%></option>
												<option value="T"><%=localeMessage.getString("transactionStatus.opt4")%></option>
												<option value="E"><%=localeMessage.getString("transactionStatus.errEnd")%></option>
												<option value="C"><%=localeMessage.getString("transactionStatus.CustomerStop")%></option>
												<option value="N"><%=localeMessage.getString("transactionStatus.noFile")%></option>
											</select>
										</td>
                              <th><%=localeMessage.getString("transactionStatus.fileResmp")%></th>
                              <td><input type="text" readonly="readonly" name="thisMsgChrgIDs" style="width:100%"/></td>
									</tr>		
									<tr>
                              <th>업무코드(명)</th><td><input type="text" readonly="readonly" name="applCd" style="width:100%"/> </td>
                              <th>업무담당자</th><td><input type="text" readonly="readonly" name="bzwkRsEmpName" style="width:100%"/> </td>
									</tr>
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.chkFileCtnt")%></th>
										<td colspan=3><input type="text" readonly="readonly" name="hdrInfoName" style="width:100%"/></td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.errCtnt")%></th>
										<td colspan=3>
											<textarea readonly="readonly" name="eAIObstclOccurCausCtnt" style="width:100%;height:85px;background: #ebebec;">
											</textarea>
										</td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.fileHdrCtnt")%></th>
										<td colspan=3><input type="text" readonly="readonly" name="bjobFileHdrCtnt" style="width:100%"/></td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.fileTrailCtnt")%></th>
										<td colspan=3><input type="text" readonly="readonly" name="bjobFileTrailCtnt" style="width:100%"/></td>
									</tr>		
								</table>
							</form>
						</div><!-- end tabFile -->
					</div><!-- end tab_container -->
					<div class="tab_container" style="margin-bottom:0px;">
						<div id="tabStage" class="tab_content">
							<table id="gridStage"></table>
							<div id="pagerStage"></div>
								<form id="stageForm">
								<table class="table_row" id="table_row_stage" cellspacing="0" style="margin-top:10px; width:100%">
									<tr>
										<th><%=localeMessage.getString("transactionStatus.progStage")%></th>
										<td>
											<select name="prcssStgeDstcd" style="width:100%">
										    	<option value=" ">                   </option>
										    	<option value="UI"><%=localeMessage.getString("transactionStatus.manUi")%></option>
										    	<option value="FE"><%=localeMessage.getString("transactionStatus.fileEvent")%></option>
										    	<option value="SS"><%=localeMessage.getString("transactionStatus.socketSvr")%> </option>
										    	<option value="SQ"><%=localeMessage.getString("transactionStatus.scheStandby")%></option>
										    	<option value="SP"><%=localeMessage.getString("transactionStatus.scheProg")%></option>
										    	<option value="FC"><%=localeMessage.getString("transactionStatus.flowCont")%></option>
										    	<option value="ST"><%=localeMessage.getString("transactionStatus.fcStart")%></option>
										    	<option value="FI"><%=localeMessage.getString("transactionStatus.fcfileChange")%></option>
										    	<option value="DS"><%=localeMessage.getString("transactionStatus.fcDataSendRecv")%></option>
										    	<option value="MI"><%=localeMessage.getString("transactionStatus.missNumInfo")%></option>
										    	<option value="MS"><%=localeMessage.getString("transactionStatus.missNumSendRecv")%></option>
										    	<option value="UE"><%=localeMessage.getString("transactionStatus.fcUnitJobEnd")%></option>
										    	<option value="AE"><%=localeMessage.getString("transactionStatus.fcAllJobEnd")%></option>
										    	<option value="EX"><%=localeMessage.getString("transactionStatus.fcException")%></option>
										    	<option value="LT"><%=localeMessage.getString("transactionStatus.fcSysStatus")%></option>
										    	<option value="SE"><%=localeMessage.getString("transactionStatus.fcSysErrNoti")%></option>
										    	<option value="SR"><%=localeMessage.getString("transactionStatus.fcSysErrReco")%></option>
										    	<option value="CK"><%=localeMessage.getString("transactionStatus.deMandTest")%></option>
										    </select>
										</td>
										<th><%=localeMessage.getString("transactionStatus.flowRule")%></th>
										<td><input type="text" readonly="readonly" name="bjobRuleCd" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.flowStage")%></th>
										<td><input type="text" readonly="readonly" name="bjobStgeCd" style="width:100%"/></td>
									</tr>
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.nodecasNo")%></th>
										<td><input type="text" readonly="readonly" name="bjobNodeCasNo" style="width:100%"/></td>
										<th>Flow<%=localeMessage.getString("transactionStatus.clsName")%></th>
										<td><input type="text" readonly="readonly" name="bjobFlowCmpoClsName" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.flowType")%></th>
										<td><input type="text" readonly="readonly" name="bjobStgePtrnName" style="width:100%"/></td>
									</tr>	
									<tr>
										<th><%=localeMessage.getString("transactionStatus.telDecPerfInfo")%><br>(RECV)</th>
										<td>
											<table width="100%">
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- TelegramID : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmDcsnID"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- <%=localeMessage.getString("transactionStatus.clsName")%>  : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmDcsnClsName"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- <%=localeMessage.getString("transactionStatus.telgmCode")%>  : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmDcsnMsgCd"/></td>
												</tr>
											</table>
										</td>
										<th><%=localeMessage.getString("transactionStatus.nodeCasInfo")%></th>
										<td>
											<table width="100%">
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- TelegramID : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="thisStgeTelgmID"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- <%=localeMessage.getString("transactionStatus.clsName")%>  : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="thisStgeClsName"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:25%;padding: 0;">- <%=localeMessage.getString("transactionStatus.telgmCode")%>  : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="thisStgeMsgCd"/></td>
												</tr>
											</table>
										</td>
										<th><%=localeMessage.getString("transactionStatus.teleFieldInfo")%></th>
										<td>
											<table width="100%">
												<tr>
													<td style="border:0px; width:28%;padding: 0;">- <%=localeMessage.getString("transactionStatus.teleCd")%> : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmPertypCdValCtnt"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:28%;padding: 0;">- <%=localeMessage.getString("transactionStatus.tranDivCd")%> : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmDstcdValCtnt"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:28%;padding: 0;">- <%=localeMessage.getString("transactionStatus.bizManCd")%> : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="telgmMgtCdValCtnt"/></td>
												</tr>
												<tr>
													<td style="border:0px; width:28%;padding: 0;">- <%=localeMessage.getString("transactionStatus.reqCd")%> : </td>
													<td style="border:0px;padding: 0;"><input type="text" readonly="readonly" name="rspnsCdValCtnt"/></td>
												</tr>
											</table>
										</td>
									</tr>
									<tr>						
                              <th><%=localeMessage.getString("transactionStatus.tranDiv")%></th>
										<td><input type="text" readonly="readonly" name="bjobMsgDstcd" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.fileName")%></th>
										<td><input type="text" readonly="readonly" name="sndrcvFileName" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.saveFileName")%></th>
										<td><input type="text" readonly="readonly" name="bkupSndrcvFileName" style="width:100%"/></td>
									</tr>
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.fileRoot")%></th>
										<td><input type="text" readonly="readonly" name="rqstRecvFileStorgDirName" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.stageStartTime")%></th>
										<td><input type="text" readonly="readonly" name="thisStgeStartHMS" style="width:100%"/></td>
										<th><%=localeMessage.getString("transactionStatus.stageStus")%></th>
										<td>
											<select name="thisStgePrcssRsultCd" style="width:100%">
												<option value=""></option>
										        <option value="Q"><%=localeMessage.getString("transactionStatus.standBy")%></option>
												<option value="S"><%=localeMessage.getString("transactionStatus.start")%></option>
												<option value="T"><%=localeMessage.getString("transactionStatus.opt4")%></option>
												<option value="E"><%=localeMessage.getString("transactionStatus.errEnd")%></option>
												<option value="C"><%=localeMessage.getString("transactionStatus.CustomerStop")%></option>
												<option value="N"><%=localeMessage.getString("transactionStatus.noFile")%></option>
											</select>
										</td>
									</tr>
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.errCtnt")%></th>
										<td colspan=5>
											<textarea readonly="readonly" name="eAIObstclOccurCausCtnt" style="width:100%;height:85px;background: #ebebec;">
											</textarea>
										</td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.telgmHdr")%></th>
										<td colspan=5><input type="text" readonly="readonly" name="bjobTelgmHdr" style="width:100%;height:100%"/></td>
									</tr>	
									<tr>						
										<th><%=localeMessage.getString("transactionStatus.telgmBody")%></th>
										<td colspan=5><input type="text" readonly="readonly" name="bjobTelgmTbody" style="width:100%;height:100%"/></td>
									</tr>		
								</table>
							</form>
						</div><!-- end tabStage -->
					</div><!-- end tab_container -->
				</div><!-- end container-1 -->
			</div><!-- end content_middle -->
		</div><!-- end right_box -->
	</body>
</html>