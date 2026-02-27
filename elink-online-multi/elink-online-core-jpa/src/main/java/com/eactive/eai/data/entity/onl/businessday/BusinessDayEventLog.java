package com.eactive.eai.data.entity.onl.businessday;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaidc03")
public class BusinessDayEventLog extends AbstractEntity<BusinessDayEventLogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private BusinessDayEventLogId id;

	@Column(length=14)
	@Comment("이벤트 처리시간")
	private String evntprcssrsultdpstyms;

	@Column(length=1)
	@Comment("이벤트 처리결과 코드")
	private String prcssrsultyn;
}
