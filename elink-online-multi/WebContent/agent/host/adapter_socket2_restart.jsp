<?xml version="1.0" encoding="euc-kr"?>
<%@ page contentType="text/xml; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="com.eactive.eai.common.util.CharsetDecoderUtil" %>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>

<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>	
<%
	// 
	//  Socket2 adapter session restart command
	
	String adapterName      = request.getParameter("adapterName");
		
	if( adapterName == null ) {
		adapterName = "" ;
	}    
    
    String retMsg = null ;
    try {
//TODO WLI => WLS
//    	retMsg = MonitoringUtil.sessionRestart( adapterName);
    } catch ( Exception e ) {
    	if (logger.isError()){
    		logger.error("MonitoringUtil.sessionRestart(" + adapterName + ")" );
    	}
    	//e.printStackTrace(new java.io.PrintWriter(out));
    }
    
    if( retMsg == null  )
    	retMsg = "" ;

    out.println( CharsetDecoderUtil.toKor(retMsg) );
%>