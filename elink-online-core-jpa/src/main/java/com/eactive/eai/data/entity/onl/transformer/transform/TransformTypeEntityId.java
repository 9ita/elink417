package com.eactive.eai.data.entity.onl.transformer.transform;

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
public class TransformTypeEntityId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("변환명")
	private String cnvsnname;

	@Column(nullable = false, length = 50)
	@Comment("레이아웃명")
	private String loutname;
	
	@Column(nullable = false, length = 10)
	@Comment("소스결과구분코드")
	private String sourcrsultdstcd;

}
