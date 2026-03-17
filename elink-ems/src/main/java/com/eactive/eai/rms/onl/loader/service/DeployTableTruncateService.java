package com.eactive.eai.rms.onl.loader.service;

import com.eactive.eai.rms.kakao.datasource.UseTruncateDataSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class DeployTableTruncateService {

    @PersistenceContext
    private EntityManager entityManager;

    private static final String[] TARGET_TABLE_NAMES = new String[] {
            "tseaihe01", "tseaihe02",
            "tseaims02",
            "tseaifr01", "tseaifr03", "tseaifr06",
            "tseaihs04", "tseaihs05",
            "tseaihs14", "tseaihs15",
            "tseaitr01", "tseaitr02", "tseaitr03",
            "tseaitr07", "tseaitr08" };

    @Transactional
    @UseTruncateDataSource
    public void truncateTables() {
        for (String tableName : TARGET_TABLE_NAMES) {
            truncateTable(tableName);
        }
    }

    private void truncateTable(String tableName) {
        entityManager.createNativeQuery("TRUNCATE TABLE " + tableName).executeUpdate();
    }

}
