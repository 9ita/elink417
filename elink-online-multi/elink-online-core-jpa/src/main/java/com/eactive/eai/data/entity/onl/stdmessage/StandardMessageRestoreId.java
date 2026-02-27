package com.eactive.eai.data.entity.onl.stdmessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class StandardMessageRestoreId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "weekday")
	@Comment("파티션을 위한 요일 코드(1:일요일, 2:월요일...)")
	private Integer weekday;

	@Column(nullable=false, length=3)
	@Comment("업무구분코드")
	private String nwuapplcd;

	@Column(nullable=false, length=50)
	@Comment("전문추적관리필드")
	private String keymgtmsgctnt;
}
