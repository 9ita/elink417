package com.eactive.eai.rms.data.entity.onl.statistics;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

/**
 * tseaist10 복합키
 * 2025-10-24 sim
 * 2025-11-05 sim logprcsno 제거
 */
@Embeddable
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
public class StatsId implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 통계일자 (YYYYMMDD) */
    @Column(length = 8, nullable = false)
    private String statcymd;

    /** 업무구분 */
    @Column(length = 4, nullable = false)
    private String eaibzwkdstcd;

    /** 송신서비스명 */
    @Column(length = 30, nullable = false)
    private String eaisvcname;

    /** 수신서비스명 */
    @Column(length = 30, nullable = false)
    private String psvbzwksysname;

    /** 시간 */
    @Column(length = 2, nullable = false)
    private String hh;

    /** 분  */
    @Column(length = 2, nullable = false)
    private String mm;

    /** 인스턴스 ID */
    @Column(length = 30, nullable = false)
    private String instid;
}
