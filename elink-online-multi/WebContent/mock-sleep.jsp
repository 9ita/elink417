<%@ page language="java" contentType="application/json; charset=utf-8"%>
<%@ page
	import="java.io.*,java.util.*,javax.servlet.*,javax.servlet.http.*,org.json.simple.*,org.apache.mina.common.ByteBuffer,org.apache.commons.io.FileUtils"%>
<%
final String MOCK_FILE_DIR="/tmp/mock/";

ServletInputStream sis = request.getInputStream();
ByteBuffer bb = ByteBuffer.allocate(1024).setAutoExpand(true);
int i=0;
byte[] cbuf = new byte[1024];
while( ( i = sis.read(cbuf, 0, 1024) ) != -1 ) {
	if (i==1024){
		bb.put(cbuf);
	}else{
		byte[] tail = new byte[i];
		System.arraycopy(cbuf, 0, tail, 0, i);
		bb.put(tail);
	}
}
byte[] requestBytes = new byte[bb.position()];
bb.position(0);
bb.get(requestBytes);

String requestMessage = new String(requestBytes);

Thread.sleep(120 * 1000L);

//File directory = new File(MOCK_FILE_DIR);
JSONObject reqJsonObj = (JSONObject)JSONValue.parse(requestMessage);
JSONObject headerObj =(JSONObject)reqJsonObj.get("Header");
JSONObject systemHeaderObj =(JSONObject)headerObj.get("systemHeader");
String mciInterfaceId =(String)systemHeaderObj.get("MCI_INTF_ID");

String tlgrTypeCode =(String)systemHeaderObj.get("TLGR_TYP_DVSN_CD"); //전문유형구분코드
String lvolDataProcDvsnCode =(String)systemHeaderObj.get("LVOL_DAT_PRCS_DVSN_CD"); //대량데이터처리구분코드

String guid = (String)systemHeaderObj.get("GUID"); //GUID
String frstGuid = (String)systemHeaderObj.get("FRST_GUID"); //FRST_GUID


File mockFile = null;
if ("M".equals(tlgrTypeCode)){
	mockFile = new File(MOCK_FILE_DIR+mciInterfaceId+"-"+lvolDataProcDvsnCode+".json");
}else{
	mockFile = new File(MOCK_FILE_DIR+mciInterfaceId+".json");
}

if(mockFile.exists()){
	String fileContent = FileUtils.readFileToString(mockFile);
	JSONObject resJsonObj = (JSONObject)JSONValue.parse(fileContent);
	JSONObject resHeaderObj =(JSONObject)resJsonObj.get("Header");
	JSONObject resSystemHeaderObj =(JSONObject)resHeaderObj.get("systemHeader");
	resSystemHeaderObj.put("GUID",guid);
	resSystemHeaderObj.put("FRST_GUID",frstGuid);
	response.setCharacterEncoding("utf-8");
	response.getWriter().println(resJsonObj.toJSONString());
	//old
	//response.getWriter().println(fileContent);
}else{
	response.getWriter().println("{\"error\":\""+mockFile.getAbsolutePath()+" is not exist\"}");
}
response.getWriter().close();
%>