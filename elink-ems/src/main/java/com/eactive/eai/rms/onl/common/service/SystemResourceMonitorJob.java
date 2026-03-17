package com.eactive.eai.rms.onl.common.service;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.quartz.SchedulerException;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.ContainerUtil;
import com.eactive.eai.rms.onl.dashboard.service.DashboardService;
import com.eactive.eai.rms.onl.vo.EAIEngineStatusVo;

import ch.qos.logback.classic.Logger;

@PersistJobDataAfterExecution
public class SystemResourceMonitorJob implements Job {
	private static final Logger logger = (Logger) LoggerFactory.getLogger(SystemResourceMonitorJob.class);
	private static final Logger SMS_LOGGER = (Logger) LoggerFactory.getLogger("SMS_LOGGER");

	// 매 2분마다 시스템 상태를체크해서 SMS로그를 남긴다
	// @ScheduleMethod(type = ScheduleType.CRON, cronExpression = "0 0/2 * * * ?")
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		JobDataMap dataMap = context.getJobDetail().getJobDataMap();
		ConcurrentHashMap<String, String> serverStatusMap = (ConcurrentHashMap<String, String>) dataMap.get("serverStatusMap");
		ConcurrentHashMap<String, String> dbStatusMap = (ConcurrentHashMap<String, String>) dataMap.get("dbStatusMap");
		String serviceType = dataMap.getString("SERVICE_TYPE");
		String runcount = dataMap.getString("runcount");
		
		int rcnt = 1;
		try {
			rcnt = Integer.parseInt(runcount);
		}
		catch(Exception ex) {
			logger.error("runcount error - " + runcount, ex);
		}
		
		ApplicationContext appContext = null;
		try {
			appContext = (ApplicationContext) context.getScheduler().getContext().get("applicationContext");
		} catch (SchedulerException e) {
			logger.error("applicationContext get module error", e);
			return;
		}
		serverStatusMap = checkServerInstance(appContext, serviceType, serverStatusMap);
		dbStatusMap = checkDBInstance(dbStatusMap);
		dataMap.put("serverStatusMap", serverStatusMap);
		dataMap.put("dbStatusMap", dbStatusMap);
		dataMap.put("runcount", "" + rcnt++);
	}

	private ConcurrentHashMap<String, String> checkServerInstance(ApplicationContext appContext, String serviceType,
			ConcurrentHashMap<String, String> serverStatusMap) {
		SMS_LOGGER.info("BEFORE-serverStatusMap > " + serverStatusMap);
		if (serverStatusMap == null) {
			serverStatusMap = new ConcurrentHashMap<String, String>();
		}
		if (serviceType == null) {
			serviceType = DataSourceTypeManager.FEP;
		}
		if (logger.isInfoEnabled())
			logger.info("checkServerInstance serviceType=" + serviceType);

		DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(serviceType));
		DashboardService dashboardService = (DashboardService) appContext.getBean("dashboardService");
		EaiServerInfoService eaiServerInfoService = (EaiServerInfoService) appContext.getBean("eaiServerInfoService");
		SMS_LOGGER.info("checkServerInstance called");
		List<Map<String, String>> serverList = eaiServerInfoService.getEaiServerIpList();
		SMS_LOGGER.info("EaiServerIpList > " + serverList);
		List<EAIEngineStatusVo> engineList = dashboardService.findEngineStatus(serverList, true);
		for (EAIEngineStatusVo engineVo : engineList) {
			engineVo.getInstanceName();
			engineVo.getHostName();
			engineVo.getServerState(); // RUNNING
			if ("2".equals(engineVo.getServerState())) {
				serverStatusMap.put(engineVo.getInstanceName(), "UP");
			} else {
				serverStatusMap.put(engineVo.getInstanceName(), "DOWN");
			}
		}
		SMS_LOGGER.info("AFTER-serverStatusMap > " + serverStatusMap);
		return serverStatusMap;
	}

	private ConcurrentHashMap<String, String> checkDBInstance(ConcurrentHashMap<String, String> dbStatusMap) {
		SMS_LOGGER.info("BDEFORE-dbStatusMap > " + dbStatusMap);
		if (dbStatusMap == null) {
			dbStatusMap = new ConcurrentHashMap<String, String>();
		}
		SMS_LOGGER.info("checkDBInstance called");
		for (DataSourceType d : DataSourceTypeManager.getOnlineDataSourceTypes()) {
			if (logger.isInfoEnabled())
				logger.info(" datasource ==> " + d.toString());
			Connection connection = null;
			try {
				connection = getConnection(d.getJndiName());
				if (connection == null) {
					dbStatusMap.put(d.getJndiName(), "DOWN");
				} else {
					dbStatusMap.put(d.getJndiName(), "UP");
				}
			} catch (Exception e) {
				logger.error("checkDBInstance failed", e);
				dbStatusMap.put(d.getJndiName(), "DOWN");
			}
		}
		SMS_LOGGER.info("AFTER-dbStatusMap > " + dbStatusMap);
		return dbStatusMap;
	}

	private Connection getConnection(String datasource) throws Exception {
		try {
			Context context = null;
			if (ContainerUtil.get() == ContainerUtil.TOMCAT) {
				Context initContext = new InitialContext();
				context = (Context) initContext.lookup("java:/comp/env");
			} else {
				context = new InitialContext();
			}
			DataSource ds = null;
			if (context != null) { // 취약점소스 수정 2020.08.24
				ds = (DataSource) context.lookup(datasource);
			}
			if (ds != null) { // 취약점소스 수정 2020.08.24
				return ds.getConnection();
			} else {
				return null;
			}
		} catch (Exception e) {
			throw e;
		}
	}
}
