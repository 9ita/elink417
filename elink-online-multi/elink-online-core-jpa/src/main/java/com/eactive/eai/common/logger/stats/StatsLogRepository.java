package com.eactive.eai.common.logger.stats;

import com.eactive.eai.common.logger.stats.vo.StatDailyLogInterface;
import com.eactive.eai.data.entity.onl.logger.StatsLog;
import com.eactive.eai.data.entity.onl.logger.StatsLogId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 거래 10분 통계 Repository
 * 2025-10-24 sim
 */
@Repository
public interface StatsLogRepository extends BaseRepository<StatsLog, StatsLogId> {
    /*
     * 10분 집계 -> 1일 집계로 groupby
     * 2025-11-13 수정: Oracle 문법
     */
    @Query(value =
            "SELECT statcymd, eaibzwkdstcd, eaisvcname, psvbzwksysname, " +
                    "hh, " +
                    "SUM(smtrsmtnoitm) AS cnt, " +
                    "SUM(smerrnoitm) AS err, " +
                    "SUM(smspnssumval) AS sumVal, " +
                    "MAX(smspnsmaxval) AS maxVal " +
                    "FROM tseaist10 " +
                    "WHERE statcymd >= :fromYmd AND statcymd <= :toYmd " +
                    "GROUP BY statcymd, eaibzwkdstcd, eaisvcname, psvbzwksysname, hh " +
                    "ORDER BY statcymd, eaibzwkdstcd, eaisvcname, hh",
            nativeQuery = true)
    List<StatDailyLogInterface> findByBetweenYmd(@Param("fromYmd") String fromYmd,
                                                 @Param("toYmd") String toYmd);

}