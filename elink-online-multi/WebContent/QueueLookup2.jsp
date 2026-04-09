<%@page import="jakarta.jms.*"%>
<%@page import="jakarta.jms.TextMessage"%>
<%@page import="jakarta.jms.MessageProducer"%>
<%@page import="jakarta.jms.Session"%>
<%@page import="jakarta.jms.Connection"%>
<%@page import="jakarta.jms.Queue"%>
<%@page import="jakarta.jms.ConnectionFactory"%>
<%@page import="javax.naming.Context"%>
<%@page import="java.util.Hashtable"%>
<%@page import="javax.naming.InitialContext"%>
<%@ page language="java" contentType="text/html; charset=utf-8"
        pageEncoding="utf-8"%>


<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<title>Insert title here</title>
</head>
<body>

        <%
                InitialContext context = null;
                Session sess = null;

                try {
                        context = new InitialContext();

                        ConnectionFactory cf = (ConnectionFactory) context.lookup("com.kbstar.eai.common.FlowRouterConnectionFactory");
                        Queue queue = (Queue) context.lookup("com.kbstar.eai.common.FlowRouterQueue");
                        
                        out.println(queue);

                } catch (Exception e) {
                        //e.printStackTrace(System.out);
                } finally {
                }
        %>
</body>
</html>
