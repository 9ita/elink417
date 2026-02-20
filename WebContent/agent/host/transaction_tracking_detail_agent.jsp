<%-- <%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.*"%>
<%@ page import="com.eactive.eai.common.ulog.UlogFinder"%>
<%@ page import="com.eactive.eai.common.util.DatetimeUtil"%>
<%@ page import="com.eactive.eai.common.ulog.UlogTooManyResultsExeception"%>
<%@ page import="com.eactive.eai.common.message.EAIMessage"%>
<%@page import="sun.misc.BASE64Encoder;"%>
<?xml version="1.0" encoding="euc-kr"?>

<Dataset>
	<Columns>
		<Column Name="EAIBzwkDstcd"	Type="string" Size="250" />
		<Column Name="MsgDpstHMS"	Type="string" Size="250" />
		<Column Name="EAISvcSerno"	Type="string" Size="250" />
		<Column Name="KESASvcName"	Type="string" Size="250" />
		<Column Name="LogPrcssSerno"	Type="string" Size="250" />
		<Column Name="EAISevrInstncName"	Type="string" Size="250" />
		<Column Name="EAISvcName"	Type="string" Size="250" />
		<Column Name="SvcHMSEonot"	Type="string" Size="250" />
		<Column Name="SvcMotivUseDstcd"	Type="string" Size="250" />
		<Column Name="SvcPrcssDsticName"	Type="string" Size="250" />
		<Column Name="FlowCtrlRoutName"	Type="string" Size="250" />
		<Column Name="IntgraDsticName"	Type="string" Size="250" />
		<Column Name="GstatSvcDsticName"	Type="string" Size="250" />
		<Column Name="SvcPrcssNo"	Type="string" Size="250" />
		<Column Name="SvcBfClmnLogYn"	Type="string" Size="250" />
		<Column Name="StndMsgUseCd"	Type="string" Size="250" />
		<Column Name="GstatSysAdptrBzwkGroupName"	Type="string" Size="250" />
		<Column Name="PrsntMsgIDName"	Type="string" Size="250" />
		<Column Name="RspnsErrcdName"	Type="string" Size="250" />
		<Column Name="MsgPrcssHMS"	Type="string" Size="250" />
		<Column Name="SevrLogLvelNo"	Type="string" Size="250" />
		<Column Name="SvcLogLvelNo"	Type="string" Size="250" />
		<Column Name="ErrEAISvcName"	Type="string" Size="250" />
		<Column Name="DmndErrChngIDName"	Type="string" Size="250" />
		<Column Name="DmndErrFldName"	Type="string" Size="250" />
		<Column Name="RspnsErrChngIDName"	Type="string" Size="250" />
		<Column Name="RspnsErrFldName"	Type="string" Size="250" />
		<Column Name="PsvIntfacDsticName"	Type="string" Size="250" />
		<Column Name="PsvBzwkSysName"	Type="string" Size="250" />
		<Column Name="PsvSysIDName"	Type="string" Size="250" />
		<Column Name="PsvSysSvcDsticName"	Type="string" Size="250" />
		<Column Name="PsvSysAdptrBzwkGroupName"	Type="string" Size="250" />
		<Column Name="FlovrYn"	Type="string" Size="250" />
		<Column Name="ChngYn"	Type="string" Size="250" />
		<Column Name="ChngMsgIDName"	Type="string" Size="250" />
		<Column Name="InptMsgIDName"	Type="string" Size="250" />
		<Column Name="BascRspnsMsgCmprCtnt"	Type="string" Size="250" />
		<Column Name="BascRspnsChngYn"	Type="string" Size="250" />
		<Column Name="BascRspnsChngMsgIDName"	Type="string" Size="250" />
		<Column Name="ErrRspnsMsgCmprCtnt"	Type="string" Size="250" />
		<Column Name="ErrRspnsChngYn"	Type="string" Size="250" />
		<Column Name="ErrRspnsChngMsgIDName"	Type="string" Size="250" />
		<Column Name="NextSvcPrcssNo"	Type="string" Size="250" />
		<Column Name="OutbndRoutName"	Type="string" Size="250" />
		<Column Name="ToutVal"	Type="string" Size="250" />
		<Column Name="CmpenSvcPrcssName"	Type="string" Size="250" />
		<Column Name="SupplBzwkDataYn"	Type="string" Size="250" />
		<Column Name="KeyMgtMsgCtnt"	Type="string" Size="250" />
		<Column Name="BzwkDataCtnt"	Type="url" Size="6144" />
		<Column Name="BzwkSvcKeyName"	Type="string" Size="250" />
		<Column Name="TotalSvcLen"	Type="string" Size="250" />
		<Column Name="Vsnno"	Type="string" Size="250" />
		<Column Name="IntgraTelgmSerno"	Type="string" Size="250" />
		<Column Name="SvcPertypCd"	Type="string" Size="250" />
		<Column Name="FrstSvcOccurHMS"	Type="string" Size="250" />
		<Column Name="GstatSevrName"	Type="string" Size="250" />
		<Column Name="PsvSevrName"	Type="string" Size="250" />
		<Column Name="RspnsCd"	Type="string" Size="250" />
		<Column Name="ChnlMdiaDstcd"	Type="string" Size="250" />
		<Column Name="SysOperEvirnCd"	Type="string" Size="250" />
		<Column Name="KESAIdiviHdrDstcd"	Type="string" Size="250" />
		<Column Name="SpareInfo3Ctnt"	Type="string" Size="250" />
		<Column Name="KESAIdiviPartlCtnt"	Type="string" Size="6144" />
		<Column Name="RspnErrorMsg"	Type="string" Size="250" />
	</Columns>
	<Rows>
<%
	String svcOgNo			= request.getParameter("svcOgNo");
	String eaiSvcCd			= request.getParameter("eaiSvcCd");
	String startTime		= request.getParameter("startTime");
	String endTime			= request.getParameter("endTime");
	String errorYn			= request.getParameter("errorYn");
	String logPssSno		= request.getParameter("LogPssSno");

	try {
		String s = System.getProperty("os.name");

		// conditions
		Map<String, String> condition = new HashMap<String, String>();
		condition.put(UlogFinder.START_TIME, startTime);
		condition.put(UlogFinder.END_TIME,  endTime);
		condition.put(UlogFinder.SERIAL_NO,  svcOgNo);
		condition.put(UlogFinder.SERVICE_NAME,  eaiSvcCd);
//		condition.put(UlogFinder.MESSAGE,  keyMgtMsgCtnt);
//		condition.put(UlogFinder.TRACE_KEY1,  trceAltkey1);
//		condition.put(UlogFinder.TRACE_KEY2,  trceAltkey2);
		condition.put(UlogFinder.ERROR_YN,  errorYn);
		condition.put(UlogFinder.LOG_PROCESS_SERNO, logPssSno);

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
%>
	<Row>

<%
	String [] refMsgIDs = m.getCurrentSvcMsg().getRefMsgIDs();
	String refMsgID = "";

	for (int i = 0; i < refMsgIDs.length; i++)
	{
		refMsgID += refMsgIDs[i] + ",";
	}

	if (!"".equals(refMsgID))
	{
		refMsgID = refMsgID.substring(0, refMsgID.length()-1);
	}
%>



<Data><%=m.getBwkCls()%></Data>
<Data><%=DatetimeUtil.getCurrentTime(m.getMsgRcvTm()).substring(0,16)%></Data>
<Data><%=m.getSvcOgNo()%></Data>
<Data><%=m.getKbMsg().getKBCommon().getTelgmRecvTranCd()%></Data>
<Data><%=m.getLogPssSno()%></Data>
<Data><%=m.getEAISvrInstNm()%></Data>
<Data><%=m.getEAISvcCd()%></Data>
<Data><%=m.getSvcTmEn()%></Data>
<Data><%=m.getSvcTsmtUsgTp()%></Data>
<Data><%=m.getSvcPssTp()%></Data>
<Data><%=m.getFlwCntlRtnNm()%></Data>
<Data><%=m.getUnifTp()%></Data>
<Data><%=m.getSngSvcCls()%></Data>
<Data><%=m.getSvcPssSeq()%></Data>
<Data><%=m.getSvcWlColLogYn()%></Data>
<Data><%=m.getStdMsgUsgCls()%></Data>
<Data><%=m.getSngSysItfTp()%></Data>
<Data><%=m.getLydMsgID()%></Data>
<Data><%=m.getRspErrCd()%></Data>
<Data><%=DatetimeUtil.getCurrentTime(m.getMsgPssTm()).substring(0,16)%></Data>
<Data><%=m.getSvrLogLvl()%></Data>
<Data><%=m.getSvcLogLvl()%></Data>
<Data><%=m.getErrEAISvcName()%></Data>
<Data><%=m.getDmndErrChngIDName()%></Data>
<Data><%=m.getDmndErrFldName()%></Data>
<Data><%=m.getRspnsErrChngIDName()%></Data>
<Data><%=m.getRspnsErrFldName()%></Data>
<Data><%=m.getCurrentSvcMsg().getPsvItfTp      ()%></Data>
<Data><%=m.getCurrentSvcMsg().getPsvBwkSysNm   ()%></Data>
<Data><%=m.getCurrentSvcMsg().getPsvSysID      ()%></Data>
<Data><%=m.getCurrentSvcMsg().getPsvSysSvcCd   ()%></Data>
<Data><%=m.getCurrentSvcMsg().getPsvSysItfTp   ()%></Data>
<Data><%=m.getCurrentSvcMsg().getFlOvrCls      ()%></Data>
<Data><%=m.getCurrentSvcMsg().getCnvEn         ()%></Data>
<Data><%=m.getCurrentSvcMsg().getCnvMsgID      ()%></Data>
<Data><%=refMsgID%></Data>
<Data><%=m.getCurrentSvcMsg().getBsRspMsgCprVl ()%></Data>
<Data><%=m.getCurrentSvcMsg().getBsRspCnvEn    ()%></Data>
<Data><%=m.getCurrentSvcMsg().getBsRspCnvMsgID ()%></Data>
<Data><%=m.getCurrentSvcMsg().getErrRspMsgCprVl()%></Data>
<Data><%=m.getCurrentSvcMsg().getErrRspCnvEn   ()%></Data>
<Data><%=m.getCurrentSvcMsg().getErrRspCnvMsgID()%></Data>
<Data><%=m.getCurrentSvcMsg().getNxtSvcPssSeq  ()%></Data>
<Data><%=m.getCurrentSvcMsg().getOutbRtnNm     ()%></Data>
<Data><%=m.getCurrentSvcMsg().getTmoVl         ()%></Data>
<Data><%=m.getCurrentSvcMsg().getCpnsSvcPssCd  ()%></Data>
<Data></Data>
<Data><%=m.getCurrentSvcMsg().getKeyMgtMsgVl   ()%></Data>

<%
	// YUN_DEBUG 2008.07.30
	Object obj = m.getBizMsg()[0] ;
	String str = null ;
	if( obj == null ) {
		str = "" ;
	} else if( obj instanceof String ) {		
		str = (String)obj ;
		byte [] temp = str.getBytes();
		for( int i = 0 ; i < temp.length ; i++ ) {
			if( temp[i] == 0 ) {
				temp[i] = ' ';
			}
		}
		str = new String(temp);
	} else if( obj instanceof byte[] ) {
		byte [] temp = (byte[])obj ;
		for( int i = 0 ; i < temp.length ; i++ ) {
			if( temp[i] == 0 ) {
				temp[i] = ' ';
			}
		}
		str = new String(temp);
	} else {
		str = obj.toString();
	}

	String bizMsg = "";

	if (str != null && !"".equals(str))
	{
		BASE64Encoder encoder = new BASE64Encoder();
		byte[] b1 = str.getBytes();
		bizMsg = encoder.encode(b1);
	}
  
        // comment : remove from below source code ( deprecated ) : YUN_DEBUG
        // m.getKbMsg().getKBCommon().getPrcssRsultTelgmRecvUapplCd() : [IntgralTelgmSerno]
        // m.getKbMsg().getKBHeader().getTelgmWritOnce() : [FirstSvcOccurHMS]        
        // m.getKbMsg().getKBCommon().getTelgmRecvUapplCd() : [PsvSevrName]
  
%>

<Data><%=bizMsg%></Data>

<Data><%=m.getKbMsg().getBwkSvcKey()%></Data>
<Data></Data>
<Data></Data>
<Data><%=m.getSvcOgNo()%></Data>
<Data><%=m.getKbMsg().getKBHeader().getTelgmDmndDstcd()%></Data>
<Data></Data>
<Data></Data>
<Data></Data>
<Data><%=m.getKbMsg().getKBCommon().getErrcd()%></Data>
<Data><%=m.getKbMsg().getKBCommon().getChnlDstcd()%></Data>
<Data><%=m.getKbMsg().getKBCommon().getSysOperEvirnDstcd()%></Data>
<Data></Data>
<Data></Data>

<%
	// str = m.getKesaMsg().getKesaEachMsg().toString();
	// YUN_DEBUG 2008.07.30
	obj = m.getKbMsg();
	str = "" ;
	if( obj == null ) {
		str = "" ;
	} else if( obj instanceof String ) {		
		str = (String)obj ;
		byte [] temp = str.getBytes();
		for( int i = 0 ; i < temp.length ; i++ ) {
			if( temp[i] == 0 ) {
				temp[i] = ' ';
			}
		}
		str = new String(temp);
	} else if( obj instanceof byte[] ) {
		byte [] temp = (byte[])obj ;
		for( int i = 0 ; i < temp.length ; i++ ) {
			if( temp[i] == 0 ) {
				temp[i] = ' ';
			}
		}
		str = new String(temp);
	} else {
		str = obj.toString();
	}	
	
	bizMsg = "";

	if (str != null && !"".equals(str))
	{
		BASE64Encoder encoder = new BASE64Encoder();
		byte[] b1 = str.getBytes();
		bizMsg = encoder.encode(b1);
	}
	
	String errMsg = m.getRspErrMsg();
	if (errMsg != null && !"".equals(errMsg))
	{
		BASE64Encoder encoder = new BASE64Encoder();
		byte[] b1 = errMsg.getBytes();
		errMsg = encoder.encode(b1);
	}
%>


<Data><%=bizMsg%></Data>
<Data><%=errMsg%></Data>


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
	}
%>
	</Rows>
</Dataset> --%>