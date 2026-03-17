<%-- <%@ page language="java" contentType="text/plain; charset=utf-8"%><%@ page import="java.io.*, java.util.*,javax.xml.parsers.*,org.w3c.dom.*,javax.xml.xpath.*,java.sql.*,javax.sql.*,
org.springframework.web.context.support.WebApplicationContextUtils,
org.springframework.web.context.WebApplicationContext,
com.eactive.eai.agent.command.*,
com.eactive.eai.agent.*,
com.eactive.eai.rms.onl.common.util.*,
com.eactive.eai.rms.common.datasource.*,
org.apache.commons.logging.Log,
org.apache.commons.logging.LogFactory,
org.springframework.beans.factory.annotation.Autowired,
com.eactive.eai.transformer.dao.jdbc.DataSourceFactory,
java.util.Arrays,
com.eactive.eai.rms.common.util.StringUtils,
com.eactive.eai.common.util.*,
com.eactive.eai.rms.common.util.CommonUtil,
com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListService,
com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListDao
" %><%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	JspForSelectListService serviceLog = (JspForSelectListService)wac.getBean("jspForSelectListService");
	String date = (String)request.getParameter("date").trim();
	String jspSelectUse = "";
	
	List list = serviceLog.selectLogList(date);
	for(int i=0; i<list.size();i++){
		HashMap tmpMap = new HashMap();
		tmpMap = (HashMap)list.get(i);
			if(tmpMap.containsKey("errMsg")){
				out.print(tmpMap.get("errMsg"));
				break;
			}
			String eaiSvcName = (String)tmpMap.get("EAISVCNAME");
			
			int len = 22 - eaiSvcName.length();
			for(int j=0; j<len; j++){
				eaiSvcName+=" ";
			}
			String str = "|";
			str +=tmpMap.get("SVRNAME")+"|";
			str +=tmpMap.get("EAISEVRINSTNCNAME")+"|";
			str +=tmpMap.get("EAIBZWKDSTCD")+"|";
			str +=tmpMap.get("TRDATE")+"|";
			str +=tmpMap.get("TRTIME")+"|";
			str +=eaiSvcName+"|";
			str +=tmpMap.get("EAIERRCD")+"|";
			str +=tmpMap.get("PGUID")+"|";
			str +=tmpMap.get("PRCSSRTDTRANCD")+"|";
			str +=tmpMap.get("LOGPRCSSSERNO")+"|";
			str +=tmpMap.get("CHNLDSTCD")+"|";
			out.println(str);			
			}
%> --%>