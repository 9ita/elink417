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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">

	var url = '<c:url value="/bap/transaction/procWorkMan.json" />';
	var isDetail = false;

	function init(key, key2, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=bjobBzwkDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.bjobBzwkDstcd).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=osidInstiDstcd]")).setNoValueInclude(true).setNoValue('','<%=localeMessage.getString("combo.all")%>').setData(json.osidInstiDstcd).rendering();
				
				if (typeof callback === 'function') {
					callback(key, key2);
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}
	function detail(key, key2) {
	
		if (!isDetail) return;
		
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				bjobMsgScheID : key,
				bjobDmndSubMsgID : key2
			},
			success : function(json) {
				var detail = json.detail;
				
				$("input,select").each(function(){
					var name = $(this).attr('name').toUpperCase();
					$(this).val(detail[name]);
				});
				
				$("select[name=bjobBzwkDstcd] option").not(":selected").remove();
				$("select[name=osidInstiDstcd] option").not(":selected").remove();
			},
			error : function(e) {
				alert("detail error : " + e.responseText);
			}
		});

	}
	$(document).ready(function() {
		$("input[name=sndrcvStartYMD],input[name=sndrcvEndYMD],input[name=bjobDmndMsgCretnYMD],input[name=msgQueeTracTdmndYMD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
		$("input[name=sndrcvStartHMS],input[name=sndrcvEndHMS],input[name=bjobDmndMsgCretnHMS],input[name=msgQueeTracTdmndHMS]").inputmask("hh:mm:ss",{'autoUnmask':true});
		$("input[name=msgPrcssPrity]").inputmask("9999",{'autoUnmask':true});
		
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.bjobMsgScheID}";
		var key2 = "${param.bjobDmndSubMsgID}";

		if (key != "" && key != "null") {
			isDetail = true;
		}

		init(key, key2, detail);

		$("#btn_delete").click(function() {
			if(!confirm("삭제하시겠습니까?")){
				return;
			}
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
					alert("삭제 되었습니다.");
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
		
		$(".focusOut").click(function(){
			document.body.focus();
		});

		buttonControl(key);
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
				<!-- 삭제 -->
				<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button>
				<!-- 이전 -->
				<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style=""><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
			</div>
			<div class="title"><%=localeMessage.getString("procWork.detailTitle")%></div>		

			<!-- detail -->
			
			<form id="ajaxForm">
				<input type="hidden" name="bjobDmndMsgID" />
				<input type="hidden" name="bjobDmndSubMsgID" "/>
				<table class="table_row" width="100%" cellspacing="0">
					<tr>
						<th width="20%"><%=localeMessage.getString("procWork.bzwkdstcd")%></td>
						<td>
							<select name="bjobBzwkDstcd" value="${param.bjobBzwkDstcd}" style="width:100%"></select> 
						</td>
					</tr>
					<tr>
						<th width="20%"><%=localeMessage.getString("procWork.osidInstiDstcd")%></td>
						<td>
							<select name="osidInstiDstcd" value="${param.osidInstiDstcd}" style="width:100%"></select> 
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.bjobPtrnDstcd")%></td>
						<td>
							<input type="text" name="bjobPtrnDstcd" value="${param.bjobPtrnDstcd}" readOnly> 
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.sysConnDstcd")%></td>
						<td>
							<input type="text" name="sysLnkgDstcd" value="${param.sysLnkgDstcd}" readOnly> 
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.telgmReTralCnt")%></td>
						<td>
							<input type="text" name="telgmReTralCnt" value="${param.telgmReTralCnt}" readOnly> 
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.jobMsgSchId")%></td>
						<td>
							<input type="text" name="bjobMsgScheID" value="${param.bjobMsgScheID}" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.sndrcvStartTime")%></td>
						<td>
							<input type="text" name="sndrcvStartYMD" maxlength=10 value="${param.sndrcvStartYMD}" size="10"readOnly>
							<input type="text" name="sndrcvStartHMS" maxlength=9 value="${param.sndrcvStartHMS}" size="8"readOnly>
							<input type="hidden" name="sndrcvStart" >
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.sndrcvEndTime")%></td>
						<td>
							<input type="text" name="sndrcvEndYMD" maxlength=10 value="${param.sndrcvEndYMD}" size="10"readOnly>
							<input type="text" name="sndrcvEndHMS" maxlength=9 value="${param.sndrcvEndHMS}" size="8"readOnly>
							<input type="hidden" name="sndrcvEnd" >
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.sndrcvfileDirName")%></td>
						<td>
							<input type="text" name="sndrcvFileDirName" value="${param.sndrcvFileDirName}" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.sndrcvfileName")%></td>
						<td>
							<input type="text" name="sndrcvFileName" value="${param.sndrcvFileName}" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.bkupSndrcvFileName")%></td>
						<td>
							<input type="text" name="bkupSndrcvFileName" value="${param.bkupSndrcvFileName}" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.msgPrcssPrity")%></td>
						<td>
							<input type="text" name="msgPrcssPrity" maxlength=3 value="${param.msgPrcssPrity}" size="3" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.jobMsgCreateTime")%></td>
						<td>
							<input type="text" name="bjobDmndMsgCretnYMD" maxlength=10 value="${param.bjobDmndMsgCretnYMD}" size="10" readOnly>
							<input type="text" name="bjobDmndMsgCretnHMS" maxlength=8 value="${param.bjobDmndMsgCretnHMS}" size="8" readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.msgQueeTracTdmndYMD")%></td>
						<td>
							<input type="text" name="msgQueeTracTdmndYMD" maxlength=10 value="${param.msgQueeTracTdmndYMD}" size="10" readOnly>
							<input type="text" name="msgQueeTracTdmndHMS" maxlength=8 value="${param.msgQueeTracTdmndHMS}" size="8"readOnly>
						</td>
					</tr>
					<tr>
						<th width="20%" ><%=localeMessage.getString("procWork.msgPrcssStuscd")%></td>
						<td>
							<input type="text" name="msgPrcssStuscd" value="${param.msgPrcssStuscd}" readOnly>
						</td>
					</tr>
				</table>
			</form>
		</div>
	</div>
</body>
</html>