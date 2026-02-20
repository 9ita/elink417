<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.common.monitor.*"%>
<%
  try {
    String recentYn = request.getParameter("recentYn");
    EAIServiceMonitor monitor = EAIServiceMonitor.getInstance();
    if( "N".equals(recentYn) ) {
      monitor.resetAll();
      out.println("INIT:OK");
    } else {
      out.print("INIT:FALSE");
    }
  } catch (Exception e) {
      out.print("INIT:FALSE");
  }
%>
