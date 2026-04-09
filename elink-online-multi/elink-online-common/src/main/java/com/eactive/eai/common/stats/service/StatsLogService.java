package com.eactive.eai.common.stats.service;

import com.eactive.eai.common.logger.stats.StatsLogRepository;
import com.eactive.eai.common.stats.mapper.StatsLogMapper;
import com.eactive.eai.common.stats.vo.WindowSnapshotRow;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.logger.StatsLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


/**
 * 거래 집계 통계 Insert DAO
 * 2025-10-24 sim
 * 2025-11-04 집계 시간 변경 따른 명칭 변경
 * 2025-11-10 명칭 변경
 */
@Service
@Transactional
public class StatsLogService {

    private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    private static final int BATCH_SIZE = 1000;

    private StatsLogRepository statsLogRepository;
    private StatsLogMapper statsLogMapper;

    @Autowired
    public StatsLogService(StatsLogRepository statsLogRepository, StatsLogMapper StatsLogMapper) {
        this.statsLogRepository = statsLogRepository;
        this.statsLogMapper = StatsLogMapper;
    }

    @Transactional
    public void saveSnapshots(List<WindowSnapshotRow> rows) {
        if (rows == null || rows.isEmpty()) return;

        // 버킷 -> Entity 변환
        List<StatsLog> all = statsLogMapper.toEntityList(rows);

        // 배치 저장
        List<StatsLog> batch = new ArrayList<>(BATCH_SIZE);
        for (StatsLog e : all) {
            batch.add(e);
            if (batch.size() == BATCH_SIZE) {
                saveBatch(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) saveBatch(batch);
    }

    private void saveBatch(List<StatsLog> batch) {
        try {
            statsLogRepository.saveAll(batch);
            statsLogRepository.flush();
        } catch (Exception ex) {
            logger.warn("StatsLogLogger] saveAll batch failed: " + ex.getMessage(), ex);
        }
    }

}
