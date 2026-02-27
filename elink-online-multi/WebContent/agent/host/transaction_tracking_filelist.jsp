<%-- <%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.Vector"%>
<%@ page import="com.eactive.eai.common.ulog.UlogIndexList"%>
<?xml version="1.0" encoding="euc-kr"?>

<Dataset>
	<Columns>
		<Column Name="FileName"	Type="string" Size="250" />
	</Columns>
	<Rows>
<%
	UlogIndexList t = new UlogIndexList();
	Vector vec = t.search();

	for(int i=0;i<vec.size();i++) {
%>
	<Row>
<%
	String fileName = vec.get(i).toString();
%>

		<Data><%=fileName%></Data>
	</Row>
<%
	}
%>
	</Rows>
</Dataset> --%>