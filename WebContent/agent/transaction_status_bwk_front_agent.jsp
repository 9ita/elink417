<%-- 
<%@ page contentType="text/xml; charset=utf-8"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>
<%@ taglib prefix="c-rt" uri="/WEB-INF/tld/c-rt.tld"%>
<%@ page import="java.util.*"%>
<%@ page import="com.eactive.eai.common.monitor.*"%>
<%@ page import="org.springframework.web.bind.RequestUtils"%>
<%@ page import="com.eactive.eai.rts.bean.TransactionOnlineVO"%>

<%
	/*
	 *	2008-02-12 에러건수 900 항목 추가
	 */
%>

<%
			EAIServiceMonitor monitor = EAIServiceMonitor.getInstance();

            String serverNm = RequestUtils.getStringParameter(request,
                "eaiSvrInstNm", "");
            String[] requiredBwkKeys = RequestUtils.getStringParameters(
                request, "requiredBwkKeys");

            double dAvg = 0;
            double dPsvAvg = 0;

            double dTps = 0;

            HashMap voByBwk = null;

            String[] voKey = requiredBwkKeys;
            //;
            ArrayList transactionList = new ArrayList();

            for (int bwkCnt = 0; bwkCnt < voKey.length; bwkCnt++) {

                TransactionOnlineVO onlineVO = null;
                voByBwk = monitor.getBwkCls(voKey[bwkCnt]);
                if (voByBwk != null) {
                    onlineVO = new TransactionOnlineVO();
                    onlineVO.setBzwkDstcd(voKey[bwkCnt]);
                    onlineVO.setEaiSvrInstName(serverNm);
                    Iterator it = voByBwk.keySet().iterator();

                    String[] keys = new String[voByBwk.size()];
                    for (int i = 0; it.hasNext(); i++) {
                        keys[i] = (String) it.next();
                    }
                    Arrays.sort(keys);

                    for (int i = 0; i < keys.length; i++) {

                        MonitorVO vo = (MonitorVO) voByBwk.get(keys[i]);

                        String[] pssCntKey = vo.getAllPssCntKey();
                        String[] pssErrCntKey  = vo.getAllErrPssCntKey();
                        
                        HashMap pssCnt = vo.getPssCnt();
                        HashMap pssCntInPeriod = vo.getPssCntInPeriod();
                        HashMap errPssCnt = vo.getErrPssCnt();
                        HashMap errPssCntInPeriod = vo.getErrPssCntInPeriod();

                        if (pssCntKey.length > 0 && pssErrCntKey.length > 0 ) {

                            onlineVO.addProc100(pssCnt.get(pssCntKey[0]).toString());
                            onlineVO.addProc200(pssCnt.get(pssCntKey[1]).toString());
                            onlineVO.addProc300(pssCnt.get(pssCntKey[2]).toString());
                            onlineVO.addProc400(pssCnt.get(pssCntKey[3]).toString());

                            onlineVO.addErr100(errPssCnt.get(pssErrCntKey[0]).toString());
                            onlineVO.addErr200(errPssCnt.get(pssErrCntKey[1]).toString());
                            onlineVO.addErr300(errPssCnt.get(pssErrCntKey[2]).toString());
                            onlineVO.addErr400(errPssCnt.get(pssErrCntKey[3]).toString());
                            onlineVO.addErr900(errPssCnt.get(pssErrCntKey[4]).toString());

                            double dAvg2 = vo.getSumOfprocessTime();
                            double dPsvAvg2 = vo.getPsvSumOfPssTime();

                            if ("AA".equalsIgnoreCase(vo.getIfType())) {
                                if ((dAvg2 > 0)
                                        && (Integer.parseInt((String) pssCnt.get(pssCntKey[1])) > 0)) {
                                    dAvg = dAvg2
                                            / Integer.parseInt((String) pssCnt.get(pssCntKey[1]))
                                            / 1000;
                                }
                                if ((dAvg2 > 0)
                                        && (Integer.parseInt((String) pssCnt.get(pssCntKey[3])) > 0)) {
                                    dAvg = dAvg2
                                            / Integer.parseInt((String) pssCnt.get(pssCntKey[3]))
                                            / 1000;
                                }
                            } else {

                                if ((dAvg2 > 0)
                                        && (Integer.parseInt((String) pssCnt.get(pssCntKey[3])) > 0)) {
                                    dAvg = dAvg2
                                            / Integer.parseInt((String) pssCnt.get(pssCntKey[3]))
                                            / 1000;
                                }

                            }
                        }
                    }
                  transactionList.add(onlineVO);
                }
            }
    %>
<c-rt:forEach items="<%= transactionList %>" var="list">
  <tr>
    <td><c:out value="${list.bzwkDstcd}" /></td>
    <td><c:out value="${list.eaiSvrInstName}" /></td>
    <td><c:out value="${list.proc100}" /></td>
    <td><c:out value="${list.proc200}" /></td>
    <td><c:out value="${list.proc300}" /></td>
    <td><c:out value="${list.proc400}" /></td>
    <td><c:out value="${list.err100}" /></td>
    <td><c:out value="${list.err200}" /></td>
    <td><c:out value="${list.err300}" /></td>
    <td><c:out value="${list.err400}" /></td>
    <td><c:out value="${list.err900}" /></td>
    <td><c:out value="${list.procTotalAvg}" /></td>
  </tr>
</c-rt:forEach>
 --%>