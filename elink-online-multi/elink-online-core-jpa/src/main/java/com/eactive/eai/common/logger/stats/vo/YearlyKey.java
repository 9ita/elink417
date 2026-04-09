package com.eactive.eai.common.logger.stats.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 연별 통계 그룹 키
 * 2025-11-27 sim
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class YearlyKey {

    /** 기준연도(YYYY) */
    private String statcy;

    /** 업무구분 */
    private String eaibzwkdstcd;

    /** 송신서비스명 */
    private String eaisvcname;

    /** 수신시스템명 */
    private String psvbzwksysname;
}
