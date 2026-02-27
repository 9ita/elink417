package com.eactive.eai.data.entity.onl.restrict;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class RestrictInfoHistoryId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=30)
	@Comment("EAI통제명")
	private String eaictrlname;

	@Column(nullable=false, length=17)
	@Comment("통제처리일시")
	private String ctrlprcssyms;

	
}