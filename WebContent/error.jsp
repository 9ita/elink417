<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" contentType="text/html;charset=utf-8" isErrorPage="true"%>
<html>
  <head>
    <title>Error</title>
  </head>
  <body>
    <p>
      An error has occurred:
    </p>
    <blockquote>
      <label value="{request.errorMessage}" defaultValue=""/>
      <br/>
      <exceptions showMessage="true"/>
    </blockquote>
  </body>
</html>
<% response.setStatus(200); %>
