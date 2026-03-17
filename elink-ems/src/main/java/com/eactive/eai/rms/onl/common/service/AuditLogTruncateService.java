package com.eactive.eai.rms.onl.common.service;

import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.kakao.datasource.UseTruncateDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
public class AuditLogTruncateService {
    public static String AUDIT_LOG = "audit_log";

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * DB 별 파티션 TRUNCATE 하는 쿼리 수행
     * POSTGRESQL 예시>
     * TRUNCATE TABLE audit_log_01;
     * @param targetMonthValue
     */
    @UseTruncateDataSource
    public void truncLogTable(String databaseType, int targetMonthValue) {
        List<String> queries = new ArrayList<>();

        String partitionPrefix;
        switch (databaseType.toLowerCase()) {
            case "postgresql":
                partitionPrefix = AUDIT_LOG + "_";
                queries.add(buildTruncateQueryPostgreSQL(partitionPrefix, targetMonthValue));
                break;

            //TODO: 다른 데이터베이스 유형에 대한 처리 추가
            default:
                throw new UnsupportedOperationException("Database type not supported: " + databaseType);
        }

        // 쿼리 일괄 실행
        executeQueries(queries);
    }

    private String buildTruncateQueryPostgreSQL(String partitionPrefix, int partitionNumber) {
        return String.format("TRUNCATE TABLE %s%s", partitionPrefix, StringUtils.leftPad(String.valueOf(partitionNumber), 2, "0"));
    }

    private void executeQueries(List<String> queries) {
        for (String query : queries) {
            log.debug("execute truncate - {}", query);
            entityManager.createNativeQuery(query).executeUpdate();
        }
    }
}