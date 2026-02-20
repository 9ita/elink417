package com.eactive.eai.data.entity.onl.b2badaptermapping;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class B2BAdapterMapId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 300)
	@Comment("EAI서버 인스턴스명")
	private String eaisevrinstncname;

	@Column(nullable = false, length = 30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Column(nullable = false, length = 8)
	@Comment("외부기관식 별명")
	private String extnlinstiidnfiname;

	@Column(nullable = false, length = 30)
	@Comment("요청 세부 업무 구분명")
	private String dmnddtalsbzwkdsticname;

}
