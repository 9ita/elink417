<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page import="java.util.Enumeration" %>
<%@ include file="agentInfo.jsp"%>

<%
    /**
     * agentProc - 인증이 완료된 후 호출 되는 페이지
     */

    String resultCode = session.getAttribute("resultCode") == null ? "" : session.getAttribute("resultCode").toString();
    String resultMessage = session.getAttribute("resultMessage") == null ? "" : session.getAttribute("resultMessage").toString();

%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">

    <style>
        table {
            border-collapse: collapse;
        }
        th, td {
            border: 1px solid;
        }
    </style>

    <script>
        var resultCode = "<%=resultCode%>";
        var resultMessage = "<%=resultMessage%>";
        if (resultCode !== '<%=RESULT_CODE_SUCCESS%>' && "" !== resultMessage) {
            alert("<%=resultMessage%>");
        }
    </script>

</head>
<body>

<!-------------------------------------------------
  [ 세션 목록 리스팅 ]
  ------------------------------------------------->
    <table>
        <tr>
            <th>Key</th>
            <th>Value</th>
        </tr>
        <tr>
            <td>Agent Id</td>
            <td><%=agentId%></td>
        </tr>

        <%
            Enumeration e = session.getAttributeNames();
            while (e.hasMoreElements()) {
                String name = e.nextElement().toString();
                String attrName = String.valueOf(session.getAttribute(name));
        %>
        <tr>
            <td bgcolor="#ffffff" width="30%"><%=name%></td>
            <td bgcolor="#dddddd"><%=attrName%></td>
        </tr>
        <% } %>

    </table>


</body>
</html>
