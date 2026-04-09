<%@ page language="java" contentType="application/json; charset=utf-8"%>
<%@ page
	import="java.io.*,java.util.*,jakarta.servlet.*,jakarta.servlet.http.*,org.json.simple.*,org.apache.mina.common.ByteBuffer,org.apache.commons.io.FileUtils"%>
<%
final String MOCK_FILE_DIR="/tmp/mock/";
String fileName = request.getParameter("file")+".json";
JSONArray jsonArray = new JSONArray();
File mockFile = new File(MOCK_FILE_DIR+fileName);
if(mockFile.exists()){
	if(mockFile.length() == 0){
		response.getWriter().println("{}");
	}else{
		String fileContent = FileUtils.readFileToString(mockFile);
		response.getWriter().println(fileContent);
	}
}else{
	response.getWriter().println("{\"error\":\""+mockFile.getAbsolutePath()+" is not exist\"}");
}
response.getWriter().close();
%>
