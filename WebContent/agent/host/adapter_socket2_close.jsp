<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="com.eactive.eai.common.util.CharsetDecoderUtil" %>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>	

<%
    //
    //  Socket2 adapter session restart command
    
    
    String adapterGroupName      = request.getParameter("adapterGroupName");
    String adapterName           = request.getParameter("adapterName");
    String remoteAddress         = request.getParameter("remoteAddress");
    String localAddress          = request.getParameter("localAddress");
    String sessionName           = request.getParameter("sessionName"); 
        
    if( adapterGroupName == null ) {
        adapterGroupName = "" ;
    }    
    if( adapterName == null ) {
        adapterName = "" ;
    }
    if( remoteAddress == null ) {
        remoteAddress = "" ;
    }
    if( localAddress == null ) {
        localAddress = "" ;
    }
    if( sessionName == null ) {
        sessionName = "" ;
    }

    
    String ret = "" ;
    
    try {
        // OLD COMMAND
        // MonitoringUtil.sessionClose(adapterGroupName, adapterName, remoteAddress, localAddress );
      
        MonitoringUtil.sessionClose( adapterGroupName, sessionName );
        ret = "true" ;
    } catch ( Exception e ) {
        ret = "false" ;

    	if (logger.isError()){
    		logger.error("MonitoringUtil.sessionClose(" + adapterGroupName + ", " + adapterName + ", " + remoteAddress + ", " + localAddress + ")" );
    	}        
        //e.printStackTrace(new java.io.PrintWriter(out));
    }
    
    
    
    out.println( ret );
%>