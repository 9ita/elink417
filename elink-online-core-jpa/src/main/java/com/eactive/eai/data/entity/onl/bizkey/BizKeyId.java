package com.eactive.eai.data.entity.onl.bizkey;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class BizKeyId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;

	@Column(nullable = false, length = 2)
	@Comment("추출구분")
	private String etractdstcd;

	@Column(nullable = false)
	@Comment("순번")
	private Integer fldprcssno;
}
