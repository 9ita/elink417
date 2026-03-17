<%@ page contentType="text/xml;charset=utf-8"%><%
String xmlData = (String)request.getAttribute("param");
System.out.println("xmlData = \n"+ xmlData);
%><%= xmlData%>