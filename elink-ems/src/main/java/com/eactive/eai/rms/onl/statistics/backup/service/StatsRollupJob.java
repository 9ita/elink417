package com.eactive.eai.rms.onl.statistics.backup.service;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.onl.common.scheduler.Schedule;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 통계 집계 JOB
 * EMS 내부에서 두 DB(eai, ems)를 모두 접근하여 집계
 * 2025-11-11 sim
 * 2025-11-13 RoutingDataSource 활용 방식으로 변경
 * 2025-11-17 StatsDailyLogService (DataSource-EAI)
 * 2025-12-01 statsRollupAggregator 로 변경
 */
@Service("statsRollupJob")
@Schedule
public class StatsRollupJob implements Job {

    private static final Logger logger = Logger.getLogger(StatsRollupJob.class);

    @Autowired
    private StatsRollupAggregator statsRollupAggregator;

    /**
     * 10분->1시간->1달->1년 집계
     */
//    @ScheduleMethod(concurrent = false, type = ScheduleType.CRON, cronExpression = "0 */10 * * * ?")
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        try {
            // EAI DataSource 지정
            DataSourceContextHolder.setDataSourceType(
                    DataSourceTypeManager.getDataSourceType("EAI")
            );

            // 통계 집계 실행
            statsRollupAggregator.allStatsRollup();

            logger.info("StatsRollupJob] Statistics Rollup Job Completed Successfully");

        } catch (Exception e) {
            logger.error("StatsRollupJob] Rollup Job Failed. " + e.getMessage());

        } finally {
            // DataSource Context 정리
            DataSourceContextHolder.clearDataSourceType();
        }
    }
}
