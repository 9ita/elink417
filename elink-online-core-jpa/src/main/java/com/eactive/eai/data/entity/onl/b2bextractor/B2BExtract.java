package com.eactive.eai.data.entity.onl.b2bextractor;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter17;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaifr06")
@org.hibernate.annotations.Table(appliesTo = "tseaifr06", comment = "B2B 라우팅 기관코드, 업무데이터 추출")
public class B2BExtract extends AbstractEntity<B2BExtractId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private B2BExtractId id;

	@Column(length = 100)
	@Comment("어댑터라우팅클래스명")
	private String adptrroutclsname;

	@Column(length = 100)
	@Comment("서비스라우팅클래스명")
	private String svcroutclsname;

	@Column(length = 17)
	@Comment("eai최종수정일시")
	@Convert(converter = LocalDateTimeToStringConverter17.class)
	@LastModifiedDate
	private LocalDateTime eailastamndyms;

	@Column(length = 1)
	@Comment("EAI서버구분코드")
	private String eaisevrdstcd;

	@Column(length = 1)
	@Comment("변경관리상태구분코드")
	private String modfimgtstusdstcd;

	@Override
	public @NonNull B2BExtractId getId() {
		return id;
	}
}
