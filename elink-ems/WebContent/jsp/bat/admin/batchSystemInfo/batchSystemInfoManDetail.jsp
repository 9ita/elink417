<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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

var url      = '<c:url value="/bat/admin/batchSystemInfo/batchSystemInfoMan.json" />';
var url_view = '<c:url value="/bat/admin/batchSystemInfo/batchSystemInfoMan.view" />';
    
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
    
	var isDetail = false;

	function unformatterFunction(cellvalue, options, rowObject) {
		return "";
	}

	function formatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "<img id='btn_pop_delete' name='img_"+rowId+"' src=<c:url value='/img/btn_grid_delete.png' /> />";
	}

	function init(key, sysCode, batType, useyn, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("PRPTYID","PRPTYDETAIL").setObj($("select[name=SYSDVSNCD]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=workGrpCd]").searchable();
				setSearchable('SYSDVSNCD');
				if (typeof callback === 'function') {
					callback(key, sysCode, batType, useyn);
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}

	function detail(key, sysCode, batType, useyn) {

		if (!isDetail) {
			envChangeEvent();
			$("select[name=USAGNM]").change();
				return;
		}
		
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				envRdvs : key,
				systemCd : sysCode,
				batchType : batType,
				useYN : useyn
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;
				$("select[name=ENVRDVSNCD]").val(detail["ENVRDVSNCD"]);
				$("select[name=SYSDVSNCD]").val(detail["SYSDVSNCD"]);
				$("input[name=ENVRDVSNNM]").val(detail["ENVRDVSNNM"]);
				$("input[name=CNTNDNS]").val(detail["CNTNDNS"]);
				var usagnm = detail["USAGNM"];
				$("select[name=USAGNM]").val(usagnm);
				if(usagnm == "AP") {
					$("input[name=FTPTYPE]").val(detail["FTPTYPE"]);
					$("input[name=APPORT]").val(detail["APPORT"]);
					$("input[name=FIXPATH]").val(detail["FIXPATH"]);
				} else if(usagnm == "DB") {
					$("input[name=DBTYPE]").val(detail["DBTYPE"]);
					$("input[name=DBPORT]").val(detail["DBPORT"]);
					$("input[name=DBSID]").val(detail["DBSID"]);					
					$("input[name=DBJNDI]").val(detail["DBJNDI"]);
				}
				
				$("input[name=CNTNID]").val(detail["CNTNID"]);
				$("input[name=CNTNPW]").val(detail["CNTNPW"]);
				$("input[name=CNTNIP]").val(detail["CNTNIP"]);
				$("select[name=USEYN]").val(detail["USEYN"]);	
						
				$("select[name=ENVRDVSNCD]").attr("disabled",true);
				$("select[name=SYSDVSNCD]").attr("disabled",true);				
				$("select[name=USAGNM]").attr("disabled",true);
					
				envChangeEvent();
				$("select[name=USAGNM]").change();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	function envChangeEvent() {
		$("select[name=USAGNM]").change(function() {
			var envVal = $(this).val();
			if(envVal == "AP") {
				$("input[name=DBTYPE]").attr("readonly",true);
				$("input[name=DBPORT]").attr("readonly",true);
				$("input[name=DBSID]").attr("readonly",true);
				$("input[name=DBJNDI]").attr("readonly",true);
				$("input[name=FTPTYPE]").val("SFTP_KEY");
				$("input[name=FTPTYPE]").attr("readonly",false);
				$("input[name=APPORT]").attr("readonly",false);

			} else {
				$("input[name=DBTYPE]").attr("readonly",false);
				$("input[name=DBPORT]").attr("readonly",false);
				$("input[name=DBSID]").attr("readonly",false);
				$("input[name=DBJNDI]").attr("readonly",false);
				$("input[name=FTPTYPE]").val("");
				$("input[name=FTPTYPE]").attr("readonly",true);
				$("input[name=APPORT]").attr("readonly",true);

			} 
			
				
		});
	} 
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.ENVRDVSNNM}";
		var sysCode = "${param.sysCode}";
		var batType = "${param.batType}";
		var useyn = "${param.useyn}";
		if (key != "" && key != "null") {
			isDetail = true;
		}

 		if(devSvr) {
 			svrType = "stg";
		} else if (stgSvr){
			svrType = "prod";
		} else if (!prdSvr){
			svrType = "dev";
		}
		
		
		init(key,sysCode, batType, useyn, detail);

		$("#btn_modify").click(function() {
			var envNms =  document.getElementById("ENVRDVSNCD");
			var envnm = envNms.options[envNms.selectedIndex].text;
			$("input[name=ENVRDVSNNM]").val(envnm);
			var postData = $('#ajaxForm').serializeArray();
			if (isDetail) {
				if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;
				
			} else {
				if ( confirm( '<%=localeMessage.getString("common.checkInsert")%>' ) != true ) return;

			}
						
			var dvsnnms = document.getElementById("SYSDVSNCD");
			var dvsnnm = dvsnnms.options[dvsnnms.selectedIndex].text;
			postData.push({
				name : "ENVRDVSNCD",
				value : envNms.options[envNms.selectedIndex].value
			});
			postData.push({
				name : "SYSDVSNCD",
				value : dvsnnms.options[dvsnnms.selectedIndex].value
			});
			
			postData.push({
				name : "SYSDVSNNM",
				value : dvsnnm
			});
			var usagnms = document.getElementById("USAGNM");
			var usagnm = usagnms.options[usagnms.selectedIndex].value;
			postData.push({
				name : "USAGNM",
				value : usagnm
			});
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
					alert("<%= localeMessage.getString("common.saveMsg") %>");
					goNav(returnUrl);//LIST로 이동
					//isDetail = true;
					//var key = json.adptrCd;
					//detail(key);
					//buttonControl(key);
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
		
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});
		$("#btn_delete").click(function() {
			if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;			
			
			var postData = $('#ajaxForm').serializeArray();
			var envNms =  document.getElementById("ENVRDVSNCD");
			var envnm = envNms.options[envNms.selectedIndex].text;
			$("input[name=ENVRDVSNNM]").val(envnm);
			var dvsnnms = document.getElementById("SYSDVSNCD");
			var dvsnnm = dvsnnms.options[dvsnnms.selectedIndex].text;
			postData.push({
				name : "ENVRDVSNCD",
				value : envNms.options[envNms.selectedIndex].value
			});
			postData.push({
				name : "SYSDVSNCD",
				value : dvsnnms.options[dvsnnms.selectedIndex].value
			});
			
			postData.push({
				name : "SYSDVSNNM",
				value : dvsnnm
			});
			var usagnms = document.getElementById("USAGNM");
			var usagnm = usagnms.options[usagnms.selectedIndex].value;
			postData.push({
				name : "USAGNM",
				value : usagnm
			});
			postData.push({
				name : "cmd",
				value : "DELETE"
			});
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(json) {
					alert("삭제 되었습니다.");
					goNav(returnUrl);//LIST로 이동
					//isDetail = true;
					//var key = json.adptrCd;
					//detail(key);
					//buttonControl(key);
				},
				error : function(e) {
					alert(e.responseText);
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
			<div class="content_middle" id="title">
				<div class="search_wrap">								
					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	
				</div>
				<div class="title">배치 시스템 정보</div>						
				<!-- detail -->
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th>환경<font color="red">*</font></th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="ENVRDVSNCD" id="ENVRDVSNCD">
										<option value="D">개발</option>
										<option value="T">테스트</option>
										<option value="O">운영</option>
									</select>
								</div><!-- end.select-style -->			
							</td>
							<th></th>
							<td style="width:30%;">
								<input type="hidden" name="ENVRDVSNNM" >
							</td>
						</tr>
						<tr>
							<th>사용여부</th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="USEYN" >
										<option value="1">사용</option>
										<option value="0">미사용</option>
									</select>
								</div><!-- end.select-style -->			
							</td>
							<th>시스템코드<font color="red">*</font></th>
							<td style="width:30%;">
								<div class="select-style" style="position: relative; width: 100%;">
									<select name="SYSDVSNCD" id="SYSDVSNCD"></select>
								</div>
							</td>
						</tr>
						<tr><th>거래유형<font color="red">*</font></th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="USAGNM" id="USAGNM" >
										<option value="AP">AP</option>										
										<option value="DB">DB</option>										
									</select>
								</div><!-- end.select-style -->			
							</td>
							<th>FTP 타입<font color="red">*</font></th>
							<td style="width:30%;">
								<input type="text" name="FTPTYPE" readonly>
							</td>
						</tr>
						<tr>
						<th>DB 타입</th><td><input type="text" name="DBTYPE"></td>
						<th>타겟 IP</th><td><input type="text" name="CNTNIP"></td>						
						</tr>
						<tr><th>타겟 DNS</th><td><input type="text" name="CNTNDNS"></td>
							<th>AP 포트</th><td><input type="text" name="APPORT"></td>
						</tr>
						<tr>
							<th>DB 포트</th><td><input type="text" name="DBPORT"></td>
							<th>DB 명(SID)</th>
							<td><input type="text" name="DBSID"></td>
						</tr>
						<tr>
							<th>계정 ID</th><td><input type="text" name="CNTNID"></td>
							<th>DB JNDI<font color="red">*</font></th>
							<td><input type="text" name="DBJNDI"></td>
						</tr>
					</table>
				</form>				
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>