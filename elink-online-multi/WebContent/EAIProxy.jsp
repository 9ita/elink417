<%@ page import="java.io.*, 
java.util.*,
javax.xml.parsers.*,
org.w3c.dom.*,
javax.xml.xpath.*,
java.sql.*,
javax.sql.*,
com.eactive.eai.common.util.*,
javax.naming.*"%><%@ page language="java" contentType="text/xml;charset=utf-8"%><%!

private String tableowner = com.eactive.eai.common.dao.Keys.TABLE_OWNER; //"inst2.";
private String dataSourceName = com.eactive.eai.common.dao.Keys.EAI_DATASOURCE; // "KBESBDefaultDataSource";

	public Connection getConnection(String dataSourceName) throws Exception {
		Connection con = null;
		try {
			ServiceLocator sl = ServiceLocator.getInstance();
			DataSource dataSource = sl.getDataSource(dataSourceName);			
			con = dataSource.getConnection();
			return con;
		}
		catch(Exception e) {
			throw e;
		}
	}
	
	public String getLayoutList(int pagesize, int pagenum, String[] condition) throws Exception {
	
		String resultXml = "";
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		int startRow = 1;
		int endRow   = 20;
		StringBuffer sb_sql = new StringBuffer();
		StringBuffer sb_countsql = new StringBuffer();
		
		startRow = (pagenum-1) * pagesize + 1;
		endRow   =  pagenum * pagesize;
		
		int rownum = 0;
		sb_countsql.append(" select count(LOUTNAME) from "+tableowner+"TSEAITR07 \n"); 
		
		sb_sql.append(" select \n"); 
		sb_sql.append(" LOUTNAME AS \"LoutName\", LOUTPTRNNAME AS \"LoutPtrnName\", \n");
		sb_sql.append(" LOUTDESC AS \"LoutDesc\", LASTAMNDHMS AS \"LastAmndHMS\", \n");
		sb_sql.append(" EAIBZWKDSTCD AS \"EAIBzwkDstcd\", UAPPLNAME AS \"UapplName\", SYSINTFACNAME AS \"SysIntfacName\" \n"); 
		sb_sql.append(" from ( \n"); 
		sb_sql.append("	select \n"); 
		sb_sql.append("	ROW_NUMBER() OVER (ORDER BY LOUTNAME) ROWNO, LOUTNAME, LOUTPTRNNAME,LOUTDESC,LASTAMNDHMS,EAIBZWKDSTCD,UAPPLNAME,SYSINTFACNAME \n"); 
		sb_sql.append("	from ( select \n"); 
		sb_sql.append("		LOUTNAME,LOUTPTRNNAME,LOUTDESC,LASTAMNDHMS,EAIBZWKDSTCD,UAPPLNAME,SYSINTFACNAME \n"); 
		sb_sql.append("		from "+tableowner+"TSEAITR07 \n"); 
		//where
		if(condition != null && condition.length > 0) {
			for(int i=0; i<condition.length; i++) {
				if(i == 0) {
					sb_sql.append("		where ");
					sb_countsql.append(" where ");
				}
				else {
					sb_sql.append("		and ");
					sb_countsql.append(" and ");
				}
				sb_sql.append(condition[i]);
				sb_sql.append("\n");
				sb_countsql.append(condition[i]+"\n");
			}
		}
		
		sb_sql.append("	) AS TMP1 \n"); 
		sb_sql.append(" ) AS TMP2 WHERE ROWNO between "+startRow+" and "+endRow+" ");
		
		String sql = sb_sql.toString();
		
		try {
			StringBuffer sb = new StringBuffer();
			conn = getConnection(dataSourceName);
			stmt = conn.createStatement();
// 			System.out.println("sql["+sql+"]");    
      		stmt.execute(sql);
      		rs = stmt.getResultSet();
      		
      		ResultSetMetaData mt = rs.getMetaData();
            
            int colCount = mt.getColumnCount();
//	System.out.println("colCount["+colCount+"]");
            String[] colNames = new String[colCount];
			String[] colTypes = new String[colCount];
            
            for(int i=0; i<colCount; i++) {
                colNames[i] = mt.getColumnName(i+1);
				colTypes[i] = mt.getColumnTypeName(i+1);
//	System.out.println("-> colNames["+i+"] = "+colNames[i]);                
            }
            
            rownum = pagesize * (pagenum -1);
            while(rs.next()) {
                sb.append("<Row rouwnum=\""+ rownum +"\">\n");
                for(int i=0; i<colCount; i++) {
                    sb.append("<Fld id=\""+colNames[i]+"\" type=\""+colTypes[i]+"\">");
                    sb.append(rs.getString(colNames[i]));
                    sb.append("</Fld>\n");
                }
                sb.append("</Row>\n");
				rownum++;
			}               
			
            StringBuffer sb_count = new StringBuffer();
            stmt.execute(sb_countsql.toString());
      		rs = stmt.getResultSet();
      		int totalCount = 0;
      		if(rs.next()) {
      			totalCount = rs.getInt(1);
      		}
      		sb_count.append("<Dao type=\"COUNT\" first=\"transaction\" secound=\"information\">\n");
      		sb_count.append("<Fld id=\"totalcount\">");
      		sb_count.append(""+totalCount);
      		sb_count.append("</Fld>\n");
      		sb_count.append("</Dao>\n");
            
      		//------------------------------------------------------
			resultXml = "<ResultElement>\n<Dao type=\"GRID\" first=\"transaction\" secound=\"information\" count=\""+rownum+"\" pagenum=\""+pagenum+"\">\n";
			resultXml = resultXml + sb.toString() + "</Dao>\n"+sb_count.toString()+"</ResultElement>";
// System.out.println(resultXml);
			return resultXml;
		}
		catch(Exception e) {
			System.out.println(e.toString());
			throw e;
		}
		finally {
			try {
				if(rs != null)	 rs.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(stmt != null) stmt.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(conn != null) conn.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}
	
	public String getLayout(String loutName) throws Exception {
	
		String resultXml = "";
		
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		StringBuffer sb_sql = new StringBuffer();
		
		int rownum = 0;
		
		sb_sql.append(" select  \n");
		sb_sql.append(" LOUTNAME AS \"LoutName\", LOUTITEMNAME AS \"LoutItemName\", LOUTITEMSERNO AS \"LoutItemSerno\", LOUTITEMIDNAME AS \"LoutItemIDName\", \n");
		sb_sql.append(" PARNTLOUTITEMIDNAME AS \"ParntLoutItemIDName\", LOUTITEMDESC AS \"LoutItemDesc\", LOUTITEMNODEPTRNIDNAME AS \"LoutItemNodePtrnIDName\", \n");
		sb_sql.append(" LOUTITEMPTRNIDNAME AS \"LoutItemPtrnIDName\", LOUTITEMPATHNAME AS \"LoutItemPathName\", LOUTITEMLENCNT AS \"LoutItemLenCnt\", \n");
		sb_sql.append(" LOUTITEMREFINFO AS \"LoutItemRefInfo\", LOUTITEMREFINFO2 AS \"LoutItemRefInfo2\", LOUTITEMOCCURPTRNDSTCD AS \"LoutItemOccurPtrnDstcd\", \n");
		sb_sql.append(" LOUTITEMMAXOCCURNOITM AS \"LoutItemMaxOccurNoitm\", LOUTITEMMINOCCURNOITM AS \"LoutItemMinOccurNoitm\", LOUTITEMBASCVAL AS \"LoutItemBascVal\", \n");
		sb_sql.append(" LOUTITEMMSKYN AS \"LoutItemMskYn\", LOUTDPTCNT AS \"LoutDptCnt\", DECPTLENCNT AS \"DecptLenCnt\", LOUTITEMREFPTRNIDNAME AS \"LoutItemRefPtrnIDName\"  \n");
		sb_sql.append(" from "+tableowner+"TSEAITR08  \n");
		//where
		sb_sql.append(" where LOUTNAME = '"+loutName+"' \n");
		sb_sql.append(" order by  LOUTITEMSERNO \n");
		
		String sql = sb_sql.toString();

		try {
			StringBuffer sb = new StringBuffer();
			conn = getConnection(dataSourceName);
			stmt = conn.createStatement();
      		stmt.execute(sql);
      		rs = stmt.getResultSet();
      		
      		ResultSetMetaData mt = rs.getMetaData();
            
            int colCount = mt.getColumnCount();
// System.out.println("colCount["+colCount+"]");
            String[] colNames = new String[colCount];
			String[] colTypes = new String[colCount];
            
            
            for(int i=0; i<colCount; i++) {
                colNames[i] = mt.getColumnName(i+1);
				colTypes[i] = mt.getColumnTypeName(i+1);
// System.out.println("-> colNames["+i+"] = "+colNames[i]);                
            }    

            sb.append("<Fld id=\""+loutName+"\">");
            sb.append("<![CDATA[");
            sb.append("<?xml version=\"1.0\" encoding=\"euc-kr\"?>\n"); 
    		sb.append("<Layout>\n"); 
    		
            while(rs.next()) {
                //sb.append("<Row rouwnum=\""+ rownum +"\" ");
                sb.append("<Row ");
                for(int i=0; i<colCount; i++) {
                    sb.append(" "+colNames[i]+"=\""+rs.getString(colNames[i])+"\" ");
                }
                sb.append("/>\n");
				rownum++;
			}
            sb.append("</Layout>\n"); 
    		sb.append("]]>");
            sb.append("</Fld>\n");

            resultXml = "<ResultElement><IOMap type=\"SELECT\" first=\"resource\" secound=\"iomap\" count=\"1\">\n";
			resultXml = resultXml + sb.toString() + "</IOMap></ResultElement>";
// System.out.println(resultXml);
			return resultXml;
		}
		catch(Exception e) {
			System.out.println(e.toString());
			throw e;
		}
		finally {
			try {
				if(rs != null)	 rs.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(stmt != null) stmt.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(conn != null) conn.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}
	
	public String getServicePort(String serviceName) throws Exception {
		String resultXml = "";
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		StringBuffer sb_sql = new StringBuffer();
		
		int rownum = 0;
		
		sb_sql.append(" SELECT  \n"); 
		sb_sql.append(" distinct HE02.EAISVCNAME\n");
		sb_sql.append(" , '' AS URL \n");
		sb_sql.append(" , AD51.PRPTY2VAL AS IPADDRESS \n");
		sb_sql.append(" , AD52.PRPTY2VAL AS PORTNUMBER \n");
		sb_sql.append(" FROM "+tableowner+"TSEAIHE02 HE02 \n"); 
		sb_sql.append(" ,"+tableowner+"TSEAIAD02 AD02 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'host.name') AD51 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'port.number') AD52 \n"); 
		sb_sql.append(" WHERE HE02.EAISVCNAME = '"+serviceName+"' \n"); 
		sb_sql.append(" AND HE02.PSVSYSADPTRBZWKGROUPNAME = AD02.ADPTRBZWKGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD51.PRPTYGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD52.PRPTYGROUPNAME \n"); 
		sb_sql.append(" UNION  \n"); 
		sb_sql.append(" SELECT  \n"); 
		sb_sql.append(" distinct HE02.EAISVCNAME\n");
		sb_sql.append(" , AD53.PRPTY2VAL AS URL \n");
		sb_sql.append(" , '' AS IPADDRESS \n");
		sb_sql.append(" , '' AS PORTNUMBER \n");
		sb_sql.append(" FROM "+tableowner+"TSEAIHE02 HE02 \n"); 
		sb_sql.append(" ,"+tableowner+"TSEAIAD02 AD02 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'URL') AD53 \n"); 
		sb_sql.append(" WHERE HE02.EAISVCNAME = '"+serviceName+"' \n"); 
		sb_sql.append(" AND HE02.PSVSYSADPTRBZWKGROUPNAME = AD02.ADPTRBZWKGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD53.PRPTYGROUPNAME \n"); 
		
		String sql = sb_sql.toString();
// 		System.out.println("SQL = \n" + sql);
		try {
			StringBuffer sb = new StringBuffer();
			conn = getConnection(dataSourceName);
			stmt = conn.createStatement();
      		stmt.execute(sql);
      		rs = stmt.getResultSet();
    
    		sb.append("<ServicePort>\n"); 

            while(rs.next()) {
                sb.append("<Row ");
                    sb.append(" ServiceCode=\""+rs.getString(1)+"\" ");
                    sb.append(" URL=\""+rs.getString(2)+"\" ");
                    sb.append(" IpAddress=\""+rs.getString(3)+"\" ");
                    sb.append(" Port=\""+rs.getString(4)+"\" ");
                sb.append("/>\n");
				rownum++;
			}
            sb.append("</ServicePort>\n"); 
			resultXml = "<ResultElement>" + sb.toString() + "</ResultElement>";
// System.out.println(resultXml);
			return resultXml;
		}
		catch(Exception e) {
			System.out.println(e.toString());
			throw e;
		}
		finally {
			try {
				if(rs != null)	 rs.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(stmt != null) stmt.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(conn != null) conn.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}
	
	public String[] getServicePortInfo(String serviceName) throws Exception {
		String resultXml = "";
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		StringBuffer sb_sql = new StringBuffer();
		
		int rownum = 0;
		
		sb_sql.append(" SELECT  \n"); 
		sb_sql.append(" distinct HE02.EAISVCNAME\n");
		sb_sql.append(" , '' AS URL \n");
		sb_sql.append(" , AD51.PRPTY2VAL AS IPADDRESS \n");
		sb_sql.append(" , AD52.PRPTY2VAL AS PORTNUMBER \n");
		sb_sql.append(" FROM "+tableowner+"TSEAIHE02 HE02 \n"); 
		sb_sql.append(" ,"+tableowner+"TSEAIAD02 AD02 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'host.name') AD51 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'port.number') AD52 \n"); 
		sb_sql.append(" WHERE HE02.EAISVCNAME = '"+serviceName+"' \n"); 
		sb_sql.append(" AND HE02.PSVSYSADPTRBZWKGROUPNAME = AD02.ADPTRBZWKGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD51.PRPTYGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD52.PRPTYGROUPNAME \n"); 
		sb_sql.append(" UNION  \n"); 
		sb_sql.append(" SELECT  \n"); 
		sb_sql.append(" distinct HE02.EAISVCNAME\n");
		sb_sql.append(" , AD53.PRPTY2VAL AS URL \n");
		sb_sql.append(" , '' AS IPADDRESS \n");
		sb_sql.append(" , '' AS PORTNUMBER \n");
		sb_sql.append(" FROM "+tableowner+"TSEAIHE02 HE02 \n"); 
		sb_sql.append(" ,"+tableowner+"TSEAIAD02 AD02 \n"); 
		sb_sql.append(" ,(SELECT PRPTYGROUPNAME, PRPTY2VAL FROM "+tableowner+"TSEAIAD15 WHERE PRPTYNAME = 'URL') AD53 \n"); 
		sb_sql.append(" WHERE HE02.EAISVCNAME = '"+serviceName+"' \n"); 
		sb_sql.append(" AND HE02.PSVSYSADPTRBZWKGROUPNAME = AD02.ADPTRBZWKGROUPNAME \n"); 
		sb_sql.append(" AND AD02.PRPTYGROUPNAME = AD53.PRPTYGROUPNAME \n"); 
		
		String sql = sb_sql.toString();
// 		System.out.println("SQL = \n" + sql);
		try {
			StringBuffer sb = new StringBuffer();
			conn = getConnection(dataSourceName);
			stmt = conn.createStatement();
      		stmt.execute(sql);
      		rs = stmt.getResultSet();
    
    		String[] portInfo = new String[4]; 

            if(rs.next()) {
            	portInfo[0] = rs.getString(1);
            	portInfo[1] = rs.getString(2);
            	portInfo[2] = rs.getString(3);
            	portInfo[3] = rs.getString(4);
			}
            else {
            	portInfo[0] = "";
            	portInfo[1] = "";
            	portInfo[2] = "";
            	portInfo[3] = "";
            }
           return portInfo;
		}
		catch(Exception e) {
			System.out.println(e.toString());
			throw e;
		}
		finally {
			try {
				if(rs != null)	 rs.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(stmt != null) stmt.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(conn != null) conn.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}
	
	public String getServiceInfo(String serviceName, int pagesize, int pagenum, String selectall) throws Exception {
		String resultXml = "";
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		
		StringBuffer sb_sql = new StringBuffer();
		
		int rownum = 0;
		int startRow = 1;
		int endRow   = 20;
		
		startRow = (pagenum-1) * pagesize + 1;
		endRow   =  pagenum * pagesize;
		
		if("N".equals(selectall)) {
			sb_sql.append(" SELECT * FROM (");
		}
		sb_sql.append(" SELECT ROW_NUMBER() OVER (ORDER BY M.EAIBZWKDSTCD, M.EAISVCNAME) ROWNO,");
		sb_sql.append("\n M.EAIBZWKDSTCD");
		sb_sql.append("\n , M.EAISVCNAME");
		sb_sql.append("\n , M.EAISVCDESC");
		sb_sql.append("\n , M.SVCMOTIVUSEDSTCD");
		sb_sql.append("\n , M.PSVINTFACDSTICNAME");
// 		sb_sql.append("\n , M.CHNGMSGIDNAME");
// 		sb_sql.append("\n , M.BASCRSPNSCHNGMSGIDNAME");
		sb_sql.append("\n , TR02.LOUTNAME AS SRCFD");
		sb_sql.append("\n , TR021.LOUTNAME AS ASCFD");
		sb_sql.append("\n , TR022.LOUTNAME AS TGTFD");
		sb_sql.append("\n FROM (");
		sb_sql.append("\n SELECT ");
		sb_sql.append("\n HE01.EAIBZWKDSTCD");
		sb_sql.append("\n , HE01.EAISVCNAME");
		sb_sql.append("\n , HE01.SVCMOTIVUSEDSTCD");
		sb_sql.append("\n , HE02.PSVINTFACDSTICNAME");
		sb_sql.append("\n , HE01.EAISVCDESC");
		sb_sql.append("\n , HE02.CHNGMSGIDNAME");
		sb_sql.append("\n , HE02.BASCRSPNSCHNGMSGIDNAME");
		sb_sql.append("\n FROM "+tableowner+"TSEAIHE01 HE01");
		sb_sql.append("\n , "+tableowner+"TSEAIHE02 HE02");
		sb_sql.append("\n WHERE HE01.EAISVCNAME LIKE '%"+serviceName+"%'");
		sb_sql.append("\n AND HE01.EAISVCNAME = HE02.EAISVCNAME");
		sb_sql.append("\n ) M");
		sb_sql.append("\n LEFT OUTER JOIN "+tableowner+"TSEAITR02 TR02");
		sb_sql.append("\n ON (M.CHNGMSGIDNAME = TR02.CNVSNNAME AND TR02.SOURCRSULTDSTCD = 'SRC_LAYOUT' AND TR02.CNVSNNAME != '')");
		sb_sql.append("\n LEFT OUTER JOIN "+tableowner+"TSEAITR02 TR021");
		sb_sql.append("\n ON (M.CHNGMSGIDNAME = TR021.CNVSNNAME AND TR021.SOURCRSULTDSTCD = 'TGT_LAYOUT' AND TR021.CNVSNNAME != '')");
		sb_sql.append("\n LEFT OUTER JOIN "+tableowner+"TSEAITR02 TR022");
		sb_sql.append("\n ON (M.BASCRSPNSCHNGMSGIDNAME = TR022.CNVSNNAME AND TR022.SOURCRSULTDSTCD = 'TGT_LAYOUT'  AND TR022.CNVSNNAME != '')");
		if("N".equals(selectall)) {
			sb_sql.append("\n ) AS T WHERE ROWNO between "+startRow+" and "+endRow+" ");
		}
		String sql = sb_sql.toString();
		System.out.println("SQL = \n" + sql);
		try {
			StringBuffer sb = new StringBuffer();
			conn = getConnection(dataSourceName);
			stmt = conn.createStatement();
      		stmt.execute(sql);
      		rs = stmt.getResultSet();
    
//     		sb.append("<ServiceInfo>\n"); 
    		sb.append("<Dao pagesize=\""+pagesize+"\" pagenum=\""+pagenum+"\"  selectall=\""+selectall+"\">\n");
    		
    		if("N".equals(selectall)) {
    			rownum = pagesize * (pagenum -1);
    		}
    		
            while(rs.next()) {
                	sb.append("<Row rouwnum=\"" + rownum + "\" ");
                    sb.append(" EAIBZWKDSTCD=\""+rs.getString("EAIBZWKDSTCD")+"\" ");
                    sb.append(" EAISVCNAME=\""+rs.getString("EAISVCNAME")+"\" ");
                    sb.append(" EAISVCDESC=\""+rs.getString("EAISVCDESC")+"\" ");
                    
                    if("ASYN".equals(rs.getString("SVCMOTIVUSEDSTCD")) && "ASYN".equals(rs.getString("PSVINTFACDSTICNAME"))) {
                    	sb.append(" REQ=\""+rs.getString("SRCFD")+"\" ");
                        sb.append(" RES=\""+rs.getString("ASCFD")+"\" ");
                    }
                    else {
                    	sb.append(" REQ=\""+rs.getString("SRCFD")+"\" ");
                        sb.append(" RES=\""+rs.getString("TGTFD")+"\" ");                        	
                    }
                    sb.append(" SVCMOTIVUSEDSTCD=\""+rs.getString("SVCMOTIVUSEDSTCD")+"\" ");
                    sb.append(" PSVINTFACDSTICNAME=\""+rs.getString("PSVINTFACDSTICNAME")+"\" ");
                    
                   	String[] portInfo = getServicePortInfo(rs.getString("EAISVCNAME"));
                   	sb.append(" URL=\""+portInfo[1]+"\" ");
                    sb.append(" IpAddress=\""+portInfo[2]+"\" ");
                    sb.append(" Port=\""+portInfo[3]+"\" ");                
                sb.append("/>\n");
				rownum++;
			}
            sb.append("</Dao>");
//             sb.append("</ServiceInfo>\n"); 
			resultXml = "<ResultElement>" + sb.toString() + "</ResultElement>";
System.out.println(resultXml);
			return resultXml;
		}
		catch(Exception e) {
			System.out.println(e.toString());
			throw e;
		}
		finally {
			try {
				if(rs != null)	 rs.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(stmt != null) stmt.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
			try {
				if(conn != null) conn.close();
			}
			catch (SQLException sqle) {
				System.out.println("SQLException was thrown: " + sqle.getMessage());
			}
		}
	}
	
	public String makeResponse(
			String serviceName,
			String returnCode,
			String returnMessage,
			String body
			) {
		StringBuffer sb = new StringBuffer();
		
		sb.append("<?xml version=\"1.0\" encoding=\"euc-kr\"?>\n"); 
		sb.append("<Response>\n"); 
		sb.append("<Header>\n"); 
		sb.append("<ServiceName>"+serviceName+"</ServiceName>\n"); 
		sb.append("<Operation>operation</Operation>\n"); 
		sb.append("<ReturnCode>"+returnCode+"</ReturnCode>\n"); 
		sb.append("<ReturnMessage>"+returnMessage+"</ReturnMessage>\n"); 
		sb.append("</Header>\n");
		sb.append(body);
		sb.append("</Response>"); 
		return sb.toString();
	}
%><%
	String responseXml = "";
	String returnCode = "SUCCESS";
	String returnMessage = "서비스가 정상적으로 수행되었습니다.";
	
	InputStream is = request.getInputStream();
	BufferedReader br = new BufferedReader(new InputStreamReader(is));
	String lbuff = br.readLine();
	
	StringBuffer sb = new StringBuffer();
	
	while (lbuff != null) {
		sb.append(lbuff);
		lbuff = br.readLine();
	}
	String reqXml = sb.toString();
	
	DocumentBuilder builder = null;
    
	String serviceName = "";
	String[] whereCaluse = null;
	try {
        builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        ByteArrayInputStream bis = new ByteArrayInputStream(reqXml.getBytes());
        Document doc = builder.parse(bis);
        
        XPathFactory factory = XPathFactory.newInstance();

        XPath xpath = factory.newXPath();

        XPathExpression expr = xpath.compile("//Header/ServiceName/text()");
        Object result = expr.evaluate(doc, XPathConstants.NODESET);
        NodeList nodes = (NodeList) result;

        for (int i = 0; i < nodes.getLength(); i++) {
        	serviceName = nodes.item(i).getNodeValue(); 
        }
        System.out.println("\n\n\n//--------------------------------------------//");
        System.out.println("EAIProxy call - serviceName = " + serviceName); 
        System.out.println(">> tableowner["+tableowner+"]");
		System.out.println(">> dataSourceName["+dataSourceName+"]");
		System.out.println("//--------------------------------------------//");
        
        Node aNode = null;
        
        if("EAILayoutList".equals(serviceName)) {
        	//-------------------------------------
        	// page info
        	//-------------------------------------
        	String pagesize = "20";
        	String pagenum = "1";
        	
        	expr = xpath.compile("//Body/Dao");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;
	        	        
	        for (int i = 0; i < nodes.getLength(); i++) {
			    NamedNodeMap mnMap = nodes.item(i).getAttributes();
	            aNode = mnMap.getNamedItem("pagesize");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	pagesize = ((Attr)aNode).getValue();
				}
	            
	            aNode = mnMap.getNamedItem("pagenum");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	pagenum = ((Attr)aNode).getValue();
				}
	        }
// System.out.println("pagesize = " + pagesize);
// System.out.println("pagenum = " + pagenum);
	        //-------------------------------------
        	expr = xpath.compile("//Body/Dao/Condition/Fld/text()");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;

	        String fldName = "", value = "", condition = "";
	        
	        int wsize = nodes.getLength();
	        whereCaluse = new String[wsize];
	        
	        for (int i = 0; i < wsize; i++) {
	        	condition =  nodes.item(i).getNodeValue();
	            NamedNodeMap mnMap = nodes.item(i).getParentNode().getAttributes();
	            aNode = mnMap.getNamedItem("id");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	fldName = ((Attr)aNode).getValue();
				}
	            
	            aNode = mnMap.getNamedItem("value");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
					value = ((Attr)aNode).getValue();
				}
				
				if("like".equalsIgnoreCase(condition)) {
					whereCaluse[i] = fldName + " " + condition + " '%" + value+"%'"; 
				}
				else {
	            	whereCaluse[i] = fldName + " " + condition + " '" + value+"'"; 
				}
// System.out.println(whereCaluse[i]);
	        }
	        int ipagesize = 20;
	        int ipagenum = 1;
	        
	        try {
	        	ipagesize = Integer.parseInt(pagesize);
	        	ipagenum = Integer.parseInt(pagenum);
	        }
	        catch(Exception e) {
	        	System.out.println("Invalid pagesize, pagenum");
	        }
	        responseXml = getLayoutList(ipagesize, ipagenum, whereCaluse);
	        
        }
        else if("EAILayout".equals(serviceName)) {
	        expr = xpath.compile("//Body/IOMap/Condition/Fld/text()");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;
			
	        String fldName = "", value = "", condition = "";
	        
	        int wsize = nodes.getLength();
	        whereCaluse = new String[wsize];
	        
	        for (int i = 0; i < wsize; i++) {
	        	condition =  nodes.item(i).getNodeValue();
	            NamedNodeMap mnMap = nodes.item(i).getParentNode().getAttributes();
	            aNode = mnMap.getNamedItem("id");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	fldName = ((Attr)aNode).getValue();
				}
	            
	            aNode = mnMap.getNamedItem("value");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
					value = ((Attr)aNode).getValue();
				}
				
				if("like".equalsIgnoreCase(condition)) {
					whereCaluse[i] = fldName + " " + condition + " '%" + value+"%'"; 
				}
				else {
	            	whereCaluse[i] = fldName + " " + condition + " '" + value+"'"; 
				}
	        }
// System.out.println("LoutName =" +value);
	        responseXml = getLayout(value);
        }
        else if("EAIServicePort".equals(serviceName)) {
	        expr = xpath.compile("//Body/ServiceCode/text()");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;
	        
	        String serviceCode = nodes.item(0).getNodeValue();

	        System.out.println("serviceCode =" +serviceCode);
	        responseXml = getServicePort(serviceCode);
        }
        else if("EAIServiceInfo".equals(serviceName)) {
        	String pagesize = "20";
        	String pagenum = "1";
        	String selectall = "N";
        	
        	expr = xpath.compile("//Body/Dao");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;
	        	        
	        for (int i = 0; i < nodes.getLength(); i++) {
			    NamedNodeMap mnMap = nodes.item(i).getAttributes();
	            aNode = mnMap.getNamedItem("pagesize");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	pagesize = ((Attr)aNode).getValue();
				}
	            
	            aNode = mnMap.getNamedItem("pagenum");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	pagenum = ((Attr)aNode).getValue();
				}
	            
	            aNode = mnMap.getNamedItem("selectall");
	            if(aNode != null && aNode.getNodeType() == Node.ATTRIBUTE_NODE) {
	            	selectall = ((Attr)aNode).getValue();
				}
	        }
	        
	        int ipagesize = 20;
	        int ipagenum = 1;
	        
	        try {
	        	ipagesize = Integer.parseInt(pagesize);
	        	ipagenum = Integer.parseInt(pagenum);
	        }
	        catch(Exception e) {
	        	System.out.println("Invalid pagesize, pagenum");
	        }
	        
	        expr = xpath.compile("//Body/ServiceCode/text()");
	        result = expr.evaluate(doc, XPathConstants.NODESET);
	        nodes = (NodeList) result;
	        
	        String serviceCode = nodes.item(0).getNodeValue();

	        System.out.println("serviceCode =" +serviceCode);
	        
	        if(serviceCode == null || serviceCode.length() <3) {
	        	returnCode = "FAIL";
				returnMessage = "Invalid serviceCode or too short - " + serviceCode;
	        }
	        else {
	        	responseXml = getServiceInfo(serviceCode, ipagesize, ipagenum, selectall);
	        }
        }
        else {
        	returnCode = "FAIL";
			returnMessage = "Invalid ServiceName - " + serviceName;
        }
        responseXml = makeResponse(serviceName, returnCode, returnMessage, responseXml);
        
	} catch(Exception e) {
		responseXml = makeResponse(serviceName, "FAIL", e.getMessage(), "");
	}
	finally {
		out.println(responseXml);
	}
%>