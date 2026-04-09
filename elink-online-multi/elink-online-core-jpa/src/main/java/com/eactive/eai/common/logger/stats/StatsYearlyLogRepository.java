package com.eactive.eai.common.logger.stats;

import com.eactive.eai.data.entity.onl.logger.StatsYearlyLog;
import com.eactive.eai.data.entity.onl.logger.StatsYearlyLogId;
import com.eactive.eai.data.jpa.BaseRepository;

import java.util.List;

/**
 * 연별 통계 테이블(tseaist04) repository
 * 2025-11-27
 */
public interface StatsYearlyLogRepository extends BaseRepository<StatsYearlyLog, StatsYearlyLogId> {

    /*
     * 기존 데이터 삭제하기 위한 조회
     * 2025-11-17
     */
    List<StatsYearlyLog> findByIdStatcyBetween(String fromY, String toY);

}
