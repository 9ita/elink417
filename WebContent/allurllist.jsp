<%@ page contentType="text/html;charset=utf-8"%>
<%@page import="java.util.*"%>
<%@ page import="com.eactive.eai.adapter.http.dynamic.HttpDynamicInAdapterManager" %>
<%
      List<String> urls = HttpDynamicInAdapterManager.getInstance().getAllUrlList();
      for(String url : urls){
%>
         <%=url%></br>
<%
      }
%>