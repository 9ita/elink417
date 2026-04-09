package com.eactive.eai.data.entity.onl.logger;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaisr01")
@org.hibernate.annotations.Table(appliesTo = "tseaisr01", comment = "통계")
public class StatLog extends AbstractEntity<StatLogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StatLogId id;

	@Column(precision = 10, scale = 6)
	@ColumnDefault("0.000000")
	private BigDecimal eaiprcssttmval;

	@Column(precision = 10, scale = 6)
	@ColumnDefault("0.000000")
	private BigDecimal eaipsvprcssttmval;

	@Column(precision = 10, scale = 6)
	@ColumnDefault("0.000000")
	private BigDecimal eaitotalprcssttmval;

	@Column(precision = 10)
	@ColumnDefault("0")
	private Long errznoitm;

	@Column(precision = 10)
	@ColumnDefault("0")
	private Long nomalnoitm;

	@Column(precision = 10)
	@ColumnDefault("0")
	private Long toutnoitm;

	@Column(precision = 10)
	@ColumnDefault("0")
	private Long wholprcssnoitm;

}
