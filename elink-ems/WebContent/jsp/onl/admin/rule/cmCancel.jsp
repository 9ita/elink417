<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");

	request.setCharacterEncoding("UTF-8");

%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">

<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url			= '<c:url value="/onl/admin/rule/cmCancel.json"/>';
var url_view	= '<c:url value="/onl/admin/rule/cmCancel.view"/>';
var url_excel	= '<c:url value="/onl/admin/rule/cmCancel.excel"/>';
var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
var devSvr		= <%=SystemUtil.isDevServer()%>;
var selectName = "searchBzwkDstcd";
function dateFormater(cellvalue, options, rowObject){
	if (cellvalue==null|| cellvalue==undefined) return "";
	if (cellvalue.trim().length < 16) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"-";
	display=display+cellvalue.substr(4,2)+"-";
	display=display+cellvalue.substr(6,2)+" ";

	display=display+cellvalue.substr(8,2)+":";
	display=display+cellvalue.substr(10,2)+":";
	display=display+cellvalue.substr(12,2)+".";
	display=display+cellvalue.substr(14,2);
	
	return display;
}	
function init (){
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {cmd : "LIST_INIT_COMBO"},
		success:function(json){
			new makeOptions("BIZCODE","BIZDESC").setObj($("select[name=searchBzwkDstcd]")).setNoValueInclude(true)
					.setNoValue("", "선택안함").setData(json.bizList).setFormat(codeName3OptionFormat).rendering();
			setSearchable(selectName);
		}
	});
}

function fnPkgNum(bzwkDstcd){
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {cmd : "LIST_PKG_COMBO", searchBzwkDstcd : bzwkDstcd},
		success:function(json){
			new makeOptions("CMID","TITLE").setObj($("select[name=searchPkgNum]")).setData(json.cmList).setFormat(codeName3OptionFormat).rendering();
		},
		error:function(e){
			alert(e.responseJSON.errorMsg);
		}
	});
}

function formatter (cellvalue, options, rowObject){
	if(cellvalue==0){
		return "신규("+cellvalue+")";
	}else if(cellvalue>0){
		return "수정("+cellvalue+")";
	}
}	
$(document).ready(function() {	
	init();
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		colNames:['<%=localeMessage.getString("cmCancel.cmPackNm")%>',
                  '<%=localeMessage.getString("cmCancel.rescNm")%>',
                  '<%=localeMessage.getString("cmCancel.rescVs")%>',
                  '<%=localeMessage.getString("cmCancel.rvDt")%>',
                  '<%=localeMessage.getString("cmCancel.genId")%>',
                  '<%=localeMessage.getString("cmCancel.devConfmSts")%>',
                  '<%=localeMessage.getString("cmCancel.stgDepSts")%>',
                  '<%=localeMessage.getString("cmCancel.rescPath")%>'
                  ],
		colModel:[
				{ name : 'PKGNUMBER'  , align:'center', sortable:false , width : "50"},
				{ name : 'FILENAME' , align:'left'  },
				{ name : 'VERSION'      , align:'center'  , width : "50", formatter:formatter},
				{ name : 'MODYDATE'      , align:'center' , width : "50" },
				{ name : 'USERID'  , align:'center'  ,width : "50"},
				{ name : 'DEVLOCK'  , align:'center'  ,width : "50"},
				{ name : 'CMSTATUS'  , align:'center'  ,width : "50" ,editoptions:{value:"true:배포;false:미배포"}, formatter:"select"},
				{ name : 'PATH'  , align:'center'  ,width : "50"}
				],
		treeGridModel: "adjacency",
        jsonReader: {
			 root : "cmList",
             repeatitems:false
        },	          
		rowNum : 10000,
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		multiselect: true,
		multiboxonly: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});			
			}
		},
		loadComplete:function (d){
			$("#cb_grid").attr("disabled","");
			if((!d.cmList.length>0) && d.status=="fail"){
				alert(d.message);
			}else{
				var devLock = d.cmList[0].DEVLOCK;	//개발확정여부는 패키지별로임
				if(devLock=="Y"){
					alert("개발확정이 된 패키지 입니다.");
					var cbs = $(".jqgrow>td>input.cbox",$("#grid")[0]);
					cbs.attr("disabled","disabled");
					cbs.click(function(){
						return;
					});
					$("#cb_grid").attr("disabled","disabled");
				}
			}
		},loadError: function (jqXHR, textStatus, errorThrown) {
        	alert(jqXHR.responseText);
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
    	},loadBeforeSend : function (xhr,settings){
			if(this.p.url ==null || this.p.url == ""){
				this.p.loadBeforeSend = null;
				return false;
			}
		},onSelectRow: function(rowId) {
			var rowData = $(this).getRowData(rowId);
			if(rowData['DEVLOCK']=="Y"){
				$("#jqg_grid_"+rowId).prop("checked","");
			}
		}
	});
	
	resizeJqGridWidth('grid','content_middle','1000');
	
	$("#btn_search").click(function(){
		var bzwkDstcd = $('select[name=searchBzwkDstcd]').val();
		var pkgNum = $('#pkgNum').val();
		if(!bzwkDstcd){
			alert("AP코드를 선택해 주세요");
			return;
		}
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam( {url :url ,postData: { cmd : 'LIST', searchBzwkDstcd : $.trim(bzwkDstcd) ,searchPkgNum : pkgNum } }).trigger("reloadGrid");

	});
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        gridToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'CM Cancel');
		return false;
	});
	
	$("#bzwkDstcd").change(function(){
		$("#pkgNum").empty();
		var bzwkDstcd = $(this).val();
		if(!bzwkDstcd) return;
		fnPkgNum($.trim(bzwkDstcd));
	});
	$("#btn_cancel").click(function(){
		var id = "grid";
		var chkArr = new Array();
		var statusArr = new Array();
		var sevrDstcdArr = new Array();
		var versionArr = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				var rowObject = $("#grid").getRowData(ids[i]);
				chkArr[chkcnt]=rowObject['FILENAME'];
				statusArr[chkcnt]=rowObject['CMSTATUS'];
				sevrDstcdArr[chkcnt]=rowObject['PATH'];
				var ver = rowObject['VERSION'];
				ver = ver.charAt(ver.length-2);
				versionArr[chkcnt]=ver;
				chkcnt++;
			}
		}
		if(chkcnt == 0){
			alert("자원이 선택되지 않았습니다."); return;
		}
		if(confirm("자원을 취소 하시겠습니까?")){  
			var apCode = $("#bzwkDstcd").val();
			var pkgNum = $("#pkgNum").val();
			
			var postData = [];
			postData.push({ name: "cmd" , value:"CHANGE_CANCEL"});
			postData.push({ name: "chkItems" , value : chkArr});
			postData.push({ name: "statusItems" , value : statusArr});
			postData.push({ name: "sevrDstcdItems" , value : sevrDstcdArr});
			postData.push({ name: "apCode" , value : $.trim(apCode)});
			postData.push({ name: "pkgNum" , value : $.trim(pkgNum)});
			postData.push({ name: "versionItems" , value : versionArr});
			$.ajax({  
				type : "POST",
				url:url,
				data:postData,
				success:function(json){
					alert("자원을 취소했습니다.");
					$("#btn_search").click();
				},
				error:function(e){
					alert(e.responseText);
					$("#btn_search").click();
				}
			});	
		}else{
			return false;
		}
		
	});
	//buttonControl();
	setBtnControl(roleString, "admin,dept_developer", "btn_cancel");
});

function setBtnControl(roleString, condiVal, compoId)
{
	var strRole		= roleString;
	var strVal		= condiVal;
	var arrRoleID	= strRole.split(',');
	var arrVal		= strVal.split(',');
	var flag		= false;
	
	$(arrRoleID).each(function(i, role) {
		$(arrVal).each(function(j, val) {
			if (role == val) {
				flag = true;
				return false;
			}
		});
	});
	if(flag)
		$("#"+compoId).show();
	else
		$("#"+compoId).hide();
}
 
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
					<%-- <img id="btn_excel" src="<c:url value="/img/btn_excel.png"/>" level="W" status="DETAIL"/> --%>
					
<%-- 					<img id="btn_cancel" src="<c:url value="/img/btn_cancel.png"/>" level="W" status="DETAIL"/> --%>
<%-- 					<img id="btn_search" src="<c:url value="/img/btn_search.png"/>" alt="" level="R" />	 --%>
					
					<button type="button" class="cssbtn" id="btn_cancel" level="W" status="DETAIL"><i class="material-icons">close</i> <%= localeMessage.getString("button.cancel") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
				</div>
				<div class="title"><%=localeMessage.getString("cmCancel.title")%></div>
				<form id="ajaxForm"  onsubmit="return false;">
				<input type="hidden" id="testPath" style="width:50%">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th width="15%"><%=localeMessage.getString("cmCancel.bizClaCd")%></th>
								<td width="35%">
									<div class="select-style"><select id="bzwkDstcd" name="searchBzwkDstcd" value="${param.searchBzwkDstcd}"></div>
								</td>
								<th width="15%"><%=localeMessage.getString("cmCancel.cmPackNum")%></th>
								<td width="35%">
									<div class="select-style"><select id="pkgNum" name="searchPkgNum" value="${param.searchPkgNum}"></div>
								</td>
							</tr>
						</tbody>
					</table>
				</form>
				<table id="grid"></table>
				<div id="pager"></div>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
	<iframe name=excelDown width=0 height=0></iframe>
</html>

