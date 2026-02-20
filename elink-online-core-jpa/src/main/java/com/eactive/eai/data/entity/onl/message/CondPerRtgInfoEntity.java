package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaifr01")
@org.hibernate.annotations.Table(appliesTo = "tseaifr01", comment = "조건부라우팅룰")
public class CondPerRtgInfoEntity extends AbstractEntity<CondPerRtgInfoEntityId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private CondPerRtgInfoEntityId id;

	@Column(length = 20)
	@Comment("비교값")
	private String cmprctnt;

	@Comment("결과처리번호")
	@ColumnDefault("0")
	private Integer rsultprcssno;

	@Column(length = 50)
	@Comment("규칙필드그룹명")
	private String rulefldgroupname;

	@Column(length = 50)
	@Comment("규칙필드명")
	private String rulefldname;

	@Override
	public @NonNull CondPerRtgInfoEntityId getId() {
		return id;
	}

	@ManyToOne
	@JoinColumn(name = "eaisvcname", insertable = false, updatable = false)
	@JoinColumn(name = "svcprcssno", insertable = false, updatable = false)
	@ToString.Exclude
	private ServiceMessageEntity serviceMessageEntity;

}
