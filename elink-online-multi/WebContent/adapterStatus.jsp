<%@page import="com.eactive.eai.adapter.socket2.protocol.*"%><%@page import="java.util.concurrent.ConcurrentHashMap,java.util.Iterator,com.eactive.eai.adapter.socket2.config.SocketAdapterManager"%><%@page import="com.eactive.eai.common.session.*"%><%@page import="com.eactive.eai.adapter.*"%><%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%><%
SessionVO svo = null;
String adapterGroupName = request.getParameter("adapterGroupName");
if (adapterGroupName != null) {
	com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
	AdapterGroupVO groupVo = manager.getAdapterGroupVO(adapterGroupName);
	boolean isAlive = groupVo.isAlive();
	System.out.println("adapterGroupName isAlive = " + isAlive);

	Iterator<AdapterVO> adapters = groupVo.getAdapters();
	
	while (adapters.hasNext()) {
		AdapterVO adapter = adapters.next();		
		System.out.println("<br> + ");
		System.out.println(adapter.getName() + " isStarted = " + adapter.isStarted());
		//out.print(adapter.isStarted());
		ISocketAdapter sadapter = SocketAdapterManager.getInstance().getSocketAdapter(adapterGroupName, adapter.getName());
		out.print(sadapter.getState().name());
	}
}
%>