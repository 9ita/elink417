package com.eactive.eai.rms.data.entity.onl.statistics;


import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;


@Data
@Embeddable
public class StatisticsJobStatusId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(unique = true, nullable = false, length = 8)
	@Comment("통계작업년월일")
	private String statcjobymd;

	@Column(unique = true, nullable = false, length = 1)
	@Comment("통계작업구분코드")
	private String statcjobcycldstcd;

}