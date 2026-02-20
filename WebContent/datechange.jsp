<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*, 
java.util.*,
com.eactive.eai.adapter.websocket.*,
com.eactive.eai.common.session.*,
com.eactive.eai.adapter.socket2.config.*
"%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>
<%
	String dateChange = request.getParameter("datechange");
	if (dateChange != null && dateChange.trim().length() >0 ){
	    List<String> adapterGroupNames =  WebSocketSessionManager.getInstance().getAdapterGroupNames();
	    for(String adapterGroupName : adapterGroupNames ){
			WebSocketSessionManager.getInstance().sessionCloseAdapter(adapterGroupName);
		}
		adapterGroupNames = SocketAdapterManager.getInstance().searchAdapterGroupName("PROTOCOL","XC3EPB");
	    for(String adapterGroupName : adapterGroupNames ){
			SocketAdapterManager.getInstance().sessionCloseAll(adapterGroupName);
		}
// 		SessionManager.getInstance().removeLocalSession();
	}
 %>
 <html>
 
 
 
 	<form action="">
 		datechahge<input type="text" name="datechange" value="Y">
 		<input type="submit" value="submit" />
 	</form>
 </html>
