package com.eactive.eai.data.entity.onl.adapter;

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
@Table(name = "tseaiad03")
@org.hibernate.annotations.Table(appliesTo = "tseaiad03", comment = "어댑터타입")
public class AdapterType extends AbstractEntity<String> implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 3)
	@Comment("어댑터 타입 코드")
	private String adptrcd;

	@Column(length = 50)
	@Comment("어댑터 타입 명")
	private String adptrname;

	@Override
	public @NonNull String getId() {
		return this.adptrcd;
	}

}