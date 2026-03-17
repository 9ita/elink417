<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@page import="org.springframework.web.context.support.WebApplicationContextUtils"%>
<%@page import="org.springframework.web.context.WebApplicationContext"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService"%>
<%@ page import="com.eactive.eai.rms.onl.tracking.vo.MemStaticsVo"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.controller.MobileMonitorController"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*"%>
<%@ page import="com.eactive.eai.rms.common.datasource.DataSourceContextHolder"%>
<%@ page import="com.eactive.eai.rms.common.datasource.DataSourceType"%>
<%@ page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.MobileMonitorService"%>

<%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	MobileMonitorService mobileMonitorService = (MobileMonitorService)wac.getBean("mobileMonitorService");

	MobileMonitorController mmC = new MobileMonitorController();
 	String nowTime = CommonUtil.getToday("");
 	String logTime = CommonUtil.getDiffSecDate(nowTime,-30,"yyyyMMddHHmmss");
 	
	
 	int logListCount = 0;
	int returnCount = 0;
	for(DataSourceType d : DataSourceTypeManager.getOnlineDataSourceTypes()){
		DataSourceContextHolder.setDataSourceType(d);
		if("ZSG".equals(d.getName())) continue;  //내부, 대외, 공동만 
 		String service = d.getName();
 	 
 		logListCount = mobileMonitorService.getLogListCount(service , logTime, nowTime);
 		
 		returnCount = returnCount + logListCount;
	}
 	out.print(returnCount);
	
%>

<%!
	private int getDayOfWeekNum() {
		Calendar c = Calendar.getInstance();
		return c.get(Calendar.DAY_OF_WEEK);
	}
	
	private String getTargetJndi( String tgt ) {
		String jndi = "" ;
		if( "내부".equals(tgt) ) {
			jndi = "DSCHCA01DataSource" ;
		} else if( "대외".equals(tgt) ) {
			jndi = "DSCHBA01DataSource" ;
		} else if( "공동".equals(tgt) ) {
			jndi = "DSCHDA01DataSource" ;
		}
		return jndi ;    	
		}
	
	private String getSevrDstcd( String tgt ) {
		String sevrDstcd = "";
		if ("내부".equals(tgt)) {
			sevrDstcd = "1";
		} else if ("대외".equals(tgt)) {
			sevrDstcd = "2";
		} else if ("공동".equals(tgt)) {
			sevrDstcd = "3";
		}
		return sevrDstcd ;    	
	}
	
	
	public Connection getConnection(String dataSourceName) throws Exception {
		Connection con = null;
		try {
			InitialContext ic = new InitialContext();
			DataSource dataSource = (DataSource) ic.lookup(dataSourceName);
			con = dataSource.getConnection();
			return con;
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}
	
	public String getLogList(String jndi, String owner, String logTime, String nowTime) throws Exception {
	
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
	
		StringBuffer sb_sql = new StringBuffer();
	
		String logTablename = "TSEAILG3" + getDayOfWeekNum();
		String logTablename2 = "TSEAILG1" + getDayOfWeekNum();
		
		sb_sql.append(" select count(*)\n");
		sb_sql.append(" from (\n");
		sb_sql.append(" select ROW_NUMBER() OVER (ORDER BY  L1.\"MsgDpstYMS\" DESC) rowno,    \n");
		sb_sql.append(" L1.\"EAIBzwkDstcd\", L1.\"EAISvcName\", L1.\"EAISvcSerno\", L1.\"LogPrcssSerno\", \n");
		sb_sql.append(" C1.\"BzwkDsticName\", L1.\"EAIErrCd\",                            \n");
		sb_sql.append(" L1.\"EAIErrCtnt\", L1.\"LgingSysID\", L1.\"MsgDpstYMS\",          \n");
		sb_sql.append(" L1.\"GstatSysAdptrBzwkGroupName\", L1.\"PsvSysAdptrBzwkGroupName\"    \n");
		sb_sql.append(" from                                                             \n");
		sb_sql.append(" " + owner + "." + logTablename + " L1,                                \n");
		sb_sql.append(" " + owner + ".tseaicm01 C1,                           \n");
		sb_sql.append("( select \"EAIBzwkDstcd\", \"MsgDpstYMS\", \"EAISvcSerno\", MIN(\"LogPrcssSerno\") AS \"LogPrcssSerno\" \n");
		sb_sql.append(" from                                                                           \n");
		sb_sql.append(" " + owner + "." + logTablename	+ "                                               \n");
		sb_sql.append(" where \"MsgDpstYMS\" between '" + logTime + "0000' and '" + nowTime + "9999'  \n");
		sb_sql.append(" and \"RspnsErrcdName\" like 'REC%'                                          \n");
		sb_sql.append(" group by \"EAIBzwkDstcd\",\"MsgDpstYMS\",\"EAISvcSerno\" ) L0 \n");
		sb_sql.append("  where L0.\"EAIBzwkDstcd\" = L1.\"EAIBzwkDstcd\" \n");
		sb_sql.append("  and   L0.\"MsgDpstYMS\" = L1.\"MsgDpstYMS\" \n");
		sb_sql.append("  and   L0.\"EAISvcSerno\" = L1.\"EAISvcSerno\" \n");
		sb_sql.append("  and   L0.\"LogPrcssSerno\" = L1.\"LogPrcssSerno\" \n");
		sb_sql.append(" and L1.\"EAIBzwkDstcd\" = C1.\"EAIBzwkDstcd\"                                  \n");
		sb_sql.append(") AS A, " + owner + "." + logTablename2 + " AS B, " + owner + ".TSEAIHE01 AS C  \n");
		sb_sql.append(" where A.\"EAIBzwkDstcd\" = B.\"EAIBzwkDstcd\" \n");
		sb_sql.append(" and A.\"MsgDpstYMS\" = B.\"MsgDpstYMS\" \n");
		sb_sql.append(" and A.\"EAISvcSerno\" = B.\"EAISvcSerno\" \n");
		sb_sql.append(" and A.\"LogPrcssSerno\" = B.\"LogPrcssSerno\" \n");
		sb_sql.append(" and A.\"EAISvcName\" = C.\"EAISvcName\" \n");
	
		String sql = sb_sql.toString();
		
		//System.out.println(sql);		
		try {
			String reVal = "";
			StringBuffer sb = new StringBuffer();
			conn = getConnection(jndi);
			stmt = conn.createStatement();
			stmt.execute(sql);
			rs = stmt.getResultSet();

			while (rs.next()) {
				String[] row = new String[1];
				reVal = rs.getString(1);
			}
			return reVal;
		} catch (Exception e) {
			System.out.println(e.toString());
			e.printStackTrace();
			throw e;
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (stmt != null)
					stmt.close();
				if (conn != null)
					conn.close();
			} catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}

%>
