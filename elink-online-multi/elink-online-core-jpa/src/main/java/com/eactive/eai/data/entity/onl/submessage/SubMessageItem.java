package com.eactive.eai.data.entity.onl.submessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaihs15")
@org.hibernate.annotations.Table(appliesTo = "tseaihs15", comment = "SUB표준전문 매핑정보")
public class SubMessageItem extends AbstractEntity<SubMessageItemId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@OrderBy 
	private SubMessageItemId id;

	@Column(length=200)
	private String columnvalue;
	
	@ManyToOne
	@JoinColumn(name = "bzwksvckeyname", insertable = false, updatable = false)
	@ToString.Exclude
	private SubMessageInfo subMessageInfo;
}
