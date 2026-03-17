package com.eactive.eai.rms.data.entity.onl.statistics;


import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaist03")
@org.hibernate.annotations.Table(appliesTo = "tseaist03", comment = "일별통계")
public class MonthlyStatistics extends AbstractEntity<MonthlyStatisticsId>
						implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private MonthlyStatisticsId id;

	@Column(precision = 10)
	@Comment("10일 오류건수")
	@ColumnDefault("0")
	private Long s10dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("10일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s10ddrspnsavgval;

	@Column(precision = 10)
	@Comment("10일 전송건수")
	@ColumnDefault("0")
	private Long s10ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("11일 오류건수")
	@ColumnDefault("0")
	private Long s11dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("11일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s11ddrspnsavgval;

	@Column(precision = 10)
	@Comment("11일 전송건수")
	@ColumnDefault("0")
	private Long s11ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("12일 오류건수")
	@ColumnDefault("0")
	private Long s12dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("12일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s12ddrspnsavgval;

	@Column(precision = 10)
	@Comment("12일 전송건수")
	@ColumnDefault("0")
	private Long s12ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("13일 오류건수")
	@ColumnDefault("0")
	private Long s13dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("13일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s13ddrspnsavgval;

	@Column(precision = 10)
	@Comment("13일 전송건수")
	@ColumnDefault("0")
	private Long s13ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("14일 오류건수")
	@ColumnDefault("0")
	private Long s14dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("14일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s14ddrspnsavgval;

	@Column(precision = 10)
	@Comment("14일 전송건수")
	@ColumnDefault("0")
	private Long s14ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("15일 오류건수")
	@ColumnDefault("0")
	private Long s15dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("15일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s15ddrspnsavgval;

	@Column(precision = 10)
	@Comment("15일 전송건수")
	@ColumnDefault("0")
	private Long s15ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("16일 오류건수")
	@ColumnDefault("0")
	private Long s16dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("16일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s16ddrspnsavgval;

	@Column(precision = 10)
	@Comment("16일 전송건수")
	@ColumnDefault("0")
	private Long s16ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("17일 오류건수")
	@ColumnDefault("0")
	private Long s17dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("17일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s17ddrspnsavgval;

	@Column(precision = 10)
	@Comment("17일 전송건수")
	@ColumnDefault("0")
	private Long s17ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("18일 오류건수")
	@ColumnDefault("0")
	private Long s18dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("18일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s18ddrspnsavgval;

	@Column(precision = 10)
	@Comment("18일 전송건수")
	@ColumnDefault("0")
	private Long s18ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("19일 오류건수")
	@ColumnDefault("0")
	private Long s19dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("19일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s19ddrspnsavgval;

	@Column(precision = 10)
	@Comment("19일 전송건수")
	@ColumnDefault("0")
	private Long s19ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("1일 오류건수")
	@ColumnDefault("0")
	private Long s1dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("1일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s1ddrspnsavgval;

	@Column(precision = 10)
	@Comment("1일 전송건수")
	@ColumnDefault("0")
	private Long s1ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("20일 오류건수")
	@ColumnDefault("0")
	private Long s20dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("20일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s20ddrspnsavgval;

	@Column(precision = 10)
	@Comment("20일 전송건수")
	@ColumnDefault("0")
	private Long s20ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("21일 오류건수")
	@ColumnDefault("0")
	private Long s21dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("21일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s21ddrspnsavgval;

	@Column(precision = 10)
	@Comment("21일 전송건수")
	@ColumnDefault("0")
	private Long s21ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("22일 오류건수")
	@ColumnDefault("0")
	private Long s22dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("22일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s22ddrspnsavgval;

	@Column(precision = 10)
	@Comment("22일 전송건수")
	@ColumnDefault("0")
	private Long s22ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("23일 오류건수")
	@ColumnDefault("0")
	private Long s23dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("23일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s23ddrspnsavgval;

	@Column(precision = 10)
	@Comment("23일 전송건수")
	@ColumnDefault("0")
	private Long s23ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("24일 오류건수")
	@ColumnDefault("0")
	private Long s24dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("24일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s24ddrspnsavgval;

	@Column(precision = 10)
	@Comment("24일 전송건수")
	@ColumnDefault("0")
	private Long s24ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("25일 오류건수")
	@ColumnDefault("0")
	private Long s25dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("25일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s25ddrspnsavgval;

	@Column(precision = 10)
	@Comment("25일 전송건수")
	@ColumnDefault("0")
	private Long s25ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("26일 오류건수")
	@ColumnDefault("0")
	private Long s26dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("26일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s26ddrspnsavgval;

	@Column(precision = 10)
	@Comment("26일 전송건수")
	@ColumnDefault("0")
	private Long s26ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("27일 오류건수")
	@ColumnDefault("0")
	private Long s27dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("27일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s27ddrspnsavgval;

	@Column(precision = 10)
	@Comment("27일 전송건수")
	@ColumnDefault("0")
	private Long s27ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("28일 오류건수")
	@ColumnDefault("0")
	private Long s28dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("28일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s28ddrspnsavgval;

	@Column(precision = 10)
	@Comment("28일 전송건수")
	@ColumnDefault("0")
	private Long s28ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("29일 오류건수")
	@ColumnDefault("0")
	private Long s29dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("29일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s29ddrspnsavgval;

	@Column(precision = 10)
	@Comment("29일 전송건수")
	@ColumnDefault("0")
	private Long s29ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("2일 오류건수")
	@ColumnDefault("0")
	private Long s2dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("2일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s2ddrspnsavgval;

	@Column(precision = 10)
	@Comment("2일 전송건수")
	@ColumnDefault("0")
	private Long s2ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("30일 오류건수")
	@ColumnDefault("0")
	private Long s30dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("30일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s30ddrspnsavgval;

	@Column(precision = 10)
	@Comment("30일 전송건수")
	@ColumnDefault("0")
	private Long s30ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("31일 오류건수")
	@ColumnDefault("0")
	private Long s31dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("31일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s31ddrspnsavgval;

	@Column(precision = 10)
	@Comment("31일 전송건수")
	@ColumnDefault("0")
	private Long s31ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("3일 오류건수")
	@ColumnDefault("0")
	private Long s3dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("3일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s3ddrspnsavgval;

	@Column(precision = 10)
	@Comment("3일 전송건수")
	@ColumnDefault("0")
	private Long s3ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("4일 오류건수")
	@ColumnDefault("0")
	private Long s4dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("4일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s4ddrspnsavgval;

	@Column(precision = 10)
	@Comment("4일 전송건수")
	@ColumnDefault("0")
	private Long s4ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("5일 오류건수")
	@ColumnDefault("0")
	private Long s5dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("5일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s5ddrspnsavgval;

	@Column(precision = 10)
	@Comment("5일 전송건수")
	@ColumnDefault("0")
	private Long s5ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("6일 오류건수")
	@ColumnDefault("0")
	private Long s6dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("6일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s6ddrspnsavgval;

	@Column(precision = 10)
	@Comment("6일 전송건수")
	@ColumnDefault("0")
	private Long s6ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("7일 오류건수")
	@ColumnDefault("0")
	private Long s7dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("7일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s7ddrspnsavgval;

	@Column(precision = 10)
	@Comment("7일 전송건수")
	@ColumnDefault("0")
	private Long s7ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("8일 오류건수")
	@ColumnDefault("0")
	private Long s8dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("8일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s8ddrspnsavgval;

	@Column(precision = 10)
	@Comment("8일 전송건수")
	@ColumnDefault("0")
	private Long s8ddtrsmtnoitm;

	@Column(precision = 10)
	@Comment("9일 오류건수")
	@ColumnDefault("0")
	private Long s9dderrnoitm;

	@Column(precision = 10, scale = 3)
	@Comment("9일 응답평균값")
	@ColumnDefault("0.000")
	private BigDecimal s9ddrspnsavgval;

	@Column(precision = 10)
	@Comment("9일 전송건수")
	@ColumnDefault("0")
	private Long s9ddtrsmtnoitm;

}