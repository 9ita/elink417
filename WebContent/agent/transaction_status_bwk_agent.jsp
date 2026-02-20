<%@ page contentType="text/xml; charset=utf-8"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>
<%@ page import="java.util.*,java.util.concurrent.*" %>
<%@ page import="com.eactive.eai.common.monitor.*"%>

<c:catch>
<%

	//
	// YUN_DEBUG (2008.05.22) : Add 900 field
	// 
	
  EAIServiceMonitor monitor = EAIServiceMonitor.getInstance();

  String recentYn = request.getParameter("recentYn");
  String serverNm = request.getParameter("eaiSvrInstNm");

  if (recentYn == null) {
    recentYn = "";
  }
  if (serverNm == null) {
    serverNm = "";
  }

  double dAvg = 0;
  double dPsvAvg = 0;
  
  int cnt400 = 0;
  double dTps = 0;

  HashMap voByBwk = null;

  String[] voKey = monitor.getAllBwkClsKey();

  for( int bwkCnt = 0 ; bwkCnt < voKey.length ; bwkCnt++) {

    voByBwk = monitor.getBwkCls(voKey[bwkCnt]);
    
    if(voByBwk != null) {

      Iterator it = voByBwk.keySet().iterator();

      String[] keys = new String[voByBwk.size()];
      for(int i = 0; it.hasNext(); i++){
          keys[i] = (String)it.next();
      }
      Arrays.sort(keys);

      for(int i = 0; i< keys.length; i++){

        MonitorVO vo = (MonitorVO)voByBwk.get(keys[i]);

        String[] pssCntKey = vo.getAllPssCntKey(); // success 4
        String[] pssErrCntKey = vo.getAllErrPssCntKey(); // error 5
        HashMap pssCnt = vo.getPssCnt();
        HashMap pssCntInPeriod = vo.getPssCntInPeriod();
        HashMap errPssCnt = vo.getErrPssCnt();
        HashMap errPssCntInPeriod = vo.getErrPssCntInPeriod();

        // recent 10min
        if (recentYn.equals("Y")) {
%>

<TR>
  <TD TOOL-TIP="<%=voKey[bwkCnt]%>"><%=voKey[bwkCnt]%></TD>
  <TD TOOL-TIP="<%=vo.getEaiServiceCode()%>"><%=vo.getEaiServiceCode()%></TD>
  <TD TOOL-TIP="<%=serverNm%>"><%=serverNm%></TD>
<%
          if (pssCntKey.length > 0 && pssErrCntKey.length > 0 ) {
            for (int j = 0; j < pssCntKey.length; j++) {
            
               if(j == 3)
                    cnt400 = Integer.parseInt(pssCntInPeriod.get(pssCntKey[j]).toString());
               else
                    cnt400 = 0;
%>

  <TD><%=pssCntInPeriod.get(pssCntKey[j])%></TD>

<%
            } // for

            for (int j = 0; j < pssErrCntKey.length; j++) {
%>

  <TD><%=errPssCntInPeriod.get(pssErrCntKey[j])%></TD>

  <%
            } // for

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
              if(vo.getIsSingle()) {
                // 단일 거래의 경우 
                dPsvAvg = dPsvAvg2
                  / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[2]))
                  / 1000;
              } else {
                // 복합거래의 경우 
                dPsvAvg = dPsvAvg2
                  / Integer.parseInt((String) pssCntInPeriod.get(pssCntKey[0]))
                  / 1000;
              }
             
            }
%>

  <TD><%=dAvg - dPsvAvg%></TD>
  <TD><%=dPsvAvg%></TD>
  <TD><%=dAvg%></TD>
  <TD><%=cnt400/dAvg%></TD>

<%

            dAvg = 0;
            dPsvAvg = 0;
          } else {

            for (int j = 0; j < 9; j++) {

%>
  <TD></TD>
<%
            }
%>
  <TD></TD>
  <TD></TD>
  <TD></TD>
  <TD></TD>
<%
          }
%>


</TR>


<%
        // day
        } else {
%>

<TR>
  <TD TOOL-TIP="<%=voKey[bwkCnt]%>"><%=voKey[bwkCnt]%></TD>
  <TD TOOL-TIP="<%=vo.getEaiServiceCode()%>"><%=vo.getEaiServiceCode()%></TD>
  <TD TOOL-TIP="<%=serverNm%>"><%=serverNm%></TD>

<%
          if (pssCntKey.length > 0 && pssErrCntKey.length > 0 ) {
            for (int j = 0; j < pssCntKey.length; j++) {
            
               if(j == 3)
                    cnt400 = Integer.parseInt(pssCnt.get(pssCntKey[j]).toString());
               else
                    cnt400 = 0;
%>
  <TD><%=pssCnt.get(pssCntKey[j])%></TD>
<%
            }
            for (int j = 0; j < pssErrCntKey.length; j++) {
%>
  <TD><%=errPssCnt.get(pssErrCntKey[j])%></TD>
<%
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
              
              if(vo.getIsSingle()) {
                // 단일 거래의 경우 
                dPsvAvg = dPsvAvg2
                    / Integer.parseInt((String) pssCnt.get(pssCntKey[2])) / 1000;
              } else {
                // 복합거래의 경우 
                dPsvAvg = dPsvAvg2
                    / Integer.parseInt((String) pssCnt.get(pssCntKey[0])) / 1000;
              }
            }
            double eaiProcTime = dAvg - dPsvAvg;
            if (eaiProcTime < 0) {
              eaiProcTime = 0;	
            }
%>

  <TD><%=eaiProcTime%></TD>
  <TD><%=dPsvAvg%></TD>
  <TD><%=dAvg%></TD>
  <TD><%=cnt400/dAvg%></TD>
<%
            dAvg = 0;
            dPsvAvg = 0;

          } else {
%>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>

            <TD></TD>
            <TD></TD>
            <TD></TD>
            <TD></TD>
<%
          }
%>
</TR>
<%
        } // end of if(recentYn == "N") today
      } // end of for(i)
    } // end of if(voByBwk != null)
  } // end of for(bwkCnt)
%>
</c:catch>

