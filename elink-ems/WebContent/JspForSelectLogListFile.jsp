<%@ page language="java" contentType="text/plain; charset=utf-8"%><%@ page import="java.io.*, java.util.*,javax.xml.parsers.*,org.w3c.dom.*,javax.xml.xpath.*,java.sql.*,javax.sql.*,
org.springframework.web.context.support.WebApplicationContextUtils,
org.springframework.web.context.WebApplicationContext,
org.springframework.beans.factory.annotation.Autowired,
java.util.Arrays,
com.eactive.eai.rms.bap.manage.jspforselectlist.JspForSelectListFileService
" %><%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	JspForSelectListFileService serviceLog = (JspForSelectListFileService)wac.getBean("jspForSelectListFileService");
	String date = (String)request.getParameter("date").trim();
	
	List list = serviceLog.selectLogListFile(date);
	for(int i=0; i<list.size();i++){
		HashMap map = new HashMap();
		map = (HashMap)list.get(i);
			if(map.containsKey("errMsg")){
				out.print(map.get("errMsg"));
				break;
			}

			String str = map.get("BJOBBZWKDSTCD")+"|";
			str +=map.get("OSIDINSTIDSTCD")+"|";
			str +=map.get("BJOBMSGDSTCD")+"|";
			str +=map.get("BJOBTRANDSTCDNAME")+"|";
			str +=map.get("BJOBPTRNDSTCD")+"|";
			str +=map.get("FILETRSMTSTARTHMS")+"|";
			out.println(str);			
			}
%>