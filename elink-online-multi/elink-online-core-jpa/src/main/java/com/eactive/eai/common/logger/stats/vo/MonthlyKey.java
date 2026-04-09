package com.eactive.eai.common.logger.stats.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 월별 통계 그룹 키
 * 2025-11-20 sim
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyKey {
    private String statcym;
    private String eaibzwkdstcd;
    private String eaisvcname;
    private String psvbzwksysname;
}