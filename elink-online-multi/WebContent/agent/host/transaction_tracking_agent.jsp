<%-- <%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.*"%>
<%@ page import="com.eactive.eai.common.util.DatetimeUtil"%>
<%@ page import="com.eactive.eai.common.ulog.UlogFinder"%>
<%@ page import="com.eactive.eai.common.ulog.UlogTooManyResultsExeception"%>
<%@ page import="com.eactive.eai.common.message.EAIMessage"%>
<?xml version="1.0" encoding="euc-kr"?>

<%
	String svcOgNo			= request.getParameter("svcOgNo");
	String eaiSvcCd			= request.getParameter("eaiSvcCd");
	String keyMgtMsgCtnt	= request.getParameter("keyMgtMsgCtnt");
	String startTime		= request.getParameter("startTime");
	String endTime			= request.getParameter("endTime");
	String trceAltkey1		= request.getParameter("trceAltkey1");
	String trceAltkey2		= request.getParameter("trceAltkey2");
	String errorYn			= request.getParameter("errorYn");


%>
		<Dataset>
			<Columns>
				<Column Name="SvcOgNo"	Type="string" Size="250" />
				<Column Name="LogPssSno" Type="string" Size="250" />
				<Column Name="KesaSvcCd" Type="string" Size="250" />
				<Column Name="EaiSvcCd" Type="string" Size="250" />
				<Column Name="SngSvrNm" Type="string" Size="250" />
				<Column Name="MdCls"	Type="string" Size="250" />
				<Column Name="BwkClsCd" Type="string" Size="250" />
				<Column Name="MsgRcvTm" Type="string" Size="250" />
				<Column Name="MsgPssTm" Type="string" Size="250" />
			</Columns>
			<Rows>
<%
	try {
		String s = System.getProperty("os.name");

		// conditions
		Map<String, String> condition = new HashMap<String, String>();
		condition.put(UlogFinder.START_TIME, startTime);
		condition.put(UlogFinder.END_TIME,  endTime);
		condition.put(UlogFinder.SERIAL_NO,  svcOgNo);
		condition.put(UlogFinder.SERVICE_NAME,  eaiSvcCd);
		condition.put(UlogFinder.MESSAGE,  keyMgtMsgCtnt);
		condition.put(UlogFinder.TRACE_KEY1,  trceAltkey1);
		condition.put(UlogFinder.TRACE_KEY2,  trceAltkey2);
		condition.put(UlogFinder.ERROR_YN,  errorYn);

		Vector<EAIMessage> list = null;

		// search
		if (s.indexOf("Window") < 0){
			Vector<String> dirs = new Vector<String> ();
			dirs.add("/fslog/eai/filedata/default");
			dirs.add("/fslog/eai/filedata/fallback");
			list = UlogFinder.search(dirs, condition);
		}else{
			Vector<String> dirs = new Vector<String> ();
			dirs.add("C:/KB_EAI/local/project-KB-ulog/log/ulog/default");
			dirs.add("C:/KB_EAI/local/project-KB-ulog/log/ulog/fallback");
			list = UlogFinder.search(dirs, condition );
		}

			for (EAIMessage m : list) {
        // comment : remove from below source code ( deprecated ) : YUN_DEBUG
        // m.getKbMsg().getKBCommon().getPrcssRsultTelgmRecvUapplCd()
%>
	<Row>
	  <Data><%=m.getSvcOgNo()%></Data>
	  <Data><%=m.getLogPssSno()%></Data>
	  <Data><%=m.getKbMsg().getKBCommon().getTelgmRecvTranCd()%></Data>
	  <Data><%=m.getEAISvcCd()%></Data>
	  <Data></Data>
	  <Data><%=m.getKbMsg().getKBCommon().getChnlDstcd()%></Data>
	  <Data><%=m.getBwkCls()%></Data>
	  <Data><%=DatetimeUtil.getCurrentTime(m.getMsgRcvTm()).substring(0,16)%></Data>
	  <Data><%=DatetimeUtil.getCurrentTime(m.getMsgPssTm()).substring(0,16)%></Data>
	</Row>
<%
			}
	} catch (UlogTooManyResultsExeception e){
%>
		<Row>
		  <Data>LIMIT_ERROR</Data>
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
	}
%>
	</Rows>
</Dataset> --%>