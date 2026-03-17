package com.eactive.eai.rms.onl.common.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.onl.dashboard.service.DashboardService;
import com.eactive.eai.rms.onl.vo.EAIEngineStatusVo;

import ch.qos.logback.classic.Logger;

@PersistJobDataAfterExecution
public class ServiceInstanceMonitorJob implements Job {
	private static final Logger logger = (Logger) LoggerFactory.getLogger(ServiceInstanceMonitorJob.class);
	private static final Logger SMS_LOGGER = (Logger) LoggerFactory.getLogger("SMS_LOGGER");

	// 서버 인스턴스의 상태를체크해서 SMS로그를 남긴다
	// DB에서 서버리스트를 조회하므로 DB장애시 에러기 발생
	// @ScheduleMethod(type = ScheduleType.CRON, cronExpression = "0 0/1 * * * ?")
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		JobDataMap dataMap = context.getJobDetail().getJobDataMap();
		Map<String, Boolean> serverStatusMap = (ConcurrentHashMap<String, Boolean>) dataMap.get("serverStatusMap");
		String serviceType = dataMap.getString("SERVICE_TYPE");

		ApplicationContext appContext = null;
		try {
			appContext = (ApplicationContext) context.getScheduler().getContext().get("applicationContext");
			serverStatusMap = checkServerInstance(appContext, serviceType, serverStatusMap);
			dataMap.put("serverStatusMap", serverStatusMap);
		} catch (Exception e) {
			logger.error("checkServerInstance error", e);
			return;
		}

	}

	private Map<String, Boolean> checkServerInstance(ApplicationContext appContext, String serviceType,
			Map<String, Boolean> serverStatusMap) {
		if (logger.isInfoEnabled())
			logger.info("PREV-serverStatusMap > " + serverStatusMap);
		
		Map<String, Boolean> statusMap = new ConcurrentHashMap<>();
		
		if (serviceType == null) {
			serviceType = DataSourceTypeManager.FEP;
		}
		if (logger.isInfoEnabled())
			logger.info("checkServerInstance serviceType=" + serviceType);

		DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(serviceType));
		DashboardService dashboardService = (DashboardService) appContext.getBean("dashboardService");
		EaiServerInfoService eaiServerInfoService = (EaiServerInfoService) appContext.getBean("eaiServerInfoService");
		List<Map<String, String>> serverList = eaiServerInfoService.getEaiServerIpList();
		List<EAIEngineStatusVo> engineList = dashboardService.findEngineStatus(serverList, true);
		
		for (EAIEngineStatusVo engineVo : engineList) {
			engineVo.getInstanceName();
			engineVo.getHostName();
			engineVo.getServerState();
			if ("2".equals(engineVo.getServerState())) {
				statusMap.put(engineVo.getInstanceName(), true);
			} else {
				statusMap.put(engineVo.getInstanceName(), false);
			}
		}
		
		if (logger.isInfoEnabled())
			logger.info("CURR-serverStatusMap > " + statusMap);
		if(serverStatusMap != null) {
			for (Map.Entry<String, Boolean> entry : statusMap.entrySet()) {
				if (!entry.getValue().equals(serverStatusMap.get(entry.getKey()))
//						&& !entry.getValue().booleanValue()
						) {
					SMS_LOGGER.info(String.format("eLink Instance[%s] is %s.", entry.getKey(), (entry.getValue().booleanValue()?"UP":"DOWN") ));
				}
			}
		}
		return statusMap;
	}
}
