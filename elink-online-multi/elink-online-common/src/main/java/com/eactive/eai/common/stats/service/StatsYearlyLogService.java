package com.eactive.eai.common.stats.service;

import com.eactive.eai.common.logger.stats.StatsMonthlyLogRepository;
import com.eactive.eai.common.logger.stats.StatsYearlyLogRepository;
import com.eactive.eai.common.logger.stats.vo.YearlyKey;
import com.eactive.eai.common.logger.stats.vo.StatYearlyLogInterface;
import com.eactive.eai.common.stats.mapper.StatsYearlyLogMapper;
import com.eactive.eai.data.entity.onl.logger.StatsYearlyLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 월별(tseaist03) -> 연별(tseaist04) 통계 집계 서비스
 * - ems StatsRollupAggregator에서 사용
 * 2025-11-28 sim
 */
@Service("statsYearlyLogService")
public class StatsYearlyLogService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter YM = DateTimeFormatter.ofPattern("yyyyMM"); // yyyyMM

    private final StatsMonthlyLogRepository statsMonthlyLogRepository;
    private final StatsYearlyLogRepository statsYearlyLogRepository;
    private final StatsYearlyLogMapper statsYearlyLogMapper;

    @Autowired
    public StatsYearlyLogService(StatsMonthlyLogRepository statsMonthlyLogRepository,
                                 StatsYearlyLogRepository statsYearlyLogRepository,
                                 StatsYearlyLogMapper statsYearlyLogMapper) {
        this.statsMonthlyLogRepository = statsMonthlyLogRepository;
        this.statsYearlyLogRepository = statsYearlyLogRepository;
        this.statsYearlyLogMapper = statsYearlyLogMapper;
    }

    /**
     * 월별 통계를 연별 피벗으로 재집계
     */
    @Transactional
    public void rebuildYearlyPivot(String fromYm, String toYm) {
        List<StatYearlyLogInterface> rows =
                statsMonthlyLogRepository.findMonthlyStatsForYear(fromYm, toYm);

        if (rows.isEmpty()) {
            return;
        }

        // Key(statcy, eaibzwkdstcd, eaisvcname, psvbzwksysname) 로 그룹핑
        Map<YearlyKey, List<StatYearlyLogInterface>> grouped =
                rows.stream().collect(Collectors.groupingBy(
                        row -> new YearlyKey(
                                row.getStatcy(),
                                row.getEaibzwkdstcd(),
                                row.getEaisvcname(),
                                row.getPsvbzwksysname()
                        ),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 그룹별 매핑 -> 엔티티 생성
        List<StatsYearlyLog> entities = new ArrayList<>(grouped.size());
        for (Map.Entry<YearlyKey, List<StatYearlyLogInterface>> e : grouped.entrySet()) {
            entities.add(statsYearlyLogMapper.toEntity(e.getKey(), e.getValue()));
        }

        // 연별 통계 삭제 후 재등록
        deleteStatsYearlyLog(fromYm, toYm);

        statsYearlyLogRepository.saveAllAndFlush(entities);
    }

    /**
     * 지난해 1월 ~ 올해 12월까지 집계
     */
    public void yearlyStatRollup() {
        LocalDate today = LocalDate.now(SEOUL);

        LocalDate prevYearStart = today.minusYears(1).withDayOfYear(1);
        LocalDate thisYearEnd = today.withMonth(12).withDayOfMonth(31);

        String fromYm = prevYearStart.format(YM);
        String toYm = thisYearEnd.format(YM);

        rebuildYearlyPivot(fromYm, toYm);
    }

    /**
     * 연별 통계(tseaist04) 삭제
     */
    private void deleteStatsYearlyLog(String fromYm, String toYm) {
        String fromCy = fromYm.substring(0,4);
        String toCy = toYm.substring(0,4);

        List<StatsYearlyLog> entityList =
                statsYearlyLogRepository.findByIdStatcyBetween(fromCy, toCy);

        if (!entityList.isEmpty()) {
            statsYearlyLogRepository.deleteAll(entityList);
        }
    }
}
