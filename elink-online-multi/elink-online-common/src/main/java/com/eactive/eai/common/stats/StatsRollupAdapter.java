package com.eactive.eai.common.stats;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.stats.vo.GroupKey;
import com.eactive.eai.common.stats.vo.InterfacePattern;
import com.eactive.eai.common.util.Logger;

/**
 * Rollup 호출 Facade
 * 2025-11-05 sim
 * 2025-11-28 sim 에러 코드 / 패턴(SS/SA/AS/AA) 기반 집계 로직 반영
 */
public final class StatsRollupAdapter {

    private static final Logger log = Logger.getLogger(Logger.LOGGER_DEFAULT);

    private StatsRollupAdapter() {
    }

    public static void rollup(EAIMessage msg) {
        try {
            // serviceUid 생성
            String serviceUid = createServiceUid(msg);
            if (serviceUid == null) return; // 매칭 불가 시 스킵

            // 집계 키 구성
            GroupKey groupKey = buildKey(msg);

            String logPssSno = String.valueOf(msg.getLogPssSno());
            long reqEpoch = Math.max(0L, msg.getMsgRcvTm());
            long resEpoch = Math.max(0L, msg.getMsgPssTm());

            // 에러 코드
            boolean isErrCode = isErrorCode(msg.getRspErrCd());
            // 인터페이스 패턴 코드
            InterfacePattern intfacptrncd = getIntfacptrncd(msg);

            switch (logPssSno) {
                case "100":
                    // 요청 수신
                    if (reqEpoch == 0L) return;
                    StatsRollup.getInstance().accept(
                            reqEpoch,
                            0L,
                            false,
                            groupKey,
                            serviceUid,
                            intfacptrncd
                    );
                    break;
                case "200":
                case "300":
                case "400":
                case "900":
                    if (reqEpoch == 0L || resEpoch == 0L) return;

                    boolean errorCnt = checkError(logPssSno, isErrCode, intfacptrncd);

                    StatsRollup.getInstance().accept(
                            reqEpoch,
                            resEpoch,
                            errorCnt,
                            groupKey,
                            serviceUid,
                            intfacptrncd
                    );
                    break;
                default:
                    break;
            }

        } catch (Exception ex) {
            if (log.isError()) {
                log.error("StatsRollupAdapter] rollup failed: " + ex.getMessage(), ex);
            }
        }
    }

    // 공백 제거 및 null 처리
    private static String trimToNull(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    private static String trimToEmpty(String s) {
        if (s == null) return "";
        return s.trim();
    }

    // 거래 고유키 생성(응답 시간 계산을 위한 거래 매칭)
    private static String createServiceUid(EAIMessage msg) {
        String svcOgNo = trimToNull(msg.getSvcOgNo());
        if (svcOgNo != null) return svcOgNo;

        String lydMsgId = trimToNull(msg.getLydMsgID());
        if (lydMsgId != null) return lydMsgId;

        String txId = trimToNull(msg.getTxId());
        String refKey = trimToNull(msg.getRefKey());
        if (txId != null && refKey != null) return txId + "#" + refKey;

        return null;
    }

    // 에러코드 여부
    private static boolean isErrorCode(String rspErrCd) {
        if (rspErrCd == null || rspErrCd.length() < 2) {
            return false;
        }
        String prefix = rspErrCd.substring(0, 2).toUpperCase();
        return "RE".equals(prefix) || "RF".equals(prefix);
    }

    /**
     * 패턴 + 단계 기반 에러 판단
     * - AA : 200/300/400/900 RE/RF면 모두 에러
     * - SS/SA/AS : 400 단계에서 RE/RF이면 에러
     */
    private static boolean checkError(String logPssSno, boolean isErrorCode, InterfacePattern intfacptrncd) {
        if (intfacptrncd.isBothAsync()) {
            return isErrorCode;
        }
        return "400".equals(logPssSno) && isErrorCode;
    }

    // 인터페이스 패턴 코드 생성
    private static InterfacePattern getIntfacptrncd(EAIMessage msg) {
        String s1 = trimToEmpty(msg.getSvcTsmtUsgTp());
        String s2 = trimToEmpty(msg.getCurrentSvcMsg().getPsvItfTp());

        char c1 = s1.isEmpty() ? ' ' : Character.toUpperCase(s1.charAt(0));
        char c2 = s2.isEmpty() ? ' ' : Character.toUpperCase(s2.charAt(0));

        String code = "" + c1 + c2;
        return InterfacePattern.from(code);
    }

    private static GroupKey buildKey(EAIMessage msg) {
        String instid = EAIServerManager.getInstance().getLocalServerName();
        String psvbzwksysname = trimToNull(msg.getCurrentSvcMsg().getPsvBwkSysNm());
        return new GroupKey(
                msg.getBwkCls(),
                msg.getEAISvcCd(),
                psvbzwksysname,
                instid
        );
    }
}
