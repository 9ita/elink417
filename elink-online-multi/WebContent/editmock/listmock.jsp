<%@page import="org.apache.commons.io.FilenameUtils"%>
<%@ page language="java" contentType="application/json; charset=utf-8"%>
<%@ page
	import="java.io.*,java.util.*,jakarta.servlet.*,jakarta.servlet.http.*,org.json.simple.*,org.apache.mina.common.ByteBuffer,org.apache.commons.io.FileUtils"%>
<%
final String MOCK_FILE_DIR="/tmp/mock/";
File mockDir = new File(MOCK_FILE_DIR);
JSONArray jsonArray = new JSONArray();
if(mockDir.exists()){
	for(String fileName : mockDir.list()) {
		jsonArray.add(FilenameUtils.removeExtension(fileName));
	}
}
String resStr = jsonArray.toJSONString();
response.getWriter().println(resStr);
response.getWriter().close();
%>
