package com.eactive.eai.rms.data.entity.onl.statistics;

import java.io.Serializable;
import jakarta.persistence.*;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "Tseaist06")
@org.hibernate.annotations.Table(appliesTo = "Tseaist06", comment = "거래요약통계")
public class TransactionSummaryStatistics extends AbstractEntity<TransactionSummaryStatisticsId>
		implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private TransactionSummaryStatisticsId id;

	@Comment("오류 건수")
	@ColumnDefault("0")
	private Long errorcnt;

	@Column(precision = 10)
	@Comment("오류 전문크기")
	@ColumnDefault("0")
	private Long errorlen;

	@Comment("정상 건수")
	@ColumnDefault("0")
	private Long successcnt;

	@Column(precision = 10)
	@Comment("정상 전문크기")
	@ColumnDefault("0")
	private Long successlen;

	@Comment("총 건수")
	@ColumnDefault("0")
	private Long totalcnt;

	@Column(precision = 10)
	@Comment("총 전문크기")
	@ColumnDefault("0")
	private Long totallen;

}