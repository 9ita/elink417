<%@ page import="java.io.*"%>
<%@ page language="java"%>
<%@ page contentType="text/html; charset=utf-8"%>
<%@ taglib prefix="c-rt" uri="/WEB-INF/tld/c-rt.tld"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>
<%@ page import="java.util.*,com.eactive.eai.common.property.PropManager"%>
<%@ page import="com.eactive.eai.common.server.Keys"%> 
<%@ page import="com.eactive.eai.common.monitor.*"%>
<%
PropManager manager = PropManager.getInstance();
Properties prop  = manager.getProperties("TRAN_BLOCK");
String type  = request.getParameter("type");
String name = System.getProperty(Keys.SERVER_KEY);
%>
<?xml version="1.0" encoding="euc-kr" ?>
<Dataset>
<Rows>
<%
	for ( Object obj : prop.keySet()){
		String key = (String)obj;
		if (key.equals(type)){
%>
<Row>
	<Data><%=name%></Data>
	<Data><%=key%></Data>
	<Data><%=prop.getProperty(key)%></Data>
</Row>
<%
		}
	}
%>
</Rows> 
</Dataset>
