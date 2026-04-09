<%@ page language="java" contentType="application/json; charset=utf-8"%>
<%@ page
	import="java.io.*,java.util.*,jakarta.servlet.*,jakarta.servlet.http.*,org.json.simple.*,org.apache.mina.common.ByteBuffer,org.apache.commons.io.FileUtils,com.eactive.eai.common.server.EAIServerManager"%>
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

//File directory = new File(MOCK_FILE_DIR);
JSONObject reqJsonObj = (JSONObject)JSONValue.parse(requestMessage);
JSONObject headerObj =(JSONObject)reqJsonObj.get("Header");


JSONObject systemHeaderObj =(JSONObject)headerObj.get("systemHeader");

EAIServerManager eaiServerManager = EAIServerManager.getInstance();
String interfaceId = "";
if (eaiServerManager.isMCI()){
	 interfaceId =(String)systemHeaderObj.get("MCI_INTF_ID");
}else if (eaiServerManager.isEAI()){
	 interfaceId =(String)systemHeaderObj.get("EAI_INTF_ID");
}else if (eaiServerManager.isFEP()){
	 interfaceId =(String)systemHeaderObj.get("FEP_INTF_ID");
}
String tlgrTypeCode =(String)systemHeaderObj.get("TLGR_TYP_DVSN_CD"); //?꾨Ц?좏삎援щ텇肄붾뱶
String lvolDataProcDvsnCode =(String)systemHeaderObj.get("LVOL_DAT_PRCS_DVSN_CD"); //??됰뜲?댄꽣泥섎━援щ텇肄붾뱶

String guid = (String)systemHeaderObj.get("GUID"); //GUID
String frstGuid = (String)systemHeaderObj.get("FRST_GUID"); //FRST_GUID

JSONObject bodyObj =(JSONObject)reqJsonObj.get("Body");
String userId = (String)bodyObj.get("USERID");
	
File mockFile = null;
if ("M".equals(tlgrTypeCode)){
	mockFile = new File(MOCK_FILE_DIR+interfaceId+"-"+lvolDataProcDvsnCode+".json");
	if (!mockFile.exists()){
		mockFile = new File(MOCK_FILE_DIR+interfaceId+".json");
	}
	
}else{
	mockFile = new File(MOCK_FILE_DIR+interfaceId+".json");
}
boolean isLoginIndividual =false;
if ("MUTMDAS00000241".equals(interfaceId)){//濡쒓렇?멸굅??
	File mockFileUser = new File(MOCK_FILE_DIR+interfaceId+"-"+userId+".json");
	if (mockFileUser.exists()){
		mockFile = mockFileUser;
		isLoginIndividual =true;
	}
}


if(mockFile.exists()){
	String fileContent = FileUtils.readFileToString(mockFile);
	JSONObject resJsonObj = (JSONObject)JSONValue.parse(fileContent);
	JSONObject resHeaderObj =(JSONObject)resJsonObj.get("Header");
	JSONObject resSystemHeaderObj =(JSONObject)resHeaderObj.get("systemHeader");
	resSystemHeaderObj.put("GUID",guid);
	resSystemHeaderObj.put("FRST_GUID",frstGuid);
	if ("MUTMDAS00000241".equals(interfaceId) && !isLoginIndividual){//濡쒓렇?멸굅??
		JSONObject resCommonHeaderObj =(JSONObject)resHeaderObj.get("systemHeader");
		resCommonHeaderObj.put("USERID",userId);
		JSONObject resBodyObj =(JSONObject)resJsonObj.get("Body");
		resBodyObj.put("USERID",userId);
		resBodyObj.put("USER_NM",userId);
		resBodyObj.put("TMNL_NO",userId);
	}
	response.setCharacterEncoding("utf-8");
	response.getWriter().println(resJsonObj.toJSONString());
	//old
	//response.getWriter().println(fileContent);
}else{
	response.getWriter().println("{\"error\":\""+mockFile.getAbsolutePath()+" is not exist\"}");
}
response.getWriter().close();
%>
