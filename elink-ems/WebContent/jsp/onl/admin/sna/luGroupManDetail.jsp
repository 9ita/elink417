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
var url      = '<c:url value="/onl/admin/sna/luGroupMan.json" />';
var url_view = '<c:url value="/onl/admin/sna/luGroupMan.view" />';

	var isDetail = false;
	
	
	function init(key1,key2,key3, callback) {
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=adptrGstatSevrName]")).setNoValueInclude(true).setNoValue("","선택").setData(json.groupRows).setFormat(codeOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=adptrGroupName]")).setNoValueInclude(true).setNoValue("","선택").setFormat(codeOptionFormat).setData(json.adapterRows).rendering();

				new makeOptions("CODE","NAME").setObj($("select[name=bkupautocnvsnyn]")).setData(json.autoCnvsnYnRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=loguseyn]")).setData(json.useYnRows).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=loglvelname]")).setData(json.logLevelRows).rendering();
				
				putSelectFromParam();
				
				console.log("loguseyn :"+$("select[name=loguseyn]").val());
				
				if(typeof callback === 'function') {
					callback( key1,key2,key3);
				}			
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
		
		var luGroupName = $('input[name=luGroupName]').val();
		if ( luGroupName == "") {
			alert("LU 그룹명 입력해 주세요");
			$('input[name=luGroupName]').focus();
			return false;
		}

		return true;
	}
	
	
	function detail( key1,key2,key3) {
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
				luGroupName : key3
			},
			success : function(json) {
				var data = json;
				$("select[name=adptrGstatSevrName]").attr('disabled', true);
				$("select[name=adptrGroupName]").attr('disabled', true);
				$("input[name=luGroupName]").attr('readonly', true);
				
				$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
					var name = $(this).attr("name");
					var tag  = $(this).prop("tagName").toLowerCase();
					$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
				});

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	
	function defaultValueSett(){
		$('input[name=softlinkportno]').val("0");
		$('input[name=wcasesscnt]').val("50");
		$('input[name=svctoutval]').val("180");
		$('input[name=dmymsgsituval]').val("0");
		$('input[name=hostsndmsgruval]').val("4096");
		$('input[name=hostdpstruval]').val("4096");
		$('input[name=uapplidname]').val("");
		$('input[name=bkupcnvsnbaseobstclrt]').val("80");
		$('input[name=bkupadptrgstatsevrname]').val("");
		$('input[name=bkupsoftlinkportno]').val("0");
		$('input[name=maxlogfileval]').val("10");
		$('input[name=changeYn]').val("0");
		
		//lu그룹명 
		$('input[name=luGroupName]').val("_");
		
	}
	
	$(document).ready(function() {
		
		var returnUrl = getReturnUrlForReturn();
		var key1 = "${param.adptrGstatSevrName}";
		var key2 = "${param.adptrGroupName}";
		var key3 = "${param.luGroupName}";
		
		if (key1 != "" && key1 != "null") {
			isDetail = true;
		}

		init(key1,key2,key3, detail);

		//초기값셋팅
		if (!isDetail)  defaultValueSett();
		
		$("#btn_modify").click(function() {
			
			if (!isValid()){
				return;
			}
			//공통부만 form으로 구성
			var postData = $('#ajaxForm').serializeArray();
			
			var adptrGstatSevrName = $('select[name=adptrGstatSevrName]').val();
			var adptrGroupName = $('select[name=adptrGroupName]').val();
			
			postData.push({	name : "adptrGstatSevrName",value : adptrGstatSevrName});
			postData.push({	name : "adptrGroupName",value : adptrGroupName});
			
			var luChangeYn = "0";
			if($("input:checkbox[name=changeYn]").is(":checked")){
				luChangeYn = "1";
			}
			postData.push({	name : "luChangeYn",value : luChangeYn});
			
			console.log(postData);
			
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
				postData.push({ name: "adptrGstatSevrName" , value:$("select[name=adptrGstatSevrName]").val()});
				postData.push({ name: "adptrGroupName" , value:$("select[name=adptrGroupName]").val()});
				//postData.push({ name: "luGroupName" , value:$("input[name=luGroupName]").val()});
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
			}else{
				return false;
			}	
		});
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});
		
		//어댑터그룹명 선택시 lu그룹명 셋팅
		$("select[name=adptrGroupName]").change(function(){
			$('input[name=luGroupName]').val($("select[name=adptrGroupName]").val() + "_");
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
				<div class="title">LU 그룹</div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th colspan="2" style="width:10%;">어댑터 기동 서버명</th>
							<td colspan="4">
								<div class="select-style">	
									<select name="adptrGstatSevrName" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th colspan="2">어댑터 그룹명</th>
							<td colspan="4">
								<div class="select-style">	
									<select name="adptrGroupName" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th colspan="2">LU 그룹명</th>
							<td colspan="4"><input type="text" name="luGroupName"  /></td>
						</tr>
						<tr>
							<th rowspan="7" style="width:10%;">세션정보</th>
							<th style="width:10%;">소프트링크 포트</th>
							<td><input type="text" name="softlinkportno" /></td>
							<th rowspan="4" style="width:10%;">백업정보</th>
							<th style="width:10%;">백업 자동 전환여부</th>
							<td>
								<div class="select-style">	
									<select name="bkupautocnvsnyn" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th>WCA 세션수</th>
							<td><input type="text" name="wcasesscnt" /></td>
							<th>백업 전환 기준 장애율</th>
							<td><input type="text" name="bkupcnvsnbaseobstclrt" style="width:50px" />(%)</td>
						</tr>
						<tr>
							<th>서비스 타임아웃 값</th>
							<td><input type="text" name="svctoutval" style="width:50px"/>초</td>
							<th>백업 어댑터 기동 서버명</th>
							<td><input type="text" name="bkupadptrgstatsevrname" /></td>
						</tr>
						<tr>
							<th>DUMMY 메세지 위치값</th>
							<td><input type="text" name="dmymsgsituval" /></td>
							<th>백업 소프트 링크 포트</th>
							<td><input type="text" name="bkupsoftlinkportno" /></td>
						</tr>
						<tr>
							<th>호스트 송신 RU 크기</th>
							<td><input type="text" name="hostsndmsgruval" /></td>
							<th rowspan="3">로그정보</th>
							<th>로그사용여부</th>
							<td>
								<div class="select-style">	
									<select name="loguseyn" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th>호스트 수신 RU 크기</th>
							<td><input type="text" name="hostdpstruval" /></td>
							<th>로그 레벨명</th>
							<td>
								<div class="select-style">	
									<select name="loglvelname" style="width:100%;"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th>어플리케이션 ID값</th>
							<td><input type="text" name="uapplidname" style="width:200px"/> <input type="checkbox" name="changeYn"/> AppID변경</td>
							<th>최대 로그 파일 값</th>
							<td><input type="text" name="maxlogfileval" style="width:50px"/>MB</td>
						</tr>
						
					</table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>