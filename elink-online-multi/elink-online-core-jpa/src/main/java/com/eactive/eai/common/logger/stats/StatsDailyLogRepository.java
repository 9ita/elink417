package com.eactive.eai.common.logger.stats;

import com.eactive.eai.common.logger.stats.vo.StatMonthlyLogInterface;
import com.eactive.eai.data.entity.onl.logger.StatsDailyLog;
import com.eactive.eai.data.entity.onl.logger.StatsDailyLogId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 시간별 통계 테이블(tseaist02) repository
 * 2025-10-30
 * 2025-11-17 sim findDailyStatsForMonth 추가
 */
public interface StatsDailyLogRepository extends BaseRepository<StatsDailyLog, StatsDailyLogId> {

    /**
     * 기존 데이터 삭제
     * 2025-11-17
     */
    List<StatsDailyLog> findByIdStatcymdBetween(String fromYmd, String toYmd);

    /**
     * 일별 통계 데이터를 월별 집계를 위해 조회
     * - 호환: PostgreSQL / MySQL / MariaDB / Oracle / H2
     */
    @Query(value =
            "SELECT " +
                    "  SUBSTR(d.statcymd, 1, 6) AS statcym, " +
                    "  d.eaibzwkdstcd AS eaibzwkdstcd, " +
                    "  d.eaisvcname AS eaisvcname, " +
                    "  d.psvbzwksysname AS psvbzwksysname, " +
                    "  SUBSTR(d.statcymd, 7, 2) AS dd, " +

                    "  (COALESCE(d.s0hhtrsmtnoitm, 0) + COALESCE(d.s1hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s2hhtrsmtnoitm, 0) + COALESCE(d.s3hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s4hhtrsmtnoitm, 0) + COALESCE(d.s5hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s6hhtrsmtnoitm, 0) + COALESCE(d.s7hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s8hhtrsmtnoitm, 0) + COALESCE(d.s9hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s10hhtrsmtnoitm, 0) + COALESCE(d.s11hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s12hhtrsmtnoitm, 0) + COALESCE(d.s13hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s14hhtrsmtnoitm, 0) + COALESCE(d.s15hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s16hhtrsmtnoitm, 0) + COALESCE(d.s17hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s18hhtrsmtnoitm, 0) + COALESCE(d.s19hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s20hhtrsmtnoitm, 0) + COALESCE(d.s21hhtrsmtnoitm, 0) + " +
                    "   COALESCE(d.s22hhtrsmtnoitm, 0) + COALESCE(d.s23hhtrsmtnoitm, 0)) AS cnt, " +

                    "  (COALESCE(d.s0hherrnoitm, 0) + COALESCE(d.s1hherrnoitm, 0) + " +
                    "   COALESCE(d.s2hherrnoitm, 0) + COALESCE(d.s3hherrnoitm, 0) + " +
                    "   COALESCE(d.s4hherrnoitm, 0) + COALESCE(d.s5hherrnoitm, 0) + " +
                    "   COALESCE(d.s6hherrnoitm, 0) + COALESCE(d.s7hherrnoitm, 0) + " +
                    "   COALESCE(d.s8hherrnoitm, 0) + COALESCE(d.s9hherrnoitm, 0) + " +
                    "   COALESCE(d.s10hherrnoitm, 0) + COALESCE(d.s11hherrnoitm, 0) + " +
                    "   COALESCE(d.s12hherrnoitm, 0) + COALESCE(d.s13hherrnoitm, 0) + " +
                    "   COALESCE(d.s14hherrnoitm, 0) + COALESCE(d.s15hherrnoitm, 0) + " +
                    "   COALESCE(d.s16hherrnoitm, 0) + COALESCE(d.s17hherrnoitm, 0) + " +
                    "   COALESCE(d.s18hherrnoitm, 0) + COALESCE(d.s19hherrnoitm, 0) + " +
                    "   COALESCE(d.s20hherrnoitm, 0) + COALESCE(d.s21hherrnoitm, 0) + " +
                    "   COALESCE(d.s22hherrnoitm, 0) + COALESCE(d.s23hherrnoitm, 0)) AS err, " +

                    "  (COALESCE(d.s0hhrspnssumval, 0) + COALESCE(d.s1hhrspnssumval, 0) + " +
                    "   COALESCE(d.s2hhrspnssumval, 0) + COALESCE(d.s3hhrspnssumval, 0) + " +
                    "   COALESCE(d.s4hhrspnssumval, 0) + COALESCE(d.s5hhrspnssumval, 0) + " +
                    "   COALESCE(d.s6hhrspnssumval, 0) + COALESCE(d.s7hhrspnssumval, 0) + " +
                    "   COALESCE(d.s8hhrspnssumval, 0) + COALESCE(d.s9hhrspnssumval, 0) + " +
                    "   COALESCE(d.s10hhrspnssumval, 0) + COALESCE(d.s11hhrspnssumval, 0) + " +
                    "   COALESCE(d.s12hhrspnssumval, 0) + COALESCE(d.s13hhrspnssumval, 0) + " +
                    "   COALESCE(d.s14hhrspnssumval, 0) + COALESCE(d.s15hhrspnssumval, 0) + " +
                    "   COALESCE(d.s16hhrspnssumval, 0) + COALESCE(d.s17hhrspnssumval, 0) + " +
                    "   COALESCE(d.s18hhrspnssumval, 0) + COALESCE(d.s19hhrspnssumval, 0) + " +
                    "   COALESCE(d.s20hhrspnssumval, 0) + COALESCE(d.s21hhrspnssumval, 0) + " +
                    "   COALESCE(d.s22hhrspnssumval, 0) + COALESCE(d.s23hhrspnssumval, 0)) AS sumVal, " +

                    "  GREATEST( " +
                    "   d.s0hhrspnsmaxval, d.s1hhrspnsmaxval, d.s2hhrspnsmaxval, d.s3hhrspnsmaxval, " +
                    "   d.s4hhrspnsmaxval, d.s5hhrspnsmaxval, d.s6hhrspnsmaxval, d.s7hhrspnsmaxval, " +
                    "   d.s8hhrspnsmaxval, d.s9hhrspnsmaxval, d.s10hhrspnsmaxval, d.s11hhrspnsmaxval, " +
                    "   d.s12hhrspnsmaxval, d.s13hhrspnsmaxval, d.s14hhrspnsmaxval, d.s15hhrspnsmaxval, " +
                    "   d.s16hhrspnsmaxval, d.s17hhrspnsmaxval, d.s18hhrspnsmaxval, d.s19hhrspnsmaxval, " +
                    "   d.s20hhrspnsmaxval, d.s21hhrspnsmaxval, d.s22hhrspnsmaxval, d.s23hhrspnsmaxval " +
                    "  ) AS maxVal " +

                    "FROM tseaist02 d " +
                    "WHERE d.statcymd BETWEEN :fromYmd AND :toYmd " +
                    "ORDER BY d.statcymd, d.eaibzwkdstcd, d.eaisvcname, d.psvbzwksysname"
            , nativeQuery = true)
    List<StatMonthlyLogInterface> findDailyStatsForMonth(
            @Param("fromYmd") String fromYmd,
            @Param("toYmd") String toYmd
    );


}
