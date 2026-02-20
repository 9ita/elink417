package com.eactive.eai.data.entity.onl.lifecycle;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "tseaifr05")
@org.hibernate.annotations.Table(appliesTo = "tseaifr05", comment = "라이프사이클 관리 테이블")
public class LifeCycle extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 200)
	@Comment("라이프사이클 클래스 명")
	private String lifecyclclsname;

	@Column(length = 1)
	@Comment("라이프사이클 사용 구분 코드")
	private String lifecyclusedstcd;

	@Comment("로딩 순서")
	@ColumnDefault("0")
	private Integer lodinseq;

	@Override
	public @NonNull String getId() {
		return lifecyclclsname;
	}

}