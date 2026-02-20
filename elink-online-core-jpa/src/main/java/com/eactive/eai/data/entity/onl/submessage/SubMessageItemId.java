package com.eactive.eai.data.entity.onl.submessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class SubMessageItemId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 200)
	@Comment("SUB메시지 서비스키")
	private String bzwksvckeyname;

	@Column(nullable = false, length = 50)
	@Comment("항목명")
	private String columnname;
}
