package com.eactive.eai.data.entity.onl.flowcontrol.jms;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data
@Embeddable
public class QueueMonitorId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 100)
	@Comment("비동기거래큐명")
	private String nonsyncztranquename;

	@Column(nullable = false, length = 300)
	@Comment("서버인스턴스명")
	private String eaisevrinstncname;

}
