<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" 
        contentType="text/xml; charset=utf-8"
        import="com.eactive.eai.common.monitor.*"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%><%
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
