package com.eactive.eai.rms.kakao.log;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.onl.common.service.LogTableDeleteService;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.context.ApplicationContext;

import java.util.List;

/**
 * 로그일수 조정이 가능한 Job (for KakaoBank-Card)
 * REMAIN_DAYS 일수 만큼 DB 거래로그 남깁니다.
 */
public class LogTableDeleteJob implements Job {

    private static final Logger logger = Logger.getLogger(LogTableDeleteJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        ApplicationContext appContext;
        LogTableDeleteService logTableDeleteService;

        try {
            appContext = (ApplicationContext) context.getScheduler().getContext().get("applicationContext");
            logTableDeleteService = (LogTableDeleteService) appContext.getBean("logTableDeleteService");
        } catch (Exception e) {
            logger.error("applicationContext get module error", e);
            throw new JobExecutionException(e);
        }

        try {
            Object remainDaysObj = context.getMergedJobDataMap().getOrDefault("REMAIN_DAYS", "6");
            int remainDays = NumberUtils.toInt(String.valueOf(remainDaysObj), 6);

            remainDays = Math.min(remainDays, 6); // 최댓값 6
            remainDays = Math.max(remainDays, 2); // 최솟값 2

            int removeDaysRange = 7 - remainDays;

            logger.info("START EMPTY_LOG_TABLE_SCHEDULER... removeDaysRange: " + removeDaysRange);
            final String today = CommonUtil.getToday("yyyyMMdd");

            // 1 (내일) ~ removeDaysRange (n일 뒤; max:4)
            // 내일의 요일부터 n일 뒤의 요일까지 Truncate 함.
            for (int addDays = 1; addDays <= removeDaysRange; addDays++) {
                String targetDay = CommonUtil.getDiffDayDate(today, addDays, "yyyyMMdd");

                logger.info("today : " + today + ", TARGET_RANGE_DAY : " + removeDaysRange + ", targetDay : " + targetDay);

                List<DataSourceType> dataTypeList = DataSourceTypeManager.getOnlineDataSourceTypes();

                for (DataSourceType d : dataTypeList) {
                    DataSourceContextHolder.setDataSourceType(d);
                    logTableDeleteService.truncLogTable(d, CommonUtil.getLogTable(targetDay, true));
                    logTableDeleteService.truncLogTable(d, CommonUtil.getLogTable(targetDay, false));
                    logTableDeleteService.truncLogTable(d, CommonUtil.getLogErrTable(targetDay));
                }
                logger.info("...EMPTY_LOG_TABLE_SCHEDULER END");

                logger.info("START EMPTY_INBOUNDERROR_LOG_TABLE...");
                targetDay = CommonUtil.getDiffDayDate(today, -30, "yyyyMMdd") + "00000000";

                logger.info("today : " + today + ", TARGET_RANGE_DAY : " + removeDaysRange + " targetDay < " + targetDay);
                for (DataSourceType d : dataTypeList) {
                    DataSourceContextHolder.setDataSourceType(d);
                    logTableDeleteService.clearInboundErrorLogTable(d, targetDay);
                }
            }

            logger.info("...EMPTY_INBOUNDERROR_LOG_TABLE END");
        } catch (Exception e) {
            logger.error("LogTableDeleteJob Error.", e);
            throw new JobExecutionException(e);
        }

    }

}

