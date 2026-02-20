package com.eactive.eai.data.entity.onl.businessday;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class BusinessDayEventLogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=40)
	@Comment("이벤트 수신시스템명")
	private String evntrecvsysname;

	@Column(nullable=false, length=1)
	@Comment("이벤트 처리구분코드")
	private String eaievntdstcd;

	@Column(nullable=false, length=14)
	@Comment("이벤트 송신시간")
	private String evntsendyms;
}
