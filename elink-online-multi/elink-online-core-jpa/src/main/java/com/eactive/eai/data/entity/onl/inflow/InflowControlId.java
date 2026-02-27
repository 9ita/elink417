package com.eactive.eai.data.entity.onl.inflow;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class InflowControlId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 20)
	@Comment("타입")
	private String type;

	@Column(nullable = false, length = 100)
	@Comment("이름")
	private String name;
}
