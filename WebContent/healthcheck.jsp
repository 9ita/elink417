<%@ page contentType="text/html;charset=utf-8"%>
<%@page import="java.util.*"%>
<%@ page import="com.eactive.eai.common.state.ElinkStateManager" %>
<%@ page import="com.eactive.eai.common.state.ElinkState" %>
<%
	ElinkStateManager manager = ElinkStateManager.getInstance();
	if (ElinkState.STARTED == manager.getState()){
%>
	<%=ElinkState.STARTED%>
<%
	}else{
		throw new Exception("not service status");
	}
%>
