<%@page import="com.eactive.eai.rms.common.context.MonitoringContext"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="java.io.*,java.util.*,com.eactive.eai.common.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*"%>
<%@ page import="com.eactive.eai.rms.common.datasource.*"%>
<%//@ page import="com.penta.scpdb.ScpDbAgent,java.sql.*,javax.sql.*"%>
<%@ page import="javax.naming.Context,com.eactive.eai.common.util.SystemUtil"%>
<%@ page import="com.eactive.eai.rms.common.util.ContainerUtil"%>
<%@ page import="org.springframework.web.context.*, org.springframework.web.context.support.*" %>
<%!
	public Connection getConnection(String datasource) throws Exception {
		try {
			InitialContext context = new InitialContext();
			DataSource ds = null;
			ds = (DataSource) context.lookup(datasource);
			return ds.getConnection();
		} catch (Exception e) {
			throw e;
		}
	}
	
	private String convertSdfTime(Calendar cal) {
		java.util.Date d = cal.getTime();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
		
		return sdf.format(d).toString();	
	}
	
	private Vector getInfo(String mciGuid, Calendar orgCal, String dsName, String schema
			,String path, String key) {
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		Vector rsList = new Vector();
		
		DataSource ds = null;
		
		DataSourceType dt = DataSourceTypeManager.getDataSourceType(dsName);
		String owner = "";
		if(dt != null){
			DataSourceContextHolder.setDataSourceType(dt);
	      	owner = dt.getSchema();
		}
		
		try{
			ServiceLocator sl = ServiceLocator.getInstance();
			ds = sl.getDataSource(dt.getJndiName());
		}catch (Exception e){
			e.printStackTrace();
			return null;
		}
		
		StringBuffer sb_sql = new StringBuffer();
		
		sb_sql.append("SELECT A.\"EAIBZWKDSTCD\" ,                                                                                     \n");
		sb_sql.append("	CASE WHEN A.\"LOGPRCSSSERNO\" = '900' THEN '세션(업무) 에러'                                                   \n");
		sb_sql.append("	ELSE '기관 무(지연)응답' END \"ERRORCTNT\",                                                                    \n");
		sb_sql.append("	B.\"ADPTRBZWKGROUPDESC\",					                                                                 \n");
		sb_sql.append("    B.\"OSIDINSTIBZWKRSEMPNAME\", B.\"OSIDINSTITELNO\",                                                          \n");
		sb_sql.append(" LEFT(A.\"EAISVCNAME\" , 3) \"Code\",																			  \n");
		sb_sql.append(" A.\"BZWKDATACTNT\" 																							  \n");
		sb_sql.append("FROM " + owner + ".TSEAILG1" + orgCal.get(Calendar.DAY_OF_WEEK) + " A, INST1.TSEAIAD01 B                       \n");
		//20201020 검색조건제외요청 GUID 검색가능하능
		//sb_sql.append("WHERE A.\"EAIBZWKDSTCD\" IN ( 'KFM ', 'KJN ' )                                                                  \n");                
		sb_sql.append("WHERE  \"MSGDPSTYMS\" BETWEEN  '" );
		orgCal.add(Calendar.MINUTE , -5);
		sb_sql.append(convertSdfTime(orgCal) + "' and '" );
		orgCal.add(Calendar.MINUTE, 10);
		sb_sql.append(convertSdfTime(orgCal));
		sb_sql.append("'   \n"); 
		sb_sql.append("AND  \"PGUID\" LIKE '" +  mciGuid.substring(0, 33) + "%'                                                         \n");  
		sb_sql.append("AND  RIGHT(\"EAISVCNAME\" , 3) = 'S02'                                                                          \n");
		sb_sql.append("AND  A.\"PSVSYSADPTRBZWKGROUPNAME\" = B.\"ADPTRBZWKGROUPNAME\"                                                  \n");      
		sb_sql.append("ORDER BY \"LOGPRCSSSERNO\" DESC                                                                                 \n"); 
		sb_sql.append("FETCH FIRST 1 ROWS ONLY                                                                                         \n");
		sb_sql.append("WITH UR                                                                                                         \n");
		
		String sql = sb_sql.toString();
		System.out.println("*************** SQL : " + sql);					
		
		try {
			conn = ds.getConnection();
			stmt = conn.createStatement();
			stmt.execute(sql);
			rs = stmt.getResultSet();
			if ( rs.next() ) {
//		Logger.getLogger(Logger.LOGGER_DEFAULT).error("*************** rs  : " + rs.toString());					
				do {
// 					System.out.println("RS 1 : " + rs.getString(1));
// 					System.out.println("RS 2 : " + rs.getString(2));
// 					System.out.println("RS 3 : " + rs.getString(3));
// 					System.out.println("RS 4 : " + rs.getString(4));
// 					System.out.println("RS 5 : " + rs.getString(5));
// 					System.out.println("RS 6 : " + rs.getString(6));
// 					System.out.println("RS 7 : " + rs.getString(7));
					
					rsList.add(rs.getString(1));
					rsList.add(rs.getString(2));
					rsList.add(rs.getString(3));
					rsList.add(rs.getString(4));
					rsList.add(rs.getString(5));
					
					String appCode = rs.getString(6);
					// 암호화 된 전문을 복호화 한다.
					String msgCtnt = rs.getString(7);
					try{
			     		//msgCtnt = new ScpDbAgent().ScpDecB64( path, key, msgCtnt.toString(), "utf-8");
					}catch (Exception e){
			  	 	 	Logger.getLogger(Logger.LOGGER_DEFAULT).info(mciGuid.substring(0, 33) + " 로그 변환데이타보기 조회중 복호화 오류 발생  ");
					}
			     		System.out.println("*************** msgCtnt : " + msgCtnt);		
					// 전문에서 기관코드 분리
					if("EBE".equalsIgnoreCase(appCode)){ 
						rsList.add(msgCtnt.substring(69,72));
					}else if("ELB".equalsIgnoreCase(appCode)){
						rsList.add(msgCtnt.substring(80,83));
					}else{
						rsList.add("NULL");
					}
					
					int cuttedLength = (int) (msgCtnt.trim().length() * 0.8);
					rsList.add(msgCtnt.substring(0, cuttedLength));
				} while ( rs.next() );
			}
		} catch ( Exception e) {
			System.out.println(e.toString());
			e.printStackTrace();
		} finally {
			try {
				if (rs != null) rs.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {	
				if (stmt != null) stmt.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if (conn != null) conn.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
		return rsList;
	}
	
	private String getBankCode(String dsName, String schema, String bankCode) {
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		DataSourceType dt = DataSourceTypeManager.getDataSourceType(dsName);
		String owner = "";
		if(dt != null){
			DataSourceContextHolder.setDataSourceType(dt);
	      	owner = dt.getSchema();
		}
		
		StringBuffer sb_sql = new StringBuffer();
		
		sb_sql.append("SELECT \"PRPTY2VAL\"            \n");
		sb_sql.append("FROM " + owner + ".TSEAICM03   \n");
		sb_sql.append("WHERE \"PRPTYGROUPNAME\" = 'BANKCODE' \n");
		sb_sql.append("AND   \"PRPTYNAME\" = '" + bankCode + "' \n");
		
		String sql = sb_sql.toString();
		try {
			conn = getConnection(dt.getJndiName());
			stmt = conn.createStatement();
			stmt.execute(sql);
			rs = stmt.getResultSet();
			
			if ( rs.next() ) {
				do {
					//System.out.println(rs.getString(1));
					
					//Logger.getLogger(Logger.LOGGER_DEFAULT).error("code : " + bankCode + "  기관명  : " + rs.getString(1));					
					return new String(rs.getString(1)+" (" + bankCode +")");
				} while ( rs.next() );
			}
		} catch ( Exception e) {
			System.out.println(e.toString());
			e.printStackTrace();
		} finally {
			try {
				if (rs != null) rs.close();				
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if (stmt != null) stmt.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if (conn != null) conn.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
		return new String("은행코드 (" + bankCode +")가 존재하지 않습니다.");
	}
	
	private Vector getDetailInfomation(String mciGuid, String path, String key) {
		//1. GUID에서 대상 일자 및 대상 디비를 파싱
		int yy = Integer.valueOf(mciGuid.substring(13,17));
		int mm = Integer.valueOf(mciGuid.substring(17,19));
		int dd = Integer.valueOf(mciGuid.substring(19,21));
		int hh = Integer.valueOf(mciGuid.substring(21,23));
		int MM = Integer.valueOf(mciGuid.substring(23,25));
		
		Calendar orgCal = new GregorianCalendar();
		
		orgCal.set(yy, mm - 1, dd, hh, MM, 00);
		//System.out.println(c);
		
		//----------------------------------------------
		// TODO : Mapping Table을 환경에 맞게 정의
		//----------------------------------------------
	
		//
		Vector rsList = null;
		
		//2. 대외디비에서 해당 GUID 검색 
		//GUID가 대외에 있는 경우는 어뎁터의 이름과 전화번호를 넘겨준다.
//		rsList = getInfo(mciGuid, orgCal, (String) dsMap.get("INSIDE"), (String) toMap.get("INSIDE"));
		rsList = getInfo(mciGuid, orgCal,"DSG", "DSG", path, key);
		//대외 거래인 경우는 대외거래로 처리, 대외 거래가 아닌 경우 공동망 거래 처리
		if ( !rsList.isEmpty() )
			return rsList;
		
		//-----------------------------------------------
		//3. 공동망디비에서 해당 GUID 검색
		//GGID가 공동망인 경우는 은행코드를 검색해서 넘겨준다.
//		rsList = getInfo(mciGuid, orgCal, (String) dsMap.get("INSIDE"), (String) toMap.get("INSIDE"));
		if (! SystemUtil.isDevServer()){
			rsList = getInfo(mciGuid, orgCal, "GSG", "GSG" , path, key);
		}
		if ( !rsList.isEmpty() && !"null".equalsIgnoreCase(rsList.get(5).toString())) {
			//은행코드가 있는 경우 은행코드를 검색해준다.
//			String bankCode = getBankCode((String) dsMap.get("INSIDE"), (String) toMap.get("INSIDE"), (String) rsList.get(5) );
			if (! SystemUtil.isDevServer()){
				String bankCode = getBankCode("GSG", "GSG", (String) rsList.get(5) );
				rsList.add(bankCode); // 인덱스 6
				}
		}
		
		if ( !rsList.isEmpty() )
			return rsList;
		else
			return null;
	}
 %>
<%  
	Vector rsSet = null;
	String mciGuid = request.getParameter("guid");

	ServletContext ctx = pageContext.getServletContext();
	WebApplicationContext wac = WebApplicationContextUtils.getRequiredWebApplicationContext(ctx);
	MonitoringContext monitoringContext = (MonitoringContext)CommonUtil.getBean(request, "monitoringContext");
	
	String path = monitoringContext.getStringProperty("SCP_PATH","/fsscp/pav/eai/agent0001/scpdb_agent_unix.ini");
	String key = monitoringContext.getStringProperty("SCP_KEY","SEC");
	
	rsSet = getDetailInfomation(mciGuid, path, key);
 %>
<% if ( rsSet != null ) { %>
	<table cellspacing="1" cellpadding="0" border="0" class="main_table">
		<tr height="25" class="main_head">
	    	<td width="165">기관명</td>
	        <td width="100">기관담당자</td>
	        <td width="100">연락처</td>
	        <td width="165">비고</td>
		</tr>
		<tr height="25" class="main_body" >
			<td align="center" > <%=rsSet.get(2) %> 
			<% if ( !"null".equalsIgnoreCase(rsSet.get(5).toString())) {
			%> <br> - <%=rsSet.get(7) %> <% } %>
			</td>
			<td align="center" > <%=rsSet.get(3) %> </td>
			<td align="center" > <%=rsSet.get(4) %> </td>
			<td align="center" > <%=rsSet.get(1) %> </td>
		</tr>
		<tr height="10" class="main_body">
			<td colspan = "3" align="left" style="padding-left:5px;"> <div onclick="javascript:showDetailInfo(this,event);" style="cursor:hand;"><b> [ 내용보기 ] </b> </td>
			<td align="right" style="padding-right:5px;"> <div onclick="self.opener = self; window.close();" style="cursor:hand;"> <b> [ 닫  기 ] </b> </div> </td>
		</tr>
		<tr id="showInfo" class="main_body" height="60" style="visibility:hidden;">
			<td colspan = "4" align="left">
			<div style = "width:100%;height:100%;overflow-y:scroll;padding:3px 3px 3px 3px;">
			 <%=rsSet.get(6) %>
			</div> 
			</td>
		</tr>
	</table>
<% } else  {%>
	<table cellspacing="1" cellpadding="0" border="0" class="main_table">
		<tr height="50" class="main_head">
			<td width="535"> 대외 기관 정보가 존재하지 않습니다. </td>
		<tr height="50" class="main_body">
			<td align="right" style="padding-right:5px;"> <div onclick="self.opener = self; window.close();" style="cursor:hand;"> <b> [ 닫  기 ] </b> </div> </td>
		</tr>
	</table>
<% } %>

</html>