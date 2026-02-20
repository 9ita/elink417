package com.eactive.eai.data.entity.onl.useDate;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class UseDateControlId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 20)
	@Comment("데이터 종류")
	private String type;

	@Column(nullable = false, length = 100)
	@Comment("데이터 명")
	private String name;
}
