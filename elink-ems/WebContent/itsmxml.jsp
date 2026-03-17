<?xml version="1.0" encoding="utf-8"?>
<%@ page contentType="text/xml; charset=utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="org.springframework.web.context.support.WebApplicationContextUtils"%>
<%@page import="org.springframework.web.context.WebApplicationContext"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@page import="org.springframework.beans.factory.annotation.Autowired"%>
<%@page import="com.eactive.eai.common.util.SystemUtil"%>
<%@ page import="java.io.*, 
java.util.*,
com.eactive.eai.rms.onl.common.util.*,
com.eactive.eai.rms.common.datasource.*,
java.util.Arrays,
java.lang.Integer,
com.eactive.eai.common.util.*,
com.eactive.eai.rms.common.util.CommonUtil,
com.eactive.eai.rms.common.datasource.DataSourceType,
com.eactive.eai.rms.onl.dashboard.repository.Dashboard2Repository,
com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService
" %>

<eai-monitoring>

<%
	WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
	Dashboard2RepositoryService dashboard2Repository = (Dashboard2RepositoryService)wac.getBean("dashboard2RepositoryService");
	String today = CommonUtil.getToday("yyyyMMdd");
	
	int SevrDsCnt = (SystemUtil.isDevServer()?3:5);
%>


<%  //서버별 당일 거래건수
	out.println("<grouptrans>");

	HashMap<String,Integer> sumMap = new HashMap<String,Integer>();
	sumMap.put("timeoutTotal",0);
	sumMap.put("syserrorTotal",1);
	sumMap.put("procTotalIncr",2);
	sumMap.put("procTotal",3);
	sumMap.put("errorTotal",4);
	sumMap.put("syserrorTotalIncr",5);
	sumMap.put("errorTotalIncr",6);

	int[] sum =  {0,0,0,0,0,0,0};
	int sortnum = 0;
	
	int typecnt = 0;
	for(DataSourceType dataSourceType : DataSourceTypeManager.getOnlineDataSourceTypes()){
		typecnt++;
	}
	
	
	for(DataSourceType dataSourceType : DataSourceTypeManager.getOnlineDataSourceTypes()){
		String typeName = dataSourceType.getName();
		String typeText = dataSourceType.getText();
		
		HashMap tmpMap = dashboard2Repository.getItsmDashTranInfo(typeName);
			
		out.println("<grouptrans");
		
		Iterator<String> it = tmpMap.keySet().iterator();
		while( it.hasNext() ) {
			String key = it.next();
			if(key.indexOf("pre") > -1) continue;
			
			if(!"group".equals(key)){
				int index = 0;
				index = sumMap.get(key);
				sum[index] += Integer.parseInt(tmpMap.get(key).toString());
			}
				if("group".equals(key)){
%>
					group= "<%=typeText%>" 
<%
				}else{
%>
				<%=key%> = "<%=tmpMap.get(key)%>" 
<%			
				}
			}
		
		sortnum++;
		
		if(typecnt > 4){ //내부-대외-공동-오픈뱅킹-DMZ-일괄전송
			if("ASG".equals(typeName)){
		%>
				sortnum = "4"	
		<%				
			}else if("ZSG".equals(typeName)){
		%>
				sortnum = "5"	
		<%				
				
			}else{
		%>
				sortnum = "<%=sortnum%>"	
		<%				
			}
			
		}else{
 			if("ZSG".equals(typeName)){
		%>
				sortnum = "5"	
		<%				
				
			}else{
		%>
				sortnum = "<%=sortnum%>"	
		<%				
			}
		}
		
		out.println("/>");
	}
	
	//합계
	out.println("<grouptrans");
%>	
	group ="합계" 
<%
	Iterator<String> it2 = sumMap.keySet().iterator();
	while( it2.hasNext() ) {
		String key = it2.next();
		
%>
		<%=key%> = "<%=sum[sumMap.get(key)]%>" 
<%
	}
	
%>
	sortnum = "<%=(sortnum+1)%>"			
<%	
	out.println("/>");
	out.println("</grouptrans>");
	
	out.println("<batchtrans>");
	out.println("<batchtrans");
	
	String batch = dashboard2Repository.getItsmDashTranInfoBatch();
	if(batch != null){
		String tmpProc[] = batch.split(",");
%>
		group = "일괄"	  send = "<%=tmpProc[0]%>"  recv="<%=tmpProc[1]%>"   sendfail="<%=tmpProc[2]%>"   recvfail="<%=tmpProc[3]%>"  quedsend="<%=tmpProc[4]%>" quedrecv="<%=tmpProc[5]%>"  
<%
		
	}
	out.println("/>");
	out.println("<batchtrans");
	
	String batch2 = dashboard2Repository.getItsmDashTranInfoBatch2();
	if(batch2 != null){
		String tmpProc2[] = batch2.split(",");
%>
		group = "배치"	 send = "<%=tmpProc2[0]%>"  recv="<%=tmpProc2[1]%>"   sendfail="<%=tmpProc2[2]%>"   recvfail="<%=tmpProc2[3]%>"  quedsend="<%=tmpProc2[4]%>" quedrecv="<%=tmpProc2[5]%>"  
<%
		
	}
	out.println("/>");
	
	out.println("</batchtrans>");
	
%>


<%
	//일자별 거래건수 전전일부터 당일
	List dayslist = new ArrayList();
	HashMap<String,HashMap> daysMap = new HashMap<String,HashMap>();
	String[] dayArray =  new String[3];
	
	String startdate = CommonUtil.getdelDate(today,3);  //시작날짜 전전일
	String nextdate = "";
	int dayKeyIndex = 0;
	while(!today.equals(nextdate)){
		nextdate = CommonUtil.getNextDate((!"".equals(nextdate)?nextdate:startdate));
		dayArray[dayKeyIndex] = nextdate;
		dayKeyIndex++;
	}
	
	
	for(DataSourceType d : DataSourceTypeManager.getDynamicDataSourceTypes() ) {
  		DataSourceContextHolder.setDataSourceType(d);
		
		String typeName = d.getName();
		String typeText = d.getText();
		dayslist = dashboard2Repository.getItsmDashDayTranList(typeName);
		
		HashMap saveMap = new HashMap();
		
		if(dayslist != null){
			for(int i=0; i<dayslist.size();i++){
				HashMap tmp = new HashMap();
				tmp = (HashMap)dayslist.get(i);
				String totcount = tmp.get("TOTCOUNT").toString();
				totcount = Integer.parseInt(totcount) < 0? "0" : totcount ;
 				saveMap.put(tmp.get("BASEYMD"),totcount);
				
			}
			
			for(int i=0; i < dayArray.length;i++){
				if(!saveMap.containsKey(dayArray[i])){
					saveMap.put(dayArray[i],"0");
				}
			}
			
			daysMap.put(typeName, saveMap);
		}
	}
	
	//배치 추가
	dayslist = dashboard2Repository.getItsmDashDayTranList("BAT");
		
	HashMap saveMap = new HashMap();
	if(dayslist != null){
		for(int i=0; i<dayslist.size();i++){
			HashMap tmp = new HashMap();
			tmp = (HashMap)dayslist.get(i);
			saveMap.put(tmp.get("BASEYMD"),tmp.get("TOTCOUNT"));
		}
		
		for(int i=0; i < dayArray.length;i++){
			if(!saveMap.containsKey(dayArray[i])){
				saveMap.put(dayArray[i],"0");
			}
		}
		
		daysMap.put("BAT", saveMap);
	}
	
	
	List totalList = new ArrayList();
	HashMap<String,Integer> keyMap = new HashMap<String,Integer>();
	keyMap.put("MCI",0);
	keyMap.put("MCU",1);
	keyMap.put("FEP",2);
	keyMap.put("EAI",3);
	keyMap.put("BAT",4);
	keyMap.put("BAP",5);
	
	int position = 0;
	
	HashMap<String,int[]> totalMap = new HashMap<String,int[]>();
	
	out.println("<daytrans>");
	if(dayslist != null){
		for(int i=0; i < dayArray.length;i++){
			int[] cntArr =  {0,0,0,0,0,0,0};
			int dsCnt = 0;
				for(DataSourceType d : DataSourceTypeManager.getDynamicDataSourceTypes() ) {
			  		DataSourceContextHolder.setDataSourceType(d);
			  		dsCnt++;
			  		String typeName = d.getName();
			  		
			  		HashMap tmp = new HashMap();
			  		tmp = daysMap.get(typeName);
			  		position = keyMap.get(typeName);
			  		cntArr[position] = Integer.parseInt(tmp.get(dayArray[i]).toString());
			  		totalMap.put(dayArray[i],cntArr);
			  		/* if(dsCnt == SevrDsCnt){  // 운영은 5  개발은3
			  			typeName = "BATCH";
				  		
				  		tmp = new HashMap();
				  		tmp = daysMap.get(typeName);
				  		position = keyMap.get(typeName);
				  		cntArr[position] = Integer.parseInt(tmp.get(dayArray[i]).toString());
				  		totalMap.put(dayArray[i],cntArr);
			  		} */
			  	}
			}
		
			Object[] mapkey = totalMap.keySet().toArray();
			Arrays.sort(mapkey);
			
			int[] totArr = new int[7];
			String key = "";
			for(int p=0; p<mapkey.length;p++) {
				key = (String)mapkey[p];
				totArr = totalMap.get(key);
				out.println("<daytrans");
				%>
					
					trandate="<%=key%>" tranTotal1="<%=totArr[0]%>" tranTotal2="<%=totArr[1]%>" tranTotal3="<%=totArr[2]%>" tranTotal4="<%=totArr[3]%>" tranTotal5="<%=totArr[4]%>" tranTotal6="<%=totArr[5]%>" tranTotal7="<%=totArr[6]%>"
	
				<%	
				
				out.println("/>");
			}
	}else{
		out.println("<daytrans");
	%>
		trandate="null" tranTotal1="0" tranTotal2="0" tranTotal3="0" tranTotal4="0" tranTotal5="0" tranTotal6="0" tranTotal7="0"
	<%	
	   out.println("/>");
	}
	out.println("</daytrans>");
%>	


<%
	//시간대별 건수
	List list = new ArrayList();
	String[] hh =  new String[14];

	HashMap<String,HashMap> hourMap = new HashMap<String,HashMap>();
	HashMap<String,String> timeMap = new HashMap<String,String>();
	int dsCnt = 0;
	for(DataSourceType dataSourceType : DataSourceTypeManager.getDynamicDataSourceTypes()){
		String typeName = dataSourceType.getName();
		String typeText = dataSourceType.getText();
		dsCnt++;
		
		list = dashboard2Repository.getItsmDashHourTranList(typeName);
		
		timeMap = new HashMap();
		if(list != null) {
			for(int i=0; i<list.size();i++){
				HashMap tmp = new HashMap();
				tmp = (HashMap)list.get(i);
				timeMap.put((String)tmp.get("BASEYMD")+(String)tmp.get("BASEHH"), tmp.get("TOTCOUNT").toString());
				hh[i] = (String)tmp.get("BASEYMD")+(String)tmp.get("BASEHH");
			}
			hourMap.put(typeName,timeMap);
		}
		
		
		/*if(dsCnt == SevrDsCnt){  // 운영은 5  개발은3  
  			typeName = "BATCH";
  			list = dashboard2Repository.getItsmDashHourTranList(typeName);
  			
  			timeMap = new HashMap();
  			 if(list != null) {
  				for(int i=0; i<list.size();i++){
  					HashMap tmp = new HashMap();
  					tmp = (HashMap)list.get(i);
  					timeMap.put((String)tmp.get("BASEYMD")+(String)tmp.get("BASEHH"), tmp.get("TOTCOUNT").toString());
  				}
  				hourMap.put(typeName,timeMap);
  			}
		}*/
		
	}	
	
	
	HashMap<String,int[]> totalHMap = new HashMap<String,int[]>();
	String todayHH = CommonUtil.getToday("yyyyMMddHH");
	
	if(list != null) {
		for(int i=0; i<hh.length;i++){
			int[] hourArr =  {0,0,0,0,0,0,0};
			dsCnt = 0;
			for(DataSourceType dataSourceType : DataSourceTypeManager.getDynamicDataSourceTypes()){
				dsCnt++;
				String typeName = dataSourceType.getName();
		  		HashMap tmp = new HashMap();
		  		tmp = hourMap.get(typeName);
		  		position = keyMap.get(typeName);
		  		hourArr[position] = Integer.parseInt(tmp.get(hh[i]).toString());
		  		
		  		/* if(dsCnt == SevrDsCnt){  // 운영은 5  개발은3
		  			typeName = "BATCH";
		  			tmp = new HashMap();
			  		tmp = hourMap.get(typeName);
			  		position = keyMap.get(typeName);
			  		hourArr[position] = Integer.parseInt(tmp.get(hh[i]).toString());
		  		} */
			}
			totalHMap.put(hh[i],hourArr);
		}
		
		out.println("<hourtrans>");
		
		Object[] mapkey2 = totalHMap.keySet().toArray();
		Arrays.sort(mapkey2);
		
		int[] totHArr = new int[7];
		String keyVal = "";
		for(int k=0; k<mapkey2.length;k++) {
			keyVal = mapkey2[k].toString();
			totHArr = totalHMap.get(keyVal);
			out.println("<hourtrans");
			
			if(Integer.parseInt(todayHH) >= Integer.parseInt(keyVal)){
%>
				trandate="<%=keyVal%>" tranTotal1="<%=totHArr[0]%>" tranTotal2="<%=totHArr[1]%>" tranTotal3="<%=totHArr[2]%>" tranTotal4="<%=totHArr[3]%>" tranTotal5="<%=totHArr[4]%>" tranTotal6="<%=totHArr[5]%>" tranTotal7="<%=totHArr[6]%>"
<%		
			}else{
%>
				trandate="<%=keyVal%>" tranTotal1="null" tranTotal2="null" tranTotal3="null" tranTotal4="null" tranTotal5="null" tranTotal6="null" tranTotal7="null"
<%	
			}
			
			out.println("/>");
		}
		out.println("</hourtrans>");
		
	}else{
		out.println("<hourtrans");
%>
			trandate="null" tranTotal1="0" tranTotal2="0" tranTotal3="0" tranTotal4="0" tranTotal5="0" tranTotal6="0"
<%	
		out.println("/>");
	}
%>

<%
	//업무 에러 리스트
	HashMap<String,HashMap<String, String>> bizErrorMap = new HashMap<String,HashMap<String, String>>();
	out.println("<bizerrors>");
	bizErrorMap = dashboard2Repository.getItsmDashBizErrorMap();
	
	if(bizErrorMap.isEmpty()){
		out.println("<bizerrors");
%> 
  	  erroryms = "null" errorcd = "null" group = "null" eaisvcname= "null" bzwkdsticname = "null" errormsg = "null"
<%	
		out.println("/>");
	}else{

	TreeMap<String,HashMap> bizMap = new TreeMap<String,HashMap>(bizErrorMap);
	Iterator<String> it = bizMap.descendingKeySet().iterator(); 

	int bizcount = 0;
	while(it.hasNext()){
		if(bizcount >= 100) break;   //itsm 쪽에 보여줄 최대 건수 
		String kVal = it.next();
		out.println("<bizerrors");
		HashMap biztmp = bizMap.get(kVal);
		kVal = kVal.substring(8,14);
%> 
 	  erroryms = "<%=kVal%>" errorcd = "<%=biztmp.get("EAIERRCD")%>" group = "<%=biztmp.get("GROUP")%>" eaisvcname= "<%=biztmp.get("EAISVCNAME")%>" bzwkdsticname = "<%=biztmp.get("BZWKDSTICNAME")%>" errormsg = "<%=biztmp.get("ERRORMSG")%>"
<%	
		out.println("/>");
   		bizcount++;
	}
}
	out.println("</bizerrors>");

%>

<%
	//타임아웃 에러 리스트
	HashMap<String,HashMap<String, String>> timeErrorMap = new HashMap<String,HashMap<String, String>>();
	out.println("<timeouterrors>");
	timeErrorMap = dashboard2Repository.getItsmDashTimeoutErrorMap();

	if(timeErrorMap.isEmpty()){
	out.println("<timeouterrors");
%> 
    erroryms = "null" errorcd = "null" group = "null" eaisvcname= "null" bzwkdsticname = "null" errormsg = "null"
<%	
	out.println("/>");
	}else{
	//타임아웃 에러리스트
	TreeMap<String,HashMap> tm = new TreeMap<String,HashMap>(timeErrorMap);
	Iterator<String> timekey = tm.descendingKeySet().iterator(); 
	
	int timecount = 0;
	while(timekey.hasNext()){
		if(timecount >= 100) break;   //itsm 쪽에 보여줄 최대 건수 
		String kVal2 = timekey.next();
		out.println("<timeouterrors");
		HashMap temp = tm.get(kVal2);
		kVal2 = kVal2.substring(8,14);
%> 
    erroryms = "<%=kVal2%>" errorcd = "<%=temp.get("EAIERRCD")%>" group = "<%=temp.get("GROUP")%>" eaisvcname= "<%=temp.get("EAISVCNAME")%>" bzwkdsticname = "<%=temp.get("BZWKDSTICNAME")%>" errormsg = "<%=temp.get("ERRORMSG")%>"
<%	
		out.println("/>");
	    timecount++;
		}
	}
	out.println("</timeouterrors>");
%>

<%

	HashMap<String,String> ctgMap = new HashMap<String,String>();
	ctgMap.put("MCI","MCI대면");
	ctgMap.put("MCU","MCI비대면");
	ctgMap.put("FEP","FEP");
	ctgMap.put("EAI","EAI");
	ctgMap.put("BAP","일괄");
	ctgMap.put("BAT","배치");
	
	HashMap<String,String> resultMap = new HashMap<String,String> ();
	HashMap<String,HashMap<String,String>> totalInstMap = new HashMap<String,HashMap<String,String>> ();
	out.println("<servertrans>");

	for(DataSourceType dataSourceType : DataSourceTypeManager.getOnlineDataSourceTypes()){
		int newcnt = 0;
		HashMap<String,String> instMap = new HashMap<String,String>();
		String typeName = dataSourceType.getName();
		String typeText = dataSourceType.getText();
		resultMap = dashboard2Repository.getItsmDashServerInstTotalProcMap(typeName);
		
		int mapsize = resultMap.size();
		
		Iterator<String> it = resultMap.keySet().iterator();
		while( it.hasNext() ) {
			String key = it.next();
			out.println("<servertrans");
%>
			group="<%=typeText%>"  category_cd = "<%=ctgMap.get(typeName)%>" node_No = "<%=key%>"  count="<%=resultMap.get(key)%>"
			
<%			
			out.println("/>");
		} 
		
	}
	out.println("</servertrans>");


	out.println("<peakdaytrans>");

	boolean isOpen = false;

	for(DataSourceType dataSourceType : DataSourceTypeManager.getDynamicDataSourceTypes()){
		String typeName = dataSourceType.getName();
		String typeText = dataSourceType.getText();
		HashMap peakMap = dashboard2Repository.getItsmDashPeakdayInfo(typeName);
		out.println("<peakdaytrans");
		if(peakMap != null){
%>
			group="<%=typeText%>"  category_cd = "<%=ctgMap.get(typeName)%>"  peakday="<%="".equals(peakMap.get("peakDay").toString())?"null":peakMap.get("peakDay")%>"  count="<%=peakMap.get("procnt")%>"
<%			
		}else{
%>
			group="<%=typeText%>"  category_cd = "<%=ctgMap.get(typeName)%>"  peakday="null"  count="null"
<%		
		}
		out.println("/>");
	}
	out.println("</peakdaytrans>");
%>

</eai-monitoring>