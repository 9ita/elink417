<%@page import="org.springframework.web.context.support.WebApplicationContextUtils"%>
<%@page import="org.springframework.web.context.WebApplicationContext"%>
<%@page import="com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListService"%>
<%@page import="org.springframework.beans.factory.annotation.Autowired"%>
<%@page import="com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListDao"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page import="java.io.*, 
java.util.*,
javax.xml.parsers.*,
org.w3c.dom.*,
javax.xml.xpath.*,
java.sql.*,
javax.sql.*,
com.eactive.eai.agent.command.*,
com.eactive.eai.agent.*,
com.eactive.eai.rms.onl.common.util.*,
com.eactive.eai.rms.common.datasource.*,
org.apache.commons.logging.Log,
org.apache.commons.logging.LogFactory,
java.util.Arrays,
com.eactive.eai.rms.common.util.StringUtils,
com.eactive.eai.common.util.*,
com.eactive.eai.rms.common.util.CommonUtil,
com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListService
" %>

<%!



%>
<%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	JspForSelectListService service = (JspForSelectListService)wac.getBean("jspForSelectListService");

	List list = service.selectEaiMsgList();
	
	
%>
<html>
	<head>
		<META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8">
		<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
		<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">
		<title>EaiMsg Select List</title>		
		<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/web_ui.css"/>"/>
	<script language="javascript" src="<c:url value="/js/jquery-1.12.1.min.js"/>"></script>
	<script language="javascript" src="<c:url value="/js/prefixfree.min.js"/>"></script> 	
<script language="JavaScript">
</script>
	</head>
	<body>
		<table>
<%
		
		for(int i=0; i<list.size();i++){
			HashMap tmpMap = new HashMap();
			tmpMap = (HashMap)list.get(i);
%>
			<tr>
				<td class="svrName" style="border-left: 1px solid black; padding: 0 10 0 10px;" ><%=tmpMap.get("SVRNAME")%></td>
				<td class="eaiBzwkDstcd" style="border-left: 1px solid black; padding: 0 10 0 10px;"><%=tmpMap.get("EAIBZWKDSTCD")%></td>
				<td class="eaiSvcName" style="border-left: 1px solid black; padding: 0 10 0 10px;"><%=tmpMap.get("EAISVCNAME") %></td>
				<td class="eaiSvcDesc" style="border-left: 1px solid black;border-right: 1px solid black; padding: 0 10 0 10px;" ><%=tmpMap.get("EAISVCDESC") %></td>
			</tr>
<%			
		}
%>
		</table>
	</body>
</html>

