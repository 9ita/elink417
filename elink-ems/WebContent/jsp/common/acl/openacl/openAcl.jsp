<!DOCTYPE html>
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
var url      = '<c:url value="/common/acl/openacl/openAcl.json" />';
var url_view = '<c:url value="/common/acl/openacl/openAcl.view" />';

var userId = '<%=userId%>';

//SM 직원여부
var isSMjob = false;

function right(str, len)
{
	return str.substr(str.length - len);
}

function init(userId) {
	$.ajax({  
		type : "POST",
		url:url,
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
			
			search();
			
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

function fontFormatterFunction2(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	
	//은행 SM일 경우 현장대리인 문구 출력
	if (userId.substr(0,1) == "T"){
		isSMjob = true;
	}
	
	if (cellvalue=='h'){ //현장대리인 결재 전
		return "<img src='<c:url value='//img/auth_agent_ing_with_agent.png'/>'/>";
	}else if (cellvalue=='b'){ //현장대리인 승인 거절
		return "<img src='<c:url value='//img/auth_agent_deny_with_agent.png'/>'/>";
	}else if (cellvalue=='N' || cellvalue=='n'){ //팀장 결재 전
		if(isSMjob){
			return  "<img src='<c:url value='//img/auth_boss_ing_with_agent.png'/>'/>";
		}else{
			return  "<img src='<c:url value='//img/auth_boss_ing.png'/>'/>";
		}
	}else if (cellvalue=='E' || cellvalue=='e'){ //EAI 관리자 결재 전
		if(isSMjob){
			return  "<img src='<c:url value='//img/auth_eai_ing_with_agent.png'/>'/>";
		}else{
			return  "<img src='<c:url value='//img/auth_eai_ing.png'/>'/>";
		}
	}else if (cellvalue=='F' || cellvalue=='f'){ //팀장 승인 거절
		if(isSMjob){
			return  "<img src='<c:url value='//img/auth_boss_deny_with_agent.png'/>'/>";
		}else{
			return  "<img src='<c:url value='//img/auth_boss_deny.png'/>'/>";
		}
	}else if (cellvalue=='Y' || cellvalue=='y'){ //EAI 적용 완료
		if(isSMjob){
			return  "<img src='<c:url value='//img/auth_eai_ok_with_agent.png'/>'/>";
		}else{
			return  "<img src='<c:url value='//img/auth_eai_ok.png'/>'/>";
		}
	}else if (cellvalue=='D' || cellvalue=='d'){ //EAI 관리자 승인 거절
		if(isSMjob){
			return  "<img src='<c:url value='//img/auth_eai_deny_with_agent.png'/>'/>";
		}else{
			return  "<img src='<c:url value='//img/auth_eai_ok.png'/>'/>";
		}
	}
}

function fontFormatterFunction3(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	
	if (cellvalue=='h'){
		return "현장대리인 결재 전";
	}else if (cellvalue=='b'){
		return "현장대리인 승인 거절";
	}else if (cellvalue=='N' || cellvalue=='n'){
		return "팀장 결재 전";
	}else if (cellvalue=='E' || cellvalue=='e'){
		return "EAI 관리자 결재 전";
	}else if (cellvalue=='F' || cellvalue=='f'){
		return "팀장 승인 거절";
	}else if (cellvalue=='Y' || cellvalue=='y'){
		return "EAI 적용 완료";
	}else if (cellvalue=='D' || cellvalue=='d'){
		return "EAI 관리자 승인 거절";
	}
}

function search(){

	var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
	var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	$("input[name=searchStartDate]").val(start);
	$("input[name=searchEndDate]").val(end);
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	postData["userId"] = userId;
	$("#grid").setGridParam({ postData: postData,datatype:"json" ,page : "1"  }).trigger("reloadGrid");
	
}


$(document).ready(function() {	
	
	init(userId);
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	gridPostData["userId"] = userId;
	$('#grid').jqGrid({
		datatype:"local",
		mtype: 'POST', 
		url: url,
		postData : gridPostData,
		colNames:['신첩 업무코드',
                  '종류',
                  '결재단계',
                  '결재 팀장명',
                  '결재 상태',
                  '결재 요청일'
                  ],
		colModel:[
				{ name : 'EAIBZWKDSTCD'    , align:'center' ,sortable:false  },
				{ name : 'PRCSSRSULTDSTCD' , align:'center' ,formatter : fontFormatterFunction},
				{ name : 'PYACCYN' 	   	   , align:'center' ,formatter : fontFormatterFunction2},
				{ name : 'BZWKSPVSRNAME'   , align:'center' },
				{ name : 'PYACCYN' 		   , align:'left'   ,formatter : fontFormatterFunction3},
				{ name : 'APLCNYMD' 	   , align:'center' ,formatter: timeStampFormat}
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
	
	//권한신청
	$("#btn_new").click(function(){
	    var args = new Object();
	    args['userId'] = userId;
	    args['userName'] = $("input[name=username]").val();
	    var url2 = url_view;
	    url2 += "?cmd=POPUP";
	    
	    var ret = showModal(url2,args,980,980, function(arg){
	    	var args = null;
	        if(arg == null || arg == undefined ) {//chrome
	            args = this.dialogArguments;
	            args.returnValue = this.returnValue;
	        } else {//ie
	            args = arg;
	        }
	        
	        if( !args || !args.returnValue ) return;
	        var ret = args.returnValue;
	        if(ret == "ok"){
	        	$("#btn_search").click();
	        }
	        
	    });
	    
	});
	
	//신청현황 조회
	$("#btn_search").click(function(){
		search();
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
					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> 
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	
				</div>
				<div class="title">사용자 EAI업무코드 등록</div>
				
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
							<td  colspan="3"><input type="text" name="username" value="${param.username}" readonly></td>
						</tr>
						<tr>
							<th>권한</th>
							<td><input type="text" name="rolename" value="${param.rolename}" readonly></td>
							<th>부서명</th>
							<td><input type="text" name="dvsnname" value="${param.dvsnname}" readonly></td>
							<th >직위명</th>
							<td><input type="text" name="jobtlname" value="${param.jobtlname}" readonly></td>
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

