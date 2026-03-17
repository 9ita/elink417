<%@page import="org.quartz.impl.matchers.GroupMatcher"%>
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.*,				
                 org.springframework.web.context.support.WebApplicationContextUtils,                 
                 org.springframework.web.context.WebApplicationContext,
                 com.eactive.eai.rms.common.datasource.DataSourceTypeManager,
                 com.eactive.eai.rms.common.datasource.DataSourceType,
                 org.quartz.*
                 " %>
                 
<% 
	ServletContext              ctx                  = request.getSession().getServletContext();
	WebApplicationContext       context              = WebApplicationContextUtils.getWebApplicationContext(ctx);

	Scheduler scheduler = (Scheduler)context.getBean("scheduler");
	ArrayList<String> jobs = new ArrayList<String>();
	ArrayList<String> triggers = new ArrayList<String>();
	
	for (String group : scheduler.getJobGroupNames()){
		for(JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(group))){
			jobs.add(jobKey.getName());
		}
		
		for(TriggerKey triggerKey : scheduler.getTriggerKeys(GroupMatcher.triggerGroupEquals(group))){
			triggers.add(triggerKey.getName());
		}
	}
	
%>
<body bgcolor="#FFFFFF" text="#000000" topmargin="0">
JOB ID List
<table border="1" cellspacing="0" cellpadding="0">
<%
	Collections.sort(jobs);	
	for (String jobId : jobs){
%>		
	<tr><td><%=jobId %></td></tr>
<%
	}
%>
</table>


Trigger
<table border="1" cellspacing="0" cellpadding="0">
<%
	Collections.sort(triggers);	
	for (String triggerId : triggers){
%>		
	<tr><td><%=triggerId %></td></tr>
<%
	}
%>
</table>


CurrentlyExecuteingJobs
<table border="1" cellspacing="0" cellpadding="0">
<%
	for(JobExecutionContext jobCtx : scheduler.getCurrentlyExecutingJobs() ){
%>		
	<tr><td><%=jobCtx %></td></tr>
<%
	}
%>
</table>





</body>
