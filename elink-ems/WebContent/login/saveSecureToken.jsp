<%-- <%@ page import="com.kbstar.wse.agent.message.HttpUserResponseUtil " %>
<%@ page import="jakarta.servlet.RequestDispatcher" %> --%>
<%
//	HttpUserResponseUtil util = new HttpUserResponseUtil(request);
//	if(util.getSecureToken() == null) {
%>
<script language="javascript" src="<%=request.getContextPath() %>/login/authentication.js">
</script>
<form name="moveForm" action="<%=request.getContextPath() %>" target="_top">
</form>
<script language="javascript">
	movePage();
</script>
<%// }  else { %>
<script language="javascript" src="<%=request.getContextPath() %>/login/authentication.js">
</script>
<script language="javascript">
saveSecureToken('<%//=util.getSecureToken()%>');
</script>

<%// } %>