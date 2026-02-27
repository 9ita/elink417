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

    if (recent_yn == null) {
      recent_yn = "";
    }

    // Total var.
    //int[] pssCntTotal = { 0, 0, 0, 0 };
    //int[] errPssCntTotal = { 0, 0, 0, 0 };

    double dAvg = 0;
    double dPsvAvg = 0;

    %>

<?xml version="1.0" encoding="euc-kr" ?>
<SHEET>
<DATA>

<%String[] voKey = monitor.getAllMonitorVOKey();

    for (int i = 0; i < voKey.length; i++) {

      MonitorVO vo = monitor.getMonitorVO(voKey[i]);

      String[] pssCntKey = vo.getAllPssCntKey();
      HashMap pssCnt = vo.getPssCnt();
      HashMap pssCntInPeriod = vo.getPssCntInPeriod();
      HashMap errPssCnt = vo.getErrPssCnt();
      HashMap errPssCntInPeriod = vo.getErrPssCntInPeriod();

      // recent 10min
      if (recent_yn.equals("Y")) {
%>

<TR>
  <TD><%=vo.getEaiServiceCode()%></TD>

  <%

        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {

            %>

  <TD><%=pssCntKey[j]%></TD>

  <%
          }
          for (int j = 0; j < pssCntKey.length; j++) {
%>

  <TD><%=pssCntKey[j]%></TD>

  <%
          }
        } else {

          for (int j = 0; j < 8; j++) {

          %>

  <TD></TD>

  <%}
        }
%>

  <TD></TD>
  <TD></TD>
  <TD></TD>
</TR>

<TR>
  <TD><%=vo.getEaiServiceCode()%></TD>


  <%
        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {
%>

  <TD><%=pssCntInPeriod.get(pssCntKey[j])%></TD>

  <%
            //pssCntTotal[j] += Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[j]));
          }

          for (int j = 0; j < pssCntKey.length; j++) {
%>

  <TD><%=errPssCntInPeriod.get(pssCntKey[j])%></TD>

  <%
            //errPssCntTotal[j] += Integer.parseInt((String) errPssCntInPeriod.get(pssCntKey[j]));
          }

          double dAvg2 = vo.getSumOfProcessTimeInPeriod();
          double dPsvAvg2 = vo.getPsvSumOfPssTimeInPeriod();

          if ("AA".equalsIgnoreCase(vo.getIfType())) {

            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[1])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[1]))
                  / 1000;
            }

            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[3])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[3]))
                  / 1000;
            }
          } else {

            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[3])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[3]))
                  / 1000;
            }

          }

          if ((dPsvAvg2 > 0)
              && (Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[2])) > 0)) {
            dPsvAvg = dPsvAvg2
                / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[2]))
                / 1000;
          }

          %>

  <TD><%=dAvg - dPsvAvg%></TD>
  <TD><%=dPsvAvg%></TD>
  <TD><%=dAvg%></TD>

  <%
        } else {

          for (int j = 0; j < 8; j++) {

          %>

  <TD></TD>

  <%}

        %>
  <TD></TD>
  <TD></TD>
  <TD></TD>

  <%}

        %>


</TR>


<%// day

      } else {

        %>

<TR>
  <TD><%=vo.getEaiServiceCode()%></TD>

  <%
        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {
            %>
  <TD><%=pssCntKey[j]%></TD>
  <%
          }
          for (int j = 0; j < pssCntKey.length; j++) {
            %>
  <TD><%=pssCntKey[j]%></TD>
  <%
          }
        } else {

          for (int j = 0; j < 8; j++) {

          %>
  <TD></TD>
  <%}
        }
%>

  <TD></TD>
  <TD></TD>
  <TD></TD>
</TR>

<TR>
  <TD><%=vo.getEaiServiceCode()%></TD>


  <%

        if (pssCntKey.length > 0) {
          for (int j = 0; j < pssCntKey.length; j++) {
            %>
  <TD><%=pssCnt.get(pssCntKey[j])%></TD>
  <%
            //pssCntTotal[j] += Integer.parseInt((String) pssCnt.get(pssCntKey[j]));
          }
          for (int j = 0; j < pssCntKey.length; j++) {
            %>
  <TD><%=errPssCnt.get(pssCntKey[j])%></TD>
  <%
            //errPssCntTotal[j] += Integer.parseInt((String) errPssCnt.get(pssCntKey[j]));
          }

          double dAvg2 = vo.getSumOfprocessTime();
          double dPsvAvg2 = vo.getPsvSumOfPssTime();

          if ("AA".equalsIgnoreCase(vo.getIfType())) {
            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCnt.get(pssCntKey[1])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCnt.get(pssCntKey[1])) / 1000;
            }
            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCnt.get(pssCntKey[3])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCnt.get(pssCntKey[3])) / 1000;
            }
          } else {

            if ((dAvg2 > 0)
                && (Integer.parseInt((String) pssCnt.get(pssCntKey[3])) > 0)) {
              dAvg = dAvg2
                  / Integer.parseInt((String) pssCnt.get(pssCntKey[3])) / 1000;
            }

          }

          if ((dPsvAvg2 > 0)
              && (Integer.parseInt((String) pssCnt.get(pssCntKey[2])) > 0)) {
            dPsvAvg = dPsvAvg2
                / Integer.parseInt((String) pssCnt.get(pssCntKey[2])) / 1000;
          }

          %>
          
  <TD><%=dAvg - dPsvAvg%></TD>
  <TD><%=dPsvAvg%></TD>
  <TD><%=dAvg%></TD>
  
  <%
        } else {

          for (int j = 0; j < 8; j++) {

          %>

  <TD></TD>

  <%}

        %>
        
  <TD></TD>
  <TD></TD>
  <TD></TD>
  <%}

      %>


</TR>

<%}

    }

    %>


<%--

<TR>
  <TD>TOTAL</TD>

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

--%>

</DATA>
</SHEET>
