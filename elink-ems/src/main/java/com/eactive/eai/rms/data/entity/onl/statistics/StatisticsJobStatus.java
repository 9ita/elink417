package com.eactive.eai.rms.data.entity.onl.statistics;

import java.io.Serializable;
import jakarta.persistence.*;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaist01")
@org.hibernate.annotations.Table(appliesTo = "tseaist01", comment = "통계작업상태")
public class StatisticsJobStatus extends AbstractEntity<StatisticsJobStatusId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StatisticsJobStatusId id;

	@Column(length = 4000)
	@Comment("에러메세지")
	private String errmsg;

	@Column(length = 16)
	@Comment("통계작업종료시각")
	private String statcjobendhms;

	@Column(nullable = false, length = 16)
	@Comment("통계작업시작시각")
	private String statcjobstarthms;

	@Column(length = 1)
	@Comment("성공여부코드")
	private String sucssyn;

}