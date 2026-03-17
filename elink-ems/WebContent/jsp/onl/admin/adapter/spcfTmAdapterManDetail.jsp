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
var url      = '<c:url value="/onl/admin/adapter/spcfTmAdapterMan.json" />';
var url_view = '<c:url value="/onl/admin/adapter/spcfTmAdapterMan.view" />';

var isDetail = false;

var selectName = "AdptrBzwkGroupName,AdptrMngDstCd"; // selectBox Name

function isValid() {
	var AdptrMngDstCd = $('#adptrMngDstCd option:selected').val();
	
	var startCronYear = $('input[name=startCronYear]').val();
	var startCronMonth = $('input[name=startCronMonth]').val();
	var startCronDay = $('input[name=startCronDay]').val();
	var startCronHour = $('input[name=startCronHour]').val();
	var startCronMin = $('input[name=startCronMin]').val();

	var stopCronYear = $('input[name=stopCronYear]').val();
	var stopCronMonth = $('input[name=stopCronMonth]').val();
	var stopCronDay = $('input[name=stopCronDay]').val();
	var stopCronHour = $('input[name=stopCronHour]').val();
	var stopCronMin = $('input[name=stopCronMin]').val();
	
	
	//관리구분 Daily 일경우 기동종료시간 둘다 입력
	if(AdptrMngDstCd == "1"){
		if(startCronHour== "" || startCronMin== "" || stopCronHour== "" || stopCronMin== ""){
			alert("기동시간 종료시간을 입력해 주세요.");
			return false;
		}
	}else if(AdptrMngDstCd == "2"){
		var startChk = $("input:checkbox[name=startYn]:checked").length;
		var stopChk = $("input:checkbox[name=stopYn]:checked").length;
		
		if(startChk < 1 && stopChk < 1){
			alert("기동시간, 종료시간중 어댑터를 기동할 시간을 선택해 주세요");
			return false;
		}
		
		
		//기동시간 체크
		if(startChk > 0){
			if(startCronYear == "" || startCronMonth== "" || startCronDay== "" || startCronHour== "" || startCronMin== ""){
				alert("기동시간을 입력해 주세요.");
				return false;
			}
		}
		
		//종료시간 체크
		if(stopChk > 0){
			if(stopCronYear == "" || stopCronMonth== "" || stopCronDay== "" || stopCronHour== "" || stopCronMin== ""){
				alert("종료시간을 입력해 주세요.");
				return false;
			}
		}
		
		
	}
	 
	return true;
	
}

function init(key ,callback){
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
				callback(key);
    		}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(key) {	
	if (!isDetail)
		return;
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'DETAIL',
			adptrBzwkGroupName : key
		},
		success : function(json) {
			var data = json;
			$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
				
			});
			
			//시간셋팅
			var AdptrStartHmsTmpArr = $("input[name=AdptrStartHms]").val().trim().split(" ");
			var AdptrStopHmsTmpArr = $("input[name=AdptrStopHms]").val().trim().split(" ");
			
			if($('#adptrMngDstCd option:selected').val() == '1'){
				$(".dailyType").attr("readonly",false);
			}else if($('#adptrMngDstCd option:selected').val() == '2'){
				$(".dailyType").attr("readonly",false);
				$(".dayType").attr("readonly",false);
			}else{ //사용안함
				$("input[name=startYn]").attr("disabled",true);
				$("input[name=stopYn]").attr("disabled",true);
				
			}
			
			
			if(AdptrStartHmsTmpArr.length > 1){
				$("input[name=startYn]").prop("checked",true);
				for(var i=0;i<=AdptrStartHmsTmpArr.length ; i++){
					$("input[name=startCronMin]").val(AdptrStartHmsTmpArr[1]);
					$("input[name=startCronHour]").val(AdptrStartHmsTmpArr[2]);
					$("input[name=startCronDay]").val(AdptrStartHmsTmpArr[3]);
					$("input[name=startCronMonth]").val(AdptrStartHmsTmpArr[4]);
					$("input[name=startCronYear]").val(AdptrStartHmsTmpArr[6]);
				}
				
			}
			
			if(AdptrStopHmsTmpArr.length > 1){
				$("input[name=stopYn]").prop("checked",true);
				for(var k=0;k<=AdptrStopHmsTmpArr.length ; k++){
					$("input[name=stopCronMin]").val(AdptrStopHmsTmpArr[1]);
					$("input[name=stopCronHour]").val(AdptrStopHmsTmpArr[2]);
					$("input[name=stopCronDay]").val(AdptrStopHmsTmpArr[3]);
					$("input[name=stopCronMonth]").val(AdptrStopHmsTmpArr[4]);
					$("input[name=stopCronYear]").val(AdptrStopHmsTmpArr[6]);
				}
			}
			
			
			
			

		},
		error : function(e) {
			alert(e.responseText);
		}
	});

}

//기동시간 cron 표현 1:초, 2:분 ,3:시 ,4:일 ,5:월 ,6:요일 ,7:연도
function startMakeCronExp(){
	var min = $("input[name=startCronMin]").val();
	var hour = $("input[name=startCronHour]").val();
	var day = $("input[name=startCronDay]").val();
	var month = $("input[name=startCronMonth]").val();
	var year = $("input[name=startCronYear]").val();
	
	var cronExp = "0 " + min+ " " +hour+ " " +day+ " "+month+ " ? "+ year;
	$("input[name=AdptrStartHms]").val(cronExp);

}


//종료시간 cron 표현 1:초, 2:분 ,3:시 ,4:일 ,5:월 ,6:요일 ,7:연도
function stopMakeCronExp(){
	var min = $("input[name=stopCronMin]").val();
	var hour = $("input[name=stopCronHour]").val();
	var day = $("input[name=stopCronDay]").val();
	var month = $("input[name=stopCronMonth]").val();
	var year = $("input[name=stopCronYear]").val();
	
	var cronExp2 = "0 "  + min+ " " +hour+ " " +day+ " "+month+ " ? "+ year;
	$("input[name=AdptrStopHms]").val(cronExp2);

}

//기동종료시간 초기화
function clearData(prop){
	$("input[name^=start],input[name^=stop]").each(function(){
		var name = $(this).attr('name');
		
		$("input[name="+name+"]").val("");
		$("input[name="+name+"]").attr("readonly",(prop=='true'?true:false));
	});
	
	//hidden
	$("input[name=AdptrStartHms]").val("");
	$("input[name=AdptrStopHms]").val("");
	
}

$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.adptrBzwkGroupName}";
	
	if (key != "" && key !="null"){
		isDetail = true;
	}	

	init(key, detail);
	
	//기동종료시간 비활성화
	$("input[name^=start],input[name^=stop]").each(function(){
		var name = $(this).attr('name');
		
		$("input[name="+name+"]").attr("readonly",true);
		
	});
	
	

	$("#btn_modify").click(function() {
		
		 if (!isValid()){
			return;
		} 
		
		
		//공통부만 form으로 구성
		var postData = $('#ajaxForm').serializeArray();
		
		if (isDetail) {
			postData.push({
				name : "cmd",
				value : "UPDATE"
			});
		} else {
			postData.push({
				name : "cmd",
				value : "INSERT"
			});
		}
		
		
		
		//return false;
		
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert("<%= localeMessage.getString("common.saveMsg") %>");
				goNav(returnUrl);//LIST로 이동
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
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
	
	$("input[name^=start]").keyup(function(){
		var name = $(this).attr('name');
		if(name == "AdptrStartHms")	return;
		
		startMakeCronExp();
	
	});
	
	$("input[name^=stop]").keyup(function(){
		var name = $(this).attr('name');
		if(name == "AdptrStopHms")	return;
		
		stopMakeCronExp();
	
	});
	
	//관리구분 선택 
	$("select[name=AdptrMngDstCd]").change(function(){
		var dstCd = $(this).val();
		
		if(dstCd != '0'){
			$("input[name=startYn]").attr("disabled",false);
			$("input[name=stopYn]").attr("disabled",false);
		}
		if(dstCd == '0'){
			$("input[name=startYn]").attr("disabled",true);
			$("input[name=stopYn]").attr("disabled",true);
		}
		
		if(dstCd == '1'){ //Daily  년 월 일 *로 셋팅후 시,분 활성화
			clearData("true");
			$("input[name=startCronYear]").val("*");
			$("input[name=startCronMonth]").val("*");
			$("input[name=startCronDay]").val("*");
			$("input[name=stopCronYear]").val("*");
			$("input[name=stopCronMonth]").val("*");
			$("input[name=stopCronDay]").val("*");
			
			$(".dailyType").attr("readonly",false);
			
			$("input[name=startYn]").prop("checked",true);
			$("input[name=stopYn]").prop("checked",true);
			
			$("input[name=startYn]").attr("disabled",true);
			$("input[name=stopYn]").attr("disabled",true);
			
		}else if(dstCd == '2'){ //기동종료
			clearData("false");
			$("input[name=startYn]").prop("checked",false);
			$("input[name=stopYn]").prop("checked",false);
			
		}else{ //사용안함
			clearData("true");
		
		}
	})
	
	//기동시간 종료시간사용여부 체크
	$("input:checkbox").on('click',function(){
		var chk = $(this).attr('name');
		var adtrDstCd = $("select[name=AdptrMngDstCd]").val();
		
		$("input[name^="+chk+"]").each(function(){
			var name = $(this).attr('name');
			if(adtrDstCd == '1'){//daily
				if($("input[name^="+chk+"]").is(":checked")){  //체크 사용
					alert("daily 필수체크")
				}
			}else if(adtrDstCd == '2'){ //기동종료
				if($("input[name^="+chk+"]").is(":checked")){  //체크 사용
					$("input[name="+name+"]").attr("readonly",false);
				}else{
					$("input[name="+name+"]").attr("readonly",true);
				}
			}
			
			
		});
		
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
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i> <%= localeMessage.getString("button.delete") %></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> <%= localeMessage.getString("button.modify") %></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	 --%>
				</div>
				<div class="title"><%=localeMessage.getString("spcfAdtrDetail.title") %></div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<!-- 공통-->
						<tr>
							<th style="width:220px;"><%=localeMessage.getString("spcfAdtrDetail.adptrbzwkgroupname") %></th>
							<td ><div style="position: relative; width: 150px;">
								<select name="AdptrBzwkGroupName" ></select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:220px;"><%=localeMessage.getString("spcfAdtrDetail.adptrmngdstcd") %></th>
							<td ><div class="select-style" style="width:180px;" >
								<select name="AdptrMngDstCd" id="adptrMngDstCd"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:220px;"><%=localeMessage.getString("spcfAdtrDetail.adptrstarthms") %>
							  <input type="checkbox" name="startYn"><span style="color:blue;"> *사용시 체크해주세요</span> </th>
							<td>
								<input type="text" name="startCronYear" style="width:65px" class="dayType"/>년, 
								<input type="text" name="startCronMonth" style="width:45px" class="dayType"/>월, 
								<input type="text" name="startCronDay" style="width:45px" class="dayType"/>일, 
								<input type="text" name="startCronHour" style="width:45px" class="dailyType"/>시, 
								<input type="text" name="startCronMin" style="width:45px" class="dailyType"/> 분
								<input type="text" name="AdptrStartHms"  style="width:100px" readonly/>
							</td>
						</tr>
						<tr>
							<th style="width:220px;"><%=localeMessage.getString("spcfAdtrDetail.adptrstophms") %>  
							<input type="checkbox" name="stopYn"><span style="color:blue;"> *사용시 체크해주세요</span></th>
							<td>
								<input type="text" name="stopCronYear" style="width:65px" class="dayType"/>년, 
								<input type="text" name="stopCronMonth" style="width:45px" class="dayType"/>월, 
								<input type="text" name="stopCronDay" style="width:45px" class="dayType" />일, 
								<input type="text" name="stopCronHour" style="width:45px" class="dailyType"/>시, 
								<input type="text" name="stopCronMin" style="width:45px" class="dailyType"/> 분
								<input type="text" name="AdptrStopHms" style="width:100px" readonly/>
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

