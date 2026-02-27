<%@ page import="java.io.*"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>


<%
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");

    //Exception process
    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";

    String stateColor = "";
    String stateText = "";

    String startColor = "";
    String startText = "";
    String startStop = "";

    %>

<?xml version="1.0" encoding="euc-kr" ?>

<SHEET>
<DATA>
<%com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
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

      if ((gvo.getType()).equals("TUXEDO")) {

        Iterator it2 = gvo.getAdapters();

        for (int j = 0; it2.hasNext(); j++) {
          AdapterVO vo = (AdapterVO) it2.next();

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
</DATA>
</SHEET>
