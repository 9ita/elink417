package com.eactive.eai.data.entity.onl.duplication;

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
@Table(name = "duplication_guid_log")
@org.hibernate.annotations.Table(appliesTo = "duplication_guid_log", comment = "guid 중복 체크로그")
public class DuplicationGuidLog extends AbstractEntity<DuplicationGuidLogId> {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private DuplicationGuidLogId id;

	@Column(name = "recv_datetime", nullable = false, length = 17)
	@Comment("수신일시")
	private String recv_datetime;

	@Column(name = "instance_name", nullable = false, length = 300)
	@Comment("인스턴스명")
	private String instance_name;

	@Column(name = "eaisvcname", nullable = false, length = 30)
	@Comment("EAI서비스명")
	private String eaisvcname;

}