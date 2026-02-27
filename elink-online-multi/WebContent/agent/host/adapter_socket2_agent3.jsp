<?xml version="1.0" encoding="euc-kr"?>
<%@ page contentType="text/xml; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>
<Dataset>
    <Columns>
    	<Column Name="EaiSvrInstNm"             Type="string" Size="255" />
        <Column Name="AdptrBzwkGroupName" Type="string" Size="255" />
        <Column Name="AdptrBzwkName"      Type="string" Size="255" />
        <Column Name="AdptrBzwkDesc"      Type="string" Size="255" />
        <Column Name="BwkClsCd"           Type="string" Size="255" />
        <Column Name="BoundUsage"         Type="string" Size="255" />
        <Column Name="SocketType"         Type="string" Size="255" />
        <Column Name="AckSupport"         Type="string" Size="255" />
        <Column Name="LocalAddress"       Type="string" Size="255" />
        <Column Name="RemoteAddress"      Type="string" Size="255" />
        <Column Name="WrittenMessages"    Type="string" Size="255" />
        <Column Name="ReadMessages"       Type="string" Size="255" />
        <Column Name="CreationTime"       Type="string" Size="255" />
        <Column Name="LastIoTime"         Type="string" Size="255" />
        <Column Name="Session"            Type="string" Size="255" />
        <Column Name="Button"             Type="string" Size="255" />        
    </Columns>
    <Rows>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>	
    
<%
    //
    //  Socket2 connection detail   
    
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");
    String adapterGroupName = request.getParameter("adapterGroupName");

    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";
      
    if( adapterGroupName == null )
        adapterGroupName = "";
      

    String stateColor = "";
    String stateText = "";

    String startColor = "";
    String startText = "";
    String startStop = "";
    
    
    String[][] arrList = null ;
    try {
        arrList = MonitoringUtil.sessionList(adapterGroupName);
    } catch ( Exception e ) {
    	if (logger.isError()){
    		logger.error("adapterGroupName=" + adapterGroupName);
    	}    	
        //e.printStackTrace(new java.io.PrintWriter(out));
    }
    if( arrList == null || arrList.length == 0 ) {
%>
        <Row>
        	<Data><%=eaiSvrInstNm%></Data>
            <Data><%=adapterGroupName%></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>
            <Data></Data>            
        </Row>
<%
    
    } else {
        int col = arrList[0].length ;
        int row = arrList.length ;    
        for( int i = 0 ; i < row ; i++ ) {
            %><Row><Data><%=eaiSvrInstNm%></Data><%
            for( int j = 0 ; j < col ; j++ ) {
                // special character
                String val = arrList[i][j];
                val = val.replaceAll("<", "&lt;");
                val = val.replaceAll(">", "&gt;");
                val = val.replaceAll(String.valueOf((char)0x00), "");
                %><Data><%=val%></Data><% 
            }
            %>
            <Data>03</Data>
            </Row><%
        }
    }
%>
    </Rows>
</Dataset>