package com.eactive.eai.data.entity.onl.authserver;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class ScopeEntityId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 200)
	@Comment("업무서비스키명")
	private String bzwksvckeyname;

	@Column(nullable = false, length = 128)
	@Comment("scope id")
	private String scopeid;
}
