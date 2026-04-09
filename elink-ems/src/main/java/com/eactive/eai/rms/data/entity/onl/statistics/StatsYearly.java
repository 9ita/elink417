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
 * 연별 집계 엔티티(tseaist04)
 * 2025-11-27 sim
 */
@Entity
@Table(name = "tseaist04", schema = "eai")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatsYearly extends AbstractEntity<StatsYearlyId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@EqualsAndHashCode.Include
	private StatsYearlyId id;

	@Column(precision = 10)
	private BigDecimal s1mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s1mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s1mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s2mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s2mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s2mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s3mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s3mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s3mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s4mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s4mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s4mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s5mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s5mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s5mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s6mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s6mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s6mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s7mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s7mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s7mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s8mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s8mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s8mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s9mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s9mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s9mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s10mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s10mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s10mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s11mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s11mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s11mnrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s12mntrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s12mnerrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s12mnrspnsavgval;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", referencedColumnName = "eaisvcname", insertable = false, updatable = false)
	private EAIMessageEntity eaiMessage;
}
