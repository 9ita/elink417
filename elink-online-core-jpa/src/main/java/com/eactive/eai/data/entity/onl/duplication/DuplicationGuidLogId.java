package com.eactive.eai.data.entity.onl.duplication;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class DuplicationGuidLogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "weekday")
	@Comment("파티션을 위한 요일 코드(1:일요일, 2:월요일...)")
	private Integer weekday;

	@Column(name = "channel_code", nullable = false, length = 3)
	@Comment("트랜잭션 별 Unique ID")
	private String channel_code;

	@Column(name = "guid", nullable = false, length = 500)
	@Comment("트랜잭션 별 Unique ID")
	private String guid;

}