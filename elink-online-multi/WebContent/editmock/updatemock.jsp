<%@page import="org.apache.commons.io.IOUtils"%>
<%@ page language="java" contentType="application/json; charset=utf-8"%>
<%@ page
	import="java.io.*,java.util.*,jakarta.servlet.*,jakarta.servlet.http.*,org.json.simple.*,org.apache.mina.common.ByteBuffer,org.apache.commons.io.FileUtils"%>
<%
final String MOCK_FILE_DIR="/tmp/mock/";
File mockDir = new File(MOCK_FILE_DIR);
String fileName = request.getParameter("file")+".json";
String contentStr = request.getParameter("content");
if(!mockDir.exists()){
	if(mockDir.mkdirs() == false){
		System.err.println("?대뜑 ?앹꽦 ?ㅽ뙣");
		return ;
	}
}
File mockFile = new File(MOCK_FILE_DIR+fileName);
FileWriter fw = new FileWriter(mockFile, false);
IOUtils.write(contentStr, fw);
IOUtils.closeQuietly(fw);
response.getWriter().println("{\"result\":\"success\"}");
response.getWriter().close();
%>
