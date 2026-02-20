package com.eactive.eai.data.entity.onl.property;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

@Embeddable
public class PropId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("프로퍼티 그룹 명")
	private String prptygroupname;

	@Column(nullable = false, length = 100)
	@Comment("프로퍼티 명")
	private String prptyname;

	public PropId() {
	}
}