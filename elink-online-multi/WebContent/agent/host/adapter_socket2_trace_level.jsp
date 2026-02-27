<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="com.eactive.eai.common.util.CharsetDecoderUtil" %>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>	
<%
	//
	//  Socket2 adapter start/stop command
	
    String adapterGroupName = request.getParameter("adapterGroupName");
	String adapterName      = request.getParameter("adapterName");
	String level            = request.getParameter("level");
	
	if( adapterGroupName == null ) {
		adapterGroupName = "" ;
	}
	
	if( adapterName == null ) {
		adapterName = "" ;
	}
	
	if( level == null ) {
		level = "" ;
	}
	
    String retMsg = null ;
    try {
    	MonitoringUtil.adapterChangeTraceLevel( adapterGroupName, adapterName, Integer.parseInt(level) );
    	retMsg = "true" ;
    } catch ( Exception e ) {
    	if (logger.isError()){
    		logger.error("MonitoringUtil.adapterChangeTraceLevel(" + adapterGroupName + ", " + adapterName + ", " + level  + ")" );
    	}    	
    	//e.printStackTrace(new java.io.PrintWriter(out));
    	retMsg = "false" ;
    }
    
    if( retMsg == null  )
    	retMsg = "" ;
    
    
    out.println( CharsetDecoderUtil.toKor(retMsg) );
%>