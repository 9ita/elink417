package com.eactive.eai.data.entity.onl.inflow;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class InflowControlLogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 4)
	@Comment("업무구분")
	private String eaibzwkdstcd;

	@Column(nullable = false, length = 17)
	@Comment("메시지수신일시")
	private String msgdpstyms;

	@Column(nullable = false, length = 300)
	@Comment("시스템서비스일련번호")
	private String eaisvcserno;
}
