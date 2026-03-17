package com.eactive.eai.rms.onl.common.service;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.util.ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class K8sServerInfoUpdateJob implements Job {

   @Override
   public void execute(JobExecutionContext context) throws JobExecutionException {

      log.info("K8sServerInfoUpdateJob Job Start");

      try {

         K8sServerInfoUpdateService service = ApplicationContextProvider.getContext().getBean(K8sServerInfoUpdateService.class);

         ApiClient client = ClientBuilder.cluster().build();
         Configuration.setDefaultApiClient(client);

         JobDataMap jobDataMap = context.getMergedJobDataMap();

         String syncMode = jobDataMap.getString("SYNC_MODE"); // IP or DOMAIN

         Map<String, String> datasourceTypeName_seriviceName_map = new HashMap<>();
         datasourceTypeName_seriviceName_map.put(DataSourceTypeManager.MCI, jobDataMap.getString("MCI_SERVICE_NAME"));
         datasourceTypeName_seriviceName_map.put(DataSourceTypeManager.EAI, jobDataMap.getString("EAI_SERVICE_NAME"));
         datasourceTypeName_seriviceName_map.put(DataSourceTypeManager.FEP, jobDataMap.getString("FEP_SERVICE_NAME"));
         datasourceTypeName_seriviceName_map.put(DataSourceTypeManager.BAT, jobDataMap.getString("BAT_SERVICE_NAME"));
         datasourceTypeName_seriviceName_map.put(DataSourceTypeManager.BAP, jobDataMap.getString("BAP_SERVICE_NAME"));

         for (DataSourceType runtimeDataSource : DataSourceTypeManager.getDynamicDataSourceTypes()) {
            if (datasourceTypeName_seriviceName_map.containsKey(runtimeDataSource.getName()) && StringUtils.isNotBlank(datasourceTypeName_seriviceName_map.get(runtimeDataSource.getName()))) {

               DataSourceContextHolder.setDataSourceType(runtimeDataSource);

               if (runtimeDataSource.isOnline()) {
                  service.updateOnlineServerInfo(K8sServerInfoUpdateService.SyncMode.valueOf(syncMode));
               } else if (runtimeDataSource.getName().equals(DataSourceTypeManager.BAT)) {
                  service.updateBatServerInfo(K8sServerInfoUpdateService.SyncMode.valueOf(syncMode));
               } else if (runtimeDataSource.getName().equals(DataSourceTypeManager.BAP)) {
                  service.updateBapServerInfo(K8sServerInfoUpdateService.SyncMode.valueOf(syncMode));
               }

            }
         }

      } catch (Exception e) {
         throw new JobExecutionException(e);
      } finally {
         log.info("K8sServerInfoUpdateJob Job End");
      }

   }

}
