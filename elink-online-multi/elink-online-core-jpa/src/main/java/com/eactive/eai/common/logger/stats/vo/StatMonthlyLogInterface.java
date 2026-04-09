package com.eactive.eai.common.logger.stats.vo;

import java.math.BigDecimal;

/**
 * 월간 통계 조회용 인터페이스
 * 2025-11-20 sim
 */
public interface StatMonthlyLogInterface {
    String getStatcym();
    String getEaibzwkdstcd();
    String getEaisvcname();
    String getPsvbzwksysname();
    String getDd();
    BigDecimal getCnt();
    BigDecimal getErr();
    BigDecimal getSumVal();
    BigDecimal getMaxVal();
}
