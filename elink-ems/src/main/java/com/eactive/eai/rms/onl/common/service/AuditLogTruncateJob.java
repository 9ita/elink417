package com.eactive.eai.rms.onl.common.service;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class AuditLogTruncateJob implements Job {

    public static Map<String, String> databaseTypeMap = new HashMap<>();

    /**
     * Audit 로그 테이블 요일별로 삭제
     * 매월 말일에 다음달 테이블 파티션 삭제 (TRUNCATE)
     * @param jobExecutionContext
     * @throws JobExecutionException
     */
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("START AUDIT_LOG_TRUNCATE_JOB SCHEDULER...");

        LocalDate now = LocalDate.now();

        // 임시 코드
        if( "L".equals(System.getProperty("eai.systemmode")) ){
            // 마지막 일자로 강제조정
            YearMonth currentYearMonth = YearMonth.now();

            // 마지막 일자 산정
            int lastDate = currentYearMonth.lengthOfMonth();

            // 이번달 말일의 LocalDate 설정
            LocalDate localDate = LocalDate.of(
                    YearMonth.now().getYear(),
                    YearMonth.now().getMonth(),
                    lastDate
            );

            now = localDate;
        }

        // 말일에 수행되기 때문에 +1 을 하면 다음달 1 일로 됨
        int monthValue = now.plusDays(1).getMonthValue();

        DataSourceType dataSourceType = DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.MONITORING);

        String databaseType = getDatabaseType(dataSourceType);
        if(databaseType == null){
            log.debug("Unable to find the database type for {}", dataSourceType.getJndiName());
            return;
        }

        DataSourceContextHolder.setDataSourceType(dataSourceType);

        ApplicationContextProvider.getContext().getBean(AuditLogTruncateService.class).truncLogTable(databaseType, monthValue);
    }

    /**
     * 현재 DataSourceType을 기준으로 데이터데이스 타입을 가져오는 메소드
     * 기동 후 변하는 값이 아니므로 JNDI명을 기준으로 MAP에 저장 및 반환한다.
     * @param d
     * @return
     */
    private synchronized String getDatabaseType(DataSourceType d) {
        String jndiName = d.getJndiName();
        if (databaseTypeMap.get(jndiName) == null) {
            if (d.getObject() instanceof DataSource) {
                DataSource dataSource = (DataSource) d.getObject();
                try (Connection connection = dataSource.getConnection()) {
                    String databaseType = connection.getMetaData().getDatabaseProductName();
                    databaseTypeMap.put(jndiName, databaseType);
                    return databaseType;
                } catch (SQLException e) {
                    throw new RuntimeException("Failed to detect database type", e);
                }
            }
        }
        return databaseTypeMap.get(jndiName);
    }
}