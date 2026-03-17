<%@ page language="java" contentType="text/plain; charset=utf-8"%><%@ page import="java.util.*,
org.springframework.web.context.support.WebApplicationContextUtils,
org.springframework.web.context.WebApplicationContext,
com.eactive.eai.rms.onl.statistics.jspforselectlist.JspForSelectListService
" %><%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	JspForSelectListService service = (JspForSelectListService)wac.getBean("jspForSelectListService");
	
	String itemParam = (String)request.getParameter("itemCnt");
	String pageParam = (String)request.getParameter("pageCnt");
	String svrDstcd = (String)request.getParameter("svrDstcd");
	int itemCnt = 1000;
	if(itemParam!=null) itemCnt = Integer.parseInt(request.getParameter("itemCnt"));
	int pageCnt = 1;
	if(pageParam!=null) pageCnt = Integer.parseInt(request.getParameter("pageCnt"));
	
	List list = service.selectEaiMsgList2(itemCnt,pageCnt,svrDstcd);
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
			str +=tmpMap.get("EAIBZWKDSTCD")+"|";
			str +=tmpMap.get("EAISVCNAME")+"|";
			str +=tmpMap.get("EAISVCDESC")+"|";
			out.println(str);			
			}
%>


