package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class CondPerRtgInfoEntityId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;

	@Column(nullable = false)
	@Comment("서비스처리순서")
	private Integer svcprcssno;

	@Column(nullable = false)
	@Comment("규칙번호")
	private Integer ruleserno;
}
