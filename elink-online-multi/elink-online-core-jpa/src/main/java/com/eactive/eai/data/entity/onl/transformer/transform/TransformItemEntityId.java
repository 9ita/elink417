package com.eactive.eai.data.entity.onl.transformer.transform;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class TransformItemEntityId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("변환명")
	private String cnvsnname;

	@Column(nullable = false, length = 1950)
	@Comment("변환결과항목경로명")
	private String cnvsnrsultitempathname;
}
