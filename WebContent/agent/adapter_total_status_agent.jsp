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

    for (int i = 0; it.hasNext(); i++) {
      groupNames[i] = (String) it.next();
    }

    Arrays.sort(groupNames);

    for (int i = 0; i < groupNames.length; i++) {

      AdapterGroupVO gvo = manager.getAdapterGroupVO(groupNames[i]);
      Iterator it2 = null;

      if (gvo == null)
        continue;

      it2 = gvo.getAdapters();

      for (int j = 0; it2.hasNext(); j++) {
        AdapterVO vo = (AdapterVO) it2.next();

        if (vo == null)
          continue;

        if (("SNA").equals(gvo.getType())) {
          sna[0]++;
          if (vo.isStatus())
            sna[1]++;
          else
            sna[2]++;
        } else if (("SOC").equals(gvo.getType())) {
          socket[0]++;
          if (vo.isStatus())
            socket[1]++;
          else
            socket[2]++;
        } else if (("X25").equals(gvo.getType())) {
          x25[0]++;
          if (vo.isStatus())
            x25[1]++;
          else
            x25[2]++;
        } else if (("WTC").equals(gvo.getType())) {
          tuxedo[0]++;
          if (vo.isStatus())
            tuxedo[1]++;
          else
            tuxedo[2]++;
        } else if (("MQ").equals(gvo.getType())) {
          mqseries[0]++;
          if (vo.isStatus())
            mqseries[1]++;
          else
            mqseries[2]++;
        } else if (("HTT").equals(gvo.getType())) {
          http[0]++;
          if (vo.isStatus())
            http[1]++;
          else
            http[2]++;
        } else if (("EJB").equals(gvo.getType())) {
          ejb[0]++;
          if (vo.isStatus())
            ejb[1]++;
          else
            ejb[2]++;
        } else if (("IMS").equals(gvo.getType())) {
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

    %>

<TR>
  <TD><%=eaiSvrInstNm%></TD>
  <TD><%=stateSNA%></TD>
  <TD><%=stateSOCKET%></TD>
  <TD><%=stateX25%></TD>
  <TD><%=stateTUXEDO%></TD>
  <TD><%=stateMQSeries%></TD>
  <TD><%=stateHTTP%></TD>
  <TD><%=stateEJB%></TD>
  <TD><%=stateIMS%></TD>
</TR>

</c:catch>


