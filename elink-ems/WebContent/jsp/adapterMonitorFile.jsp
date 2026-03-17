<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ page language="java" contentType="application/vnd.ms-excel; charset=utf-8"%>
<%@ page import="com.eactive.eai.rms.onl.adapter.info.AdapterInfosManager" %>
<%@ page import="com.eactive.eai.rms.onl.adapter.info.AdapterInfosVO" %>
<%@ page import="com.eactive.eai.rms.onl.common.service.EaiServerInfoService" %>
<%@ page import="com.eactive.eai.rms.onl.vo.AdaptersVO" %>
<%@ page import="com.eactive.eai.rms.onl.server.repository.Repository" %>
<%@ page import="org.springframework.beans.factory.annotation.Autowired" %>
<%@ page import="org.springframework.beans.factory.annotation.Qualifier" %>
<%@ page import="org.springframework.web.context.*, org.springframework.web.context.support.*" %>
<%@ page import="java.util.*,java.io.*,java.text.SimpleDateFormat,java.nio.file.*,com.eactive.eai.rms.common.datasource.*" %>

<%!
public String convertSdfTime(Calendar cal) {
	java.util.Date d = cal.getTime();
	SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
	return sdf.format(d).toString();	
}	

%>

<%
	
	String reqInstType = "";

	ServletContext ctx = pageContext.getServletContext();
    WebApplicationContext wac =
          WebApplicationContextUtils.getRequiredWebApplicationContext(ctx);
    Repository repository = (Repository) wac.getBean("repository");
	
	//1. 어댑터명 /인스턴스 AR로 구성된 MAP생성
	Map<String, ArrayList<String>> adapterInstanceMap = null;
	
	//2. 총 어댑터 설정 상태에 대한 정보 
 	AdapterInfosManager adapterInfosManager = AdapterInfosManager.getInstance();
	HashMap<String, AdapterInfosVO> adapterInfosMap =  (HashMap<String, AdapterInfosVO>) adapterInfosManager.getAdaptersMap().clone();
	
	//3. 인스턴스에서 온 정보
	//스키마별로 JDBC SY02 테이블 List를 받아옴
	List<Map<String, String>> list = null ;
	
	//내부/대외/공동망 별로 구성 설정
	
	List returnList = new ArrayList();
	
for(DataSourceType d : DataSourceTypeManager.getDataSourceTypes() ) {
		if(!"NSG".equals(d.getName()) && !"DSG".equals(d.getName()) && !"GSG".equals(d.getName()) && !"ASG".equals(d.getName()) ) continue; // 내부. 대외.공동.오픈뱅킹 외 skip
		
		DataSourceContextHolder.setDataSourceType(d);
		reqInstType = d.getName();
		
		adapterInstanceMap = new HashMap<String, ArrayList<String>>();
		
		System.out.println(" reqInstType : " + reqInstType);
		list = adapterInfosManager.getEaiServerIpList(reqInstType);
	
		if(list == null) {
			System.out.println(reqInstType +" not found!");
		}
		else {
			for( Map<String,String> map : list ) {
				String inst = map.get("EAISVRINSTNM");
		        String ip   = map.get("EAISVRIP");
		        //String port = map.get("EAISVRLSNPORT");
		        String host = map.get("HOSTNAME");
		        
		        System.out.println(inst + " " + ip + " " + host);
	        	
		        Object obj = repository.getMonitorData(host, inst, AdaptersVO.class.getName());
		        if(obj == null) {
					continue;
		        }
		        
		         AdaptersVO vo = (AdaptersVO)obj;
		         
		         if ( vo != null ) {
					if ( vo.disconAdaptersGroup != null ) { 
						System.out.println(vo.disconAdaptersGroup);
						//AdapterManager와 동일한 형태의 HashMap을 구성
						String adapterGroup = vo.getDisconAdaptersGroup();
						
						if(adapterGroup == null) {
							break;
						}
						
						String[] parseAdapters = adapterGroup.split(",");
						ArrayList<String> instList = null;
						
						for ( String adapterName : parseAdapters ) {
							if ( adapterName.equals(inst) ) {
								continue;
							}
							
							if ( adapterInstanceMap.containsKey(adapterName) ) {
								instList = (ArrayList<String>) adapterInstanceMap.get(adapterName);
							} else {
								instList = new ArrayList<String>();
							}
							instList.add(inst);
							adapterInstanceMap.put(adapterName, instList);
						}		
					}
				} 
		    }
		
	    
	    //4.실제 데이터 처리부
	    String[] adapterNames = (String[] ) adapterInstanceMap.keySet().toArray(new String[adapterInstanceMap.size()]);
	    
	    java.util.Arrays.sort(adapterNames);
	    
	    HashMap<String,String> keyMap = new HashMap<String,String>();
		keyMap.put("NSG","내부");
		keyMap.put("DSG","대외");
		keyMap.put("GSG","공동망");
		keyMap.put("ASG","오픈뱅킹");
		boolean flagbit = false;
		
	    for ( String adapterName : adapterNames ) {
 	    	System.out.println("1 - " + adapterName); 
 	    	HashMap resultMap = new HashMap();
	    	try{
	    		ArrayList<String> adptInfos = (ArrayList<String>) adapterInfosMap.get(adapterName).getALEAISevrInstncName();
		    	ArrayList<String> adapterInstanceList = adapterInstanceMap.get(adapterName);
	
		    	//A. INBOUND SERVER 서버인 경우 하나만 붙어도 됨
		    	flagbit = false;
		    	
		    	if ( adapterInfosMap.get(adapterName).getSocketType().equals("SERVER") 
		    			&& adapterInfosMap.get(adapterName).getBoundType().equals("INBOUND") ) {
		    		for ( String tempOb : adptInfos ) {
		    			if ( !adapterInstanceList.contains(tempOb) ) { //비정상연결 어댑터 인스턴스맵에 해당 인스턴스가 없을경우는 표시안함
		    				flagbit = true;
		    				break;
		    			}
		    		}
		    	}
		    	
		    	if ( flagbit ) continue;
		    	
	    		resultMap.put("INSTYPE", keyMap.get(reqInstType));
			    resultMap.put("ADAPTERNAME", adapterName);
			    resultMap.put("SOCKETTYPE", adapterInfosMap.get(adapterName).getSocketType());
			    resultMap.put("ADPTRBZWKGROUPDESC", adapterInfosMap.get(adapterName).getAdptrBzwkGroupDesc());
			    resultMap.put("HOSTNAME", adapterInfosMap.get(adapterName).getHostName());
			    resultMap.put("PORT", adapterInfosMap.get(adapterName).getPortNumber());
			    
		    } catch (Exception e) {
		    	//e.printStackTrace();
		    	System.out.println("Key : " + adapterName + " is not founded" );
		    	resultMap = new HashMap();
	    		resultMap.put("INSTYPE", keyMap.get(reqInstType));
			    resultMap.put("ADAPTERNAME", adapterName);
			    resultMap.put("SOCKETTYPE", "");
			    resultMap.put("ADPTRBZWKGROUPDESC", "");
			    resultMap.put("HOSTNAME", "");
			    resultMap.put("PORT", "");
		    }finally{
		    	if(!resultMap.isEmpty()) returnList.add(resultMap);
		    }
		    
		}
	}
}
  
  
 %>
 
<%

	//String file_name="Adapter Monitor";
	Calendar cal = new GregorianCalendar();
	String fileMakingTime = convertSdfTime(cal);
	String file_name = "adapterMonitor_" + fileMakingTime;
	String excelName = new String(file_name.getBytes(),"utf-8")+".xls";
	
	response.setContentType("application/vnd.ms-excel");
	response.setHeader("Content-Disposition", "attachment; filename="+excelName);
	response.setHeader("Content-Description", "SQL Result Data");
	response.setHeader("pragma", "no-cache");
	request.setCharacterEncoding("utf-8");
	response.setCharacterEncoding("utf-8");
 
%> 

<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<script language="javascript" src="<c:url value="/common/js/common.js" />"></script>
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/> 
<script language="javascript" >
</script>

</head>
	<body>
		<table border=1>
			<thead>
				<tr>
					<th>서버구분</th>
					<th>어댑터명</th>
					<th>대외기관명</th>
					<th>서버타입</th>
					<th>HOST</th>
					<th>PORT</th>
				</tr>
			</thead>
<%	if(returnList != null) {
		for(int i=0; i<returnList.size();i++ ){
			HashMap tmp = (HashMap)returnList.get(i);
%>				
		<tr>
			<td><%=tmp.get("INSTYPE") %></td>
			<td><%=tmp.get("ADAPTERNAME") %></td>
			<td><%=tmp.get("ADPTRBZWKGROUPDESC") %></td>
			<td><%=tmp.get("SOCKETTYPE") %></td>
			<td><%=tmp.get("HOSTNAME") %></td>
			<td><%=tmp.get("PORT") %></td>
		</tr>
<% 
	}
}
%>
				
		</table>
	</body>
</html>


