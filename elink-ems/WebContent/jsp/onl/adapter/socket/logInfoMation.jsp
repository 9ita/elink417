<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp"%>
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
</head>
<body>
	<div class="right_box">
		<div class="content_top">
			<ul>
				<li><a href=#>${rmsMenuPath}</a></li>
			</ul>
		</div>
		<!-- end content_top -->
		<div class="content_middle">
			<div class="title"><%= localeMessage.getString("logInfoMation.socketLogLocInfo") %></div>
			<table class="search_condition" cellspacing=0; style="width: 70%;">
				<tbody>
					<tr>
						<th style="width: 200px;"><%= localeMessage.getString("logInfoMation.logLocInfo") %></th>
						<td><br>
							<p>/log/elink/mci|eai|fep|opa/EAI Instance Name/netAdapter.log</p>
							<p>Example : /log/elink/mci/mciSvr11/netAdapter.log</p>
							<br></td>
					</tr>
					<tr>
						<th style="width: 200px;"><%= localeMessage.getString("logInfoMation.errLogLocInfo") %></th>
						<td><br>
							<p>/log/elink/mci|eai|fep|opa/EAI Instance Name/netAdapterError.log</p>
							<p>Example : /log/elink/mci/mciSvr11/netAdapterError.log</p>
							<br></td>
					</tr>
				</tbody>
			</table>

			<div id="pager"></div>
		</div>
		<!-- end content_middle -->
	</div>
	<!-- end right_box -->



</body>
</html>