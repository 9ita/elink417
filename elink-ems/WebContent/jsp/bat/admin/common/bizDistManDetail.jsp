<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">
	var url      = '<c:url value="/bat/admin/common/bizDistMan.json" />';
	var url_view = '<c:url value="/bat/admin/common/bizDistMan.view" />';
	
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
	
	var isDetail = false;
	
	function isValid() {

		var eaiBzwkDstcd = $('input[name=eaiBzwkDstcd]').val(); 
		if ( eaiBzwkDstcd == "") {
			alert("<%= localeMessage.getString("unifbwkDetail.checkRequired1") %>");
			$('input[name=eaiBzwkDstcd]').focus();
			return false;
		}
		
		var bzwkDsticName = $('input[name=bzwkDsticName]').val();
		if ( bzwkDsticName == "") {
			alert("<%= localeMessage.getString("unifbwkDetail.checkRequired1") %>");
			$('input[name=bzwkDsticName]').focus();
			return false;
		}

		return true;
	}

	function init( key, callback) {
		if (typeof callback === 'function') {
			callback( key);
		}
	
	}
	function detail( key) {

		if (!isDetail)
			return;
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				eaiBzwkDstcd : key
			},
			success : function(json) {
				var data = json;
				$("input[name=eaiBzwkDstcd]").attr('readonly', true);
				
				$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
					var name = $(this).attr("name");
					var tag  = $(this).prop("tagName").toLowerCase();
					
					//컬럼TYPE CHAR 빈값일경우 trim 처리
					var dataVal = data[name.toUpperCase()];
					if(dataVal != null){
						dataVal = dataVal.trim();
					}
					$(tag+"[name="+name+"]").val(dataVal);
				});

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.eaiBzwkDstcd}";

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
		
		init(key, detail);

		$("#btn_modify").click(function() {
			if (!isValid()) return;
			
			if (isDetail) {
				if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;
			} else {
				if ( confirm( '<%=localeMessage.getString("common.checkInsert")%>' ) != true ) return;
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
			
			if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){  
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
			}else{
				return false;
			}	
			
		});
		
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});

		$("#btn_download_sql").click(function() {
			
			if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;
			
			var postData = $('#ajaxForm').serializeArray();
			var fileName = "EAIBZWDSTCD_INPUT_QUERY.sql";			

			var eaiBzwkDstcdList = [];
			eaiBzwkDstcdList.push($("input[name=eaiBzwkDstcd]").val().trim());
			
			postData.push({
				name : "eaiBzwkDstcdList",
				value : eaiBzwkDstcdList
			});
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
			postData.push({
				name : "fileName",
				value : fileName
			});

			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					var filePath = args.path;
					var url2 = url_view + "?cmd=LIST_FILE_DOWNLOAD";
 			      	url2 = url2 + '&returnUrl='+getReturnUrl();
			      	url2 = url2 + '&menuId='+'${param.menuId}';
				    url2 = url2 + '&filePath='+filePath;
				    url2 = url2 + '&fileName='+fileName;
			            	
					goNav(url2);
					
					alert("업무구분코드 입력 SQL문이 다운로드되었습니다.")
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
		$("img[id=btn_clone_"+svrType+"]").click(function() {
			
			if ( confirm( "복사하시겠습니까?" ) != true ) return;
			
			var postData = $('#ajaxForm').serializeArray();

			var eaiBzwkDstcdList = [];
			eaiBzwkDstcdList.push($("input[name=eaiBzwkDstcd]").val().trim());
			
			postData.push({
				name : "eaiBzwkDstcdList",
				value : eaiBzwkDstcdList
			});
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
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
					if (args.error == "") {
	 					alert("업무코드가 복사되었습니다.");
					} else {
						if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
							alert("업무코드가 이미 존재하여 복사되지 않었습니다.");
						} else {
							alert("오류가 발생하여 복사되지 않았습니다. 오류 : "+args.error);
						}
					}
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
			
		});
		
		buttonControl(key);
		titleControl(key);

 		if(devSvr) {
			setBtnHide(roleString, " ", "btn_clone_dev");
			setBtnHide(roleString, " ", "btn_clone_prod");
			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_stg");
		} else if (stgSvr){
			setBtnHide(roleString, " ", "btn_clone_dev");
			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_prod");
		} else if (prdSvr){
 			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, " ", "btn_clone_prod");		
  			setBtnHide(roleString, " ", "btn_clone_dev");
		} else {
 			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, " ", "btn_clone_prod");		
  			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_dev");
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
			<div class="content_middle">
				<div class="search_wrap">
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" status="DETAIL"/>					 --%>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i><%=localeMessage.getString("button.modify")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title">업무구분</div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
					
						<tr>
							<th style="width:20%;"><%= localeMessage.getString("eaiMsg.bizCode") %></th>
							<td><input type="text" name="eaiBzwkDstcd" maxlength=4 style="display:inline-block; width:calc(100% - 25px);"/>
							<img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.search3") %></th>
							<td><input type="text" name="bzwkDsticName" /></td>
						</tr>
						<tr>
							<th style="width:20%;"><%= localeMessage.getString("unifbwk.applCd") %></th>
							<td><input type="text" name="applCd" maxlength=4/></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.description") %></th>
							<td><input type="text" name="bzwkDsticDesc" /></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.trackAsisKey1") %></th>
							<td><input type="text" name="trackAsisKey1Name" /></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.trackAsisKey2") %></th>
							<td><input type="text" name="trackAsisKey2Name" /></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.rsempName") %></th>
							<td><input type="text" name="rsEmpName" /></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.rspblpsncntpctnt") %></th>
							<td><input type="text" name="rsPblpsncntpcTnt" /></td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("unifbwk.groupCoCd") %></th>
							<td><input type="text" name="groupCoCd" /></td>
						</tr>
					</table>
				</form>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>