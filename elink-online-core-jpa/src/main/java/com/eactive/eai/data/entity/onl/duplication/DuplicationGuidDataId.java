package com.eactive.eai.data.entity.onl.duplication;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class DuplicationGuidDataId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "recv_datetime", nullable = false, length = 17)
	@Comment("수신일시")
	private String recv_datetime;
	
	@Column(name = "uuid", unique = true, nullable = false, length = 300)
	@Comment("uuid")
	private String uuid;

}