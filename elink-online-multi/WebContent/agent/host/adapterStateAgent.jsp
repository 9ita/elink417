<%-- <%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.rts.common.context.AgentContext" %>
<%@ page import="com.eactive.eai.rts.biz.bizcommon.vo.AdapterStatusMBean" %>
<%
  AgentContext context = AgentContext.getInstance();
  AdapterStatusMBean statusMBean = 
      (AdapterStatusMBean)context.getBean("adapterStatusMBean");
  String eaiSvrInstNm = statusMBean.getEaiSvrInstNm();
  String snaStatus = "" + statusMBean.getSnaStatus();
  String socketStatus = "" + statusMBean.getSocketStatus();
  String tuxedoStatus = "" + statusMBean.getTuxedoStatus();
  String mqStatus = "" + statusMBean.getMqStatus();
  String httpStatus = "" + statusMBean.getHttpStatus();
  String ejbStatus = "" + statusMBean.getEjbStatus();
  String imsStatus = "" + statusMBean.getImsStatus();
%>
<tr merge="FALSE">
  <td-rt value="<%= eaiSvrInstNm %>"  />
  <td-rt value="<%= snaStatus %>" />
  <td-rt value="<%= socketStatus %>" />
  <td-rt value="<%= tuxedoStatus %>" />
  <td-rt value="<%= mqStatus %>" />
  <td-rt value="<%= httpStatus %>" />
  <td-rt value="<%= ejbStatus %>" />
  <td-rt value="<%= imsStatus %>" />
</tr>
 --%>