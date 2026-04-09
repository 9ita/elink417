package com.eactive.eai.rms.data.entity.man.mmilog;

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
public class MMILogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length = 16)
	@Comment("배포수신시각")
	private String msgDpstHms;

	@Column(length = 30)
	@Comment("EAI 서비스명")
	private String eaiSvcName;
}
