package com.eactive.eai.data.entity.onl.transformer.function;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaitr05")
@org.hibernate.annotations.Table(appliesTo = "tseaitr05", comment = "변환 함수 파라메터")
public class Parameter extends AbstractEntity<ParameterId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ParameterId id;

	@Column(length = 4000)
	@Comment("변환함수 파라메터 설명")
	private String cnvsnfuntnparmdesc;

	@Comment("변환함수 파라메터 유형ID명")
	@ColumnDefault("0")
	private Integer cnvsnfuntnparmptrnidname;

	@Comment("변환함수 파라메터 일련번호")
	@ColumnDefault("0")
	private Integer cnvsnfuntnparmserno;

	@ManyToOne
	@JoinColumn(name = "cnvsnfuntnname", insertable = false, updatable = false)
	@ToString.Exclude
	private Function function;

}