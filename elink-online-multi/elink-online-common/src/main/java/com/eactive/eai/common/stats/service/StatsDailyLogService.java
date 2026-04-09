package com.eactive.eai.common.stats.service;

import com.eactive.eai.common.logger.stats.StatsDailyLogRepository;
import com.eactive.eai.common.logger.stats.StatsLogRepository;
import com.eactive.eai.common.logger.stats.vo.DailyKey;
import com.eactive.eai.common.logger.stats.vo.StatDailyLogInterface;
import com.eactive.eai.common.stats.mapper.StatsDailyLogMapper;
import com.eactive.eai.data.entity.onl.logger.StatsDailyLog;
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
 * 10분 -> 일별 통계 집계 서비스
 * - ems StatsRollupAggregator에서 사용
 * 2025-11-07 sim
 * 2025-11-18 기존 삭제 후 추가로 로직 변경(기존과 동일)
 */
@Service("statsDailyLogService")
public class StatsDailyLogService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter YMD = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private StatsLogRepository statsLogRepository;
    private StatsDailyLogRepository statsDailyLogRepository;
    private StatsDailyLogMapper statsDailyLogMapper;

    @Autowired
    public StatsDailyLogService(StatsLogRepository statsLogRepository,
                                StatsDailyLogRepository statsDailyLogRepository,
                                StatsDailyLogMapper statsDailyLogMapper) {
        this.statsLogRepository = statsLogRepository;
        this.statsDailyLogRepository = statsDailyLogRepository;
        this.statsDailyLogMapper = statsDailyLogMapper;
    }

    /**
     * fromYmd ~ toYmd 기간 재집계
     */
    @Transactional
    public void rebuildDailyPivot(String fromYmd, String toYmd) {
        List<StatDailyLogInterface> rows = statsLogRepository.findByBetweenYmd(fromYmd, toYmd);
        if (rows.isEmpty()) return;

        // Key(statcymd, eaibzwkdstcd, eaisvcname, psvbzwksysname) 로 그룹핑
        Map<DailyKey, List<StatDailyLogInterface>> grouped =
                rows.stream().collect(Collectors.groupingBy(
                        row -> new DailyKey(
                                row.getStatcymd(),
                                row.getEaibzwkdstcd(),
                                row.getEaisvcname(),
                                row.getPsvbzwksysname()
                        ),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 그룹별 매핑 -> 엔티티 생성
        List<StatsDailyLog> entities = new ArrayList<>(grouped.size());
        for (Map.Entry<DailyKey, List<StatDailyLogInterface>> e : grouped.entrySet()) {
            entities.add(statsDailyLogMapper.toEntity(e.getKey(), e.getValue()));
        }

        // 통계 삭제 후 등록
        deleteStatsDailyLog(fromYmd, toYmd);

        statsDailyLogRepository.saveAllAndFlush(entities);
    }

    /**
     * 집계
     */
    public void dailyStatRollup() {
        String ymd = todayYmd();
        rebuildDailyPivot(minusDays(ymd, 1), ymd);
    }

    /**
     * 최근 N일 재집계
     */
    @Transactional
    public void rebuildRecentDays(int daysBack) {
        LocalDate today = LocalDate.now(SEOUL);
        String toYmd = today.plusDays(1).format(YMD);
        String fromYmd = today.minusDays(daysBack - 1).format(YMD);
        rebuildDailyPivot(fromYmd, toYmd);
    }

    private static String minusDays(String ymd, int days) {
        LocalDate d = LocalDate.parse(ymd, DateTimeFormatter.BASIC_ISO_DATE);
        return d.minusDays(days).format(DateTimeFormatter.BASIC_ISO_DATE);
    }

    private String todayYmd() {
        return LocalDate.now(ZoneId.of("Asia/Seoul"))
                .format(DateTimeFormatter.BASIC_ISO_DATE);
    }

    /**
     * statcymd 범위로 데이터 삭제
     */
    private void deleteStatsDailyLog(String fromYmd, String toYmd) {
        List<StatsDailyLog> entityList = statsDailyLogRepository.findByIdStatcymdBetween(fromYmd, toYmd);

        // 삭제
        if (!entityList.isEmpty()) {
            statsDailyLogRepository.deleteAll(entityList);
        }
    }
}
