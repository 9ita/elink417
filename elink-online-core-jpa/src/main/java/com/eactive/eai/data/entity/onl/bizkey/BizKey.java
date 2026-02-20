package com.eactive.eai.data.entity.onl.bizkey;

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
@Table(name = "tseaifr03")
@org.hibernate.annotations.Table(appliesTo = "tseaifr03", comment = "업무키 추출정보")
public class BizKey extends AbstractEntity<BizKeyId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private BizKeyId id;

	@Column(length = 200)
	@Comment("업무필드명")
	private String bzwkfldname;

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

	@Column(length = 3)
	@Comment("메시지유형")
	private String msgdstcd;

	@Override
	public @NonNull BizKeyId getId() {
		return id;
	}
}
