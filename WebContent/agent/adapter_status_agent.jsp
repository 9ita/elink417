<%@ page import="java.io.*"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>

<c:catch>

<%
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");
    String adapterType = request.getParameter("adapterType");

    //Exception process
    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";
    if (adapterType == null)
      adapterType = "";


    String stateColor = "";
    String stateText = "";

    String startColor = "";
    String startText = "";
    String startStop = "";

    com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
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

      // YUN_DEBUG (20080619) : 천기숙 과장 요청 사항
      // YUN_DEBUG (20080623) : 최준호 과장 요청 사항
      if ( adapterType.equals(gvo.getType()) || 
           ( adapterType.equals("HTT") && "HQS".equals(gvo.getType())) ||
           ( adapterType.equals("HTT") && "HXC".equals(gvo.getType())) 
         ) {

        Iterator it2 = gvo.getAdapters();

        for (int j = 0; it2.hasNext(); j++) {
          AdapterVO vo = (AdapterVO) it2.next();
          
          if(vo == null)
            continue;

          if (vo.isStatus()) {
            stateColor = "BLUE";
            stateText = "normal";
          } else {
            stateColor = "RED";
            stateText = "abnormal";
          }

          if (vo.isStarted()) {
            startColor = "BLUE";
            startText = "starting";
            startStop = "1";
          } else {
            startColor = "RED";
            startText = "stop";
            startStop = "0";
          }
%>

<TR>
  <TD><%=eaiSvrInstNm%></TD>
  <TD><%=gvo.getName() + " [" + String.valueOf(gvo.currentTx()) + "]"%></TD>
  <TD><%=vo.getName()%></TD>
  <TD><%=gvo.getGubun()%></TD>
  <TD COLOR="<%=stateColor%>"><%=stateText%></TD>
  <TD COLOR="<%=startColor%>"><%=startText%></TD>
  <TD><%=startStop%></TD>
  <TD><%=gvo.getName()%></TD>
</TR>


<%
        }
      }
    }
%>

</c:catch>

