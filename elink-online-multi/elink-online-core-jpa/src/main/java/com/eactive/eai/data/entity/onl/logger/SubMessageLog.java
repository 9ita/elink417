package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Lob;
import jakarta.persistence.MappedSuperclass;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@MappedSuperclass
public abstract class SubMessageLog extends AbstractEntity<SubMessageLogId> implements RollingTable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private SubMessageLogId id;

	@Column(length = 200)
	@Comment("SUB메시지 레이아웃명")
	private String layoutname;

	@Column(length = 3)
	@Comment("SUB메시지 타입")
	private String type;

	@Column(length = 20)
	@Comment("SUB메시지 엔코드")
	private String encode;

	@Column(columnDefinition = "TEXT")
	@Comment("SUB메시지헤더")
	@Lob
	private String headerdata;
}
