<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.common.util.RunCommandUtil" %>
<%@ taglib uri="/WEB-INF/tld/c.tld" prefix="c"%><%
	String result =""; 
	RunCommandUtil r = new RunCommandUtil();
	String cmd = "/fswas/wasadm/script/eai/was_sna_status.sh";
		result = r.execCommand(cmd);
%><%= result %>