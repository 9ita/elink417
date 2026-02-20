<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*,com.eactive.eai.common.util.*"%>
<%@ page import="javax.sql.*,java.sql.*"%>
<%@ page import="com.eactive.eai.common.dao.*"%>
<%!
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
	private Connection getConnection( ) throws Exception {
		DataSource dataSource = null;
		try {
			ServiceLocator sl = ServiceLocator.getInstance();
            dataSource = sl.getDataSource(com.eactive.eai.common.dao.Keys.EAI_DATASOURCE);  
            Connection con = dataSource.getConnection();
		
		    return con;
		} catch (Exception e) {
		    throw new SQLException(
		        "BaseDAO] Cannot create a JDBC Connection. - " + e.getMessage());
		}
	}
	
	private HashMap getDisabledadapterList() throws Exception {
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		HashMap disabledMap = new HashMap();
		
		StringBuffer sb_sql = new StringBuffer();
	
		sb_sql.append(" SELECT ADPTRBZWKGROUPNAME, EAISEVRDSTCD \n");
		sb_sql.append(" FROM "+ Keys.TABLE_OWNER + "TSEAIAD01 \n");
		sb_sql.append(" WHERE EAISEVRDSTCD IN ( '6', '7', '8', '9' ) \n");
	
		try	{			
		conn = getConnection();
		stmt = conn.createStatement();
  		stmt.execute(sb_sql.toString());
  		rs = stmt.getResultSet();
  		
  		
  		while(rs.next()) {
  			disabledMap.put(rs.getString(1),rs.getString(2));
		}               

		return disabledMap;
	}
	catch(Exception e) {
    	if (logger.isError()){
    		logger.error(e.toString(),e);
    	}
		throw e;
	}
	finally {
		try {
			if(rs != null)	 rs.close();
			if(stmt != null) stmt.close();
			if(conn != null) conn.close();
		}
		catch (SQLException sqle) {
	    	if (logger.isError()){
	    		logger.error("SQLException was thrown: " + sqle.getMessage());
	    	}
		}
	}
}
%>
<?xml version="1.0" encoding="euc-kr"?>

<Dataset>
	<Columns>

		  <Column Name="EAISvrInstNm" Type="string" Size="20" />
		  <Column Name="WCAStatus" Type="string" Size="20" />
		  <Column Name="SOCKETStatus" Type="string" Size="20" />
		  <Column Name="TUXEDOStatus" Type="string" Size="20" />
		  <Column Name="MQStatus" Type="string" Size="20" />
		  <Column Name="HTTPStatus" Type="string" Size="20" />
		  <Column Name="EJBStatus" Type="string" Size="20" />
		  <Column Name="IMSStatus" Type="string" Size="20" />
	</Columns>
	<Rows>

<%
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");

    //Exception process
    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";

    // (Total count, running count, stop count)
    int[] sna = { 0, 0, 0 };
    int[] socket = { 0, 0, 0 };
    int[] x25 = { 0, 0, 0 };
    int[] tuxedo = { 0, 0, 0 };

    int[] mqseries = { 0, 0, 0 };
    int[] http = { 0, 0, 0 };
    int[] ejb = { 0, 0, 0 };
    int[] ims = { 0, 0, 0 };

    String stateSNA = "0";
    String stateSOCKET = "0";
    String stateX25 = "0";
    String stateTUXEDO = "0";

    String stateMQSeries = "0";
    String stateHTTP = "0";
    String stateEJB = "0";
    String stateIMS = "0";

    String stateColor = "";

    com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
    java.util.HashMap voMap = manager.getAllAdapterGroupVO();

    Iterator it = voMap.keySet().iterator();

    String[] groupNames = new String[voMap.size()];
	
    for (int i = 0; it.hasNext(); i++)
    {
		groupNames[i] = (String) it.next();
    }

    Arrays.sort(groupNames);
	
    //------------------------------------------
    // 모니터링 제외 대상 어댑터조회 - 2009.09.23
    //------------------------------------------
    HashMap disabledMap = new HashMap();
    try {
    	disabledMap = getDisabledadapterList();
    }
    catch(Exception ex) {
    	if (logger.isError()){
    		logger.error("adapter_total_status_agent.jsp - getDisabledadapterList AdapterGroup Select Error. Skip ");
    	}	
    }
    //------------------------------------------
    
    for (int i = 0; i < groupNames.length; i++)
    {	AdapterGroupVO gvo = manager.getAdapterGroupVO(groupNames[i]);
		Iterator it2 = null;
		
		//------------------------------------------
	    // 모니터링 대상여부가 아닌 어댑터는 Skip한다. - 2009.09.23
	    //------------------------------------------
		if(disabledMap !=null && disabledMap.size() > 0) {
			if(disabledMap.get(groupNames[i]) != null) {
				continue;
			}
		}
		//------------------------------------------
		
		if (gvo == null) continue;
		
		it2 = gvo.getAdapters();
		
		for (int j = 0; it2.hasNext(); j++)
		{
			AdapterVO vo = (AdapterVO) it2.next();
			
			if (vo == null)
				continue;

			if (("SNA").equals(gvo.getType()))
			{
				sna[0]++;
				if (vo.isStatus())
				  sna[1]++;
				else
				  sna[2]++;
			}
			else if (("SOC").equals(gvo.getType()))
			{
			  socket[0]++;
			  	if (vo.isStatus())
			    	socket[1]++;
			  	else
			    	socket[2]++;
			}
			else if (("X25").equals(gvo.getType()))
			{
				x25[0]++;
				if (vo.isStatus())
				  x25[1]++;
				else
				  x25[2]++;
			}
			else if (("WTC").equals(gvo.getType()))
			{
				tuxedo[0]++;
				if (vo.isStatus())
				  tuxedo[1]++;
				else
				  tuxedo[2]++;
			}
			else if (("MQ").equals(gvo.getType()))
			{
				mqseries[0]++;
				if (vo.isStatus())
				  mqseries[1]++;
				else
				  mqseries[2]++;
			}
			else if (("HTT").equals(gvo.getType()))
			{
				http[0]++;
				if (vo.isStatus())
				  http[1]++;
				else
				  http[2]++;
			}
			else if (("EJB").equals(gvo.getType()))
			{
				ejb[0]++;
				if (vo.isStatus())
				  ejb[1]++;
				else
				  ejb[2]++;
			}
			else if (("IMS").equals(gvo.getType()))
			{
				ims[0]++;
				if (vo.isStatus())
				  ims[1]++;
				else
				  ims[2]++;
			}

		} // end of for(j)

	} // end of for(i)

	//SNA
	if ((sna[0] == 0) || (sna[1] == 0))
		stateSNA = "0";
	else if ((sna[2] == 0))
		stateSNA = "2";
	else if ((sna[2] > 0))
		stateSNA = "1";
	
	//SOCKET
	if ((socket[0] == 0) || (socket[1] == 0))
		stateSOCKET = "0";
	else if ((socket[2] == 0))
		stateSOCKET = "2";
	else if ((socket[2] > 0))
		stateSOCKET = "1";

	//X.25
	if ((x25[0] == 0) || (x25[1] == 0))
		stateX25 = "0";
	else if ((x25[2] == 0))
		stateX25 = "2";
	else if ((x25[2] > 0))
		stateX25 = "1";

    //TUXEDO
    if ((tuxedo[0] == 0) || (tuxedo[1] == 0))
		stateTUXEDO = "0";
    else if ((tuxedo[2] == 0))
		stateTUXEDO = "2";
    else if ((tuxedo[2] > 0))
		stateTUXEDO = "1";

	//MQseries
	if ((mqseries[0] == 0) || (mqseries[1] == 0))
		stateMQSeries = "0";
	else if ((mqseries[2] == 0))
		stateMQSeries = "2";
	else if ((mqseries[2] > 0))
		stateMQSeries = "1";

	//HTTP
	if ((http[0] == 0) || (http[1] == 0))
		stateHTTP = "0";
	else if ((http[2] == 0))
		stateHTTP = "2";
	else if ((http[2] > 0))
		stateHTTP = "1";

	//EJB
	if ((ejb[0] == 0) || (ejb[1] == 0))
		stateEJB = "0";
	else if ((ejb[2] == 0))
		stateEJB = "2";
	else if ((ejb[2] > 0))
		stateEJB = "1";

	//IMS
	if ((ims[0] == 0) || (ims[1] == 0))
		stateIMS = "0";
	else if ((ims[2] == 0))
		stateIMS = "2";
	else if ((ims[2] > 0))
		stateIMS = "1";
	
	
	//--------------------------------------
	// 등록된 어댑터가 없는 경우 3으로 설정
	//--------------------------------------
	if(sna     [0] == 0 ) stateSNA      = "3" ;   
	if(socket  [0] == 0 ) stateSOCKET   = "3" ;
	if(x25     [0] == 0 ) stateX25      = "3" ;
	if(tuxedo  [0] == 0 ) stateTUXEDO   = "3" ;
	if(mqseries[0] == 0 ) stateMQSeries = "3" ;
	if(http    [0] == 0 ) stateHTTP     = "3" ;
	if(ejb     [0] == 0 ) stateEJB      = "3" ;
	if(ims     [0] == 0 ) stateIMS      = "3" ;
	//--------------------------------------
%>

		<Row>
			<Data><%=eaiSvrInstNm%></Data>
			<Data><%=stateSNA%></Data>
			<Data><%=stateSOCKET%></Data>
			<Data><%=stateX25%></Data>
			<Data><%=stateTUXEDO%></Data>
			<Data><%=stateMQSeries%></Data>
			<Data><%=stateHTTP%></Data>
			<Data><%=stateEJB%></Data>
			<Data><%=stateIMS%></Data>
		</Row>
	</Rows>
</Dataset>
