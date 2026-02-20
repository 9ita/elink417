package com.eactive.eai.data.entity.onl.sessioninfo;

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
@Table(name="tseaism05")
@org.hibernate.annotations.Table(appliesTo = "tseaism05", comment = "세션정보 이력")
public class SessionHistory extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=40)
	@Comment("세션이력ID")
	private String historyid;

	@Column(length=1000)
	@Comment("세션정보")
	private String body;

	@Column(length=38)
	@Comment("GUID")
	private String guid;

	@Column(length=10)
	@Comment("구분코드")
	private String historydstcd;

	@Column(length=1)
	@Comment("응답결과구분")
	private String rspnsrsltdvsn;

	@Column(length=20)
	@Comment("처리시간")
	private String trantime;

	@Column(length=20)
	@Comment("로그인아이디")
	private String userid;

	@Column(length=40)
	@Comment("UUID")
	private String uuid;
	
	@Override
	public @NonNull String getId() {
		return historyid;
	}
}
