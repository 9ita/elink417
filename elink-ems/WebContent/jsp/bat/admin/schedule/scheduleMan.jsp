<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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

var url      = '<c:url value="/bat/admin/schedule/scheduleMan.json" />';
var url_view = '<c:url value="/bat/admin/schedule/scheduleMan.view" />';

var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
var devSvr		= <%=SystemUtil.isDevServer()%>;
var prdSvr		= <%=SystemUtil.isProdServer()%>;
var stgSvr		= <%=SystemUtil.isStagingServer()%>;
var svrType		= '';

	function init( callback ) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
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
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		
       //if("${param.searchEaiBzwkDstcd}" != "") {
       //   postData["searchEaiBzwkDstcd"]="${param.searchEaiBzwkDstcd}";
       //   $("select[name=searchEaiBzwkDstcd]").val(postData["searchEaiBzwkDstcd"]).attr("selected","selected");
       //}
       //if("${param.searchBatchType}" != "") {
       //   postData["searchBatchType"]="${param.searchBatchType}";
       //   $("select[name=searchBatchType]").val(postData["searchBatchType"]).attr("selected","selected");
       //}
       //if("${param.searchThisMsgScheDesc}" != "") {
       //   postData["searchThisMsgScheDesc"]="${param.searchThisMsgScheDesc}";
       //   $("select[name=searchThisMsgScheDesc]").val(postData["searchThisMsgScheDesc"]).attr("selected","selected");
       //}
       
      $("#grid").setGridParam({ url:url,postData: postData, datatype:"json" }).trigger("reloadGrid");
	}

	function dateFormater(cellvalue, options, rowObject){
		if (cellvalue==null|| cellvalue==undefined) return "";
		if (cellvalue.trim().length !=4) return "";
		var display = "";
		display=display+cellvalue.substr(0,2)+":";
		display=display+cellvalue.substr(2,2);
	
		return display;
	}	

$(document).ready(function() {	

	if(devSvr) {
		svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
      colNames:['<%=localeMessage.getString("cron.schedId")%>',
				  '<%=localeMessage.getString("batSchedule.name")%>',
              	  '<%=localeMessage.getString("batSchedule.type")%>',
                  '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
                  '<%=localeMessage.getString("common.startTime")%>',
                  '<%=localeMessage.getString("common.endTime")%>',
                  '<%=localeMessage.getString("batSchedule.interval")%>',
                  'CRON EXP',
                  '<%=localeMessage.getString("batInterfaceMan.useYn")%>'
                  ],
		colModel:[
				{ name : 'BJOBMSGSCHEID'  , align:'center' ,width:65  },
				{ name : 'THISMSGSCHEDESC', align:'left'   },
				{ name : 'SCHEKIND'       , align:'center',width:50 ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == 'T' ) {
				                 	return 'timer';
                                 } else if ( cellvalue == 'F' ) {
				                 	return 'polling';
                                 } else if ( cellvalue == 'D' ) {
                                return 'Daily';
                                 } else if ( cellvalue == 'C' ) {
                                return 'CRON';
                                 } else {
                                  	return cellvalue;
                                 }
                              }
				},
            { name : 'BATCHTYPE'  , align:'center' ,width:50  , hidden: true,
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
				{ name : 'SNDRCVSTARTHMS'  , align:'center', width:50 , formatter: dateFormater },
				{ name : 'SNDRCVENDHMS'    , align:'center', width:50 , formatter: dateFormater },
				{ name : 'DAYCYCLETIME'    , align:'center', width:50 , formatter: dateFormater },
            { name : 'CRONEXP'          , align:'center', width:50 },
				{ name : 'THISMSGUSEYN'    , align:'center' ,width:50 ,
				  formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '<%=localeMessage.getString("combo.usey")%>';
                                 } else {
                                  	return '<span style="color:red"><%=localeMessage.getString("combo.usen")%></span>';
                                 }
                              }
				}],
        jsonReader: {
             repeatitems:false
        },	          
		pager : $('#pager'),
		
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
 		multiselect: true,
		multiboxonly: false,		
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var bjobMsgScheID = rowData['BJOBMSGSCHEID'];
            var workGrpCd = rowData['WORKGRPCD'];
            var url2 = url_view;
            url2 = url2 + '?cmd=DETAIL';
            url2 = url2 + '&page='+$(this).getGridParam("page");
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
			//검색값
            url2 = url2 + '&'+getSearchUrl();
            //key값
            url2 = url2 + '&bjobMsgScheID='+bjobMsgScheID;
            url2 = url2 + '&workGrpCd='+workGrpCd;
            goNav(url2);
        },
        loadComplete: function() {
            var rows = $(this).getDataIDs();
            for (var i = 0; i < rows.length; i++) {
                var cronVal = $("#grid").getCell(rows[i], 'SCHEKIND');
                var $row = $("#" + rows[i]);
                if (cronVal == 'CRON') {
                    $row.find("td:nth-child(6), td:nth-child(7), td:nth-child(8)").css("background-color", "#888888");
                } else {
                    $row.find("td:nth-child(9)").css("background-color", "#888888");
                }
            }
        },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}	
    	}
	});
	
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 = url2 + '?cmd=DETAIL';
		url2 = url2 + '&page=1';
		url2 = url2 + '&returnUrl='+getReturnUrl();
        url2 = url2 + '&menuId='+'${param.menuId}';
		//검색값
        url2 = url2 + '&'+getSearchUrl();

        goNav(url2);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	$("#btn_delete").click(function() {
		
		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("삭제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;			
		
		var bjobMsgScheIDList = [];
		for (var i = 0; i <data.length; i++) {
			bjobMsgScheIDList.push(data[i]["BJOBMSGSCHEID"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DELETE"
		});
		postData.push({
			name : "bjobMsgScheIDList",
			value : bjobMsgScheIDList
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert(data.length+"건의 스케쥴이 삭제 되었습니다.");
				$("#btn_search").click();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	
	$("img[id=btn_clone_"+svrType+"]").click(function() {

		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("복사 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "복사하시겠습니까?" ) != true ) return;
		
		var bjobMsgScheIDList = [];
		for (var i = 0; i <data.length; i++) {
			bjobMsgScheIDList.push(data[i]["BJOBMSGSCHEID"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "bjobMsgScheIDList",
			value : bjobMsgScheIDList
		});
		postData.push({
			name : "svrType",
			value : svrType
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
 				if (args.result != "" && args.error == "") {
					alert("스케쥴 "+data.length+"건이 복사되었습니다.");
				} else if (args.error != "") {
					if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
						alert("일부 스케쥴이 이미 존재하여 복사되지 않었습니다.");
					} else {
						alert("오류가 발생하여 일부 스케쥴이 복사되지 않았습니다. 오류 : "+args.error);
					}
				}
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
	});
	
	buttonControl();
	init(detail);
	
	if(devSvr) {
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_prod");
		setBtnHide(roleString, "admin", "btn_clone_stg");
	} else if (stgSvr){
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, "admin", "btn_clone_prod");			
	} else if (prdSvr){
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, " ", "btn_clone_dev");
	} else {
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, "admin", "btn_clone_dev");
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
					<button type="button" class="cssbtn" id="btn_new" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
                    <button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%=localeMessage.getString("batSchedule.title")%><span class="tooltip">EAI 배치 시스템에서 사용하는 작업 스케쥴 목록</span></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:10%;"><%=localeMessage.getString("eaiMsg.bizCode")%></th>
							<td style="width:15%;">
								<div class="select-style" style="width: 100%;">
									<select name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
									</select>
								</div>
							</td>
							<th style="width:10%;"><%=localeMessage.getString("cron.schedId")%></th>
							<td style="width:15%;">
								<input type="text" name="searchBjobMsgScheId" value="${param.searchBjobMsgScheId}">
							</td>
							<th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.useYn")%></th>
							<td style="width:15%;">
								<div class="select-style">							
									<select name="searchThisMsgUseYn" readonly="readonly" >
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
									</select>
								</div>								
							</td>
							</tr><tr>
							<!-- <th style="width:100px;">스케쥴명</th>
							<td>
								<input type="text" name="searchThisMsgScheDesc" value="${param.searchThisMsgScheDesc}">
							</td> -->
							<th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td style="width:15%;">
								<div class="select-style">
									<select name="searchBatchType" value="${param.searchBatchType}">
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="FF">FILE2FILE</option>
                              <option value="DD">DB2DB</option>
                              <option value="FD">FILE2DB</option>
                              <option value="DF">DB2FILE</option>                           
									</select>
								</div><!-- end.select-style -->		
							</td>
							<th style="width:10%;"><%=localeMessage.getString("batAdapterMan.ifId")%></th>
							<td style="width:15%;">
								<input type="text" name="searchIntfId" value="${param.searchIntfId}">
							</td>
							<th style="width:10%;"></th>
							<td style="width:15%;"></td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>