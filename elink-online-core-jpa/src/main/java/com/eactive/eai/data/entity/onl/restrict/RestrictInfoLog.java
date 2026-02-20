package com.eactive.eai.data.entity.onl.restrict;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaitl02")
@org.hibernate.annotations.Table(appliesTo = "tseaitl02", comment = "거래통제 로그")
public class RestrictInfoLog extends AbstractEntity<RestrictInfoLogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private RestrictInfoLogId id;

	@Column(length=1)
	@Comment("EAI통제명구분코드")
	private String eaictrlnamedstcd;

	@Column(length=12)
	@Comment("대외기관코드")
	private String eaiosidinsticd;

	@Column(length=300)
	@Comment("EAI서버 인스턴스명")
	private String eaisevrinstncname;

	@Column(length=30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Override
	public @NonNull RestrictInfoLogId getId() {
		return id;
	}
}
