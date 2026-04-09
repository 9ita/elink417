package com.eactive.eai.rms.data.entity.onl.statistics;

import com.eactive.eai.data.entity.AbstractEntity;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 10분 통계 집계 테이블 엔티티 (tseaist10)
 * - 건수, 오류건수, 응답시간 합계/평균/최대
 * 2025-10-24 sim
 * 2025-11-03 sim 10분 -> 5분에 따른 명칭 변경
 * 2025-11-11 sim 5 -> 10분 롤백
 */

@Entity
@Table(name = "tseaist10", schema = "eai")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stats extends AbstractEntity<StatsId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StatsId id; // 복합키

	/** 거래 건수 */
	@Column(precision = 10)
	@ColumnDefault("0")
	private Long smtrsmtnoitm;

	/** 오류 건수 */
	@Column(precision = 10)
	@ColumnDefault("0")
	private Long smerrnoitm;

	/** 응답시간 합계 */
	@Column(precision = 18)
	@ColumnDefault("0")
	private Long smspnssumval;

	/** 응답시간 최대값 */
	@Column(precision = 10, scale = 3)
	@ColumnDefault("0.000")
	private BigDecimal smspnsmaxval;

	/** 응답시간 평균값 */
	@Column(precision = 10, scale = 3)
	@ColumnDefault("0.000")
	private BigDecimal smspnsavgval;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", referencedColumnName = "eaisvcname", insertable = false, updatable = false)
	private EAIMessageEntity eaiMessage;

}
