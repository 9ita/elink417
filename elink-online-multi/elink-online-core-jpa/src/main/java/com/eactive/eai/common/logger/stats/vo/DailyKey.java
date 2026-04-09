package com.eactive.eai.common.logger.stats.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 일별 통계 그룹 키
 * 2025-11-04 sim
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyKey {
    private String statcymd;
    private String eaibzwkdstcd;
    private String eaisvcname;
    private String psvbzwksysname;
}