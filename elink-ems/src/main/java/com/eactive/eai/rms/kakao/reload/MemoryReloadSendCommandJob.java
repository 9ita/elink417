package com.eactive.eai.rms.kakao.reload;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;

import java.util.HashMap;
import java.util.function.Predicate;

@Slf4j
@DisallowConcurrentExecution
public class MemoryReloadSendCommandJob implements Job {

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        log.info("=== MemoryReloadSendCommandJob START ===");

        JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
        AgentUtilService agentUtilService = (AgentUtilService) ApplicationContextProvider.getContext().getBean("onlAgentUtilService");

        jobDataMap.forEach((k, v) -> {
            if (k.contains("COMMAND")) {
                String serviceType = k.split("_")[0];
                if (serviceType != null && DataSourceTypeManager.getDataSourceTypeNames().contains(serviceType)) {
                    DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(serviceType));
                    if (v instanceof String) {
                        try {
                            HashMap<String, Object> result = agentUtilService.broadcast(new CommonCommand((String) v));
                            if (result.values().stream().allMatch(Predicate.isEqual("success"))) {
                                log.warn("broadcast success at {}, command: {}", serviceType, v);
                            } else {
                                log.warn("WARNING!!! broadcast failed at {}, command: {}, result: {}", serviceType, v, result);
                            }
                        } catch (Exception e) {
                            log.warn("WARNING!!! broadcast failed at {}, command: {}", serviceType, v);
                        }
                    }
                } else {
                    log.warn("JobDataMapKey invalid: {}", serviceType);
                }
            }
        });

        log.info("=== MemoryReloadSendCommandJob END ===");

    }
}