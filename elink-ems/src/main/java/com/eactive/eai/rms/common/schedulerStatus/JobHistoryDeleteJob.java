package com.eactive.eai.rms.common.schedulerStatus;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.data.entity.man.scheduler.JobHistoryService;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.log4j.Logger;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@DisallowConcurrentExecution
public class JobHistoryDeleteJob implements Job {

    private static final Logger logger = Logger.getLogger(JobHistoryDeleteJob.class);

    private static final int DEFAULT_REMAIN_DAYS = 7;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        try {
            JobHistoryService jobHistoryService = ApplicationContextProvider.getContext().getBean(JobHistoryService.class);

            String dataMapRemainDays = jobExecutionContext.getMergedJobDataMap().getString("REMAIN_DAYS");
            int remainDays = NumberUtils.toInt(dataMapRemainDays, DEFAULT_REMAIN_DAYS);

            String baseLineTime = LocalDateTime.now().minusDays(remainDays).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

            jobHistoryService.deleteHistory(baseLineTime);
        } catch (Exception e) {
            logger.error(e);
            throw new JobExecutionException(e);
        }

    }

}
