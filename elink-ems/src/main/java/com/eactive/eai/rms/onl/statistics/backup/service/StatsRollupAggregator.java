package com.eactive.eai.rms.onl.statistics.backup.service;

import com.eactive.eai.common.stats.service.StatsDailyLogService;
import com.eactive.eai.common.stats.service.StatsMonthlyLogService;
import com.eactive.eai.common.stats.service.StatsYearlyLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

/**
 * 통계 집계 어댑터
 * 일 -> 월 -> 연 집계 서비스 호출
 * 2025-11-19 sim
 * 2025-11-20 sim 월별 집계 추가
 */
@Slf4j
@Service
public class StatsRollupAggregator {

    @Autowired
    private StatsDailyLogService statsDailyLogService;

    @Autowired
    private StatsMonthlyLogService statsMonthlyLogService;

    @Autowired
    private StatsYearlyLogService statsYearlyLogService;


    /**
     * 일/월/연 통계 수집 실행
     */
    @Transactional
    public void allStatsRollup() {

        try {
            log.info("StatsRollupAggregator] Start Daily Rollup.");
            statsDailyLogService.dailyStatRollup();

            log.info("StatsRollupAggregator] Start Monthly Rollup.");
            statsMonthlyLogService.monthlyStatRollup();

            log.info("StatsRollupAggregator] Start Yearly Rollup.");
            statsYearlyLogService.yearlyStatRollup();


        } catch (Exception e) {
            throw new RuntimeException("StatsRollupAggregator] Stats Rollup Error.", e);
        }
    }
}