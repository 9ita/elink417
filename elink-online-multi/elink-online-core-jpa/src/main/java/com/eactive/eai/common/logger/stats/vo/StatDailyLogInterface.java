package com.eactive.eai.common.logger.stats.vo;

import java.math.BigDecimal;

/**
 * 일별 통계 인터페이스
 * 2025-11-04 sim
 **/
public interface StatDailyLogInterface {
    String getStatcymd();
    String getEaibzwkdstcd();
    String getEaisvcname();
    String getPsvbzwksysname();
    String getHh();
    BigDecimal getCnt();
    BigDecimal getErr();
    BigDecimal getSumVal();
    BigDecimal getMaxVal();
}
