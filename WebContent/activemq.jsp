<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*, 
java.util.*
,javax.management.*
,org.apache.activemq.spring.*
,org.apache.activemq.broker.*
,org.apache.activemq.broker.jmx.*
,com.eactive.eai.flowcontrol.jms.FCActiveMqReceiver
"%>
<%!
BrokerService brokerService = new BrokerService();
public BrokerViewMBean getQueue(){
   ObjectName brokerViewMBean = null;
   try {
      brokerViewMBean = new ObjectName("org.apache.activemq:type=Broker,brokerName=localhost");
   } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
   }
   BrokerViewMBean proxy = (BrokerViewMBean)brokerService.getManagementContext().newProxyInstance(brokerViewMBean, BrokerViewMBean.class, true);
   return proxy;
}

%>
<%
   response.setHeader("Pragma", "No-cache");
   response.setHeader("Cache-Control", "no-cache");
   response.setHeader("Expires", "0");
%>
<%
   BrokerViewMBean bean = getQueue();
%>
bean =  <%=bean %><br>
<%
    ObjectName[] queues = bean.getQueues();
   for(ObjectName queue : queues ){
      QueueViewMBean proxy = (QueueViewMBean)brokerService.getManagementContext().newProxyInstance(queue, QueueViewMBean.class, true);
      String name = proxy.getName();
      long l = proxy.getQueueSize();
%>
------------------<br>
objectname =  <%=queue%><br>
name =  <%=name%><br>
size =  <%=l%><br>
<%
   }
%>