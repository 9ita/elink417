package com.eactive.eai.rms.data.entity.onl.statistics;

import com.eactive.eai.data.entity.AbstractEntity;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 일별 집계 엔티티(tseaist02)
 * 2025-11-05 sim
 */
@Entity
@Table(name = "tseaist02")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatsDaily extends AbstractEntity<StatsDailyId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StatsDailyId id;

	@Column(precision = 10)
	private BigDecimal s0hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s0hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s0hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s0hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s0hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s10hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s10hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s10hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s10hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s10hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s11hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s11hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s11hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s11hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s11hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s12hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s12hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s12hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s12hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s12hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s13hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s13hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s13hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s13hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s13hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s14hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s14hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s14hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s14hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s14hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s15hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s15hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s15hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s15hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s15hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s16hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s16hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s16hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s16hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s16hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s17hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s17hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s17hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s17hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s17hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s18hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s18hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s18hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s18hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s18hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s19hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s19hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s19hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s19hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s19hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s1hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s1hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s1hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s1hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s1hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s20hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s20hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s20hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s20hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s20hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s21hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s21hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s21hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s21hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s21hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s22hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s22hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s22hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s22hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s22hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s23hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s23hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s23hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s23hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s23hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s2hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s2hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s2hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s2hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s2hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s3hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s3hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s3hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s3hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s3hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s4hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s4hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s4hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s4hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s4hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s5hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s5hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s5hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s5hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s5hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s6hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s6hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s6hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s6hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s6hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s7hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s7hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s7hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s7hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s7hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s8hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s8hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s8hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s8hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s8hhtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s9hherrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s9hhrspnsavgval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s9hhrspnssumval;

	@Column(precision = 10, scale = 3)
	private BigDecimal s9hhrspnsmaxval;

	@Column(precision = 10)
	private BigDecimal s9hhtrsmtnoitm;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", referencedColumnName = "eaisvcname", insertable = false, updatable = false)
	private EAIMessageEntity eaiMessage;
}