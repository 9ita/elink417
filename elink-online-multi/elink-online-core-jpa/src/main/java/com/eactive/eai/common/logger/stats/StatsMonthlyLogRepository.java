package com.eactive.eai.common.logger.stats;

import com.eactive.eai.common.logger.stats.vo.StatYearlyLogInterface;
import com.eactive.eai.data.entity.onl.logger.StatsMonthlyLog;
import com.eactive.eai.data.entity.onl.logger.StatsMonthlyLogId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 월별 통계 테이블(tseaist03) repository
 * 2025-11-20
 */
public interface StatsMonthlyLogRepository extends BaseRepository<StatsMonthlyLog, StatsMonthlyLogId> {

    /*
     * 기존 데이터 삭제를 위한 조회
     * 2025-11-17
     */
    List<StatsMonthlyLog> findByIdStatcymBetween(String fromYm, String toYm);

    /**
     * 월별 → 연별 집계를 위한 중간 데이터 조회
     * - 호환: PostgreSQL / MySQL / MariaDB / Oracle / H2
     */
    @Query(value =
            "SELECT " +
                    "  SUBSTR(m.statcym, 1, 4) AS statcy, " +
                    "  SUBSTR(m.statcym, 5, 2) AS mm, " +
                    "  m.eaibzwkdstcd           AS eaibzwkdstcd, " +
                    "  m.eaisvcname             AS eaisvcname, " +
                    "  m.psvbzwksysname         AS psvbzwksysname, " +

                    // cnt: 한 달(1~31일) 송신 건수 합계
                    "  (COALESCE(m.s1ddtrsmtnoitm, 0)  + COALESCE(m.s2ddtrsmtnoitm, 0)  + " +
                    "   COALESCE(m.s3ddtrsmtnoitm, 0)  + COALESCE(m.s4ddtrsmtnoitm, 0)  + " +
                    "   COALESCE(m.s5ddtrsmtnoitm, 0)  + COALESCE(m.s6ddtrsmtnoitm, 0)  + " +
                    "   COALESCE(m.s7ddtrsmtnoitm, 0)  + COALESCE(m.s8ddtrsmtnoitm, 0)  + " +
                    "   COALESCE(m.s9ddtrsmtnoitm, 0)  + COALESCE(m.s10ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s11ddtrsmtnoitm, 0) + COALESCE(m.s12ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s13ddtrsmtnoitm, 0) + COALESCE(m.s14ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s15ddtrsmtnoitm, 0) + COALESCE(m.s16ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s17ddtrsmtnoitm, 0) + COALESCE(m.s18ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s19ddtrsmtnoitm, 0) + COALESCE(m.s20ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s21ddtrsmtnoitm, 0) + COALESCE(m.s22ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s23ddtrsmtnoitm, 0) + COALESCE(m.s24ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s25ddtrsmtnoitm, 0) + COALESCE(m.s26ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s27ddtrsmtnoitm, 0) + COALESCE(m.s28ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s29ddtrsmtnoitm, 0) + COALESCE(m.s30ddtrsmtnoitm, 0) + " +
                    "   COALESCE(m.s31ddtrsmtnoitm, 0)) AS cnt, " +

                    // err: 한 달(1~31일) 오류 건수 합계
                    "  (COALESCE(m.s1dderrnoitm, 0)  + COALESCE(m.s2dderrnoitm, 0)  + " +
                    "   COALESCE(m.s3dderrnoitm, 0)  + COALESCE(m.s4dderrnoitm, 0)  + " +
                    "   COALESCE(m.s5dderrnoitm, 0)  + COALESCE(m.s6dderrnoitm, 0)  + " +
                    "   COALESCE(m.s7dderrnoitm, 0)  + COALESCE(m.s8dderrnoitm, 0)  + " +
                    "   COALESCE(m.s9dderrnoitm, 0)  + COALESCE(m.s10dderrnoitm, 0) + " +
                    "   COALESCE(m.s11dderrnoitm, 0) + COALESCE(m.s12dderrnoitm, 0) + " +
                    "   COALESCE(m.s13dderrnoitm, 0) + COALESCE(m.s14dderrnoitm, 0) + " +
                    "   COALESCE(m.s15dderrnoitm, 0) + COALESCE(m.s16dderrnoitm, 0) + " +
                    "   COALESCE(m.s17dderrnoitm, 0) + COALESCE(m.s18dderrnoitm, 0) + " +
                    "   COALESCE(m.s19dderrnoitm, 0) + COALESCE(m.s20dderrnoitm, 0) + " +
                    "   COALESCE(m.s21dderrnoitm, 0) + COALESCE(m.s22dderrnoitm, 0) + " +
                    "   COALESCE(m.s23dderrnoitm, 0) + COALESCE(m.s24dderrnoitm, 0) + " +
                    "   COALESCE(m.s25dderrnoitm, 0) + COALESCE(m.s26dderrnoitm, 0) + " +
                    "   COALESCE(m.s27dderrnoitm, 0) + COALESCE(m.s28dderrnoitm, 0) + " +
                    "   COALESCE(m.s29dderrnoitm, 0) + COALESCE(m.s30dderrnoitm, 0) + " +
                    "   COALESCE(m.s31dderrnoitm, 0)) AS err, " +

                    // sumVal: 한 달(1~31일) 응답시간 합계
                    "  (COALESCE(m.s1ddrspnssumval, 0)  + COALESCE(m.s2ddrspnssumval, 0)  + " +
                    "   COALESCE(m.s3ddrspnssumval, 0)  + COALESCE(m.s4ddrspnssumval, 0)  + " +
                    "   COALESCE(m.s5ddrspnssumval, 0)  + COALESCE(m.s6ddrspnssumval, 0)  + " +
                    "   COALESCE(m.s7ddrspnssumval, 0)  + COALESCE(m.s8ddrspnssumval, 0)  + " +
                    "   COALESCE(m.s9ddrspnssumval, 0)  + COALESCE(m.s10ddrspnssumval, 0) + " +
                    "   COALESCE(m.s11ddrspnssumval, 0) + COALESCE(m.s12ddrspnssumval, 0) + " +
                    "   COALESCE(m.s13ddrspnssumval, 0) + COALESCE(m.s14ddrspnssumval, 0) + " +
                    "   COALESCE(m.s15ddrspnssumval, 0) + COALESCE(m.s16ddrspnssumval, 0) + " +
                    "   COALESCE(m.s17ddrspnssumval, 0) + COALESCE(m.s18ddrspnssumval, 0) + " +
                    "   COALESCE(m.s19ddrspnssumval, 0) + COALESCE(m.s20ddrspnssumval, 0) + " +
                    "   COALESCE(m.s21ddrspnssumval, 0) + COALESCE(m.s22ddrspnssumval, 0) + " +
                    "   COALESCE(m.s23ddrspnssumval, 0) + COALESCE(m.s24ddrspnssumval, 0) + " +
                    "   COALESCE(m.s25ddrspnssumval, 0) + COALESCE(m.s26ddrspnssumval, 0) + " +
                    "   COALESCE(m.s27ddrspnssumval, 0) + COALESCE(m.s28ddrspnssumval, 0) + " +
                    "   COALESCE(m.s29ddrspnssumval, 0) + COALESCE(m.s30ddrspnssumval, 0) + " +
                    "   COALESCE(m.s31ddrspnssumval, 0)) AS sumVal " +

                    "FROM tseaist03 m " +
                    "WHERE m.statcym BETWEEN :fromYm AND :toYm " +
                    "ORDER BY statcy, mm, m.eaibzwkdstcd, m.eaisvcname, m.psvbzwksysname"
            , nativeQuery = true)
    List<StatYearlyLogInterface> findMonthlyStatsForYear(
            @Param("fromYm") String fromYm,
            @Param("toYm")   String toYm
    );
}

