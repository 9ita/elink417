package com.eactive.eai.data.entity.onl.pushinfo;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaism03")
@org.hibernate.annotations.Table(appliesTo = "tseaism03", comment = "PUSH 상세정보")
public class PushInfoDetail extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 150)
	@Comment("GUID")
	private String guid;

	@Column(length=30)
	@Comment("사용자ID")
	private String userid;

	@Column(name="session_id", length=150)
	@Comment("세션ID")
	private String sessionId;

	@Column(name="instance_id", length=30)
	@Comment("인스턴스ID")
	private String instanceId;

	@Column(name="wsoc_remote_addr", length=40)
	@Comment("웹소켓IP")
	private String wsocRemoteAddr;
	
	@Column(name="push_result", length=10)
	@Comment("PUSH 결과")
	private String pushResult;

	@Column(name="error_content", length=4000)
	@Comment("에러내용")
	private String errorContent;

	@Column(name="push_datetime", length=14)
	@Comment("PUSH 송신시간")
	private String pushDatetime;
	
	@Override
	public @NonNull String getId() {
		return guid;
	}
	
}
