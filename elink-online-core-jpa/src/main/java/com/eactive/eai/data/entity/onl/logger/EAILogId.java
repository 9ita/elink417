package com.eactive.eai.data.entity.onl.logger;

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
public class EAILogId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 4)
	@Comment("EAI업무구분코드")
	private String eaibzwkdstcd;

	@Column(nullable = false, length = 17)
	@Comment("메시지수신시각")
	private String msgdpstyms;

	@Column(nullable = false, length = 300)
	@Comment("EAI서비스일련번호")
	private String eaisvcserno;

	@Column(nullable = false, length = 3)
	@Comment("로그처리일련번호")
	private String logprcssserno;

}
