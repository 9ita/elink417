package com.eactive.eai.data.entity.onl.property;

import java.io.Serializable;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Entity
@Table(name = "tseaicm03")
@org.hibernate.annotations.Table(appliesTo = "tseaicm03", comment = "프로퍼티 정보")
public class Prop extends AbstractEntity<PropId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private PropId id;

	@Column(length=1000)
	@Comment("프로퍼티 값")
	private String prpty2val;
	
	@ManyToOne
	@JoinColumn(name = "prptygroupname", insertable = false, updatable = false)
	@ToString.Exclude
	private PropGroup propGroup;


}