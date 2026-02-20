package com.eactive.eai.data.entity.onl.c2rservice;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class C2RServiceId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 8)
	@Comment("외부기관식별명")
	private String extnlinstiidnfiname;

	@Column(nullable = false)
	@Comment("서비스처리순서")
	private Integer svcprcssno;
}
