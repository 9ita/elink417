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
var url      ='<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.json" />';
var url_view ='<c:url value="/onl/admin/adapter/spcfTmAdapterHistoryMan.view" />';

var isDetail = false;

var selectName = "AdptrBzwkGroupName,AdptrMngDstCd"; // selectBox Name


function init(key ,key2 , callback){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=AdptrBzwkGroupName]")).setFormat(codeName3OptionFormat).setData(json.adapterRows).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=AdptrMngDstCd]")).setFormat(codeName3OptionFormat).setData(json.adptrTypeRows).rendering();
			
			if(key == "") setSearchable(selectName);	// 콤보에 searchable 설정
			
			if(typeof callback === 'function') {
				callback(key,key2);
    		}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(key, key2) {
	
	if (!isDetail)
		return;
	
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'DETAIL',
			adptrBzwkGroupName : key,
			adptrEventHms : key2 
		},
		success : function(json) {
			var data = json;
			$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
				
				if(name.toUpperCase() == "ADPTRMNGDSTCD"){
					var fomatData = data[name.toUpperCase()];
					fomatData = (fomatData == "1"?"Daily":"기동/종료");
					$(tag+"[name="+name+"]").val(fomatData);
				}
				
				
				if(name.toUpperCase() == "ADPTRSTARTSTOP"){
					var fomatData2 = data[name.toUpperCase()];
					fomatData2 = (fomatData2.trim() == 'START'?"기동":"종료");
					$(tag+"[name="+name+"]").val(fomatData2);
				}
				
			});
			
			//시간셋팅
			var AdptrStartHmsTmpArr = $("input[name=AdptrStartHms]").val().trim().split(" ");
			var AdptrStopHmsTmpArr = $("input[name=AdptrStopHms]").val().trim().split(" ");
			

		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}


$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.adptrBzwkGroupName}";
	var key2 ="${param.adptrEventHms}";
	
	if (key != "" && key !="null"){
		isDetail = true;
	}	

	detail(key,key2);
	
	//기동종료시간 비활성화
	$("input[name^=start],input[name^=stop]").each(function(){
		var name = $(this).attr('name');
		$("input[name="+name+"]").attr("readonly",true);
		
	});
	
	$("#btn_delete").click(function() {
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "DELETE"
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert("<%= localeMessage.getString("common.deleteMsg") %>");
				goNav(returnUrl);//LIST로 이동

			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	$("#btn_previous").click(function() {
		goNav(returnUrl);//LIST로 이동
	});
	

	buttonControl(key);
	titleControl(key);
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
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	
				</div>
				<div class="title"><%=localeMessage.getString("spcfAdtrHistoryDetail.title1")%></div>
										
				<div class="table_row_title">[<%=localeMessage.getString("spcfAdtrHistoryDetail.title2")%>]</div>
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<!-- 공통-->
						<tr>
							<th style="width:150px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrbzwkgroupname")%></th>
							<td ><input type="text" name="AdptrBzwkGroupName" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrmngdstcd")%></th>
							<td > <input type="text" name="AdptrMngDstCd" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrstarthms")%></th>
							<td>
								<input type="text" name="AdptrStartHms"  readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrstophms")%></th>
							<td>
								<input type="text" name="AdptrStopHms" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.lastamnuserid")%> </th>
							<td>
								<input type="text" name="lastAmnUserId" readonly="readonly" />
							</td>
						</tr>
						
					</table>
					
					<div class="table_row_title">[<%=localeMessage.getString("spcfAdtrHistoryDetail.title3")%>]</div>
					
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrStartStop")%></th>
							<td>
								<input type="text" name="adptrStartStop" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.adptrEventHms")%></th>
							<td>
								<input type="text" name="adptrEventHms" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.AdptrEvtStatus")%></th>
							<td>
								<input type="text" name="AdptrEvtStatus" readonly="readonly" />
							</td>
						</tr>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("spcfAdtrHistoryDetail.AdptrEvtErrCtnt")%></th>
							<td>
								<textarea rows="" cols="" name="AdptrEvtErrCtnt" style="width: 100%;height:125px" readonly="readonly" ></textarea>
							</td>
						</tr>
					</table>
				</form>
				
				<!-- grid -->
				<table id="grid" ></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

