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
@Table(name = "tseaifr11")
@org.hibernate.annotations.Table(appliesTo = "tseaifr11", comment = "유량제어 로그")
public class InflowControlLog extends AbstractEntity<InflowControlLogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private InflowControlLogId id;

	@Column(length = 50)
	@Comment("어댑터그룹명")
	private String adptrbzwkgroupname;

	@Column(length = 300)
	@Comment("서버인스턴스명")
	private String eaisevrinstncname;

	@Column(length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;

	@Comment("임계치")
	@ColumnDefault("0")
	private Integer threshold;

	@Comment("초당 임계치")
	@ColumnDefault("0")
	private Integer thresholdpersecond;

	@Column(length = 12)
	@Comment("임계치 TimeUnit")
	private String thresholdtimeunit;

	@Override
	public @NonNull InflowControlLogId getId() {
		return id;
	}
}
