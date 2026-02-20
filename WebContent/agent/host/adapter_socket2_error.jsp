<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="com.eactive.eai.common.util.CharsetDecoderUtil" %>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>	
<%
	//
	//  Socket2 adapter error info
	
    String adapterGroupName = request.getParameter("adapterGroupName");
	String adapterName      = request.getParameter("adapterName");
	
	if( adapterGroupName == null ) {
		adapterGroupName = "" ;
	}
	
	if( adapterName == null ) {
		adapterName = "" ;
	}
    
    String[] errorList = null ;
    try {
    	errorList = MonitoringUtil.adapterError(adapterGroupName, adapterName);
    } catch ( Exception e ) {
    	if (logger.isError()){
    		logger.error("adapterGroupName=" + adapterGroupName + ",adapterName=" + adapterName );
    	}    	
    	//e.printStackTrace(new java.io.PrintWriter(out));
    }
    
    
    // YUN_DEBUG
    if( errorList != null ){ 
    	if (logger.isDebug()){
    		logger.debug("YUN_DEBUG : ret line count=" + errorList.length );
    		
    	}
    }else{
    	if (logger.isDebug()){
    		logger.debug("YUN_DEBUG : ret is null" );
    	}
    }

    
    if( errorList == null || errorList.length == 0 ) {
    	out.println("");
    } else {
    	int count = 0 ;
    	for( int i = 0 ; i < errorList.length ; i++ ) {
    		out.println( ++count + ":" + CharsetDecoderUtil.toKor(errorList[i]));    		
    	}    	
    }
%>