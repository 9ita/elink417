package com.eactive.eai.data.entity.onl.inflow;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaifr09")
@org.hibernate.annotations.Table(appliesTo = "tseaifr09", comment = "유량제어")
public class InflowControl extends AbstractEntity<InflowControlId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private InflowControlId id;

	@Comment("임계치")
	@ColumnDefault("0")
	private Integer threshold;

	@Comment("초당 임계치")
	@ColumnDefault("0")
	private Integer thresholdpersecond;

	@Column(length = 12)
	@Comment("임계치 TimeUnit")
	private String thresholdtimeunit;

	@Column(length = 1)
	@Comment("사용여부")
	private String useyn;

	@Override
	public @NonNull InflowControlId getId() {
		return id;
	}
}
