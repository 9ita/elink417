package com.eactive.eai.rms.data.entity.onl.code;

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
public class CodeId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("코드 그룹")
	private String codegroup;

	@Column(nullable = false, length = 100)
	@Comment("코드")
	private String code;

}