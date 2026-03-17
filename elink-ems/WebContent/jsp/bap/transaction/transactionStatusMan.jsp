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
	function sendRecvFormat (cellvalue){
		if ( cellvalue == 'S' ){
			return '<%=localeMessage.getString("transactionStatus.send")%>';
		}else if ( cellvalue == 'R' ){
			return '<%=localeMessage.getString("transactionStatus.recv")%>';
		}
		return cellvalue;
	}
	
	function init(url, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchBjobBzwkDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.bjobBzwkDstcd).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=searchGroupCoCd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.groupCoCd).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=searchOsidInstiDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.osidInstiDstcd).rendering();
				putSelectFromParam();
				if (typeof callback === 'function') {
					callback(url,"");
				}
				setSearchable("searchBjobBzwkDstcd");
				setSearchable("searchOsidInstiDstcd");
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}
	
	function detail(url,activeTab){
		activeTab = activeTab?activeTab:"${param.activeTab}";
		if(activeTab){
			 $(".tab_content").hide();
			 $("#" + activeTab).show();
			 $("ul.tabs li").each(function(){
				 if($(this).attr("rel")==activeTab){
					 $("ul.tabs li").removeClass("active");
					 $(this).addClass("active");
				 }
			});
		}else{
	        activeTab = $("ul.tabs li.active").attr("rel");						
		}
		
		var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val().replace(":","");
		var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val().replace(":","");
		
		$("input[name=searchStartTime]").val(start);
		$("input[name=searchEndTime]").val(end);
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
		postData["activeTab"] = activeTab;
		var searchGb = $("select[name=searchGb]").val();
		var searchText = $("input[name=searchText]").val();
		if ( searchGb == 'FILE'){
			postData["searchSndrcvFileName"] = searchText;
		}else if ( searchGb == 'UUID'){
			postData["searchBjobDmndMsgID"] = searchText;
		}else if ( searchGb == 'SUBUUID'){
			postData["searchBbjobDmndSubMsgID"] = searchText;
		}else if ( searchGb == 'INFID'){
			postData["searchInfID"] = searchText;
		}
//alert("---------searchText : " + searchText);
        if ( activeTab == 'tabE'){
         $("#gridE").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
        }else if ( activeTab == 'tabF'){
			$("#gridF").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
        }else if ( activeTab == 'tabQ'){
			$("#gridQ").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
        }else if ( activeTab == 'tabS'){
			$("#gridS").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
        }else if ( activeTab == 'tabA'){
         $("#gridA").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
        }
	}
	
$(document).ready(function() {	

	$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});

	var url = '<c:url value="/bap/transaction/transactionStatusMan.json" />';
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
	
//	init(url, detail);
	
	$("select[name=searchBjobBzwkDstcd]").change(function(){
		$.ajax({  
		    type : "POST",
		    url:url,
		    dataType:"json",
		    data:{ cmd: 'LIST_ORGN_COMBO',
		           bjobBzwkDstcd : $(this).val()
		         },
		    success:function(json){
		    	$("select[name=searchOsidInstiDstcd] option").remove();
		    	new makeOptions("CODE","NAME").setObj($("select[name=searchOsidInstiDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.osidInstiDstcd).rendering();
		    }
		});
	});
	$(".tab_content").hide();
    $(".tab_content:last").show();
	
 	$("ul.tabs li").click(function () {
        $("ul.tabs li").removeClass("active");
        $(this).addClass("active");
        $(".tab_content").hide();
        var activeTab = $(this).attr("rel");
        $("#" + activeTab).show();
        detail(url,activeTab);
    });	 

	$('#gridE').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.bzwkdName")%>',
                   '<%=localeMessage.getString("transactionStatus.osidInst")%>',
		             '<%=localeMessage.getString("transactionStatus.groupType")%>',
                   '<%=localeMessage.getString("transactionStatus.msgDivCode")%>',
		             '<%=localeMessage.getString("transactionStatus.jobType")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
		             '<%=localeMessage.getString("transactionStatus.fileName")%>',
		             '<%=localeMessage.getString("transactionStatus.fileSize")%>',
		             '<%=localeMessage.getString("transactionStatus.sendStatus")%>',
                   '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.endPlan")%>',
		             '<%=localeMessage.getString("transactionStatus.tranStartTime")%>',
		             '<%=localeMessage.getString("transactionStatus.tranEndTime")%>',
		             '<%=localeMessage.getString("transactionStatus.delayTime")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'  , align : 'left'   , hidden:true },
		             { name : 'BJOBBZWKNAME'      , align : 'left'   , width:'200' },
		             { name : 'OSIDINSTINAME'     , align : 'left'   , width:'200' },
		             { name : 'GROUPCOCD'         , align : 'left'   , width:'146' , hidden:true },
		             { name : 'BJOBTRANDSTCDNAME' , align : 'left'   , width:'100' },
		             { name : 'SENDRECVYN'        , align : 'center' , width:'70' , formatter: sendRecvFormat},
		             { name : 'INFID'             , align : 'left'   , width:'120' },
		             { name : 'SNDRCVFILENAME'    , align : 'left'   , width:'200' },
		             { name : 'SNDRCVFILESIZE'    , align : 'right'  , width:'70' , formatter: 'integer' },
		             { name : 'TRANPRCSSDSTCD'    , align : 'center' , width:'70' , formatter: statusFormat },
                   { name : 'SNDRCVSTARTHMS'    , align : 'center' , width:'70' , formatter: timeFormat },
                   { name : 'SNDRCVENDHMS'      , align : 'center' , width:'70' , formatter: timeFormat },
		             { name : 'TRANSTARTHMS'      , align : 'center' , width:'159' , formatter: timeStampFormat },
		             { name : 'TRANENDHMS'        , align : 'center' , width:'159' , formatter: timeStampFormat },
		             { name : 'DELAYTIME'         , align : 'center' , width:'70' , formatter: timeFormat }
		              ],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pagerE'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		//autoheight : true,
		height : 500, //$("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var args = new Object();
		    args['eaiBzwkDstcd']  = rowData['EAIBZWKDSTCD'];
		    args['msgDpstYMS']    = rowData['MSGDPSTYMS'];
		    args['logPrcssSerno'] = rowData['LOGPRCSSSERNO'];
		    args['eaiSvcSerno']   = rowData['EAISVCSERNO'];
		    
		    /* var url2 = '<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
		    url2 = url2 + "?cmd=DETAIL";
		    showModal(url2,args,810,1218); */
		    var activeTab = $("ul.tabs li.active").attr("rel");
		    
		    var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
		    url2 = url2 + "?cmd=DETAIL";
            url2 = url2 + '&menuId='+'${param.menuId}';
            url2 = url2 + '&page=1';
	    	url2 = url2 + '&returnUrl='+getReturnUrl();
	    	url2 = url2 + '&' + getSearchUrl();
	    	url2 = url2 + '&activeTab=' + activeTab;
		    url2 = url2 + "&bjobDmndMsgID="    + rowData['BJOBDMNDMSGID'];
		    url2 = url2 + "&bjobDmndSubMsgID=" + rowData['BJOBDMNDSUBMSGID'];
		    goNav(url2);

		    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
		    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
		    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
		    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
		    //goNav(url2);
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		},			
	    loadComplete:function (d){
	    	//$("#grid").tuiTableRowSpan("0");
	    	resizeJqGridWidth('gridE','tabE','1500');
	    },
        loadError: function (jqXHR, textStatus, errorThrown) {
       		var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},
    	loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		}	
	});
 		
	$('#gridF').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.bzwkdName")%>',
                   '<%=localeMessage.getString("transactionStatus.osidInst")%>',
		             '<%=localeMessage.getString("transactionStatus.groupType")%>',
                   '<%=localeMessage.getString("transactionStatus.msgDivCode")%>',
		             '<%=localeMessage.getString("transactionStatus.jobType")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
                   '<%=localeMessage.getString("transactionStatus.sendStatus")%>',
                   '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.endPlan")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'  , align : 'left'   , hidden:true },
		             { name : 'BJOBBZWKNAME'      , align : 'left'   , width:'200' },
		             { name : 'OSIDINSTINAME'     , align : 'left'   , width:'200' },
		             { name : 'GROUPCOCD'         , align : 'left'   , width:'146' , hidden:true },
		             { name : 'BJOBTRANDSTCDNAME' , align : 'left'   , width:'100' },
		             { name : 'SENDRECVYN'        , align : 'center' , width:'70' , formatter: sendRecvFormat},
		             { name : 'INFID'             , align : 'left'   , width:'120' },
                   { name : 'TRANPRCSSDSTCD'    , align : 'center' , width:'70' , formatter: statusFormat },
                   { name : 'SNDRCVSTARTHMS'    , align : 'center' , width:'70' , formatter: timeFormat },
                   { name : 'SNDRCVENDHMS'      , align : 'center' , width:'70' , formatter: timeFormat }
		              ],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pagerF'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		height : 500, //$("#container").height(),
		width : 1500,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var args = new Object();
		    args['eaiBzwkDstcd']  = rowData['EAIBZWKDSTCD'];
		    args['msgDpstYMS']    = rowData['MSGDPSTYMS'];
		    args['logPrcssSerno'] = rowData['LOGPRCSSSERNO'];
		    args['eaiSvcSerno']   = rowData['EAISVCSERNO'];
		    
		    /* var url2 = '<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
		    url2 = url2 + "?cmd=DETAIL";
		    showModal(url2,args,810,1218); */
		    var activeTab = $("ul.tabs li.active").attr("rel");
		    
		    var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
		    url2 = url2 + "?cmd=DETAIL";
            url2 = url2 + '&menuId='+'${param.menuId}';
            url2 = url2 + '&page=1';
	    	url2 = url2 + '&returnUrl='+getReturnUrl();
	    	url2 = url2 + '&' + getSearchUrl();
		    url2 = url2 + '&activeTab=' + activeTab;
		    url2 = url2 + "&bjobDmndMsgID="    + rowData['BJOBDMNDMSGID'];
		    url2 = url2 + "&bjobDmndSubMsgID=" + rowData['BJOBDMNDSUBMSGID'];
		    goNav(url2);

		    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
		    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
		    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
		    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
		    //goNav(url2);
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		
		},			
	    loadComplete:function (d){
	    	//$("#grid").tuiTableRowSpan("0");
	    	resizeJqGridWidth('gridF','tabF','1500');
	    },
	    loadError: function (jqXHR, textStatus, errorThrown) {
       		var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},
    	loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		}	
	});

	$('#gridQ').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.bzwkdName")%>',
		             '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.msgDivCode")%>',
		             '<%=localeMessage.getString("transactionStatus.jobType")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
		             '<%=localeMessage.getString("transactionStatus.sendStatus")%>',
                   '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.endPlan")%>',
		             '<%=localeMessage.getString("transactionStatus.msgCreatTime")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'  , align : 'left'   , hidden:true },
		             { name : 'BJOBBZWKNAME'      , align : 'left'   , width:'200' },
		             { name : 'OSIDINSTINAME'     , align : 'left'   , width:'200' },
		             { name : 'BJOBTRANDSTCDNAME' , align : 'left'   , width:'100' },
		             { name : 'SENDRECVYN'        , align : 'center' , width:'70' , formatter: sendRecvFormat},
		             { name : 'INFID'             , align : 'left'   , width:'120' },
		             { name : 'TRANPRCSSDSTCD'    , align : 'center' , width:'70' , formatter: statusFormat },
                   { name : 'SNDRCVSTARTHMS'    , align : 'center' , width:'70', formatter: timeFormat},
                   { name : 'SNDRCVENDHMS'      , align : 'center' , width:'70', formatter: timeFormat},
		             { name : 'BJOBDMNDMSGCRETNHMS', align : 'center' , width:'159', formatter: timeStampFormat }
		              ],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pagerQ'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		height : 500, //$("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var args = new Object();
		    args['eaiBzwkDstcd']  = rowData['EAIBZWKDSTCD'];
		    args['msgDpstYMS']    = rowData['MSGDPSTYMS'];
		    args['logPrcssSerno'] = rowData['LOGPRCSSSERNO'];
		    args['eaiSvcSerno']   = rowData['EAISVCSERNO'];
		    
		    /* var url2 = '<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
		    url2 = url2 + "?cmd=DETAIL";
		    showModal(url2,args,810,1218); */
		    var activeTab = $("ul.tabs li.active").attr("rel");
		    
		    var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
		    url2 = url2 + "?cmd=DETAIL";
            url2 = url2 + '&menuId='+'${param.menuId}';
            url2 = url2 + '&page=1';
	    	url2 = url2 + '&returnUrl='+getReturnUrl();
	    	url2 = url2 + '&' + getSearchUrl();
		    url2 = url2 + '&activeTab=' + activeTab;
		    url2 = url2 + "&bjobDmndMsgID="    + rowData['BJOBDMNDMSGID'];
		    url2 = url2 + "&bjobDmndSubMsgID=" + rowData['BJOBDMNDSUBMSGID'];
		    goNav(url2);

		    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
		    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
		    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
		    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
		    //goNav(url2);
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		
		},			
	    loadComplete:function (d){
	    	//$("#grid").tuiTableRowSpan("0");
	    	resizeJqGridWidth('gridQ','tabQ','1500');
	    },
	    loadError: function (jqXHR, textStatus, errorThrown) {
       		var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},
    	loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		}
		
	});
	
	$('#gridS').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.bzwkdName")%>',
                   '<%=localeMessage.getString("transactionStatus.osidInst")%>',
                   '<%=localeMessage.getString("transactionStatus.msgDivCode")%>',
		             '<%=localeMessage.getString("transactionStatus.jobType")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
		             '<%=localeMessage.getString("transactionStatus.fileName")%>',
		             '<%=localeMessage.getString("transactionStatus.fileSize")%>',
		             '<%=localeMessage.getString("transactionStatus.progressRate")%>(%)',
		             '<%=localeMessage.getString("transactionStatus.progSize")%>',
		             '<%=localeMessage.getString("transactionStatus.sendStatus")%>',
                   '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.endPlan")%>',
		             '<%=localeMessage.getString("transactionStatus.tranStartTime")%>',
		             '<%=localeMessage.getString("transactionStatus.tranEndTime")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'  , align : 'left'   , hidden:true },
		             { name : 'BJOBBZWKNAME'      , align : 'left'   , width:'200' },
		             { name : 'OSIDINSTINAME'     , align : 'left'   , width:'200' },
		             { name : 'BJOBTRANDSTCDNAME' , align : 'left'   , width:'100' },
		             { name : 'SENDRECVYN'        , align : 'center' , width:'70'  , formatter: sendRecvFormat},
		             { name : 'INFID'             , align : 'left'   , width:'120' },
		             { name : 'SNDRCVFILENAME'    , align : 'left'   , width:'200' },
		             { name : 'SNDRCVFILESIZE'    , align : 'right'  , width:'70'  , formatter: 'integer' },
		             { name : 'RATE'              , align : 'right'  , width:'70'  },
		             { name : 'CURRENTFILESIZE'   , align : 'right'  , width:'70'  , formatter: 'integer' },
		             { name : 'TRANPRCSSDSTCD'    , align : 'center' , width:'70'  , formatter: statusFormat },
                   { name : 'SNDRCVSTARTHMS'    , align : 'center' , width:'70'  , formatter: timeFormat , hidden:true},
                   { name : 'SNDRCVENDHMS'      , align : 'center' , width:'70'  , formatter: timeFormat , hidden:true},
		             { name : 'TRANSTARTHMS'      , align : 'center' , width:'159' , formatter: timeStampFormat },
		             { name : 'TRANENDHMS'        , align : 'center' , width:'159' , formatter: timeStampFormat, hidden:true }
		              ],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pagerS'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		height : 500, //$("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var args = new Object();
		    args['eaiBzwkDstcd']  = rowData['EAIBZWKDSTCD'];
		    args['msgDpstYMS']    = rowData['MSGDPSTYMS'];
		    args['logPrcssSerno'] = rowData['LOGPRCSSSERNO'];
		    args['eaiSvcSerno']   = rowData['EAISVCSERNO'];
		    
		    /* var url2 = '<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
		    url2 = url2 + "?cmd=DETAIL";
		    showModal(url2,args,810,1218); */
		    var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
		    var activeTab = $("ul.tabs li.active").attr("rel");
		    
		    url2 = url2 + "?cmd=DETAIL";
            url2 = url2 + '&menuId='+'${param.menuId}';
            url2 = url2 + '&page=1';
	    	url2 = url2 + '&returnUrl='+getReturnUrl();
	    	url2 = url2 + '&' + getSearchUrl();
		    url2 = url2 + '&activeTab=' + activeTab;
		    url2 = url2 + "&bjobDmndMsgID="    + rowData['BJOBDMNDMSGID'];
		    url2 = url2 + "&bjobDmndSubMsgID=" + rowData['BJOBDMNDSUBMSGID'];
		    goNav(url2);

		    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
		    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
		    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
		    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
		    //goNav(url2);
		},
		//그리드 헤더 화살표 삭제(정렬X)
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		
		},			
	    loadComplete:function (d){
	    	//$("#grid").tuiTableRowSpan("0");
	    	resizeJqGridWidth('gridS','tabS','1500');
	    },
	    loadError: function (jqXHR, textStatus, errorThrown) {
       		var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},
    	loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		}	
		
	});

	$('#gridA').jqGrid({
		datatype : "json",
		mtype : 'POST',
		colNames : [ 'UUID',
		             'SUBUUID',
		             '<%=localeMessage.getString("transactionStatus.bzwkdName")%>',
                   '<%=localeMessage.getString("transactionStatus.osidInst")%>',
		             '<%=localeMessage.getString("transactionStatus.groupType")%>',
		             '<%=localeMessage.getString("transactionStatus.schedule")%>',
                   '<%=localeMessage.getString("transactionStatus.msgDivCode")%>',
		             '<%=localeMessage.getString("transactionStatus.jobType")%>',
		             '<%=localeMessage.getString("transactionStatus.infId")%>',
		             '<%=localeMessage.getString("transactionStatus.fileName")%>',
		             '<%=localeMessage.getString("transactionStatus.fileSize")%>',
		             '<%=localeMessage.getString("transactionStatus.sendStatus")%>',
                   '<%=localeMessage.getString("transactionStatus.beginPlan")%>',
                   '<%=localeMessage.getString("transactionStatus.endPlan")%>',
		             '<%=localeMessage.getString("transactionStatus.tranStartTime")%>',
		             '<%=localeMessage.getString("transactionStatus.tranEndTime")%>'
		              ],
		colModel : [ { name : 'BJOBDMNDMSGID'     , align : 'left'   , hidden:true },
		             { name : 'BJOBDMNDSUBMSGID'  , align : 'left'   , hidden:true },
		             { name : 'BJOBBZWKNAME'      , align : 'left'   , width:'150' },
		             { name : 'OSIDINSTINAME'     , align : 'left'   , width:'150' },
		             { name : 'GROUPCOCD'         , align : 'left'   , width:'146' , hidden:true },
                   { name : 'BJOBMSGSCHEID'     , align : 'left'   , width:'150' },
		             { name : 'BJOBTRANDSTCDNAME' , align : 'left'   , width:'100' },
		             { name : 'SENDRECVYN'        , align : 'center' , width:'70' , formatter: sendRecvFormat},
		             { name : 'INFID'             , align : 'left'   , width:'120' },
		             { name : 'SNDRCVFILENAME'    , align : 'left'   , width:'300' },
		             { name : 'SNDRCVFILESIZE'    , align : 'right'  , width:'70' , formatter: 'integer' },
		             { name : 'TRANPRCSSDSTCD'    , align : 'center' , width:'70' , formatter: statusFormat },
                   { name : 'SNDRCVSTARTHMS'    , align : 'center' , width:'70', formatter: timeFormat},
                   { name : 'SNDRCVENDHMS'      , align : 'center' , width:'70', formatter: timeFormat},
		             { name : 'TRANSTARTHMS'      , align : 'center' , width:'159', formatter: timeStampFormat },
		             { name : 'TRANENDHMS'        , align : 'center' , width:'159', formatter: timeStampFormat }
		              ],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pagerA'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		rowList : eval('[${rmsDefaultRowList}]'),
		height : 500,  // $("#container").height(),
		autowidth : true,
		viewrecords : true,
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
		    var args = new Object();
		    args['bjobDmndMsgID']    = rowData['BJOBDMNDMSGID'];
		    args['bjobDmndSubMsgID'] = rowData['BJOBDMNDSUBMSGID'];
		    if ( args['bjobDmndMsgID'] == null || args['bjobDmndMsgID'] == ''  || args['bjobDmndSubMsgID'] == null || args['bjobDmndSubMsgID'] == ''){
		    	alert ('<%=localeMessage.getString("transactionStatus.alert1")%>');
		    	return;
		    }
		    
		    var url2 = '<c:url value="/bap/transaction/transactionStatusMan.view" />';
		    var activeTab = $("ul.tabs li.active").attr("rel");
		    
		    url2 = url2 + "?cmd=DETAIL";
            url2 = url2 + '&menuId='+'${param.menuId}';
            url2 = url2 + '&page=1';
	    	url2 = url2 + '&returnUrl='+getReturnUrl();
	    	url2 = url2 + '&' + getSearchUrl();
		    url2 = url2 + '&activeTab=' + activeTab;
		    url2 = url2 + "&bjobDmndMsgID="    + rowData['BJOBDMNDMSGID'];
		    url2 = url2 + "&bjobDmndSubMsgID=" + rowData['BJOBDMNDSUBMSGID'];

		    goNav(url2);
		},
		//그리드 헤더 화살표 삭제(정렬X)
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		
		},		
	    loadComplete:function (d){
	    	//$("#grid").tuiTableRowSpan("0");
			resizeJqGridWidth('gridA','tabA','1500');
	    },
	    loadError: function (jqXHR, textStatus, errorThrown) {
       		var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},
    	loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		}	
	});
	
	resizeJqGridWidth('gridE','tabE','1500');
	resizeJqGridWidth('gridF','tabF','1500');
	resizeJqGridWidth('gridQ','tabQ','1500');
	resizeJqGridWidth('gridS','tabS','1500');
	resizeJqGridWidth('gridA','tabA','1500');

	$("#btn_search").click(function(){
		var activeTab = $("ul.tabs li.active").attr("rel");
      detail(url,activeTab);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
	init(url, detail);
	
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
	
	//대시보드 파라메터
	var dashParam1 = localStorage.getItem("searchProcessType");
	var dashParam2 = localStorage.getItem("searchStatus");
	
	if(dashParam1 != null){
		$("select[name=searchProcessType]").val(dashParam1);
		localStorage.removeItem("searchProcessType");
		dashParam1 = null;		
	}
	if(dashParam2 != null){
		$("select[name=searchStatus]").val(dashParam2);
		localStorage.removeItem("searchStatus");
		dashParam2 = null;		
	}
	
	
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
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	
				</div>
				<div class="title"><%=localeMessage.getString("transactionStatus.title")%></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
                      <!-- 업무구분명 -->
                     <th style="width:100px;"><%=localeMessage.getString("transactionStatus.bzwkdName")%></th>
							<td style="width:200px;">
								<div class="select-style">	
									<select type="text" name="searchBjobBzwkDstcd" value="${param.searchBjobBzwkDstcd}">
									</select>
								</div>									
							</td>
                     <!-- 대외기관 -->
                     <th style="width:100px;"><%=localeMessage.getString("transactionStatus.osidInst")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select type="text" name="searchOsidInstiDstcd" value="${param.searchOsidInstiDstcd}">
									</select>
								</div>
							</td>
							<!-- 검색구분 -->
							<th style="width:100px;"><%=localeMessage.getString("transactionStatus.searchType")%></th>
							<td style="width:300px;">
								<div class="select-style" style="display:inline-block; width:30%;">
									<select type="text" name="searchGb" value="${param.searchGb}">
                              <option value="FILE"><%=localeMessage.getString("transactionStatus.msgDivCode")%></option>
										<option value="UUID">UUID</option>
										<option value="SUBUUID">SUBUUID</option>
                              <option value="INFID">INFID</option>
									</select>
								</div>	
								<input type="text" name="searchText" value="${param.searchText}" style="width:65%;">
							</td>							
						</tr>
						<tr>
							<!-- 송수신구분 -->
							<th style="width:100px;"><%=localeMessage.getString("transactionStatus.jobType")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select type="text" name="searchProcessType" value="${param.searchProcessType}">
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="S"><%=localeMessage.getString("transactionStatus.send")%></option>
										<option value="R"><%=localeMessage.getString("transactionStatus.recv")%></option>
									</select>
								</div>
							</td>
							<!-- 전송상태 -->
							<th style="width:100px;"><%=localeMessage.getString("transactionStatus.sendStatus")%></th>
							<td style="width:200px;">
								<div class="select-style">
									<select type="text" name="searchStatus" value="${param.searchStatus}">
										<option value="A"><%=localeMessage.getString("combo.all")%></option>
										<option value="L"><%=localeMessage.getString("transactionStatus.opt1")%></option>
										<option value="F"><%=localeMessage.getString("transactionStatus.opt2")%></option>
										<option value="Q"><%=localeMessage.getString("transactionStatus.opt3")%></option>
										<option value="S"><%=localeMessage.getString("transactionStatus.start")%></option>
										<option value="T"><%=localeMessage.getString("transactionStatus.opt4")%></option>
										<option value="E"><%=localeMessage.getString("transactionStatus.errEnd")%></option>
										<option value="C"><%=localeMessage.getString("transactionStatus.CustomerStop")%></option>
										<option value="N"><%=localeMessage.getString("transactionStatus.noFile")%></option>
									</select>
								</div>
							</td>
							<!-- 거래기간 -->
							<th style="width:100px;"><%=localeMessage.getString("transactionStatus.tranPeriod")%></th>
							<td style="width:300px;">
								<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" maxlength="10" value="${param.searchStartYYYYMMDD}" size="10" style="width:80px;">
								<input type="text" name="searchStartHHMM" maxlength="8" value="${param.searchStartHHMM}" size="8" style="width:80px;"> ~
								<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" maxlength="10" value="${param.searchEndYYYYMMDD}" size="10" style="width:80px;">
								<input type="text" name="searchEndHHMM" maxlength="8" value="${param.searchEndHHMM}" size="8" style="width:80px;">
								<input type="hidden" name="searchStartTime" value="20170201000000">
								<input type="hidden" name="searchEndTime" value="20170201235959">
							</td> 
						</tr>
					</tbody>
				</table>
				<div id="container-1" >
					<ul class="tabs">
						<li rel="tabE"><%=localeMessage.getString("transactionStatus.tabE")%></li>
						<li rel="tabF"><%=localeMessage.getString("transactionStatus.opt2")%></li>
						<li rel="tabQ"><%=localeMessage.getString("transactionStatus.opt3")%></li>
						<li rel="tabS"><%=localeMessage.getString("transactionStatus.start")%></li>
						<li class="active" rel="tabA"><%=localeMessage.getString("transactionStatus.transStatus")%></li>
					</ul>
					<div class="tab_container" id="tab_container">
						<div id="tabE" class="tab_content">
							<table id="gridE" ></table>
							<div id="pagerE"></div>
						</div>
						<div id="tabF" class="tab_content">
							<table id="gridF" ></table>
							<div id="pagerF"></div>
						</div>
						<div id="tabQ" class="tab_content">
							<table id="gridQ" ></table>
							<div id="pagerQ"></div>							
						</div>
						<div id="tabS" class="tab_content">
							<table id="gridS" ></table>
							<div id="pagerS"></div>							
						</div>
						<div id="tabA" class="tab_content">
							<table id="gridA" ></table>
							<div id="pagerA"></div>							
						</div>
					</div>					
				</div>			
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

