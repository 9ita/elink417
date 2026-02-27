<%@ page contentType="text/html;charset=utf-8"%>
<%@page import="java.util.*"%>
<%@ page import="com.eactive.eai.adapter.http.dynamic.HttpDynamicInAdapterManager" %>
<%
		String[] names = StdErrorCodeManager.getInstance().getAllKeyNames();
		for(String name : names){
			String value = StdErrorCodeManager.getInstance().getSTDErrorCode(name);
%>
			<%=name%>:<%=value %></br>
<%
		}
%>