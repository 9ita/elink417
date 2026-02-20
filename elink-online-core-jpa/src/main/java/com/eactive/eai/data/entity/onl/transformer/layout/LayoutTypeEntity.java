package com.eactive.eai.data.entity.onl.transformer.layout;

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

@Entity
@Table(name = "tseaitr06")
@org.hibernate.annotations.Table(appliesTo = "tseaitr06", comment = "변환 레이아웃 타입")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class LayoutTypeEntity extends AbstractEntity<String> implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 20)
	@Comment("레이아웃유형명")
	private String loutptrnname;

	@Column(length = 4000)
	@Comment("레이아웃유형설명")
	private String loutptrndesc;

	@Column(length = 200)
	@Comment("메시지레이아웃생성클래스명")
	private String msgloutcretnclsname;

	@Override
	public @NonNull String getId() {
		return loutptrnname;
	}

}