package com.eactive.eai.data.entity.onl.transformer.transform;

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
@Table(name = "tseaitr03")
@org.hibernate.annotations.Table(appliesTo = "tseaitr03", comment = "변환 매핑")
public class TransformItemEntity extends AbstractEntity<TransformItemEntityId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private TransformItemEntityId id;

	@Column(length = 2000)
	@Comment("변환명령명")
	private String cnvsncmdname;

	@Column(length = 200)
	@Comment("변환항목기본값")
	private String cnvsnitembascval;

	@Comment("변환항목일련번호")
	@ColumnDefault("0")
	private Integer cnvsnitemserno;

	@ManyToOne
	@JoinColumn(name = "cnvsnname", updatable = false, insertable = false)
	@ToString.Exclude
	private TransformEntity transformEntity;

}