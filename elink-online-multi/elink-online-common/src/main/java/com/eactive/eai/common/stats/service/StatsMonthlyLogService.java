package com.eactive.eai.common.stats.service;

import com.eactive.eai.common.logger.stats.StatsDailyLogRepository;
import com.eactive.eai.common.logger.stats.StatsMonthlyLogRepository;
import com.eactive.eai.common.logger.stats.vo.MonthlyKey;
import com.eactive.eai.common.logger.stats.vo.StatMonthlyLogInterface;
import com.eactive.eai.common.stats.mapper.StatsMonthlyLogMapper;
import com.eactive.eai.data.entity.onl.logger.StatsMonthlyLog;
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
 * 일별(tseaist02) -> 월별(tseaist03) 통계 집계 서비스
 * - ems StatsRollupAggregator에서 사용
 * 2025-11-20 sim
 */
@Service("statsMonthlyLogService")
public class StatsMonthlyLogService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter YMD = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private StatsDailyLogRepository statsDailyLogRepository;
    private StatsMonthlyLogRepository statsMonthlyLogRepository;
    private StatsMonthlyLogMapper statsMonthlyLogMapper;

    @Autowired
    public StatsMonthlyLogService(StatsDailyLogRepository statsDailyLogRepository,
                                  StatsMonthlyLogRepository statsMonthlyLogRepository,
                                  StatsMonthlyLogMapper statsMonthlyLogMapper) {
        this.statsDailyLogRepository = statsDailyLogRepository;
        this.statsMonthlyLogRepository = statsMonthlyLogRepository;
        this.statsMonthlyLogMapper = statsMonthlyLogMapper;
    }
    /**
     * fromYmd ~ toYmd 기간에 속한 일별 통계를 월별 피벗으로 재집계
     */
    @Transactional(readOnly = false)
    public void rebuildMonthlyPivot(String fromYmd, String toYmd) {
        List<StatMonthlyLogInterface> rows =
                statsDailyLogRepository.findDailyStatsForMonth(fromYmd, toYmd);

        if (rows.isEmpty()) return;

        // Key(statcymd, eaibzwkdstcd, eaisvcname, psvbzwksysname) 로 그룹핑
        Map<MonthlyKey, List<StatMonthlyLogInterface>> grouped =
                rows.stream().collect(Collectors.groupingBy(
                        row -> new MonthlyKey(
                                row.getStatcym(),
                                row.getEaibzwkdstcd(),
                                row.getEaisvcname(),
                                row.getPsvbzwksysname()
                        ),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 그룹별 매핑 -> 엔티티 생성
        List<StatsMonthlyLog> entities = new ArrayList<>(grouped.size());
        for (Map.Entry<MonthlyKey, List<StatMonthlyLogInterface>> e : grouped.entrySet()) {
            entities.add(statsMonthlyLogMapper.toEntity(e.getKey(), e.getValue()));
        }

        // 월별 통계 삭제 후 재등록
        deleteStatsMonthlyLog(fromYmd, toYmd);

        statsMonthlyLogRepository.saveAllAndFlush(entities);
    }

    /**
     * 지난달~이번달 집계
     */
    public void monthlyStatRollup() {
        LocalDate today = LocalDate.now(SEOUL);

        LocalDate prevMonthStart = today.minusMonths(1).withDayOfMonth(1);
        LocalDate thisMonthEnd = today.withDayOfMonth(today.lengthOfMonth());

        String fromYmd = prevMonthStart.format(YMD); // 지난달 1일
        String toYmd = thisMonthEnd.format(YMD);   // 이번달 말일

        rebuildMonthlyPivot(fromYmd, toYmd);
    }

    /**
     * 월별 통계(tseaist03) 삭제
     */
    private void deleteStatsMonthlyLog(String fromYmd, String toYmd) {
        String fromYm = fromYmd.substring(0, 6);
        String toYm = toYmd.substring(0, 6);

        List<StatsMonthlyLog> entityList =
                statsMonthlyLogRepository.findByIdStatcymBetween(fromYm, toYm);

        if (!entityList.isEmpty()) {
            statsMonthlyLogRepository.deleteAll(entityList);
        }
    }
}
