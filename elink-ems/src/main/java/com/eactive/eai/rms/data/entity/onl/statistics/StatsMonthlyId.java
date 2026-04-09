package com.eactive.eai.rms.data.entity.onl.statistics;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

/**
 * 월별 집계 ID(tseaist03)
 * 2025-11-20 sim
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StatsMonthlyId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(unique = true, nullable = false, length = 8)
    private String statcym;

    @Column(unique = true, nullable = false, length = 4)
    private String eaibzwkdstcd;

    @Column(unique = true, nullable = false, length = 30)
    private String eaisvcname;

    @Column(length = 30, nullable = false)
    private String psvbzwksysname;
}