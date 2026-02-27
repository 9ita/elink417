<%@ page import="java.io.*"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>

<c:catch>

<%
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");

    //Exception process
    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";

    String luNm = "";
    String luBackupMode = "";

    String stateColor = "";
    String stateText = "";

    String startColor = "";
    String startText = "";
    String startStop = "";
    String backupMode = "";

    com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
    com.eactive.eai.adapter.wca.cfg.SNAAdapterManager snaManager = com.eactive.eai.adapter.wca.cfg.SNAAdapterManager.getInstance();
    
    java.util.HashMap voMap = manager.getAllAdapterGroupVO();

    //out.println(voMap.size());
    Iterator it = voMap.keySet().iterator();
    String[] groupNames = new String[voMap.size()];
    for (int i = 0; it.hasNext(); i++) {
      groupNames[i] = (String) it.next();
    }
    Arrays.sort(groupNames);

    for (int i = 0; i < groupNames.length; i++) {
      AdapterGroupVO gvo = manager.getAdapterGroupVO(groupNames[i]);

      if(gvo == null)
        continue;

      if (("SNA").equals(gvo.getType())) {

        Iterator it2 = gvo.getAdapters();

        for (int j = 0; it2.hasNext(); j++) {
          AdapterVO vo = (AdapterVO) it2.next();

          if(vo == null)
            continue;

          if (vo.isStatus()) {
            stateColor = "BLUE";
            stateText = "정상";
          } else {
            stateColor = "RED";
            stateText = "비정상";
          }

          if (vo.isStarted()) {
            startColor = "BLUE";
            startText = "기동중";
            startStop = "1";
          } else {
            startColor = "RED";
            startText = "중지";
            startStop = "0";
          }
          
          HashMap mapBackupMode = null;//snaManager.getBackupMode( gvo.getName().trim() );
          
          if(mapBackupMode.size() > 0) {
          
            Iterator it3 = mapBackupMode.keySet().iterator();
            
            while(it3.hasNext()) {
              
              luNm = (String)it3.next();
              
              boolean bBackupMode = ((Boolean)mapBackupMode.get(luNm)).booleanValue() ;
              
              if(bBackupMode)
                backupMode = "3";
              else
                backupMode = "2";
                
              if(bBackupMode)
                luBackupMode = "백업";
              else
                luBackupMode = "정상";

%>

<TR>
  <TD><%=eaiSvrInstNm%></TD>
  <TD><%=gvo.getName() + " [" + String.valueOf(gvo.currentTx()) + "]"%></TD>
  <TD><%=vo.getName()%></TD>
  <TD><%=luNm%></TD>
  <TD><%=gvo.getGubun()%></TD>
  <TD COLOR="<%=stateColor%>"><%=stateText%></TD>
  <TD COLOR="<%=startColor%>"><%=startText%></TD>
  <TD><%=startStop%></TD>
  <TD><%=luBackupMode%></TD>
  <TD><%=backupMode%></TD>
  <TD><%=gvo.getName()%></TD>
</TR>

<%
            } // end of while
            
          } else {
%>

<TR>
  <TD><%=eaiSvrInstNm%></TD>
  <TD><%=gvo.getName() + " [" + String.valueOf(gvo.currentTx()) + "]"%></TD>
  <TD><%=vo.getName()%></TD>
  <TD></TD>
  <TD><%=gvo.getGubun()%></TD>
  <TD COLOR="<%=stateColor%>"><%=stateText%></TD>
  <TD COLOR="<%=startColor%>"><%=startText%></TD>
  <TD><%=startStop%></TD>
  <TD></TD>
  <TD></TD>
  <TD><%=gvo.getName()%></TD>
</TR>

<%
          }
          
          
        } // end of for(j)
      }
    } // end of for(i)
%>

</c:catch>
