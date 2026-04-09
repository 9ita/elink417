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
 * 월별 집계 엔티티(tseaist03)
 * 2025-11-20 sim
 */
@Entity
@Table(name = "tseaist03", schema = "eai")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatsMonthly extends AbstractEntity<StatsMonthlyId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StatsMonthlyId id;

	@Column(precision = 10)
	private BigDecimal s1ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s1dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s1ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s2ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s2dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s2ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s3ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s3dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s3ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s4ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s4dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s4ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s5ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s5dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s5ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s6ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s6dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s6ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s7ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s7dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s7ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s8ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s8dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s8ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s9ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s9dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s9ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s10ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s10dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s10ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s11ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s11dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s11ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s12ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s12dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s12ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s13ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s13dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s13ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s14ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s14dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s14ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s15ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s15dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s15ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s16ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s16dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s16ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s17ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s17dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s17ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s18ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s18dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s18ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s19ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s19dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s19ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s20ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s20dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s20ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s21ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s21dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s21ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s22ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s22dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s22ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s23ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s23dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s23ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s24ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s24dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s24ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s25ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s25dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s25ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s26ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s26dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s26ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s27ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s27dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s27ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s28ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s28dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s28ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s29ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s29dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s29ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s30ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s30dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s30ddrspnsavgval;

	@Column(precision = 10)
	private BigDecimal s31ddtrsmtnoitm;

	@Column(precision = 10)
	private BigDecimal s31dderrnoitm;

	@Column(precision = 10, scale = 3)
	private BigDecimal s31ddrspnsavgval;

	// sum values
	@Column(precision = 15, scale = 3)
	private BigDecimal s1ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s2ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s3ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s4ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s5ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s6ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s7ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s8ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s9ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s10ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s11ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s12ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s13ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s14ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s15ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s16ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s17ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s18ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s19ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s20ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s21ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s22ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s23ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s24ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s25ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s26ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s27ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s28ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s29ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s30ddrspnssumval;

	@Column(precision = 15, scale = 3)
	private BigDecimal s31ddrspnssumval;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", referencedColumnName = "eaisvcname", insertable = false, updatable = false)
	private EAIMessageEntity eaiMessage;

}
