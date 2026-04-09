package com.eactive.eai.common.logger.stats.vo;

import java.math.BigDecimal;

/**
 * 연간 통계 조회용 인터페이스
 * 2025-11-27 sim
 */
public interface StatYearlyLogInterface {
    String getStatcy();
    String getMm();
    String getEaibzwkdstcd();
    String getEaisvcname();
    String getPsvbzwksysname();
    BigDecimal getCnt();
    BigDecimal getErr();
    BigDecimal getSumVal();
}
