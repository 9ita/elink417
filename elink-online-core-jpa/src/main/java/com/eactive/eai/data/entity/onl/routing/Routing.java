package com.eactive.eai.data.entity.onl.routing;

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
@Table(name="tseaifr02")
@org.hibernate.annotations.Table(appliesTo = "tseaifr02", comment = "라우팅 정보")
public class Routing extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	@Comment("라우팅명")
	private String routname;

	@Column(length=3)
	@Comment("어댑터코드")
	private String adptrcd;

	@Column(length=1)
	@Comment("레이어구분코드")
	private String layerdstcd;

	@Column(length=200)
	@Comment("동기라우팅")
	private String motivrouturiname;

	@Column(length=200)
	@Comment("비동기라우팅")
	private String nonmotivrouturiname;

	@Override
	public @NonNull String getId() {
		return routname;
	}
}