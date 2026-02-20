<%@ page
	import="java.io.*,java.util.*,javax.xml.parsers.*,org.w3c.dom.*,javax.xml.xpath.*,java.sql.*,javax.sql.*,javax.naming.*"%><%@ 
page
	import="com.eactive.eai.transformer.layout.*,com.eactive.eai.transformer.message.*,com.eactive.eai.common.util.Logger"%><%@ 
page
	language="java" contentType="text/html;charset=utf-8"%><%!private String tableowner = com.eactive.eai.common.dao.Keys.TABLE_OWNER; //"inst2.";
	private String dataSourceName = com.eactive.eai.common.dao.Keys.EAI_DATASOURCE; // "KBESBDefaultDataSource";
	private String field_delimiter = "^FLD^";
	private String line_delimiter = "^LINE^";

	public Connection getConnection(String dataSourceName) throws Exception {
		Connection con = null;
		try {
			InitialContext ic = new InitialContext();
			DataSource dataSource = (DataSource) ic.lookup(dataSourceName);
			con = dataSource.getConnection();
			return con;
		} catch (Exception e) {
			//e.printStackTrace();
			throw e;
		}
	}

	public ArrayList getItemInfo(Item sitem, int path) {
		ArrayList alist = new ArrayList();

		StringBuffer sb = new StringBuffer();
		if (sitem.getNodeTypeId() == Item.NODE_MESSAGE
				|| sitem.getNodeTypeId() == Item.NODE_GROUP) {
			sb.append(sitem.getName());
			sb.append(field_delimiter);
			sb.append(sitem.getDescription());
			sb.append(field_delimiter);
			Object obj = sitem.getValue();

			String value = "";

			if (obj == null) {
				value = " ";
			} else if (obj instanceof String) {
				value = new String(((String) obj).getBytes());
			} else if (obj instanceof byte[]) {
				value = new String((byte[]) obj);
			} else {
				value = "";
			}

			sb.append(value);

			sb.append(field_delimiter);
			sb.append(" ");

			alist.add(sb.toString());

			List list = sitem.getChildList();
			path++;
			for (int i = 0; i < list.size(); i++) {
				//System.out.println("LOOP ["+path+"]["+i+"]["+ ((Item)list.get(i)).getName() +"]");                    
				if (!((Item) list.get(i)).toString("", false).equals("")) {
					ArrayList slist = getItemInfo((Item) list.get(i), path);
					for (int j = 0; j < slist.size(); j++) {
						alist.add((String) slist.get(j));
					}
				}
			}
		} else {
			sb.append(sitem.getName());
			sb.append(field_delimiter);
			sb.append(sitem.getDescription());
			sb.append(field_delimiter);
			Object obj = sitem.getValue();

			String value = "";
			if (obj == null) {
				value = "NULL";
			} else if (obj instanceof String) {
				value = new String(((String) obj).getBytes());
			} else if (obj instanceof byte[]) {
				value = new String((byte[]) obj);
			} else {
				value = "";
			}

			sb.append(value);

			sb.append(field_delimiter);
			sb.append("" + sitem.getLength());

			alist.add(sb.toString());
		}
		return alist;
	}

	public int getDayOfWeek(String yyyymmdd) {
		if (yyyymmdd.length() < 8) {
			return -1;
		}

		Calendar calendar = Calendar.getInstance(Locale.KOREAN);
		//System.out.println(calendar.getTimeZone());
		calendar.set(Integer.parseInt(yyyymmdd.substring(0, 4)), Integer
				.parseInt(yyyymmdd.substring(4, 6)) - 1, Integer
				.parseInt(yyyymmdd.substring(6, 8)));
		//System.out.println(calendar);

		return calendar.get(Calendar.DAY_OF_WEEK);
	}%>
<%
	Message message = null;
	String bzwkDstcd = request.getParameter("bzwkDstcd");
	String msgDpstYMS = request.getParameter("msgDpstYMS");
	String uuid = request.getParameter("uuid");
	String seq = request.getParameter("seq");

	String loutName = "";
	String bizMessage = "";

	String errorMsg = null;
	/*
	System.out.println("bzwkDstcd  = " + bzwkDstcd);
	System.out.println("msgDpstYMS     = " + msgDpstYMS);
	System.out.println("uuid= " + uuid);
	System.out.println("seq = " + seq);     
	 */
	Connection conn = null;
	Statement stmt = null;
	ResultSet rs1 = null;
	ResultSet rs2 = null;
	ResultSet rs3 = null;

	ResultSet rsTmp = null;

	String errorCode = "";
	String inboundType = "";
	String outboundType = "";
	String reqTransName = "";
	String resTransName = "";
	String errTransName = "";
	String svcPrcssNo = "1";
	String logErrcd = "";
	int mediaLen = 0;
	String eaiSvcName = "";
	
	StringBuffer sb_sql1 = new StringBuffer();
	StringBuffer sb_sql2 = new StringBuffer();

	int dayOfWeek = -1;
	if (msgDpstYMS != null) {
		dayOfWeek = getDayOfWeek(msgDpstYMS);
	}

	if (dayOfWeek < 1) {
		errorMsg = "Invalid Input msgDpstYMS :" + msgDpstYMS;
	}

	sb_sql1.append(" select EAISevrInstncName,EAISvcName,RspnsErrcdName, \n");
	sb_sql1.append(" SvcMotivUseDstcd, PsvIntfacDsticName,                   \n");
	sb_sql1.append(" EAIOutptDataPtrnDstcd, SvcPrcssNo,  \n");
	sb_sql1.append(" ChngMsgIDName, InptMsgIDName, InptMdiaCgryLen,      \n");
	sb_sql1.append(" BascRspnsChngMsgIDName, ErrRspnsChngMsgIDName,          \n");
	sb_sql1.append(" BzwkDataCtnt                                                \n");
	sb_sql1.append(" from " + tableowner + "tseailg1" + dayOfWeek	+ " \n");
	sb_sql1.append(" where EAIBzwkDstcd = '" + bzwkDstcd + "' \n");
	sb_sql1.append(" and MsgDpstYMS = '" + msgDpstYMS + "' \n");
	sb_sql1.append(" and EAISvcSerno = '" + uuid + "' \n");
	sb_sql1.append(" and LogPrcssSerno = '" + seq + "' \n");
	
	sb_sql2.append(" select BzwkDataCtnt                                         \n");
	sb_sql2.append(" from " + tableowner + "tseailg2" + dayOfWeek + "\n");
	sb_sql2.append(" where EAIBzwkDstcd = '" + bzwkDstcd + "' \n");
	sb_sql2.append(" and MsgDpstYMS = '" + msgDpstYMS + "' \n");
	sb_sql2.append(" and EAISvcSerno = '" + uuid + "' \n");
	sb_sql2.append(" and LogPrcssSerno = '" + seq + "' order by BzwkDataSerno   \n");

	try {
		//-----------------------------------------
		// 1. Get Log Data
		//-----------------------------------------             
		StringBuffer sb = new StringBuffer();

		conn = getConnection(dataSourceName);

		stmt = conn.createStatement();

		//System.out.println("PARSE : SQL - "+ sb_sql1.toString());

		rs1 = stmt.executeQuery(sb_sql1.toString());
		if (rs1.next()) {
			errorCode = rs1.getString("RSPNSERRCDNAME");
			inboundType = rs1.getString("SVCMOTIVUSEDSTCD");
			outboundType = rs1.getString("PSVINTFACDSTICNAME");
			reqTransName = rs1.getString("CHNGMSGIDNAME");
			resTransName = rs1.getString("BASCRSPNSCHNGMSGIDNAME");
			errTransName = rs1.getString("ERRRSPNSCHNGMSGIDNAME");
			bizMessage = rs1.getString("BZWKDATACTNT");
			logErrcd = rs1.getString("EAIOUTPTDATAPTRNDSTCD");
   			eaiSvcName	 = rs1.getString("EAISVCNAME");
   			
			svcPrcssNo = rs1.getString("SVCPRCSSNO");
			mediaLen = rs1.getInt("INPTMDIACGRYLEN");

			rs2 = stmt.executeQuery(sb_sql2.toString());
			while (rs2.next()) {
				bizMessage = bizMessage + rs2.getString("BzwkDataCtnt");
			}
		}

		/*
		System.out.println("PARSE : errorCode - " + errorCode);
		System.out.println("PARSE : inboundType - " + inboundType);
		System.out.println("PARSE : outboundType - " + outboundType);
		System.out.println("PARSE : reqTransName - " + reqTransName);
		System.out.println("PARSE : resTransName - " + resTransName);
		System.out.println("PARSE : errTransName - " + errTransName);
		*/
		
		// A-S 거래일 경우 100 로그에서 변환정보를 읽어와야 한다.
		if ("2".equals(svcPrcssNo.trim())) {
			sb_sql1.setLength(0);
			sb_sql1.append(" select ChngMsgIDName, InptMsgIDName, \n");
			sb_sql1.append(" BascRspnsChngMsgIDName, ErrRspnsChngMsgIDName \n");
			sb_sql1.append(" from " + tableowner + "tseailg1" + dayOfWeek + " \n");
			sb_sql1.append(" where EAIBzwkDstcd = '" + bzwkDstcd + "' \n");
			sb_sql1.append(" and MsgDpstYMS = '" + msgDpstYMS + "' \n");
			sb_sql1.append(" and EAISvcSerno = '" + uuid + "' \n");
			sb_sql1.append(" and LogPrcssSerno = '100' \n");
			rsTmp = stmt.executeQuery(sb_sql1.toString());

			if (rsTmp.next()) {
				reqTransName = rsTmp.getString("CHNGMSGIDNAME");
				resTransName = rsTmp
						.getString("BASCRSPNSCHNGMSGIDNAME");
			}

		}

		String tranName = "";
		boolean isSrc = true;
		//-----------------------------------------
		// 2. Get Layout Name
		//-----------------------------------------
		if ("ASYN".equals(inboundType) && "ASYN".equals(outboundType)
				&& "1".equals(svcPrcssNo.trim())) {
			tranName = reqTransName;

			if ("100".equals(seq)) {
				isSrc = true;
			} else if ("200".equals(seq)) {
				isSrc = false;
			} else if ("300".equals(seq)) {
				isSrc = true;
			} else if ("400".equals(seq)) {
				isSrc = false;
			} else {
				tranName = ""; // no parsing
			}
		} else {
			if ("100".equals(seq)) {
				tranName = reqTransName;
				isSrc = true;
			} else if ("200".equals(seq)) {
				tranName = reqTransName;
				isSrc = false;
			} else if ("300".equals(seq)) {
				tranName = resTransName;
				isSrc = true;
			} else if ("400".equals(seq)) {
				tranName = resTransName;
				isSrc = false;
			} else {
				tranName = ""; // no parsing
			}
		}

		//ERROR 맵핑처리를 위해 Error 시 레이아웃을 에러로 변환
		if (logErrcd.equals("02") && errTransName.trim().length() != 0)
			tranName = errTransName;
	
		/*
		System.out.println("PARSE : tranName - " + tranName);
		System.out.println("isSrc : SourceFlag - " + isSrc);
		*/
		sb_sql1.setLength(0);
		sb_sql1.append(" select LoutName from " + tableowner + "tseaitr02 ");
		sb_sql1.append(" where CnvsnName = '" + tranName + "' ");
		if (isSrc) {
			sb_sql1.append(" and SourcRsultDstcd = 'SRC_LAYOUT' ");
		} else {
			sb_sql1.append(" and SourcRsultDstcd = 'TGT_LAYOUT' ");
		}

		//System.out.println("PARSE : SQL - " + sb_sql1.toString());

		rs3 = stmt.executeQuery(sb_sql1.toString());
		if (rs3.next()) {	
			loutName = rs3.getString("LOUTNAME");
			//-----------------------------------------
			// 3. Parsing BizMessage
			//-----------------------------------------
	
			//System.out.println("PARSE : start - " + loutName);
			LayoutManager manager = LayoutManager.getManager();
			
			// 암호화 된 전문을 복호화 한다.
			try{
			//	bizMessage = new ScpDbAgent().ScpDecB64( "/fsscp/pav/eai/agent0001/scpdb_agent_unix.ini", "SEC", bizMessage, "EUC-KR" );  
			}catch (Exception e){
	  	 	 	Logger.getLogger(Logger.LOGGER_DEFAULT).info(eaiSvcName + " 로그 변환데이타보기 조회중 복호화 오류 발생  ");
			}

			message = MessageFactory.getFactory().getMessage(loutName);
			if (message != null && message instanceof EbcdicMessage) {
				byte[] ebc = bizMessage.getBytes();
				if (ebc.length > 702 && bizMessage.endsWith("ZZ")) {
					byte[] data = new byte[ebc.length - 702 - mediaLen];
					System.arraycopy(ebc, 700 + mediaLen, data, 0,
							data.length);
					message.setData(data);
				} else {
					message.setData(ebc);
				}
			} else if (message != null && message instanceof BytesMessage) {
				byte[] asc = bizMessage.getBytes();
				if (asc.length > 702 && bizMessage.endsWith("ZZ")) {
					byte[] data = new byte[asc.length - 702 - mediaLen];
					System.arraycopy(asc, 700 + mediaLen, data, 0,
							data.length);
					message.setData(data);
				} else {
					message.setData(asc);
				}
			} else if (message != null && message instanceof XMLMessage) {
				String xmlMessage = bizMessage;
	
				if (xmlMessage.indexOf("<?xml") >= 0) {
					xmlMessage = "<?xml version=\"1.0\" encoding=\"euc-kr\"?>"
							+ xmlMessage;
				}
	
				xmlMessage = "<" + loutName + ">" + bizMessage + "</"
						+ loutName + ">";
				message.setData(xmlMessage);
			}
		}else {		// 레이아웃이 존재하지 않는 경우
			errorMsg = "레이아웃이 존재하지 않아 변환데이타 보기를 지원하지 않습니다. ";
		}
	} catch (Exception e) {
		System.out.println(e.toString());
		//e.printStackTrace();
		errorMsg = "전문 데이타 파싱중 오류 발생 _ " + e.getMessage();
	} finally {
		try {
			if (rs1 != null) rs1.close();
			if (rs2 != null) rs2.close();
			if (rs3 != null) rs3.close();
			if (rsTmp != null) rsTmp.close();
			if (stmt != null) stmt.close();
			if (conn != null)
				conn.close();
		} catch (SQLException sqle) {
			System.out.println("SQLException was thrown: "
					+ sqle.getMessage());
		}
	}

	if (errorMsg != null) {
		out.println("AGENT_ERROR : " + errorMsg);
	}

	if (message != null && errorMsg == null) {
		StringBuffer sb = new StringBuffer();
		Item root = message;
		ArrayList alist = getItemInfo(root, 0);

		String itemInfo = "";
		for (int i = 0; i < alist.size(); i++) {
			itemInfo = (String) alist.get(i);
			sb.append(itemInfo);
			sb.append(line_delimiter);
		}
		out.println(sb.toString());
	}
%>