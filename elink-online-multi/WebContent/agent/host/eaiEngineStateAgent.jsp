<%-- <%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.rts.common.context.AgentContext" %>
<%@ page import="com.eactive.eai.rts.biz.bizcommon.vo.EAIEngineStatusMBean" %>
<%@ page import="com.eactive.eai.rts.common.context.MonitoringContext" %>
<?xml version="1.0" encoding="euc-kr"?>

<Dataset>
	<Columns>
		  <Column Name="ServerName" Type="string" Size="250" />
		  <Column Name="ServerState" Type="string" Size="250" />
		  <Column Name="Monitoring" Type="string" Size="250" />
		  <Column Name="Jms" Type="string" Size="250" />
		  <Column Name="JmsFileStoreState" Type="string" Size="250" />
		  <Column Name="HeepFree" Type="string" Size="250" />
		  <Column Name="OpenSocket" Type="string" Size="250" />
		  <Column Name="AccepnBacklog" Type="string" Size="250" />
		  <Column Name="PendingRequest" Type="string" Size="250" />
	</Columns>
	<Rows>

<%
  AgentContext context = AgentContext.getInstance();
  EAIEngineStatusMBean bean =
      (EAIEngineStatusMBean)context.getBean("eaiEngineStatusMBean");
  String heapSize = "Heap Size : " + String.valueOf(bean.getHeapSizeCurrent());

  MonitoringContext monitoringContext = (MonitoringContext)context.getBean("monitoringContext");

  String jmsFileStorePath = "Path :" + monitoringContext.getProperty(MonitoringContext.JMS_FILE_STORE_PATH);
%>

		<Row>
			<Data><%= bean.getServerName() %></Data>
			<Data><%= bean.getServerState() %></Data>
			<Data>Á¤»ó</Data>
			<Data><%= String.valueOf(bean.getJmsState()) %></Data>
			<Data><%= String.valueOf(bean.getJmsFileStoreUseAge()) %></Data>
			<Data><%= String.valueOf(bean.getHeapFreeCurrent()) %></Data>
			<Data><%= String.valueOf(bean.getOpenSocketsCurrentCount()) %></Data>
			<Data><%= String.valueOf(bean.getAcceptBacklog()) %></Data>
			<Data><%= String.valueOf(bean.getPendingRequestCurrentCount()) %></Data>
		</Row>
	</Rows>
</Dataset> --%>