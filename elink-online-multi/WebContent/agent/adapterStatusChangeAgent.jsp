<%@ page import="java.io.*"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>
<%
    String adapterGroupName = request.getParameter("adapterGroupName");
    String adapterName = request.getParameter("adapterName");
    String statusVal = request.getParameter("status");
	boolean status = false;
	String returnMsg = null;
    
	try {
    	status = Boolean.parseBoolean(statusVal);
	}
	catch(Exception ex) {
		returnMsg = ex.toString();
	}
	
	if(returnMsg == null) {
	    com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
	    AdapterGroupVO group = manager.getAdapterGroupVO(adapterGroupName);
		if(group == null) {
			returnMsg = "Adapter group not found " + adapterGroupName;
		}
		else {
	   		AdapterVO vo = group.getAdapterVO(adapterName);
			if(vo == null) {
				returnMsg = "Adapter not found " + adapterGroupName + " " + adapterName;
			}
			else {
	            try {
					vo.setStatusForcely(status);
					returnMsg = String.format("Adapter(%s, %s) setStatusForcely to %s", adapterGroupName, adapterName, status);
	            }
	            catch(Exception ex) {
	            	ex.printStackTrace();
	            	returnMsg = ex.toString();
	            }
	            
			}
		}
	}
%><result>
	<message><%=returnMsg%></message>
</result>