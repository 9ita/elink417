<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.eactive.eai.rms.onl.common.util.K8sUtil" %>
<%@ page import="java.util.*" %>

<%

    String namespace = request.getParameter("namespace");
    String label = request.getParameter("label");

    final Map<String, String> queryLabels = new HashMap<>();
    Arrays.stream(label.split(";")).forEach(str -> {
        String[] split = str.split(",");
        queryLabels.put(split[0], split[1]);
    });

    String result;
    StringBuilder builder = new StringBuilder();
    try {
        K8sUtil.getServerInfoByK8sApi(namespace, queryLabels).forEach(builder::append);
        result = builder.toString();
    } catch (Exception e) {
        Arrays.stream(e.getStackTrace()).toList().forEach(builder::append);
        result = builder.toString();
    }

    response.setContentType("text/plain;");

%>
<%=result%>