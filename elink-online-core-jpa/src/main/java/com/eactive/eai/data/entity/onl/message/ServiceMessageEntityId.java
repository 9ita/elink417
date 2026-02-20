package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class ServiceMessageEntityId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 30)
	@Comment("EAI서비스코드")
	private String eaisvcname;

	@Column(nullable = false)
	@Comment("서비스처리순서")
	private Integer svcprcssno;
}
