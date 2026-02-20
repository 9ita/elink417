package com.eactive.eai.data.entity.onl.logger;

import lombok.Data;
import org.hibernate.annotations.Comment;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Data

@Embeddable
public class GatewayErrorLogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "weekday")
	@Comment("파티션을 위한 요일 코드(1:일요일, 2:월요일...)")
	private Integer weekday;

	@Column(nullable=false, length=10)
	@Comment("업무구분코드")
	private String appCode;

	@Column(nullable=false,length=17)
	@Comment("메시지시간")
	private String msgYms;

	@Column(nullable=false, length=60)
	@Comment("UUID")
	private String uuid;

	@Column(nullable=false, length=3)
	@Comment("로그순서")
	private String logSeq;

}
