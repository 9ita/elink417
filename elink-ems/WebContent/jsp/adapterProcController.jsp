<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.rms.onl.adapter.info.AdapterInfosManager" %>
<%@ page import="com.eactive.eai.rms.onl.adapter.info.AdapterInfosVO" %>
<%@ page import="com.eactive.eai.rms.onl.common.service.EaiServerInfoService" %>
<%@ page import="com.eactive.eai.rms.onl.vo.AdaptersVO" %>
<%@ page import="com.eactive.eai.rms.onl.server.repository.Repository" %>
<%@ page import="org.springframework.beans.factory.annotation.Autowired" %>
<%@ page import="org.springframework.beans.factory.annotation.Qualifier" %>
<%@ page import="org.springframework.web.context.*, org.springframework.web.context.support.*" %>
<%@ page import="java.util.*" %>

<script language="JavaScript" type="text/JavaScript">
	function showDetail(adapterName) {
		alert(adapterName);
	}
</script>
<%
	//화면에 출력할 값
	//
	String strout = null;
	StringBuffer sb = new StringBuffer();
	StringBuffer sb_last = new StringBuffer();
	
	ServletContext ctx = pageContext.getServletContext();
    WebApplicationContext wac =
          WebApplicationContextUtils.getRequiredWebApplicationContext(ctx);
    Repository repository = (Repository) wac.getBean("repository");
	
	//1. 어댑터명 /인스턴스 AR로 구성된 MAP생성
	Map<String, ArrayList<String>> adapterInstanceMap = new HashMap<String, ArrayList<String>>();
	
	//2. 총 어댑터 설정 상태에 대한 정보 
 	AdapterInfosManager adapterInfosManager = AdapterInfosManager.getInstance();
	HashMap<String, AdapterInfosVO> adapterInfosMap =  (HashMap<String, AdapterInfosVO>) adapterInfosManager.getAdaptersMap().clone();
	
	//3. 인스턴스에서 온 정보
	//스키마별로 JDBC SY02 테이블 List를 받아옴
	List<Map<String, String>> list = null ;
	
	//내부/대외/공동망 별로 구성 설정
	String reqInstType = request.getParameter("instType");
	
	
	//System.out.println(reqInstType);
	list = adapterInfosManager.getEaiServerIpList(reqInstType);
	
	if(list == null) {
		strout = reqInstType +" not found!";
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
	        	System.out.println(inst + " " + ip + " " + host +"-> getMonitorData is null, skip...");
				continue;
	        }
	         AdaptersVO vo = (AdaptersVO)obj;
	         if ( vo != null ) {
				if ( vo.disconAdaptersGroup != null ) { 
					System.out.println(vo.disconAdaptersGroup);
					//AdapterManager와 동일한 형태의 HashMap을 구성
					String adapterGroup = vo.getDisconAdaptersGroup();
					
					if(adapterGroup == null) {
						System.out.println("adapterGroup is null");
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
	    
	    sb.append("<table>");
	    sb.append("<tr>");
	    sb_last.append("<table>");
		sb_last.append("<tr>");
	    
	    int i=1;
	    int j=1;
	    //SORT
	    java.util.Arrays.sort(adapterNames);
	    
	    boolean flagbit = false;
	    for ( String adapterName : adapterNames ) {
 	    	//System.out.println("1 - " + adapterName); 
	    	try {
	    		ArrayList<String> adptInfos = (ArrayList<String>) adapterInfosMap.get(adapterName).getALEAISevrInstncName();
	    		
		    	ArrayList<String> adapterInstanceList = adapterInstanceMap.get(adapterName);
		    	flagbit = false;
		    	
		    	//A. INBOUND SERVER 서버인 경우 하나만 붙어도 됨
		    	if ( adapterInfosMap.get(adapterName).getSocketType().equals("SERVER") 
		    			&& adapterInfosMap.get(adapterName).getBoundType().equals("INBOUND") ) {
		    		for ( String tempOb : adptInfos ) {
		    			if ( !adapterInstanceList.contains(tempOb) ) {
		    				flagbit = true;
		    				//System.out.println("INBOUND SEVER NAME :" + adapterName);
		    				break;
		    			}
		    		}
		    	}
		    	
		    	if ( flagbit ) continue;
		    	//INBOUND SERVER 처리 끝
		    				
		    	//B. ALL 인 경우의 처리
		    	if ( adptInfos.contains("ALL") ){
		    		//sb.append(" </tr> </table> <table> <tr>   ");
		    		ArrayList<String> allInstreplaceAL = new ArrayList<String>();	    	
		    		for( Map<String,String> map : list ) {
		    			String inst = map.get("EAISVRINSTNM");
		    			allInstreplaceAL.add(inst);
		    			//System.out.println(inst);
		    		}
		    		adptInfos = allInstreplaceAL;
		    	}
		    	
		    	if ( adptInfos.size() < 5 ) { //인스턴스가 4개 이상인 경우 table 처리 (UI 가시성 향상)
			    	//System.out.println("Key : " + adapterName);
			    	sb.append("<td>");
			    	sb.append("<table height=\"60px\" width=\"130px\" cellspacing=\"1\" cellpadding=\"0\" border=\"1\" class=\"adapter_innertable\" onclick=\"alert('" +"어뎁터명 : "+ adapterName + "\\n기관명 : "  + adapterInfosMap.get(adapterName).adptrBzwkGroupDesc + "\\n담당자 : " + adapterInfosMap.get(adapterName).getOsidInstiBzwkRsempName() + "\\n연락처 : " + adapterInfosMap.get(adapterName).getOsidInstiTelno()+ "\\n호스트 [port] 정보 : " + adapterInfosMap.get(adapterName).getHostName()+" [ "+ adapterInfosMap.get(adapterName).getPortNumber()+" ]');\"> ");
			    	sb.append("<tr>");
			    	sb.append("<td colspan=\" " +  adptInfos.size() + "\"> " + adapterName + "</td> ");
			    	sb.append("</tr>"); 
					sb.append("<tr>");												
		
			    	//C. 모니터링 제외 어댑터의 처리
			    	for ( String tempOb : adptInfos ) {
			    		if ( adapterInstanceList.contains(tempOb) ) {
			    			sb.append(" <td align=\"center\" bgcolor=\"red\" style=\"color: #FFFFFF;\"> " + tempOb.substring(tempOb.length()-5,tempOb.length()-4) + "/"+ tempOb.substring(tempOb.length()-1,tempOb.length()) + " </td>");
			    			//System.out.println("Domain Name : " + tempOb + " -> false");
			    		}
			    		else {
			    			sb.append(" <td align=\"center\" bgcolor=\"blue\" style=\"color: #FFFFFF;\"> " + tempOb.substring(tempOb.length()-5,tempOb.length()-4) + "/"+ tempOb.substring(tempOb.length()-1,tempOb.length()) + " </td>");
			    			//System.out.println("Domain Name : " + tempOb + " -> true");
			    		}
			    	}
			    	sb.append("</tr>");
			    	sb.append("</table>");
			    	sb.append("</td>");
			    	if ( i++ % 7 == 0 )
	    				sb.append("</tr><tr>");
			    } else {
			    	//4개가 아닌 어댑터는 라인 바꿈에서 삭제.
			    	
			    	sb_last.append("<td>");
			    	sb_last.append("<table height=\"60px\" width=\"80px\" cellspacing=\"1\" cellpadding=\"0\" border=\"1\" class=\"adapter_innertable\" onclick=\"alert('" +"어뎁터명 : "+ adapterName + "\\n기관명 : "  + adapterInfosMap.get(adapterName).adptrBzwkGroupDesc + "\\n담당자 : " + adapterInfosMap.get(adapterName).getOsidInstiBzwkRsempName() + "\\n연락처 : " + adapterInfosMap.get(adapterName).getOsidInstiTelno()+ "\\n호스트 [port] 정보 : " + adapterInfosMap.get(adapterName).getHostName()+" [ "+ adapterInfosMap.get(adapterName).getPortNumber()+" ]');\">              ");
			    	sb_last.append("<tr>");
			    	sb_last.append("<td colspan=\" " +  adptInfos.size() + "\"> " + adapterName + "</td> ");
			    	sb_last.append("</tr>"); 
					sb_last.append("<tr>");												
		
		
			    	//C. 모니터링 제외 어댑터의 처리
			    		
			    	for ( String tempOb : adptInfos ) {
			    		if ( adapterInstanceList.contains(tempOb) ) {
			    			sb_last.append(" <td align=\"center\" bgcolor=\"red\" style=\"color: #FFFFFF;\"> " + tempOb.substring(tempOb.length()-5,tempOb.length()-4) + "/"+ tempOb.substring(tempOb.length()-1,tempOb.length()) + " </td>");
			    			//System.out.println("Domain Name : " + tempOb + " -> false");
			    		}
			    		else {
			    			sb_last.append(" <td align=\"center\" bgcolor=\"blue\" style=\"color: #FFFFFF;\"> " + tempOb.substring(tempOb.length()-5,tempOb.length()-4) + "/"+ tempOb.substring(tempOb.length()-1,tempOb.length()) + " </td>");
			    			//System.out.println("Domain Name : " + tempOb + " -> true");
			    		}
			    	}
			    	sb_last.append("</tr>");
			    	sb_last.append("</table>");
			    	sb_last.append("</td>");
			    	if ( j++ % 3 == 0 )
	    				sb_last.append("</tr><tr>");
			    }
		    } catch (Exception e) {
		    	e.printStackTrace();
		    	System.out.println("Key : " + adapterName + " is not founded" );
		    }
		    
	    }
	    sb.append("</tr>");
	    sb.append("</table>");
	    sb_last.append("</tr>");
	    sb_last.append("</table>");		
	}
    
    strout = sb.toString() + sb_last.toString();
 %>
 
 <%=strout %>
