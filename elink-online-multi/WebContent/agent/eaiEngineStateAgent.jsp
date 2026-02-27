<%-- <%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.rts.context.AgentContext" %>
<%@ page import="com.eactive.eai.rts.bean.EAIEngineStatusMBean" %>
<%@ page import="com.eactive.eai.rts.context.MonitoringContext" %>
<%@ taglib uri="/WEB-INF/tld/c.tld" prefix="c"%>
<%
  AgentContext context = AgentContext.getInstance();
  EAIEngineStatusMBean bean = 
      (EAIEngineStatusMBean)context.getBean("eaiEngineStatusMBean");
  String heapSize = "Heap Size : " + String.valueOf(bean.getHeapSizeCurrent());
  
  MonitoringContext monitoringContext = (MonitoringContext)context.getBean("monitoringContext");
  
  String jmsFileStorePath = "Path :" + monitoringContext.getProperty(MonitoringContext.JMS_FILE_STORE_PATH);
%>
<tr merge="FALSE">
  <td-rt value="<%= bean.getServerName() %>"  />
  <td-rt value="<%= bean.getServerState() %>" />
  <td-rt value="Á¤»ó" />
  <td-rt value="<%= String.valueOf(bean.getJmsState()) %>" />
  <td-rt toolTip="<%= jmsFileStorePath %>" value="<%= String.valueOf(bean.getJmsFileStoreUseAge()) %>" />
  <td-rt toolTip="<%= heapSize %>" value="<%= String.valueOf(bean.getHeapFreeCurrent()) %>" />
  <td-rt value="<%= String.valueOf(bean.getOpenSocketsCurrentCount()) %>" />
  <td-rt value="<%= String.valueOf(bean.getAcceptBacklog()) %>" />
  <td-rt value="<%= String.valueOf(bean.getPendingRequestCurrentCount()) %>" />
</tr> --%>