<%@ page import="java.io.*"%>
<%@ page language="java"%>
<%@ page contentType="text/html; charset=utf-8"%>
<%@ taglib prefix="c-rt" uri="/WEB-INF/tld/c-rt.tld"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>
<%@ page import="java.util.*"%>
<%@ page import="com.eactive.eai.common.monitor.*"%>


<%
    EAIServiceMonitor monitor = EAIServiceMonitor.getInstance();
    //java.util.Iterator iter = monitor.getAllMonitorVO();

    String recent_yn = request.getParameter("recent_yn");
    String svrNm = request.getParameter("svrNm");

    if (recent_yn == null) {
      recent_yn = "";
    }
    if (svrNm == null) {
      svrNm = "";
    }
    

    // Total var.
    int[] pssCntTotal = { 0, 0, 0, 0 , 0, 0, 0, 0 , 0, 0, 0, 0, 0 };
    int[] errPssCntTotal = { 0, 0, 0, 0 , 0, 0, 0, 0 , 0, 0, 0, 0, 0 };

    double dAvg = 0;
    double dPsvAvg = 0;


    String[] voKey = monitor.getAllMonitorVOKey();

    for (int i = 0; i < voKey.length; i++) {

      MonitorVO vo = monitor.getMonitorVO(voKey[i]);

      String[] pssCntKey = vo.getAllPssCntKey();
      HashMap pssCnt = vo.getPssCnt();
      HashMap pssCntInPeriod = vo.getPssCntInPeriod();
      HashMap errPssCnt = vo.getErrPssCnt();
      HashMap errPssCntInPeriod = vo.getErrPssCntInPeriod();

      // recent 10min
      if (recent_yn.equals("Y")) {

        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {

            pssCntTotal[j] += Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[j]));
            errPssCntTotal[j] += Integer.parseInt((String) errPssCntInPeriod.get(pssCntKey[j]));
            
          }
        }

      // day
      } else {

        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {
            
            pssCntTotal[j] += Integer.parseInt((String) pssCnt.get(pssCntKey[j]));
            errPssCntTotal[j] += Integer.parseInt((String) errPssCnt.get(pssCntKey[j]));
            
          }
        }

      }
    }
  %>

<?xml version="1.0" encoding="euc-kr" ?>
<SHEET> <DATA>

<TR>
  <TD><%=svrNm%></TD>

  <%for (int j = 0; j < pssCntTotal.length; j++) {
%>
  <TD><%=pssCntTotal[j]%></TD>
  <%
    }

    for (int j = 0; j < errPssCntTotal.length; j++) {
%>
  <TD><%=errPssCntTotal[j]%></TD>
  <%
    }
%>
  <TD></TD>
  <TD></TD>
</TR>

</DATA> </SHEET>
