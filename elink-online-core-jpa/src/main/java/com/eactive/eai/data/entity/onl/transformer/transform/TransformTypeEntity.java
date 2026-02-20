package com.eactive.eai.data.entity.onl.transformer.transform;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaitr02")
@org.hibernate.annotations.Table(appliesTo = "tseaitr02", comment = "변환 레이아웃")
public class TransformTypeEntity extends AbstractEntity<TransformTypeEntityId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private TransformTypeEntityId id;

	@ManyToOne
	@JoinColumn(name = "cnvsnname", updatable = false, insertable = false)
	@ToString.Exclude
	private TransformEntity transformEntity;

}