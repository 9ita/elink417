<%@ page language="java" contentType="text/html; charset=utf-8"%>

<HTML>
<HEAD>
<META http-equiv="Content-Style-Type" content="text/css">
<LINK href="theme/Master.css" rel="stylesheet"
	type="text/css">
<TITLE></TITLE>
<script language="javascript">
function challenge() {
	document.logout.submit();
}
</script>
</HEAD>


<BODY onLoad="challenge()">
<form name="logout" method=post action="<%=request.getContextPath() %>/LoginServlet?method=challenge">
<table cellspacing=0 cellpadding=0 width=100% height=100% border=0 >
	<tr>
		<td align=center valign=middle>
			<table style="border: 1  rgb(0,0,255) solid"  cellpadding="5" cellspacing="5" width="403">
				<tr><td colspan="2" height="5"></td></tr>
				<TR>
					<TH align=right width="77" height="181"></TH>
					<TD width="252" height="181"><h3>로그아웃 중입니다.....</h3></TD>
				</TR>
			</table>
		</td>
	</tr>
</table>

</form>
</BODY>
</html>
