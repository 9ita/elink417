package com.eactive.eai.rms.data.entity.onl.statistics;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

/**
 * 시간별 집계 ID(tseaist02)
 * 2025-11-05 sim
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StatsDailyId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(unique = true, nullable = false)
    private String statcymd;

    @Column(unique = true, nullable = false)
    private String eaibzwkdstcd;

    @Column(unique = true, nullable = false)
    private String eaisvcname;

    @Column(length = 30, nullable = false)
    private String psvbzwksysname;

//	@Column(unique=true, nullable=false, length=2)
//	private String intfacptrncd;
//
//	@Column(unique=true, nullable=false, length=4)
//	private String chnlmdiadstcd;
//
//	@Column(unique=true, nullable=false, length=1)
//	private String stndmsguseyn;
}