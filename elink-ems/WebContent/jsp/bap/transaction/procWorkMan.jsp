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

var url		= '<c:url value="/bap/transaction/procWorkMan.json" />';
var urlView	= '<c:url value="/bap/transaction/procWorkMan.view" />';
var selectName = 'searchBjobBzwkDstcd,searchOsidInstiDstcd';

function init(callback) {
	$.ajax({
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchBjobBzwkDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.bjobBzwkDstcd).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchOsidInstiDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.osidInstiDstcd).rendering();
			
			setSearchable(selectName);
			if (typeof callback === 'function') {
				callback();
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}

function list()
{   
	var start = $("input[name=searchStartYYYYMMDD1]").val().replace(/-/gi,"");
	start = start + $("input[name=searchStartHHMM1]").val();
	
	var end = $("input[name=searchEndYYYYMMDD1]").val().replace(/-/gi,"");
	end = end + $("input[name=searchEndHHMM1]").val();
	
	if(start > end){
		alert("조회기간을 확인해주세요.");
		return false;
	}
	
	// 송수신 종료시간
	//var start2	= zeroToStr($("input[name=searchStartYYYYMMDD2]").val() + $("input[name=searchStartHHMM2]").val());
	//var end2	= zeroToStr($("input[name=searchEndYYYYMMDD2]").val() + $("input[name=searchEndHHMM2]").val());

	// 송수신 시작시간
	$("input[name=searchStartTime1]").val(start);
	$("input[name=searchEndTime1]").val(end);

	// 송수신 종료시간
	//$("input[name=searchStartTime2]").val(start2);
	//$("input[name=searchEndTime2]").val(end2);
	
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
   $("#grid").setGridParam({ url:url, postData: postData ,page : "1", datatype:"json" }).trigger("reloadGrid");
}

$(document).ready(function() {
	 var sDate = "${param.searchStartYYYYMMDD1}";
	 var eDate = "${param.searchEndYYYYMMDD1}";
	 var sTime = "${param.searchStartHHMM1}";
	 var eTime = "${param.searchEndHHMM1}";
	
	// 송수신 시작, 종료시간 셋팅.
	$("input[name=searchStartYYYYMMDD1],input[name=searchEndYYYYMMDD1],input[name=searchStartYYYYMMDD2],input[name=searchEndYYYYMMDD2]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
	$("input[name=searchStartHHMM1],input[name=searchEndHHMM1],input[name=searchStartHHMM2],input[name=searchEndHHMM2]").inputmask("hh:mm:ss",{'autoUnmask':true});
	
	$("input[name=searchStartYYYYMMDD1],input[name=searchEndYYYYMMDD1],input[name=searchStartYYYYMMDD2],input[name=searchEndYYYYMMDD2]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val(getToday());
		}
	});
	
	$("input[name=searchStartHHMM1],input[name=searchStartHHMM2]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val('000000');
		}
	});
	
	$("input[name=searchEndHHMM1],input[name=searchEndHHMM2]").each(function(){
		if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
			$(this).val('235959');
		}
	});
	
	 if(sDate!=""){
		 $("input[name=searchStartYYYYMMDD1]").val(sDate);
	 }
	 if(eDate!=""){
		 $("input[name=searchEndYYYYMMDD1]").val(sDate);
	 }
	 if(sTime!=""){
		 $("input[name=searchStartHHMM1]").val(sDate);
	 }
	 if(eTime!=""){
		 $("input[name=searchEndHHMM1]").val(sDate);
	 }
	// End 송수신 시작, 종료시간 셋팅.
	
	// grid 생성.
//     var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
// 		url: url,
// 		postData : gridPostData,
		colNames:['UUID',
		          'SUBUUID',
		          '<%=localeMessage.getString("procWork.bzwkdstcd")%>',
		          '<%=localeMessage.getString("procWork.bzwkdstName")%>',
		          '<%=localeMessage.getString("procWork.osidInstiDstcd")%>',
		          '<%=localeMessage.getString("procWork.osidInstiName")%>',
		          '<%=localeMessage.getString("procWork.sndrcvfileDirName")%>',
		          '<%=localeMessage.getString("procWork.sndrcvfileName")%>',
		          '<%=localeMessage.getString("procWork.jobMsgSchId")%>',
		          '<%=localeMessage.getString("procWork.msgPrcssPrity")%>',
		          '<%=localeMessage.getString("procWork.sndrcvStartTime")%>',
		          '<%=localeMessage.getString("procWork.sndrcvEndTime")%>',
		          '<%=localeMessage.getString("procWork.jobMsgCreateTime")%>',
		          '<%=localeMessage.getString("procWork.modifyDay")%>',
                  ],
		colModel:[
				{ name : 'BJOBDMNDMSGID'		, align:'left'	, hidden:true },
		        { name : 'BJOBDMNDSUBMSGID'		, align:'left'	, hidden:true },
				{ name : 'BJOBBZWKDSTCD'		, align:'left'	,sortable:false  },
				{ name : 'BJOBBZWKDSTCDNAME'	, align:'left'  },
				{ name : 'OSIDINSTIDSTCD'		, align:'left'  },
				{ name : 'OSIDINSTIDSTCDNAME'	, align:'left'  },
				{ name : 'SNDRCVFILEDIRNAME'	, align:'left'	, hidden:true  },
				{ name : 'SNDRCVFILENAME'		, align:'left'	, },
				{ name : 'BJOBMSGSCHEID'		, align:'left'	, hidden:true  },
				{ name : 'MSGPRCSSPRITY'		, align:'right'  },
				{ name : 'SNDRCVSTARTHMS'		, align:'center' , formatter: timeStampFormat  },
				{ name : 'SNDRCVENDHMS'			, align:'center' , formatter: timeStampFormat  },
				{ name : 'BJOBDMNDMSGCRETNHMS'	, align:'center' , formatter: timeStampFormat  },
				{ name : 'THISMSGAMNDHMS'		, align:'center' , formatter: timeStampFormat	, hidden:true  }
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
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
			$(".ui-jqgrid-labels").css("height", "20px");						// grid header 높이
			$("#jqgh_grid_BJOBDMNDMSGCRETNHMS").css("height", "auto");			// grid header cell 높이
			$("#jqgh_grid_BJOBDMNDMSGCRETNHMS").css("margin-bottom", "5px");	// grid header cell 외부여백
		},			
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var bjobMsgScheID		= rowData['BJOBMSGSCHEID'];
            var bjobDmndSubMsgID	= rowData['BJOBDMNDSUBMSGID'];
            
            var url = urlView;
            url = url + '?cmd=DETAIL';
            url = url + '&page='+$(this).getGridParam("page");
            url = url + '&returnUrl='+getReturnUrl();
            url = url + '&menuId='+'${param.menuId}';
			//검색값
            url = url + '&'+getSearchUrl();
            //key값
            url = url + '&bjobMsgScheID='+bjobMsgScheID;
            url = url + '&bjobDmndSubMsgID='+bjobDmndSubMsgID;
            goNav(url);
        }      
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');
	
	$("#btn_search").click(function(){
		list();
	});
	
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
	init(list);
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
					<!-- 검색 -->
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%=localeMessage.getString("procWork.title")%></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;"><%=localeMessage.getString("procWork.sndrcvStartTime")%></th>
							<td colspan=5>
								<input type="text" name="searchStartYYYYMMDD1" id="startDatepicker" maxlength="10" value="" size="10" style="width:80px;">
								<input type="text" name="searchStartHHMM1" maxlength="8" value="" size="8" style="width:80px;"> ~
								<input type="text" name="searchEndYYYYMMDD1" id="endDatepicker" maxlength="10" value="" size="10" style="width:80px;">
								<input type="text" name="searchEndHHMM1" maxlength="8" value="" size="8" style="width:80px;">
								<input type="hidden" name="searchStartTime1" value="20170201000000">
								<input type="hidden" name="searchEndTime1" value="20170201235959">
							</td>
						</tr>
						<tr>
                     <th style="width:100px;"><%=localeMessage.getString("procWork.bzwkdstName")%></th>
							<td>
								<div class="select-style">	
									<select type="text" name="searchBjobBzwkDstcd" value="${param.searchBjobBzwkDstcd}">
									</select>
								</div><!-- end.select-style -->									
							</td>	
                     <th style="width:100px;"><%=localeMessage.getString("procWork.osidInstiName")%></th>
							<td>
								<div class="select-style">
									<select type="text" name="searchOsidInstiDstcd" value="${param.searchOsidInstiDstcd}">
									</select>
								</div>
							</td>
							<th style="width:100px;"><%=localeMessage.getString("procWork.sndrcvfileName")%></th>
							<td>
								<input type="text" name="searchSndrcvFileName" value="${param.searchSndrcvFileName}">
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

