package com.eactive.eai.data.entity.onl.server;

import java.io.Serializable;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Cacheable
@Entity
@Table(name = "tseaisy02")
@org.hibernate.annotations.Table(appliesTo = "tseaisy02", comment = "eLink WAS서버 정보 테이블")
public class EAIServer extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "eaisevrinstncname", unique = true, nullable = false, length = 300)
	@Comment("서버 인스턴스명")
	private String eaisevrinstncname;

	@Column(length = 500)
	@Comment("클라우드라우터 url")
	private String cloudrouterurl;

	@Column(length = 50)
	@Comment("서버 IP주소")
	private String eaisevrip;

	@Column(length = 20)
	@Comment("장애극복 서버명")
	private String flovrsevrname;

	@Column(length = 300)
	@Comment("호스트명")
	private String hostname;

	@Column(length = 5)
	@Comment("서버리슨 포트명")
	private String sevrlsnportname;

	@Override
	public @NonNull String getId() {
		return eaisevrinstncname;
	}

}