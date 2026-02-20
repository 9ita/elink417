<?xml version="1.0" encoding="euc-kr"?>
<%@ page contentType="text/xml; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.config.MonitoringUtil"%>
<%@ page import="java.util.*,com.eactive.eai.common.util.Logger" %>
<Dataset>
	<Columns>
		<Column Name="AdptrBzwkGroupName" Type="string" Size="255" />
		<Column Name="AdptrBzwkName"      Type="string" Size="255" />
		<Column Name="AdptrBzwkDesc"      Type="string" Size="255" />
		<Column Name="Status"             Type="string" Size="255" />
		<Column Name="Level"              Type="string" Size="255" />
		<Column Name="Level0"             Type="string" Size="255" />
		<Column Name="Level1"             Type="string" Size="255" />
		<Column Name="Level2"             Type="string" Size="255" />
		<Column Name="Level3"             Type="string" Size="255" />
	</Columns>
	<Rows>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
%>		
<%
	//
	//  Socket2 status info

	
    String[][] arrList = null ;
    try {
    	arrList = MonitoringUtil.adapterTraceLevel();
    } catch ( Exception e ) {
    	if (logger.isError()){
    		logger.error(e.toString());
    	}    	
    }
    
    if( arrList == null ) {
%>
		<Row>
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
			out.println("<Row>");
			for( int j = 0 ; j < col ; j++ ) {
				if( j <= 4 )
					out.println("<Data>" + arrList[i][j] + "</Data>");
				else
					break;					
			}
			
			// forth data is current level setting value
			
			out.println("<Data>0</Data>");
			out.println("<Data>1</Data>");
			out.println("<Data>2</Data>");			
			out.println("<Data>3</Data>");			
			out.println("</Row>");
		}
	}
%>
	</Rows>
</Dataset>
