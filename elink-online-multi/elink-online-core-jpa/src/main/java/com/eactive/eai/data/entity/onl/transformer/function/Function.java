package com.eactive.eai.data.entity.onl.transformer.function;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaitr04")
@org.hibernate.annotations.Table(appliesTo = "tseaitr04", comment = "변환 함수")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class Function extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 50)
	@Comment("볌환함수 명")
	private String cnvsnfuntnname;

	@Column(length = 4000)
	@Comment("볌환함수 설명")
	private String cnvsnfuntndesc;

	@Column(length = 200)
	@Comment("변환함수 클래스 명")
	private String cnvsnfuntnclsname;

	@Comment("변환함수 유형ID명")
	@ColumnDefault("0")
	private Integer cnvsnfuntnptrnidname;

	@Comment("변환함수 반환유형 ID명")
	@ColumnDefault("0")
	private Integer cnvsnfuntnretunptrnidname;

	@Override
	public @NonNull String getId() {
		return cnvsnfuntnname;
	}

	@OneToMany(mappedBy = "function", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Parameter> parameters;
	
	public void sortChildren() {
        Collections.sort(parameters, Comparator.comparing(Parameter::getCnvsnfuntnparmserno));
    }

}