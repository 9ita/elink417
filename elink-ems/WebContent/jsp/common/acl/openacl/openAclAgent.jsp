<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
	
	String userId = "";

	if(request.getAttribute("userId") != null){
		userId = (String)request.getAttribute("userId");
	}

%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/common/acl/openacl/openAclAgent.json" />';
var url2     = '<c:url value="/common/acl/openacl/openAcl.json" />';


var userId = '<%=userId%>';

function init(userId) {
	$.ajax({  
		type : "POST",
		url:url2,
		data:{cmd:'LIST_USER_INFO', userId : userId},
		success:function(json){
			$("#detail input").each(function(){
				var name = $(this).attr('name').toUpperCase();
				$(this).val(json[name]);
			});
			
			$("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
			
			$("input[name=searchStartYYYYMMDD]").each(function(){
				if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
					$(this).val(getBeforeDay('7'));
				}
			});
			
			$("input[name=searchEndYYYYMMDD]").each(function(){
				if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
					$(this).val(getToday());
				}
			});
			
			list();
			
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
	
}

// if ( ds_grd.NameString(i, "PyaccYn") == "h" )
// 	ds_grd.NameString(i, "PyaccYn") = "현장대리인 결재 전";
// else if ( ds_grd.NameString(i, "PyaccYn") == "b" )
// 	ds_grd.NameString(i, "PyaccYn") = "현장대리인 승인 거절";
// else if ( ds_grd.NameString(i, "PyaccYn") == "N"  || ds_grd.NameString(i, "PyaccYn") == "n" )
// 	ds_grd.NameString(i, "PyaccYn") = "팀장 결재 전";
// else if ( ds_grd.NameString(i, "PyaccYn") == "E"  || ds_grd.NameString(i, "PyaccYn") == "e")
// 	ds_grd.NameString(i, "PyaccYn") = "EAI 관리자 결재 전";
// else if ( ds_grd.NameString(i, "PyaccYn") == "F"  || ds_grd.NameString(i, "PyaccYn") == "f")
// 	ds_grd.NameString(i, "PyaccYn") = "팀장 승인 거절";
// else if ( ds_grd.NameString(i, "PyaccYn") == "Y"  || ds_grd.NameString(i, "PyaccYn") == "y")
// 	ds_grd.NameString(i, "PyaccYn") = "EAI 적용 완료";
// else if ( ds_grd.NameString(i, "PyaccYn") == "D"  || ds_grd.NameString(i, "PyaccYn") == "d")
// 	ds_grd.NameString(i, "PyaccYn") = "EAI 관리자 승인 거절";
function fontFormatterFunction(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	if (cellvalue=='N'){
		return "신규";
	}else{
		return "삭제";
	}
}

function fontFormatterFunction3(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	
	if (cellvalue=='h'){
		return "현장대리인 결재 전";
	}else if (cellvalue=='b'){
		return "<font color='#EECEE0'>현장대리인 승인 거절</font>";
	}else if (cellvalue=='N' || cellvalue=='n'){
		return "팀장 결재 전";
	}else if (cellvalue=='E' || cellvalue=='e'){
		return "EAI 관리자 결재 전";
	}else if (cellvalue=='F' || cellvalue=='f'){
		return "<font color='#EECEE0'>팀장 승인 거절</font>";
	}else if (cellvalue=='Y' || cellvalue=='y'){
		return  "<font color='#B4E5FF'>EAI 적용 완료</font>";
	}else if (cellvalue=='D' || cellvalue=='d'){
		return "<font color='#EECEE0'>EAI 관리자 승인 거절</font>";
	}
}

//결재승인 or 결재거부
function saveDB(appFlag){
	
	var params = new Array();
	var ids = $("#grid").jqGrid('getDataIDs');
	var chkcnt = 0;
	
	for(var i=0;i<ids.length;i++){
		if($("input:checkbox[id='jqg_grid_"+ids[i]+"']").is(":checked")){
			var rowObject = $("#grid").getRowData(ids[i]);
			params.push(rowObject);
			chkcnt++;
		}
	}
	
	if(chkcnt == 0){
		if(appFlag =='n'){
			alert("먼저 결재할 데이터를 체크해 주세요.");
		}else{
			alert('먼저 거절할 데이터를 체크해 주세요.!');
		}
		return false;
	}
	
	if(appFlag =='n'){
		if (confirm("자원을 결재해도 되겠습니까?    ")==false){
			return;
		}
	}else{
		if (confirm("자원을 승인 거절 하시겠습니까?   ")==false){
			return;
		}
	}
	
	var postData = [];
	postData.push({ name: "cmd" 		 , value:"UPDATE_AGENT_ACL"});
	postData.push({ name: "appFlag" 	 , value: appFlag});
	postData.push({ name: "gridData" 	 , value:JSON.stringify(params)});
	console.log(postData);
	
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : postData,
		success : function(json) {
			if(json.message == "success"){
				alert("결재 완료하였습니다");
				list();
			}else{
				alert("결재중 에러가 발생했습니다.");
			}
			
		},
		error : function(jqXHR, textStatus, errorThrown) {
			alert("error : "+jqXHR.status + " error : "+textStatus + " error : "+errorThrown);
		}
	});
}

function list(){
	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	$("input[name=searchStartDate]").val(start);
	$("input[name=searchEndDate]").val(end);
	
	var postData = getSearchForJqgrid("cmd","LIST_AGENT_APPRV_LIST"); //jqgrid에서는 object 로 
	postData["userId"] = userId;
	$("#grid").setGridParam({ postData: postData ,datatype:'json',page : "1"  }).trigger("reloadGrid");
}

$(document).ready(function() {	
	
	init(userId);
	
	var gridPostData = getSearchForJqgrid("cmd","LIST_AGENT_APPRV_LIST"); //jqgrid에서는 object 로 
	gridPostData["userId"] = userId;
	
	$('#grid').jqGrid({
		datatype:"local",
 		mtype: 'POST', 
   		url: url,
  		postData : gridPostData,
		colNames:['요청 직원명',
                  '요청 직원번호',
                  '신청업무코드',
                  '신청 종류',
                  '결재 상태',
                  '결재 요청일',
                  '결재 요청일'
                  ],
		colModel:[
				{ name : 'USERNAME'     , align:'left'	,sortable:false  },
				{ name : 'EMPNUM' 	    , align:'left'  },
				{ name : 'EAIBZWKDSTCD' , align:'left'  },
				{ name : 'PRCSSRSULTDSTCD'   , align:'left' ,formatter : fontFormatterFunction },
				{ name : 'PYACCYN'     , align:'left'  ,formatter : fontFormatterFunction3},
				{ name : 'APLCNYMD'    , align:'left'  ,formatter: timeStampFormat},
				{ name : 'APLCNYMD_ORG'     , align:'left'  ,hidden:true}
				],
        jsonReader: {
             repeatitems:false
        },	          
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		multiselect : true,
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		rowList : eval('[${rmsDefaultRowList}]'),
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

	//결재 승인
	$("#btn_approve").click(function(){
		saveDB('n');
	});
	
	//결재 거부
	$("#btn_deny").click(function(){
		saveDB('b');
		
	});
	
	//신청현황 조회
	$("#btn_search").click(function(){
		list();
	});
	
	//검색조건 달력
	$("#startDatepicker").datepicker();
	$("#endDatepicker").datepicker();
	
	buttonControl();
	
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
					<img src="<c:url value="/img/btn_biz_ok.png"/>" alt="" id="btn_approve" level="W" /> 
					<img src="<c:url value="/img/btn_biz_deny.png"/>" alt="" id="btn_deny" level="W" /> 
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	
				</div>
				<div class="title">사용자 EAI업무코드 현장대리인 결재</div>
				
				<table id="detail" class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;">결재 요청일자</th>
							<td colspan="5">
								<input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
								~ 
								<input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:80px; border:1px solid #ebebec;">
								<input type="hidden" name="searchStartDate" value="" style="width:0px;">
								<input type="hidden" name="searchEndDate" value="" style="width:0px;">
							</td>	
						</tr>
						<tr>
							<th>행번</th>
							<td><input type="text" name="userid" value="${param.userid}" readonly></td>
							<th>사용자명</th>
							<td><input type="text" name="username" value="${param.username}" readonly></td>
						</tr>
						<tr>
							<th>권한</th>
							<td><input type="text" name="rolename" value="${param.rolename}" readonly></td>
							<th>부서명</th>
							<td><input type="text" name="dvsnname" value="${param.dvsnname}" readonly></td>
						</tr>
					</tbody>
				</table>
					<div class="table_row_title">
						<table><tr>
							<td class="table_row_title">
								※ 결재 프로세스 : 
							</td>
							<td>&nbsp;</td>
							<td>
								업무담당자 > 팀장 > EAI 관리자
							</td>
							</tr>
							<tr><td></td>
							<td>&nbsp;</td>
							<td>SM > 현장대리인 > 팀장 > EAI 관리자</td>
						</tr></table>		
					</div>
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

