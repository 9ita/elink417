package com.eactive.eai.data.entity.onl.stdmessage;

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
@Table(name="tseaihs05")
@org.hibernate.annotations.Table(appliesTo = "tseaihs05", comment = "내부표준전문 매핑정보")
public class StandardMessageItem extends AbstractEntity<StandardMessageItemId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@OrderBy 
	private StandardMessageItemId id;

	@Column(length=200)
	private String columnvalue;
	
	@ManyToOne
	@JoinColumn(name = "bzwksvckeyname", insertable = false, updatable = false)
	@ToString.Exclude
	private StandardMessageInfo standardMessageInfo;
}
