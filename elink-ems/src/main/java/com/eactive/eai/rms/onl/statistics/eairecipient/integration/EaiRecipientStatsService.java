package com.eactive.eai.rms.onl.statistics.eairecipient.integration;

import com.eactive.eai.data.entity.onl.message.QEAIMessageEntity;
import com.eactive.eai.rms.data.entity.onl.statistics.QStats;
import com.eactive.eai.rms.data.entity.onl.statistics.QStatsDaily;
import com.eactive.eai.rms.data.entity.onl.statistics.QStatsMonthly;
import com.eactive.eai.rms.data.entity.onl.statistics.QStatsYearly;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("eaiRecipientStatsService")
public class EaiRecipientStatsService {

    @Autowired
    private EntityManager entityManager;

    /**
     * 실시간 통계 조회
     */
    public Map<String, Object> findRealtimeStats(Map<String, Object> param) {

        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        String searchStartDateTime = (String) param.get("searchStartDateTime");
        String searchEndDateTime = (String) param.get("searchEndDateTime");
        String searchPsvbzwksysname = (String) param.get("searchPsvbzwksysname");

        // 시작 날짜시분 파싱
        String startDate = searchStartDateTime.substring(0, 8);
        String startHhStr = searchStartDateTime.substring(8, 10);
        String startMmStr = searchStartDateTime.substring(10, 12);
        int startHh = Integer.parseInt(startHhStr);
        int startMm = Integer.parseInt(startMmStr);
        int startTotalMin = startHh * 60 + startMm;

        // 종료 날짜시분 파싱
        String endDate = searchEndDateTime.substring(0, 8);
        String endHhStr = searchEndDateTime.substring(8, 10);
        String endMmStr = searchEndDateTime.substring(10, 12);
        int endHh = Integer.parseInt(endHhStr);
        int endMm = Integer.parseInt(endMmStr);
        int endTotalMin = endHh * 60 + endMm;

        QStats qStats = QStats.stats;
        QEAIMessageEntity qEaiMessage = QEAIMessageEntity.eAIMessageEntity;

        NumberExpression<Integer> hhNum =
                Expressions.numberTemplate(
                        Integer.class,
                        "cast({0} as integer)",
                        qStats.id.hh
                );

        NumberExpression<Integer> mmNum =
                Expressions.numberTemplate(
                        Integer.class,
                        "cast({0} as integer)",
                        qStats.id.mm
                );

        // HH*60 + MM
        NumberExpression<Integer> totalMin =
                hhNum.multiply(60).add(mmNum);

        // 시간 범위 조건
        BooleanExpression timeCondition;

        if (startDate.equals(endDate)) {
            // 같은 날: startTime ~ endTime
            timeCondition = qStats.id.statcymd.eq(startDate)
                    .and(totalMin.between(startTotalMin, endTotalMin));
        } else {
            // 다른 날: 복합 조건
            BooleanExpression startDayCondition =
                    qStats.id.statcymd.eq(startDate)
                            .and(totalMin.goe(startTotalMin));

            BooleanExpression middleDayCondition =
                    qStats.id.statcymd.gt(startDate)
                            .and(qStats.id.statcymd.lt(endDate));

            BooleanExpression endDayCondition =
                    qStats.id.statcymd.eq(endDate)
                            .and(totalMin.loe(endTotalMin));

            timeCondition = startDayCondition
                    .or(middleDayCondition)
                    .or(endDayCondition);
        }

        BooleanExpression psvbzwknameCondition = buildFilterCondition(
                qStats.id.psvbzwksysname,
                searchPsvbzwksysname
        );

        List<Tuple> tuples = queryFactory
                .select(
                        qStats.id.psvbzwksysname,
                        qStats.id.statcymd,
                        qStats.id.hh,
                        qStats.id.mm,
                        qStats.smtrsmtnoitm.sumLong(),
                        qStats.smerrnoitm.sumLong(),
                        qStats.smspnsavgval.sumBigDecimal()
                )
                .from(qStats)
                .leftJoin(qStats.eaiMessage, qEaiMessage)
                .where(timeCondition, psvbzwknameCondition)
                .groupBy(
                        qStats.id.psvbzwksysname,
                        qStats.id.statcymd,
                        qStats.id.hh,
                        qStats.id.mm
                )
                .orderBy(qStats.id.psvbzwksysname.asc())
                .fetch();

        // totalSum 초기화
        List<String> slots = generateDateTimeSlots(searchStartDateTime, searchEndDateTime);

        // totalSum 초기화 (응답 키는 HHMM만 사용)
        Map<String, Object> totalSumMap = new HashMap<>();
        for (String slotDt : slots) {
            String hhmm = slotDt.substring(8, 12);
            totalSumMap.put("TRSMTNOITM_" + hhmm + "_SUM", 0L);
            totalSumMap.put("ERRNOITM_" + hhmm + "_SUM", 0L);
            totalSumMap.put("SPNSAVGVAL_" + hhmm + "_SUM", 0.0);
        }

        Map<String, List<Tuple>> groupedByPsvbzwksys = groupByPsvbzwksysname(tuples, qStats.id.psvbzwksysname);

        List<Map<String, Object>> rows = new ArrayList<>();

        for (Map.Entry<String, List<Tuple>> entry : groupedByPsvbzwksys.entrySet()) {
            String psvbzwksys = entry.getKey();
            List<Tuple> list = entry.getValue();

            Map<String, Tuple> byDtHm = new HashMap<>();
            for (Tuple t : list) {
                String d = t.get(qStats.id.statcymd);

                String hh = t.get(qStats.id.hh);
                String mm = t.get(qStats.id.mm);

                hh = String.format("%02d", Integer.parseInt(hh));
                mm = String.format("%02d", Integer.parseInt(mm));

                byDtHm.put(d + hh + mm, t); // "yyyyMMddHHmm"
            }

            Map<String, Object> row = new HashMap<>();
            row.put("PSVBZWKSYSNAME", psvbzwksys);

            for (String slotDt : slots) {
                String hhmm = slotDt.substring(8, 12);

                long trs = 0L;
                long err = 0L;
                double avg = 0.0;

                Tuple t = byDtHm.get(slotDt);
                if (t != null) {
                    Long trsL = t.get(qStats.smtrsmtnoitm.sumLong());
                    Long errL = t.get(qStats.smerrnoitm.sumLong());
                    BigDecimal avgBd = t.get(qStats.smspnsavgval.sumBigDecimal());

                    trs = trsL != null ? trsL : 0L;
                    err = errL != null ? errL : 0L;
                    avg = avgBd != null ? avgBd.doubleValue() : 0.0;
                }

                row.put("TRSMTNOITM_" + hhmm, trs);
                row.put("ERRNOITM_" + hhmm, err);
                row.put("SPNSAVGVAL_" + hhmm, avg);

                totalSumMap.put("TRSMTNOITM_" + hhmm + "_SUM",
                        (Long) totalSumMap.get("TRSMTNOITM_" + hhmm + "_SUM") + trs);
                totalSumMap.put("ERRNOITM_" + hhmm + "_SUM",
                        (Long) totalSumMap.get("ERRNOITM_" + hhmm + "_SUM") + err);
                totalSumMap.put("SPNSAVGVAL_" + hhmm + "_SUM",
                        (Double) totalSumMap.get("SPNSAVGVAL_" + hhmm + "_SUM") + avg);
            }

            rows.add(row);
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("totalSum", totalSumMap);
        responseMap.put("totalCount", rows.size());
        responseMap.put("rows", rows);
        responseMap.put("type", "R");

        return responseMap;
    }

    private List<String> generateDateTimeSlots(String startDt, String endDt) {
        java.time.format.DateTimeFormatter f =
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmm");

        java.time.LocalDateTime start = java.time.LocalDateTime.parse(startDt, f);
        java.time.LocalDateTime end = java.time.LocalDateTime.parse(endDt, f);

        List<String> slots = new ArrayList<>();
        for (java.time.LocalDateTime cur = start;
             !cur.isAfter(end);
             cur = cur.plusMinutes(10)) {
            slots.add(cur.format(f)); // "yyyyMMddHHmm"
        }
        return slots;
    }


    /**
     * 일별 통계 조회
     */
    public Map<String, Object> findDailyStats(Map<String, Object> param) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        String searchStart = (String) param.get("searchStart");
        String searchEnd = (String) param.get("searchEnd");
        String searchPsvbzwksysname = (String) param.get("searchPsvbzwksysname");

        QStatsDaily qStatsDaily = QStatsDaily.statsDaily;
        QEAIMessageEntity qeaiMessageEntity = QEAIMessageEntity.eAIMessageEntity;

        // 수신자명 필터 조건
        BooleanExpression psvbzwknameCondition = buildFilterCondition(
                qStatsDaily.id.psvbzwksysname,
                searchPsvbzwksysname
        );

        List<Tuple> tuples =
                queryFactory
                        .select(
                                qStatsDaily.id.psvbzwksysname,
                                qStatsDaily.s0hhtrsmtnoitm, qStatsDaily.s0hherrnoitm, qStatsDaily.s0hhrspnsavgval,
                                qStatsDaily.s1hhtrsmtnoitm, qStatsDaily.s1hherrnoitm, qStatsDaily.s1hhrspnsavgval,
                                qStatsDaily.s2hhtrsmtnoitm, qStatsDaily.s2hherrnoitm, qStatsDaily.s2hhrspnsavgval,
                                qStatsDaily.s3hhtrsmtnoitm, qStatsDaily.s3hherrnoitm, qStatsDaily.s3hhrspnsavgval,
                                qStatsDaily.s4hhtrsmtnoitm, qStatsDaily.s4hherrnoitm, qStatsDaily.s4hhrspnsavgval,
                                qStatsDaily.s5hhtrsmtnoitm, qStatsDaily.s5hherrnoitm, qStatsDaily.s5hhrspnsavgval,
                                qStatsDaily.s6hhtrsmtnoitm, qStatsDaily.s6hherrnoitm, qStatsDaily.s6hhrspnsavgval,
                                qStatsDaily.s7hhtrsmtnoitm, qStatsDaily.s7hherrnoitm, qStatsDaily.s7hhrspnsavgval,
                                qStatsDaily.s8hhtrsmtnoitm, qStatsDaily.s8hherrnoitm, qStatsDaily.s8hhrspnsavgval,
                                qStatsDaily.s9hhtrsmtnoitm, qStatsDaily.s9hherrnoitm, qStatsDaily.s9hhrspnsavgval,
                                qStatsDaily.s10hhtrsmtnoitm, qStatsDaily.s10hherrnoitm, qStatsDaily.s10hhrspnsavgval,
                                qStatsDaily.s11hhtrsmtnoitm, qStatsDaily.s11hherrnoitm, qStatsDaily.s11hhrspnsavgval,
                                qStatsDaily.s12hhtrsmtnoitm, qStatsDaily.s12hherrnoitm, qStatsDaily.s12hhrspnsavgval,
                                qStatsDaily.s13hhtrsmtnoitm, qStatsDaily.s13hherrnoitm, qStatsDaily.s13hhrspnsavgval,
                                qStatsDaily.s14hhtrsmtnoitm, qStatsDaily.s14hherrnoitm, qStatsDaily.s14hhrspnsavgval,
                                qStatsDaily.s15hhtrsmtnoitm, qStatsDaily.s15hherrnoitm, qStatsDaily.s15hhrspnsavgval,
                                qStatsDaily.s16hhtrsmtnoitm, qStatsDaily.s16hherrnoitm, qStatsDaily.s16hhrspnsavgval,
                                qStatsDaily.s17hhtrsmtnoitm, qStatsDaily.s17hherrnoitm, qStatsDaily.s17hhrspnsavgval,
                                qStatsDaily.s18hhtrsmtnoitm, qStatsDaily.s18hherrnoitm, qStatsDaily.s18hhrspnsavgval,
                                qStatsDaily.s19hhtrsmtnoitm, qStatsDaily.s19hherrnoitm, qStatsDaily.s19hhrspnsavgval,
                                qStatsDaily.s20hhtrsmtnoitm, qStatsDaily.s20hherrnoitm, qStatsDaily.s20hhrspnsavgval,
                                qStatsDaily.s21hhtrsmtnoitm, qStatsDaily.s21hherrnoitm, qStatsDaily.s21hhrspnsavgval,
                                qStatsDaily.s22hhtrsmtnoitm, qStatsDaily.s22hherrnoitm, qStatsDaily.s22hhrspnsavgval,
                                qStatsDaily.s23hhtrsmtnoitm, qStatsDaily.s23hherrnoitm, qStatsDaily.s23hhrspnsavgval
                        )
                        .from(qStatsDaily)
                        .leftJoin(qStatsDaily.eaiMessage, qeaiMessageEntity)
                        .where(
                                qStatsDaily.id.statcymd.between(searchStart, searchEnd),
                                psvbzwknameCondition
                        )
                        .orderBy(qStatsDaily.id.psvbzwksysname.asc())
                        .fetch();

        Map<String, Tuple> groupedByPsvbzwksys = groupByPsvbzwksysnameDaily(tuples, qStatsDaily.id.psvbzwksysname);

        Map<String, Object> totalSumMap = new HashMap<>();

        for (int h = 0; h < 24; h++) {
            totalSumMap.put("HHTRSMTNOITM" + h + "_SUM", BigDecimal.ZERO);
            totalSumMap.put("HHERRNOITM" + h + "_SUM", BigDecimal.ZERO);
            totalSumMap.put("HHRSPNSAVGVAL" + h + "_SUM", BigDecimal.ZERO);
        }

        List<Map<String, Object>> rows = new ArrayList<>();

        for (Tuple t : groupedByPsvbzwksys.values()) {
            Map<String, Object> map = new HashMap<>();

            map.put("PSVBZWKSYSNAME", t.get(qStatsDaily.id.psvbzwksysname));

            for (int h = 0; h < 24; h++) {
                int baseIndex = 1 + (h * 3);  // 0번째는 eaibzwkdstcd, 1부터 시작

                BigDecimal trsmtValue = t.get(baseIndex, BigDecimal.class);
                BigDecimal errValue = t.get(baseIndex + 1, BigDecimal.class);
                BigDecimal avgValue = t.get(baseIndex + 2, BigDecimal.class);

                map.put("HHTRSMTNOITM" + h, trsmtValue);
                map.put("HHERRNOITM" + h, errValue);
                map.put("HHRSPNSAVGVAL" + h, avgValue);
            }

            // totalSum 누적 - 각 업무 row마다 1번씩만 더함
            for (int h = 0; h < 24; h++) {
                int baseIndex = 1 + (h * 3);

                BigDecimal trsmtValue = t.get(baseIndex, BigDecimal.class);
                BigDecimal errValue = t.get(baseIndex + 1, BigDecimal.class);
                BigDecimal avgValue = t.get(baseIndex + 2, BigDecimal.class);

                BigDecimal currentTrsmt = (BigDecimal) totalSumMap.get("HHTRSMTNOITM" + h + "_SUM");
                BigDecimal currentErr = (BigDecimal) totalSumMap.get("HHERRNOITM" + h + "_SUM");
                BigDecimal currentAvg = (BigDecimal) totalSumMap.get("HHRSPNSAVGVAL" + h + "_SUM");

                totalSumMap.put("HHTRSMTNOITM" + h + "_SUM",
                        currentTrsmt.add(trsmtValue != null ? trsmtValue : BigDecimal.ZERO));
                totalSumMap.put("HHERRNOITM" + h + "_SUM",
                        currentErr.add(errValue != null ? errValue : BigDecimal.ZERO));
                totalSumMap.put("HHRSPNSAVGVAL" + h + "_SUM",
                        currentAvg.add(avgValue != null ? avgValue : BigDecimal.ZERO));
            }

            rows.add(map);
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("totalSum", totalSumMap);
        resultMap.put("totalCount", rows.size());
        resultMap.put("rows", rows);
        resultMap.put("type", "D");

        return resultMap;
    }

    /**
     * 월별 통계 조회
     */
    public Map<String, Object> findByMonthlyStats(Map<String, Object> paramMap) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        String searchStart = (String) paramMap.get("searchStart");
        String searchEnd = (String) paramMap.get("searchEnd");
        String searchPsvbzwksysname = (String) paramMap.get("searchPsvbzwksysname");

        QStatsMonthly qStatsMonthly = QStatsMonthly.statsMonthly;
        QEAIMessageEntity qEaiMessage = QEAIMessageEntity.eAIMessageEntity;

        // 수신자명 필터 조건
        BooleanExpression psvbzwknameCondition = buildFilterCondition(
                qStatsMonthly.id.psvbzwksysname,
                searchPsvbzwksysname
        );

        List<Tuple> tuples = queryFactory
                .select(
                        qStatsMonthly.id.psvbzwksysname,
                        qStatsMonthly.s1ddtrsmtnoitm, qStatsMonthly.s1dderrnoitm, qStatsMonthly.s1ddrspnsavgval,
                        qStatsMonthly.s2ddtrsmtnoitm, qStatsMonthly.s2dderrnoitm, qStatsMonthly.s2ddrspnsavgval,
                        qStatsMonthly.s3ddtrsmtnoitm, qStatsMonthly.s3dderrnoitm, qStatsMonthly.s3ddrspnsavgval,
                        qStatsMonthly.s4ddtrsmtnoitm, qStatsMonthly.s4dderrnoitm, qStatsMonthly.s4ddrspnsavgval,
                        qStatsMonthly.s5ddtrsmtnoitm, qStatsMonthly.s5dderrnoitm, qStatsMonthly.s5ddrspnsavgval,
                        qStatsMonthly.s6ddtrsmtnoitm, qStatsMonthly.s6dderrnoitm, qStatsMonthly.s6ddrspnsavgval,
                        qStatsMonthly.s7ddtrsmtnoitm, qStatsMonthly.s7dderrnoitm, qStatsMonthly.s7ddrspnsavgval,
                        qStatsMonthly.s8ddtrsmtnoitm, qStatsMonthly.s8dderrnoitm, qStatsMonthly.s8ddrspnsavgval,
                        qStatsMonthly.s9ddtrsmtnoitm, qStatsMonthly.s9dderrnoitm, qStatsMonthly.s9ddrspnsavgval,
                        qStatsMonthly.s10ddtrsmtnoitm, qStatsMonthly.s10dderrnoitm, qStatsMonthly.s10ddrspnsavgval,
                        qStatsMonthly.s11ddtrsmtnoitm, qStatsMonthly.s11dderrnoitm, qStatsMonthly.s11ddrspnsavgval,
                        qStatsMonthly.s12ddtrsmtnoitm, qStatsMonthly.s12dderrnoitm, qStatsMonthly.s12ddrspnsavgval,
                        qStatsMonthly.s13ddtrsmtnoitm, qStatsMonthly.s13dderrnoitm, qStatsMonthly.s13ddrspnsavgval,
                        qStatsMonthly.s14ddtrsmtnoitm, qStatsMonthly.s14dderrnoitm, qStatsMonthly.s14ddrspnsavgval,
                        qStatsMonthly.s15ddtrsmtnoitm, qStatsMonthly.s15dderrnoitm, qStatsMonthly.s15ddrspnsavgval,
                        qStatsMonthly.s16ddtrsmtnoitm, qStatsMonthly.s16dderrnoitm, qStatsMonthly.s16ddrspnsavgval,
                        qStatsMonthly.s17ddtrsmtnoitm, qStatsMonthly.s17dderrnoitm, qStatsMonthly.s17ddrspnsavgval,
                        qStatsMonthly.s18ddtrsmtnoitm, qStatsMonthly.s18dderrnoitm, qStatsMonthly.s18ddrspnsavgval,
                        qStatsMonthly.s19ddtrsmtnoitm, qStatsMonthly.s19dderrnoitm, qStatsMonthly.s19ddrspnsavgval,
                        qStatsMonthly.s20ddtrsmtnoitm, qStatsMonthly.s20dderrnoitm, qStatsMonthly.s20ddrspnsavgval,
                        qStatsMonthly.s21ddtrsmtnoitm, qStatsMonthly.s21dderrnoitm, qStatsMonthly.s21ddrspnsavgval,
                        qStatsMonthly.s22ddtrsmtnoitm, qStatsMonthly.s22dderrnoitm, qStatsMonthly.s22ddrspnsavgval,
                        qStatsMonthly.s23ddtrsmtnoitm, qStatsMonthly.s23dderrnoitm, qStatsMonthly.s23ddrspnsavgval,
                        qStatsMonthly.s24ddtrsmtnoitm, qStatsMonthly.s24dderrnoitm, qStatsMonthly.s24ddrspnsavgval,
                        qStatsMonthly.s25ddtrsmtnoitm, qStatsMonthly.s25dderrnoitm, qStatsMonthly.s25ddrspnsavgval,
                        qStatsMonthly.s26ddtrsmtnoitm, qStatsMonthly.s26dderrnoitm, qStatsMonthly.s26ddrspnsavgval,
                        qStatsMonthly.s27ddtrsmtnoitm, qStatsMonthly.s27dderrnoitm, qStatsMonthly.s27ddrspnsavgval,
                        qStatsMonthly.s28ddtrsmtnoitm, qStatsMonthly.s28dderrnoitm, qStatsMonthly.s28ddrspnsavgval,
                        qStatsMonthly.s29ddtrsmtnoitm, qStatsMonthly.s29dderrnoitm, qStatsMonthly.s29ddrspnsavgval,
                        qStatsMonthly.s30ddtrsmtnoitm, qStatsMonthly.s30dderrnoitm, qStatsMonthly.s30ddrspnsavgval,
                        qStatsMonthly.s31ddtrsmtnoitm, qStatsMonthly.s31dderrnoitm, qStatsMonthly.s31ddrspnsavgval
                )
                .from(qStatsMonthly)
                .leftJoin(qStatsMonthly.eaiMessage, qEaiMessage)
                .where(
                        qStatsMonthly.id.statcym.between(searchStart, searchEnd),
                        psvbzwknameCondition
                )
                .orderBy(qStatsMonthly.id.psvbzwksysname.asc())
                .fetch();

        Map<String, List<Tuple>> groupedByPsvbzwksys = groupByPsvbzwksysname(tuples, qStatsMonthly.id.psvbzwksysname);

        List<Map<String, Object>> results = new ArrayList<>();
        Map<String, Object> totalSumMap = new HashMap<>();

        // totalSum 초기화
        for (int day = 1; day <= 31; day++) {
            totalSumMap.put("MNTRSMTNOITM" + day + "_SUM", 0L);
            totalSumMap.put("MNERRNOITM" + day + "_SUM", 0L);
            totalSumMap.put("MNRSPNSAVGVAL" + day + "_SUM", 0.0);
        }

        // Tuple 결과 처리
        for (Map.Entry<String, List<Tuple>> entry : groupedByPsvbzwksys.entrySet()) {
            String psvbzwksys = entry.getKey();
            List<Tuple> tupleList = entry.getValue();

            Map<String, Object> result = new HashMap<>();
            result.put("PSVBZWKSYSNAME", psvbzwksys);

            // 모든 튜플에서 일별 데이터를 합산
            long[] dayTrsTotal = new long[31];
            long[] dayErrTotal = new long[31];
            double[] dayAvgTotal = new double[31];

            for (Tuple t : tupleList) {
                for (int day = 1; day <= 31; day++) {
                    int baseIndex = 1 + (day - 1) * 3;

                    BigDecimal transmit = t.get(baseIndex, BigDecimal.class);
                    BigDecimal error = t.get(baseIndex + 1, BigDecimal.class);
                    BigDecimal avg = t.get(baseIndex + 2, BigDecimal.class);

                    dayTrsTotal[day - 1] += transmit != null ? transmit.longValue() : 0L;
                    dayErrTotal[day - 1] += error != null ? error.longValue() : 0L;
                    dayAvgTotal[day - 1] += avg != null ? avg.doubleValue() : 0.0;
                }
            }

            // Map에 저장 및 totalSum 누적
            for (int day = 1; day <= 31; day++) {
                result.put("MNTRSMTNOITM" + day, dayTrsTotal[day - 1]);
                result.put("MNERRNOITM" + day, dayErrTotal[day - 1]);
                result.put("MNRSPNSAVGVAL" + day, dayAvgTotal[day - 1]);

                // totalSum 누적
                long totalTransmit = (Long) totalSumMap.get("MNTRSMTNOITM" + day + "_SUM");
                long totalError = (Long) totalSumMap.get("MNERRNOITM" + day + "_SUM");
                double totalAvg = (Double) totalSumMap.get("MNRSPNSAVGVAL" + day + "_SUM");

                totalSumMap.put("MNTRSMTNOITM" + day + "_SUM", totalTransmit + dayTrsTotal[day - 1]);
                totalSumMap.put("MNERRNOITM" + day + "_SUM", totalError + dayErrTotal[day - 1]);
                totalSumMap.put("MNRSPNSAVGVAL" + day + "_SUM", totalAvg + dayAvgTotal[day - 1]);
            }

            results.add(result);
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("totalSum", totalSumMap);
        responseMap.put("totalCount", results.size());
        responseMap.put("rows", results);
        responseMap.put("type", "M");

        return responseMap;
    }

    /**
     * 연별 통계 조회
     */
    public Map<String, Object> findYearlyStats(Map<String, Object> param) {

        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        String searchStart = (String) param.get("searchStart"); // YYYY
        String searchEnd = (String) param.get("searchEnd");   // YYYY
        String searchPsvbzwksysname = (String) param.get("searchPsvbzwksysname");

        QStatsYearly qStatsYearly = QStatsYearly.statsYearly;
        QEAIMessageEntity qEaiMessage = QEAIMessageEntity.eAIMessageEntity;

        BooleanExpression psvbzwknameCondition = buildFilterCondition(
                qStatsYearly.id.psvbzwksysname,
                searchPsvbzwksysname
        );

        List<Tuple> tuples = queryFactory
                .select(
                        qStatsYearly.id.psvbzwksysname,
                        qStatsYearly.s1mntrsmtnoitm, qStatsYearly.s1mnerrnoitm, qStatsYearly.s1mnrspnsavgval,
                        qStatsYearly.s2mntrsmtnoitm, qStatsYearly.s2mnerrnoitm, qStatsYearly.s2mnrspnsavgval,
                        qStatsYearly.s3mntrsmtnoitm, qStatsYearly.s3mnerrnoitm, qStatsYearly.s3mnrspnsavgval,
                        qStatsYearly.s4mntrsmtnoitm, qStatsYearly.s4mnerrnoitm, qStatsYearly.s4mnrspnsavgval,
                        qStatsYearly.s5mntrsmtnoitm, qStatsYearly.s5mnerrnoitm, qStatsYearly.s5mnrspnsavgval,
                        qStatsYearly.s6mntrsmtnoitm, qStatsYearly.s6mnerrnoitm, qStatsYearly.s6mnrspnsavgval,
                        qStatsYearly.s7mntrsmtnoitm, qStatsYearly.s7mnerrnoitm, qStatsYearly.s7mnrspnsavgval,
                        qStatsYearly.s8mntrsmtnoitm, qStatsYearly.s8mnerrnoitm, qStatsYearly.s8mnrspnsavgval,
                        qStatsYearly.s9mntrsmtnoitm, qStatsYearly.s9mnerrnoitm, qStatsYearly.s9mnrspnsavgval,
                        qStatsYearly.s10mntrsmtnoitm, qStatsYearly.s10mnerrnoitm, qStatsYearly.s10mnrspnsavgval,
                        qStatsYearly.s11mntrsmtnoitm, qStatsYearly.s11mnerrnoitm, qStatsYearly.s11mnrspnsavgval,
                        qStatsYearly.s12mntrsmtnoitm, qStatsYearly.s12mnerrnoitm, qStatsYearly.s12mnrspnsavgval
                )
                .from(qStatsYearly)
                .leftJoin(qStatsYearly.eaiMessage, qEaiMessage)
                .where(
                        qStatsYearly.id.statcy.between(searchStart, searchEnd),
                        psvbzwknameCondition
                )
                .orderBy(qStatsYearly.id.psvbzwksysname.asc())
                .fetch();

        Map<String, List<Tuple>> groupedByPsvbzwksys = groupByPsvbzwksysname(tuples, qStatsYearly.id.psvbzwksysname);

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> totalSumMap = new HashMap<>();

        // totalSum 초기화
        for (int month = 1; month <= 12; month++) {
            totalSumMap.put("MNTRSMTNOITM" + month + "_SUM", 0L);
            totalSumMap.put("MNERRNOITM" + month + "_SUM", 0L);
            totalSumMap.put("MNRSPNSAVGVAL" + month + "_SUM", 0.0);
        }

        for (Map.Entry<String, List<Tuple>> entry : groupedByPsvbzwksys.entrySet()) {
            String psvbzwksys = entry.getKey();
            List<Tuple> tupleList = entry.getValue();

            Map<String, Object> row = new HashMap<>();
            row.put("PSVBZWKSYSNAME", psvbzwksys);

            // 모든 튜플에서 월별 데이터를 합산
            long[] monthTrsTotal = new long[12];
            long[] monthErrTotal = new long[12];
            double[] monthAvgTotal = new double[12];

            for (Tuple t : tupleList) {
                for (int month = 1; month <= 12; month++) {
                    int base = 1 + (month - 1) * 3;

                    BigDecimal trs = t.get(base, BigDecimal.class);
                    BigDecimal err = t.get(base + 1, BigDecimal.class);
                    BigDecimal avg = t.get(base + 2, BigDecimal.class);

                    monthTrsTotal[month - 1] += trs != null ? trs.longValue() : 0L;
                    monthErrTotal[month - 1] += err != null ? err.longValue() : 0L;
                    monthAvgTotal[month - 1] += avg != null ? avg.doubleValue() : 0.0;
                }
            }

            // Map에 저장 및 totalSum 누적
            for (int month = 1; month <= 12; month++) {
                row.put("MNTRSMTNOITM" + month, monthTrsTotal[month - 1]);
                row.put("MNERRNOITM" + month, monthErrTotal[month - 1]);
                row.put("MNRSPNSAVGVAL" + month, monthAvgTotal[month - 1]);

                totalSumMap.put(
                        "MNTRSMTNOITM" + month + "_SUM",
                        (Long) totalSumMap.get("MNTRSMTNOITM" + month + "_SUM") + monthTrsTotal[month - 1]
                );
                totalSumMap.put(
                        "MNERRNOITM" + month + "_SUM",
                        (Long) totalSumMap.get("MNERRNOITM" + month + "_SUM") + monthErrTotal[month - 1]
                );
                totalSumMap.put(
                        "MNRSPNSAVGVAL" + month + "_SUM",
                        (Double) totalSumMap.get("MNRSPNSAVGVAL" + month + "_SUM") + monthAvgTotal[month - 1]
                );
            }

            rows.add(row);
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("totalSum", totalSumMap);
        responseMap.put("totalCount", rows.size());
        responseMap.put("rows", rows);
        responseMap.put("type", "Y");

        return responseMap;
    }

    /**
     * 수신자명 필터 조건 생성
     */
    private BooleanExpression buildFilterCondition(StringPath fieldPath, String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return null;  // QueryDSL에서 null은 자동 무시됨
        }
        return fieldPath.containsIgnoreCase(keyword);
    }

    /**
     * 수신자별로 그룹화 (중복 제거)
     */
    private Map<String, List<Tuple>> groupByPsvbzwksysname(List<Tuple> tuples, StringPath psvbzwknamePath) {
        return tuples.stream()
                .collect(Collectors.groupingBy(t -> t.get(psvbzwknamePath)));
    }

    /**
     * 수신자별로 그룹화 (중복 제거)
     * 각 수신자당 1개의 Tuple만 유지하여 응답시간 중복 누적 방지
     */
    private Map<String, Tuple> groupByPsvbzwksysnameDaily(List<Tuple> tuples, StringPath psvbzwknamePath) {
        return tuples.stream()
                .collect(Collectors.toMap(
                        t -> t.get(psvbzwknamePath),
                        t -> t,
                        (t1, t2) -> t1  // 중복 시 첫 번째 값 유지
                ));
    }

}

