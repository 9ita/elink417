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
<!-- [추가 2026-01-16] XML diff 라이브러리 -->
<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/xmldiff/diff2html.min.css"/>" />
<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/xmldiff/xml-diff.css"/>" />
<jsp:include page="/jsp/common/include/script.jsp" />
<!-- [추가 2026-01-16] XML diff 라이브러리 -->
<script language="javascript" src="<c:url value="/xmldiff/diff.min.js"/>"></script>
<script language="javascript" src="<c:url value="/xmldiff/diff2html.min.js"/>"></script>
<script language="javascript" src="<c:url value="/js/vkbeautify.js"/>"></script>

<script language="javascript">
var url      = '<c:url value="/common/acl/mmiLog/mmiLogMan.json" />';
var url_view = '<c:url value="/common/acl/mmiLog/mmiLogMan.view" />';

var currentData = null;
var prevData = null;

function dateFormater(data){
	if (data==null|| data==undefined) return "";
	if (data.trim().length <16) return "";
	var display = "";
	display=display+data.substr(0,4)+"-";
	display=display+data.substr(4,2)+"-";
	display=display+data.substr(6,2)+" ";

	display=display+data.substr(8,2)+":";
	display=display+data.substr(10,2)+":";
	display=display+data.substr(12,2)+".";
	display=display+data.substr(14,2);
	return display;
}

function init(msgDpstHMS, eaiSvcName){
	detail(msgDpstHMS, eaiSvcName);
}

function detail(msgDpstHMS, eaiSvcName) {
	if (!isDetail) return;

	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'DETAIL',
			msgDpstHMS : msgDpstHMS,
			eaiSvcName : eaiSvcName
		},
		success : function(json) {
			currentData = json;
			displayDetail(json);

			// 이전 버전 조회
			requestPrevVersion(json.EAISVCNAME, json.MSGDPSTHMS);
		},
		error : function(e) {
			alert(e.responseText);
		}
	});
}

function displayDetail(data) {
	$("input").attr('readonly', true);

	$("input[name=msgDpstHMS]").val(dateFormater(data.MSGDPSTHMS));
	$("input[name=hdn_msgDpstHMS]").val(data.MSGDPSTHMS);
	$("input[name=eaiSvcName]").val(data.EAISVCNAME);
	$("input[name=verinfo]").val(data.VERINFO);
	$("input[name=actionType]").val(data.ACTIONTYPE == 'U' ? 'Upload' : (data.ACTIONTYPE == 'D' ? 'Delete' : data.ACTIONTYPE));
	$("input[name=deployId]").val(data.DEPLOYID);
	$("input[name=resultCd]").val(data.RESULTCD);
	$("input[name=resultMsg]").val(data.RESULTMSG);

	// XML 내용 표시
	var formattedXml = data.CONTENT ? vkbeautify.xml(data.CONTENT) : '';
	$("#xml_current").text(formattedXml);
	$("#xml_current_hidden").text(formattedXml);
}

function requestPrevVersion(eaiSvcName, msgDpstHMS) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'PREV',
			eaiSvcName : eaiSvcName,
			msgDpstHMS : msgDpstHMS
		},
		success : function(json) {
			if (json) {
				prevData = json;
				var formattedXml = json.CONTENT ? vkbeautify.xml(json.CONTENT) : '';
				$("#xml_prev").text(formattedXml);
				$("input[name=prevMsgDpstHMS]").val(json.MSGDPSTHMS);
				$("input[name=prevVerinfo]").val(json.VERINFO);
				$("#prev_version_info").text('[이전 버전: ' + json.VERINFO + ' (' + dateFormater(json.MSGDPSTHMS) + ')]');

				// XML diff 표시
				showXmlDiff();
			} else {
				prevData = null;
				$("#xml_prev").text('이전 버전 없음');
				$("input[name=prevMsgDpstHMS]").val('');
				$("input[name=prevVerinfo]").val('');
				$("#prev_version_info").text('[이전 버전 없음]');
				$("#xml_diff").html('<div style="padding:20px;text-align:center;color:#999;">이전 버전이 없습니다.</div>');
			}
		},
		error : function(e) {
			prevData = null;
			$("#xml_prev").text('이전 버전 조회 실패');
			$("#xml_diff").html('');
		}
	});
}

function showXmlDiff() {
	if (!currentData || !prevData) {
		$("#xml_diff").html('<div style="padding:20px;text-align:center;color:#999;">비교할 데이터가 없습니다.</div>');
		return;
	}

	var oldXml = prevData.CONTENT ? vkbeautify.xml(prevData.CONTENT) : '';
	var newXml = currentData.CONTENT ? vkbeautify.xml(currentData.CONTENT) : '';

	// jsdiff로 라인 단위 변경 부분 계산
	var diffResult = Diff.diffLines(oldXml, newXml);

	var leftHtml = '';  // 이전 버전 (삭제된 부분)
	var rightHtml = ''; // 현재 버전 (추가된 부분)
	var hasChanges = false;

	diffResult.forEach(function(part) {
		if (part.added || part.removed) {
			hasChanges = true;
			var lines = part.value.split('\n');
			if (lines[lines.length - 1] === '') lines.pop();

			lines.forEach(function(line) {
				var escapedLine = escapeHtml(line);
				if (part.added) {
					rightHtml += '<span class="diff-added">' + escapedLine + '</span>\n';
				} else {
					leftHtml += '<span class="diff-removed">' + escapedLine + '</span>\n';
				}
			});
		}
	});

	var html = '';
	if (!hasChanges) {
		html = '<div style="padding:20px;text-align:center;color:#999;">변경된 내용이 없습니다.</div>';
	} else {
		html = '<table class="diff-side-by-side"><tr>';
		html += '<td class="diff-left"><div class="diff-title">삭제된 내용 (이전)</div><pre class="snapshot-diff-content">' + (leftHtml || '<span style="color:#999;">없음</span>') + '</pre></td>';
		html += '<td class="diff-right"><div class="diff-title">추가된 내용 (현재)</div><pre class="snapshot-diff-content">' + (rightHtml || '<span style="color:#999;">없음</span>') + '</pre></td>';
		html += '</tr></table>';
	}

	$("#xml_diff").html(html);
}

function escapeHtml(text) {
	var div = document.createElement('div');
	div.appendChild(document.createTextNode(text));
	return div.innerHTML;
}

// 이전 Revision으로 이동
function gotoPrevRevision() {
	if (!currentData) return;

	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'PREV',
			eaiSvcName : currentData.EAISVCNAME,
			msgDpstHMS : currentData.MSGDPSTHMS
		},
		success : function(json) {
			if (json) {
				currentData = json;
				displayDetail(json);
				requestPrevVersion(json.EAISVCNAME, json.MSGDPSTHMS);
			} else {
				alert('이전 버전이 없습니다.');
			}
		},
		error : function(e) {
			alert('이전 버전 조회 실패');
		}
	});
}

// 다음 Revision으로 이동
function gotoNextRevision() {
	if (!currentData) return;

	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'NEXT',
			eaiSvcName : currentData.EAISVCNAME,
			msgDpstHMS : currentData.MSGDPSTHMS
		},
		success : function(json) {
			if (json) {
				currentData = json;
				displayDetail(json);
				requestPrevVersion(json.EAISVCNAME, json.MSGDPSTHMS);
			} else {
				alert('다음 버전이 없습니다.');
			}
		},
		error : function(e) {
			alert('다음 버전 조회 실패');
		}
	});
}

$(document).ready(function() {
	var returnUrl = getReturnUrlForReturn();
	var msgDpstHMS = "${param.msgDpstHMS}";
	var eaiSvcName = "${param.eaiSvcName}";

	if ((msgDpstHMS != "" && msgDpstHMS != "null")||(eaiSvcName != "" && eaiSvcName != "null")) {
		isDetail = true;
	}

	init(msgDpstHMS, eaiSvcName);

	$("#btn_previous").click(function() {
		goNav(returnUrl);
	});

	// 이전 Revision
	$("#btn_prevrevision").click(function() {
		gotoPrevRevision();
	});

	// 다음 Revision
	$("#btn_nextrevision").click(function() {
		gotoNextRevision();
	});

	// XML 복사 버튼
	$("#btn_xmlcopy_current").click(function() {
		window.navigator.clipboard.writeText($("#xml_current").text()).then(function() {
			alert("현재 버전 XML 복사완료");
		});
	});

	$("#btn_xmlcopy_prev").click(function() {
		window.navigator.clipboard.writeText($("#xml_prev").text()).then(function() {
			alert("이전 버전 XML 복사완료");
		});
	});

	// 이전 버전의 이전/다음 스냅샷
	$("#btn_prevsnapshot").click(function() {
		if (!prevData) return;

		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'PREV',
				eaiSvcName : prevData.EAISVCNAME,
				msgDpstHMS : prevData.MSGDPSTHMS
			},
			success : function(json) {
				if (json) {
					prevData = json;
					var formattedXml = json.CONTENT ? vkbeautify.xml(json.CONTENT) : '';
					$("#xml_prev").text(formattedXml);
					$("input[name=prevMsgDpstHMS]").val(json.MSGDPSTHMS);
					$("input[name=prevVerinfo]").val(json.VERINFO);
					$("#prev_version_info").text('[이전 버전: ' + json.VERINFO + ' (' + dateFormater(json.MSGDPSTHMS) + ')]');
					showXmlDiff();
				} else {
					alert('더 이전 버전이 없습니다.');
				}
			},
			error : function(e) {
				alert('이전 버전 조회 실패');
			}
		});
	});

	$("#btn_nextsnapshot").click(function() {
		if (!prevData || !currentData) return;

		if (prevData.MSGDPSTHMS >= currentData.MSGDPSTHMS) {
			alert('더이상의 정보가 없습니다.');
			return;
		}

		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'NEXT',
				eaiSvcName : prevData.EAISVCNAME,
				msgDpstHMS : prevData.MSGDPSTHMS
			},
			success : function(json) {
				if (json && json.MSGDPSTHMS < currentData.MSGDPSTHMS) {
					prevData = json;
					var formattedXml = json.CONTENT ? vkbeautify.xml(json.CONTENT) : '';
					$("#xml_prev").text(formattedXml);
					$("input[name=prevMsgDpstHMS]").val(json.MSGDPSTHMS);
					$("input[name=prevVerinfo]").val(json.VERINFO);
					$("#prev_version_info").text('[이전 버전: ' + json.VERINFO + ' (' + dateFormater(json.MSGDPSTHMS) + ')]');
					showXmlDiff();
				} else {
					alert('더이상의 정보가 없습니다.');
				}
			},
			error : function(e) {
				alert('다음 버전 조회 실패');
			}
		});
	});
});
</script>
</head>
<body>
	<div class="right_box">
		<div class="content_top">
			<ul class="path">
				<li><a href="#">${rmsMenuPath}</a></li>
			</ul>
		</div>
		<div class="content_middle" id="content_middle">
			<div class="search_wrap">
				<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
				<button type="button" class="cssbtn" id="btn_prevrevision" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> 이전 Revision</button>
				<button type="button" class="cssbtn" id="btn_nextrevision" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_forward</i> 다음 Revision</button>
			</div>

			<div class="title"><%= localeMessage.getString("mmiLog.titleDetail")%></div>

			<div class="table_row_title">배포 정보</div>
			<form id="ajaxForm">
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:13%;">배포시각</th>
						<td style="width:37%;"><input type="text" name="msgDpstHMS" style="width: 100%" /><input type="hidden" name="hdn_msgDpstHMS"/></td>
						<th style="width:13%;">IF서비스코드</th>
						<td style="width:37%;"><input type="text" name="eaiSvcName" style="width: 100%" /></td>
					</tr>
					<tr>
						<th>버전</th>
						<td><input type="text" name="verinfo" style="width: 100%" /></td>
						<th>액션유형</th>
						<td><input type="text" name="actionType" style="width: 100%" /></td>
					</tr>
					<tr>
						<th>배포자ID</th>
						<td><input type="text" name="deployId" style="width: 100%" /></td>
						<th>처리결과</th>
						<td><input type="text" name="resultCd" style="width: 100%" /></td>
					</tr>
					<tr>
						<th>처리메시지</th>
						<td colspan="3"><input type="text" name="resultMsg" style="width: 100%" /></td>
					</tr>
				</table>
			</form>

			<div class="table_row_title">XML 비교</div>
			<table id="xml_compare" class="table_row" cellspacing="0">
				<tbody>
					<tr height="30px">
						<th class="border-right_solid" width="100%" colspan="2">
							[XML 변경 비교]
						</th>
					</tr>
					<tr>
						<td valign="top" colspan="2" style="max-height:400px; overflow:auto;">
							<div id="xml_diff"></div>
						</td>
					</tr>
					<tr height="40px">
						<th class="border-right_solid" width="50%">
							<span id="prev_version_info">[이전 버전]</span>
							<button type="button" class="cssbtn" id="btn_prevsnapshot" level="R"><i class="material-icons">arrow_back</i> 이전</button>
							<button type="button" class="cssbtn" id="btn_nextsnapshot" level="R"><i class="material-icons">arrow_forward</i> 다음</button>
							<button type="button" class="cssbtn" id="btn_xmlcopy_prev" level="R"><i class="material-icons">content_copy</i> XML 복사</button>
							<input type="hidden" name="prevMsgDpstHMS"/>
							<input type="hidden" name="prevVerinfo"/>
						</th>
						<th class="border-right_solid" width="50%">
							<span id="current_version_info">[현재 버전]</span>
							<button type="button" class="cssbtn" id="btn_xmlcopy_current" level="R"><i class="material-icons">content_copy</i> XML 복사</button>
						</th>
					</tr>
					<tr>
						<td valign="top" class="xml-old" style="max-height:300px; overflow:auto;">
							<div class="pre_container">
								<pre id="xml_prev"></pre>
							</div>
						</td>
						<td valign="top" class="xml-new" style="max-height:300px; overflow:auto;">
							<div class="pre_container">
								<pre id="xml_current"></pre>
								<pre id="xml_current_hidden" class="display_none"></pre>
							</div>
						</td>
					</tr>
				</tbody>
			</table>

		</div>
	</div>
</body>
</html>
