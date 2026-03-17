<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">
var url      = '<c:url value="/onl/admin/sna/luInfoMan.json" />';
var url_view = '<c:url value="/onl/admin/sna/luInfoMan.view" />';

var selectType = true;

	var isDetail = false;
	
	
	function init(key1,key2,key3,key4,key5,callback) {
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=adptrGstatSevrName]")).setNoValueInclude(true).setNoValue("","선택").setData(json.groupRows).setFormat(codeOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=adptrGroupName]")).setNoValueInclude(true).setNoValue("","선택").setFormat(codeOptionFormat).setData(json.adapterRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=bkupluyn]")).setData(json.useYnRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=loguseyn]")).setData(json.useYnRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=sndrcvdstcd]")).setFormat(nameOptionFormat).setData(json.sndRcvDstCdRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=loglvelname]")).setData(json.logLevelRows).rendering();

				if(isDetail){
					new makeOptions("CODE","NAME").setObj($("select[name=luGroupName]")).setNoValueInclude(true).setNoValue("","선택").setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
				}
				
				putSelectFromParam();
				
				
				if(typeof callback === 'function') {
					callback(key1,key2,key3,key4,key5);
				}			
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
	}
	
	function changeCombo(adptrGstatSevrName,adptrGroupName) {

		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_CHANGE_COMBO', adptrGstatSevrName : adptrGstatSevrName ,adptrGroupName : adptrGroupName},
			success:function(json){
				//lu그룹명
				$('select[name=luGroupName]').attr('disabled', false);
				$("select[name=luGroupName] option").remove();
				new makeOptions("CODE","NAME").setObj($("select[name=luGroupName]")).setFormat(codeOptionFormat).setData(json.luGroupList).rendering();
				
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
	}
	
	function isValid() {

		var adptrGstatSevrName = $('select[name=adptrGstatSevrName]').val(); 
		if ( adptrGstatSevrName == "") {
			alert("어댑터 기동 서버명 입력해 주세요");
			$('select[name=adptrGstatSevrName]').focus();
			return false;
		}
		
		var adptrGroupName = $('select[name=adptrGroupName]').val();
		if ( adptrGroupName == "") {
			alert("어댑터 그룹명 입력해 주세요");
			$('select[name=adptrGroupName]').focus();
			return false;
		}
		
		var luGroupName = $('select[name=luGroupName]').val();
		if(selectType){
			if ( luGroupName == null) {
				alert("LU 그룹명을 선택해 주세요");
				$('select[name=luGroupName]').focus();
				return false;
			}
		}
		
		var puName = $('input[name=puName]').val();
		if ( puName == "") {
			alert("PU명을 입력해 주세요");
			$('input[name=puName]').focus();
			return false;
		}
		
		var luName = $('input[name=luName]').val();
		if ( luName == "") {
			alert("LU 그룹명 입력해 주세요");
			$('input[name=luName]').focus();
			return false;
		}
		
		var uapplidname = $('input[name=uapplidname]').val();
		if ( uapplidname == "") {
			alert("어플리케이션 ID값 입력해 주세요");
			$('input[name=uapplidname]').focus();
			return false;
		}
		
		var maxlogfileval = $('input[name=maxlogfileval]').val();
		if ( maxlogfileval == "") {
			alert("최대 로그 파일 값을 입력해 주세요");
			$('input[name=maxlogfileval]').focus();
			return false;
		}

		return true;
	}
	
	function detail( key1,key2,key3,key4,key5) {
		if (!isDetail)
			return;
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				adptrGstatSevrName : key1,
				adptrGroupName : key2,
				luGroupName : key3,
				puName : key4,
				luName : key5
			},
			success : function(json) {
				var data = json;
				$("select[name=adptrGstatSevrName]").attr('disabled', true);
				$("select[name=adptrGroupName]").attr('disabled', true);
				$("select[name=luGroupName]").attr('disabled', true);
				$("input[name=luName]").attr('readonly', true);
				$("input[name=puName]").attr('readonly', true);
				
				var adptrGroupName = "";
				var luGroupName = "";
				
				$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
					var name = $(this).attr("name");
					var tag  = $(this).prop("tagName").toLowerCase();
					
					$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
					
					if(name.toUpperCase() == "LUINFOREGIHMS"){
						var luinforegihms = data[name.toUpperCase()];
						$(tag+"[name="+name+"]").val(dateFormater(luinforegihms));
					}
					
					if(name.toUpperCase() == "LUAMNDHMS"){
						var luamndhms = data[name.toUpperCase()];
						$(tag+"[name="+name+"]").val(dateFormater(luamndhms));
					}
					
					if(name.toUpperCase() == "ADPTRGROUPNAME"){
						adptrGroupName = data[name.toUpperCase()];
					}
					
					if(name.toUpperCase() == "LUGROUPNAME"){
						luGroupName = data[name.toUpperCase()];
					}
				
					
				});
				
				//select 리스테에 매칭되는 그룹명 lu 그룹명이 없을경우 
				if($("select[name=adptrGroupName]").val() == null){
					selectType = false;
					$("input[name=InputadptrGroupName]").val(adptrGroupName);
					$("input[name=InputluGroupName]").val(luGroupName);
					
					$(".selectType").hide();
					$(".textType").show();
				}
				

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	
	function dateFormater(dateVal){ //20190513134307
		if (dateVal==null|| dateVal==undefined) return "";
		if (dateVal.trim().length <14) return "";
		var rtnval = "";
		rtnval=rtnval+dateVal.substr(0,4)+"년 ";
		rtnval=rtnval+dateVal.substr(4,2)+"월 ";
		rtnval=rtnval+dateVal.substr(6,2)+"일 ";
		rtnval=rtnval+dateVal.substr(8,2)+":";
		rtnval=rtnval+dateVal.substr(10,2)+":";
		rtnval=rtnval+dateVal.substr(12,2);
		return rtnval;
	}	
	
	
	$(document).ready(function() {
		
		var returnUrl = getReturnUrlForReturn();
		var key1 = "${param.adptrGstatSevrName}";
		var key2 = "${param.adptrGroupName}";
		var key3 = "${param.luGroupName}";
		var key4 = "${param.puName}";
		var key5 = "${param.luName}";
		
		key4 = decodeURIComponent(key4);
		
		if (key1 != "" && key1 != "null") {
			isDetail = true;
			$(".range").hide();
		}

		init(key1,key2,key3,key4,key5, detail);
		
		//lu그룹명
		//$('select[name=luGroupName]').attr('disabled', true);
		
		$("input[name=luinforegihms]").attr('readonly', true);
		$("input[name=luamndhms]").attr('readonly', true);

		$("#btn_modify").click(function() {
			
			if (!isValid()){
				return;
			}
			//공통부만 form으로 구성
			var postData = $('#ajaxForm').serializeArray();
			
			var adptrGstatSevrName = $('select[name=adptrGstatSevrName]').val();
			var adptrGroupName = "";
			var luGroupName = "";
			
			if(selectType){
			 adptrGroupName = $('select[name=adptrGroupName]').val();
			 luGroupName = $('select[name=luGroupName]').val();
			}else{
			 adptrGroupName = $('input[name=InputadptrGroupName]').val();
			 luGroupName = $('input[name=InputluGroupName]').val();
				
			}
			
			postData.push({	name : "adptrGstatSevrName",value : adptrGstatSevrName});
			postData.push({	name : "adptrGroupName",value : adptrGroupName});
			postData.push({	name : "luGroupName",value : luGroupName});
			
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
			
			  $.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(json) {
					if(json.message == "success"){
						alert("<%= localeMessage.getString("common.saveMsg") %>");
						goNav(returnUrl);//LIST로 이동
					}else{
						alert(json.message);
					}
				},
				error : function(e) {
					alert("error"+e.responseText);
				}
			});  
		});
		
		$("#btn_delete").click(function() {
			
			if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){  
				
				var postData = $('#ajaxForm').serializeArray();
				
				var adptrGroupName = "";
				var luGroupName = "";
				
				if(selectType){
					adptrGroupName = $('select[name=adptrGroupName]').val();
					luGroupName = $('select[name=luGroupName]').val();
				}else{
					adptrGroupName = $('input[name=InputadptrGroupName]').val();
					luGroupName = $('input[name=InputluGroupName]').val();
				}
				
				postData.push({ name: "adptrGstatSevrName" , value: $('select[name=adptrGstatSevrName]').val()});
				postData.push({ name: "adptrGroupName" , value:adptrGroupName});
				postData.push({ name: "luGroupName" , value:luGroupName});
				
				
				postData.push({
					name : "cmd",
					value : "DELETE"
				});
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(json) {
						if(json.message == "success"){
							alert("<%= localeMessage.getString("common.deleteMsg") %>");
							goNav(returnUrl);//LIST로 이동
						}else{
							alert(json.message);
						}
						
	
					},
					error : function(e) {
						alert(e.responseText);
					}
				});
			}else{
				return false;
			}	
		});
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});
		
		//어댑터그룹명 선택시 lu그룹명 셋팅
		$("select[name=adptrGstatSevrName],select[name=adptrGroupName]").change(function(){ // lu그룹명 select 
			var adptrGstatSevrName = $("select[name=adptrGstatSevrName]").val();
			var adptrGroupName = $("select[name=adptrGroupName]").val();
			
			if(adptrGstatSevrName != "" && adptrGroupName != ""){
				changeCombo(adptrGstatSevrName,adptrGroupName)
			}
			
		});
		
		
		
		

		buttonControl(isDetail);
		titleControl();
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
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				
					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	
				</div>
				<div class="title">LU 정보</div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="2" >어댑터 기동 서버명</th>
							<td colspan="3">
								<div class="select-style">	
									<select name="adptrGstatSevrName"></select>
								</div>
							</td>
						</tr>
						<tr class="selectType">
							<th colspan="2">어댑터 그룹명</th>
							<td colspan="3">
								<div class="select-style">	
									<select name="adptrGroupName"></select>
								</div>
							</td>
						</tr>
						<tr class="selectType">
							<th colspan="2">LU 그룹명</th>
							<td colspan="3">
								<div class="select-style">	
									<select name="luGroupName"></select>
								</div>
							</td>
						</tr>
						
						<tr class="textType" style="display:none;">
							<th colspan="2">어댑터 그룹명</th>
							<td colspan="3">
								<input type="text" name="InputadptrGroupName">
							</td>
						</tr>
						<tr class="textType" style="display:none;">
							<th colspan="2">LU 그룹명</th>
							<td colspan="3">
								<input type="text" name="InputluGroupName">
							</td>
						</tr>
						
						<tr>
							<th colspan="2">PU명</th>
							<td colspan="3"><input type="text" name="puName"  /></td>
						</tr>
						<tr>
							<th colspan="2">LU명</th>
							<td><input type="text" name="luName" style="width:50px" /> <span class="range">범위 :<input type="text" name="range1" style="width:50px"/> ~ <input type="text" name="range2" style="width:50px"/> </span></td>
							<th>백업 LU여부</th>
							<td>
								<div class="select-style">	
									<select name="bkupluyn"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th colspan="2"><%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%></th>
							<td>
								<div class="select-style">	
									<select name="sndrcvdstcd"></select>
								</div>
							</td>
							<th>어플리케이션 ID값</th>
							<td><input type="text" name="uapplidname" /></td>
						</tr>
						<tr>
							<th colspan="2">등록일</th>
							<td><input type="text" name="luinforegihms" /></td>
							<th>수정일</th>
							<td><input type="text" name="luamndhms" /></td>
						</tr>
						<tr>
							<th rowspan="3" style="width:80px">LU 로그정보</th>
							<th>로그사용여부</th>
							<td colspan="3">
								<div class="select-style">	
									<select name="loguseyn"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th>로그 레벨명</th>
							<td colspan="3">
								<div class="select-style">	
									<select name="loglvelname"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:100px">최대 로그 파일 값</th>
							<td colspan="3"><input type="text" name="maxlogfileval" style="width:50px" />MB</td>
						</tr>
						
					</table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>