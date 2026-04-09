package com.eactive.eai.common.stats;

import com.eactive.eai.common.stats.vo.GroupKey;
import com.eactive.eai.common.stats.vo.InterfacePattern;
import com.eactive.eai.common.stats.vo.WindowSnapshotRow;
import com.eactive.eai.common.util.Logger;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;

/**
 * 통계 집계
 * - 요청 시각을 기준으로 윈도우 + 그레이스
 * - finalSnapshotByGrace() 호출 시 (now - (window + grace))를 기준으로 윈도우 확정 후 스냅샷 반환
 * 2025-10-27 sim
 * 2025-11-05 sim logprcsno 제거 및 컬럼명 변경
 *                버킷에서 100, 400 수집 후 스냅샷 집계시 계산하는 로직으로 변경
 * 2025-11-10 sim 버킷 intfacptrncd(거래패턴코드) 추가
 *                집계 10분으로 롤백
 * 2025-11-28 sim corrId -> serviceUid 명칭 통일
 * 2025-12-01 sim 구조 리팩토링
 */
public class StatsRollup {

    // 설정값
    private static final long WINDOW_MINUTES = 10L;  // 윈도우 10분
    private static final long GRACE_MINUTES = 10L;  // 그레이스 10분
    private static final ZoneId ZONE = ZoneId.systemDefault();

    private static final Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    // GroupKey의 집계 컨테이너
    private static final class Acc {
        // key: serviceUid
        final ConcurrentMap<String, CorrRecord> records = new ConcurrentHashMap<>();
    }

    //(serviceUid)에 대한 집계 컬럼
    private static final class CorrRecord {
        volatile long reqTime; // 요청 시각
        volatile long resTime; // 마지막 응답 시각
        volatile boolean error; // 에러 여부
        volatile InterfacePattern intfacptrncd = InterfacePattern.UNKNOWN; // 인터페이스 패턴코드
    }

    private static final StatsRollup INSTANCE = new StatsRollup();

    public static StatsRollup getInstance() {
        return INSTANCE;
    }

    // 윈도우 버킷
    private final ConcurrentMap<Long, ConcurrentMap<GroupKey, Acc>> windowBuckets = new ConcurrentHashMap<>();

    // 확정 윈도우 스냅샷
    private final ConcurrentLinkedQueue<WindowSnapshotRow> finalizedQueue = new ConcurrentLinkedQueue<>();

    private StatsRollup() {
    }

    // 거래수신 (인터페이스 유형 포함: "SS","SA","AS","AA")
    public void accept(long reqEpochMillis,
                       long resEpochMillis,
                       boolean isError,
                       GroupKey groupKey,
                       String serviceUid,
                       InterfacePattern intfacptrncd) {

        if (reqEpochMillis <= 0L || groupKey == null || serviceUid == null || serviceUid.isEmpty()) {
            if (logger.isDebug()) {
                logger.debug("StatsRollup] skip accept: req={}, key={}, uid={}", reqEpochMillis, groupKey, serviceUid);
            }
            return;
        }

        long wstartMillis = floorToMin(reqEpochMillis);

        // 윈도우 버킷 가져오기
        ConcurrentMap<GroupKey, Acc> bucket =
                windowBuckets.computeIfAbsent(wstartMillis, k -> new ConcurrentHashMap<>());

        // GroupKey 별 Acc 가져오기
        Acc acc = bucket.computeIfAbsent(groupKey, g -> new Acc());

        // serviceUid 별 집계
        CorrRecord record = acc.records.computeIfAbsent(serviceUid, uid -> new CorrRecord());

        // 인터페이스 패턴
        if (intfacptrncd != null && intfacptrncd != InterfacePattern.UNKNOWN) {
            record.intfacptrncd = intfacptrncd;
        }

        // 요청 시각
        if (reqEpochMillis > 0L) {
            long prev = record.reqTime;
            if (prev == 0L || reqEpochMillis < prev) {
                record.reqTime = reqEpochMillis;
            }
        }

        // 응답 시각
        if (resEpochMillis > 0L) {
            long prev = record.resTime;
            if (resEpochMillis > prev) {
                record.resTime = resEpochMillis;
            }

            // 오류 여부
            if (isError) {
                record.error = true;
            }
        }
    }

    // (현재 - 그레이스) 기준 윈도우를 확정 및 스냅샷을 finalizedQueue에 집계
    public void finalSnapshotByGrace() {
        long now = System.currentTimeMillis();
        long targetWstart = floorToMin(now - minutesToMillis(WINDOW_MINUTES + GRACE_MINUTES));

        ConcurrentMap<GroupKey, Acc> bucket = windowBuckets.remove(targetWstart);
        if (bucket == null || bucket.isEmpty()) {
            if (logger.isDebug()) {
                logger.debug("StatsRollup] finalize: empty bucket for {}", Instant.ofEpochMilli(targetWstart));
            }
            return;
        }

        List<WindowSnapshotRow> rows = toSnapshotRows(targetWstart, bucket);
        for (WindowSnapshotRow r : rows) {
            finalizedQueue.add(r);
            if (logger.isDebug()) {
                logger.debug("StatsRollup] FINALIZED {}", r);
            }
        }
    }

    // 스냅샷 반환
    public List<WindowSnapshotRow> getFinalRows() {
        List<WindowSnapshotRow> out = new ArrayList<>();
        WindowSnapshotRow row;
        while ((row = finalizedQueue.poll()) != null) {
            out.add(row);
        }
        return out;
    }

    // 버킷 -> 스냅샷 변환
    private List<WindowSnapshotRow> toSnapshotRows(long wstartMillis, ConcurrentMap<GroupKey, Acc> bucket) {
        ZonedDateTime wstart = Instant.ofEpochMilli(wstartMillis).atZone(ZONE);
        String statcymd = pad(wstart.getYear(), 4)
                + pad(wstart.getMonthValue(), 2)
                + pad(wstart.getDayOfMonth(), 2);
        String hh = pad(wstart.getHour(), 2);
        String mm = pad((wstart.getMinute() / (int) WINDOW_MINUTES) * (int) WINDOW_MINUTES, 2);

        long wendMillis = wstartMillis + minutesToMillis(WINDOW_MINUTES);
        long graceLimitMs = wendMillis + minutesToMillis(GRACE_MINUTES);

        List<WindowSnapshotRow> out = new ArrayList<>();

        for (Map.Entry<GroupKey, Acc> entry : bucket.entrySet()) {
            GroupKey key = entry.getKey();
            Acc acc = entry.getValue();

            // 집계 컬럼 구하기
            StatsResult s = calculateStats(acc, graceLimitMs);

            if (s.cntAll <= 0L) {
                continue;
            }

            double avg = (s.timedCnt > 0L) ? round3(((double) s.sumMs) / (double) s.timedCnt) : 0.0d;
            double max = round3((double) s.maxMs);

            WindowSnapshotRow row = WindowSnapshotRow.builder()
                    .statcymd(statcymd)
                    .hh(hh)
                    .mm(mm)
                    .eaibzwkdstcd(key.eaibzwkdstcd)
                    .eaisvcname(key.eaisvcname)
                    .psvbzwksysname(key.psvbzwksysname)
                    .instid(key.instid)
                    .smtrsmtnoitm(s.cntAll)
                    .smerrnoitm(s.err)
                    .smspnssumval((s.timedCnt > 0L) ? s.sumMs : 0L)
                    .smspnsmaxval((s.timedCnt > 0L) ? max : 0.0d)
                    .smspnsavgval((s.timedCnt > 0L) ? avg : 0.0d)
                    .build();

            out.add(row);
        }

        return out;
    }

    // 서비스별 집계 결과
    private static class StatsResult {
        long cntAll;
        long timedCnt;
        long err;
        long sumMs;
        long maxMs;
    }

    // 집계 컬럼
    private StatsResult calculateStats(Acc acc, long graceLimitMs) {
        StatsResult s = new StatsResult();

        if (acc == null || acc.records == null || acc.records.isEmpty()) {
            return s;
        }

        for (CorrRecord r : acc.records.values()) {
            if (r == null || r.reqTime <= 0L) {
                // 요청이 없는 레코드는 드랍
                continue;
            }

            s.cntAll++;

            if (r.intfacptrncd == InterfacePattern.AA) {
                // 단방향: 지연시간 집계는 안 하고 에러만 카운트
                if (r.error) {
                    s.err++;
                }
                continue;
            }

            long res = r.resTime;
            if (res <= 0L || res > graceLimitMs) {
                // 응답 로그 아직 미존재 or 그레이스 초과
                continue;
            }

            long elapsed = Math.max(0L, res - r.reqTime);
            s.sumMs += elapsed;
            if (elapsed > s.maxMs) {
                s.maxMs = elapsed;
            }
            s.timedCnt++;

            if (r.error) {
                s.err++;
            }
        }

        return s;
    }

    private static long floorToMin(long epochMillis) {
        ZonedDateTime zdt = Instant.ofEpochMilli(epochMillis)
                .atZone(ZONE)
                .truncatedTo(ChronoUnit.MINUTES);
        int m = zdt.getMinute();
        int floored = (m / (int) WINDOW_MINUTES) * (int) WINDOW_MINUTES;
        ZonedDateTime f = zdt.withMinute(floored).withSecond(0).withNano(0);
        return f.toInstant().toEpochMilli();
    }

    private static long minutesToMillis(long m) {
        return m * 60_000L;
    }

    private static String pad(int v, int width) {
        String s = String.valueOf(v);
        while (s.length() < width) s = "0" + s;
        return s;
    }

    private static double round3(double v) {
        return Math.round(v * 1000.0d) / 1000.0d;
    }
}
