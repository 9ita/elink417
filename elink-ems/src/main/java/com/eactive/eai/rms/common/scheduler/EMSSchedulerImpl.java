package com.eactive.eai.rms.common.scheduler;

import com.eactive.eai.rms.common.util.ContainerUtil;
import com.eactive.eai.rms.data.entity.man.scheduler.JobData;
import com.eactive.eai.rms.data.entity.man.scheduler.JobInfo;
import com.eactive.eai.rms.data.entity.man.scheduler.JobInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.*;
import org.quartz.impl.matchers.EverythingMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static org.quartz.CronScheduleBuilder.cronSchedule;

@Slf4j
@Component
@Transactional(transactionManager = "transactionManagerForEMS")
public class EMSSchedulerImpl implements EMSScheduler {

    public static final String CLUSTERED = "CLUSTERED";

    @Autowired
    @Qualifier("scheduler")
    private Scheduler scheduler;

    @Autowired
    @Qualifier("clusteredScheduler")
    private Scheduler clusteredScheduler;

    @Autowired
    private JobLoggingListener loggingListener;

    @Autowired
    private JobInfoService jobInfoService;

    private String getTriggerName(String jobName) {
        return jobName + "-trigger";
    }

    @EventListener
    public void handleContextRefresh(ContextRefreshedEvent event) {

        if (event.getApplicationContext().getParent() != null) {
            // root context가 아니면 동작 하지 않음
            return;
        }

        jobInfoService.findAll().stream().forEach(jobInfo -> {
            try {
                refreshJob(jobInfo.getId());
            } catch (Exception e) {
                log.error("initialize error job : {}", jobInfo, e);
            }
        });

        try {
            scheduler.getListenerManager().addJobListener(loggingListener, EverythingMatcher.allJobs());
            clusteredScheduler.getListenerManager().addJobListener(loggingListener, EverythingMatcher.allJobs());
        } catch (SchedulerException e1) {
            log.error("Error during add job listener", e1);
        }
    }

    @EventListener
    public void handleContextStopped(ContextClosedEvent event) {

        if (event.getApplicationContext().getParent() != null) {
            // root context가 아니면 동작 하지 않음
            return;
        }

        jobInfoService.findAll().stream().forEach(jobInfo -> {
            try {
                refreshJob(jobInfo.getId());
            } catch (Exception e) {
                log.error("deleteJob,addJob error", e);
            }
        });
    }

    @Override
    public void refreshJob(String jobName) throws Exception {

        JobInfo jobInfo = jobInfoService.findById(jobName).orElse(null);

        if (jobInfo == null) {
            JobKey tempCheckJobKey = new JobKey(jobName, Scheduler.DEFAULT_GROUP);
            if (scheduler.checkExists(tempCheckJobKey)) scheduler.deleteJob(tempCheckJobKey);
            if (clusteredScheduler.checkExists(tempCheckJobKey)) clusteredScheduler.deleteJob(tempCheckJobKey);
            return;
        }

        final JobKey jobKey = new JobKey(jobInfo.getId(), Scheduler.DEFAULT_GROUP);
        final TriggerKey triggerKey = new TriggerKey(getTriggerName(jobInfo.getId()), Scheduler.DEFAULT_GROUP);

        boolean isClusteredJob = CLUSTERED.equals(jobInfo.getInstanceName());
        boolean isJobUse = "Y".equalsIgnoreCase(jobInfo.getUseYn());

        if (isClusteredJob) {

            // individual scheduler에서 해당 job을 삭제하고, clustered scheduler에 해당 job을 새로 등록함.
            if (scheduler.checkExists(jobKey)) scheduler.deleteJob(jobKey);

            if (isJobUse) {
                JobDetail job = JobBuilder
                        .newJob((Class<? extends Job>) Class.forName(jobInfo.getJobClassName()))
                        .withIdentity(jobKey)
                        .storeDurably()
                        .build();

                CronTrigger trigger = TriggerBuilder.newTrigger()
                        .withIdentity(triggerKey)
                        .withSchedule(cronSchedule(jobInfo.getCronExp()))
                        .usingJobData(mapToJobDataMap(jobInfo.getJobDatas()))
                        .forJob(jobKey)
                        .build();

                if (clusteredScheduler.checkExists(triggerKey)) {
                    Date date = clusteredScheduler.rescheduleJob(triggerKey, trigger);
                    log.info("Clustered Job [{}] Re-Scheduled: " + date.getTime(), jobInfo.getId());
                } else {
                    Date date = clusteredScheduler.scheduleJob(job, trigger);
                    log.info("Clustered Job [{}] New-Scheduled: " + date.getTime(), jobInfo.getId());
                }

            } else {
                if (clusteredScheduler.checkExists(jobKey)) clusteredScheduler.deleteJob(jobKey);
                log.info("Clustered Job [{}] Deleted.", jobInfo.getId());
            }

        } else {

            // clustered scheduler에서 해당 job을 삭제하고, individual scheduler에 해당 job을 새로 등록함.
            if (clusteredScheduler.checkExists(jobKey)) clusteredScheduler.deleteJob(jobKey);

            if (isJobUse && StringUtils.equalsAnyIgnoreCase(jobInfo.getInstanceName(), "ALL", ContainerUtil.getInstanceName())) {

                /**
                 * FIXME: 2024. 05. 22. sunwook.
                 * 권장사항 : trigger에 jobDataMap 설정하여 Job을 구현한 implements에서는 mergedJobDataMap을 가져와서 실행
                 * 사유 : 사용여부 Y -> Y 업데이트 시 reload event가 수신되었을 때, Job을 삭제, 새로 등록 하지 않고 reschedule 할 수 있음, @PersistJobDataAfterExecution을 사용 할 수 있음.
                 * 제약사항 : trigger에 jobDataMap을 사용하려면 mergedJobDataMap을 사용해야 하므로 현재 구현되어 있는 코드에서 jobDataMap을 가져오는 방식을 수정해야함.
                 * 현재는 기존 Job과 호환을 고려해 jobDetail에 dataMap을 세팅함.
                 */
                JobDetail job = JobBuilder
                        .newJob((Class<? extends Job>) Class.forName(jobInfo.getJobClassName()))
                        .withIdentity(jobKey)
                        .usingJobData(mapToJobDataMap(jobInfo.getJobDatas()))
                        .build();

                CronTrigger trigger = TriggerBuilder.newTrigger()
                        .withIdentity(triggerKey)
                        .withSchedule(cronSchedule(jobInfo.getCronExp()))
//                        .usingJobData(mapToJobDataMap(jobInfo.getJobDatas()))
                        .forJob(jobKey)
                        .build();

                if (scheduler.checkExists(triggerKey)) {
//                    Date date = scheduler.rescheduleJob(triggerKey, trigger); // 위의 FIXME 때문에 reschedule 하지 않고 delete & schedule 함.
                    if (scheduler.checkExists(jobKey)) scheduler.deleteJob(jobKey);
                    Date date = scheduler.scheduleJob(job, trigger);
                    log.info("Individual Job [{}] Re-Scheduled: " + date.getTime(), jobInfo.getId());
                } else {
                    Date date = scheduler.scheduleJob(job, trigger);
                    log.info("Individual Job [{}] New-Scheduled: " + date.getTime(), jobInfo.getId());
                }

            } else {
                if (scheduler.checkExists(jobKey)) scheduler.deleteJob(jobKey);
                log.info("Individual Job [{}] Deleted.", jobInfo.getId());
            }
        }

    }

    private JobDataMap mapToJobDataMap(List<JobData> jobDataList) {
        JobDataMap result = new JobDataMap();
        jobDataList.forEach(jobData -> result.put(jobData.getId().getDataKey(), jobData.getDataValue()));
        return result;
    }

}
