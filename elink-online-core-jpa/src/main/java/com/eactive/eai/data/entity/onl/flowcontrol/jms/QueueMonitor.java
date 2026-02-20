package com.eactive.eai.data.entity.onl.flowcontrol.jms;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiqm01")
@org.hibernate.annotations.Table(appliesTo = "tseaiqm01", comment = "비동기큐")
public class QueueMonitor extends AbstractEntity<QueueMonitorId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private QueueMonitorId id;

	@Column(length = 4)
	@Comment("EAI업무구분 코드")
	private String eaibzwkdstcd;

	@Column(length = 200)
	@Comment("EAI업무명")
	private String eaiquebzwkctnt;

	@Column(length = 400)
	@Comment("EAI큐업무세부내용")
	private String eaiquebzwkdtalsctnt;

	@Column(precision = 10)
	@Comment("EAI큐임계치값")
	@ColumnDefault("0")
	private BigDecimal eaiquecrtcnmvlval;

	@Column(length = 1)
	@Comment("구분코드")
	private String queusagdstcd;

	@Column(length = 1)
	@Comment("사용여부코드")
	private String queuseyn;

	@Override
	public @NonNull QueueMonitorId getId() {
		return id;
	}
}
