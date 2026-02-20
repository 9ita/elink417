package com.eactive.eai.data.entity.onl.transformer.function;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class ParameterId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("변환함수 명")
	private String cnvsnfuntnname;

	@Column(nullable = false, length = 50)
	@Comment("변환함수파라메터명")
	private String cnvsnfuntnparmname;

}