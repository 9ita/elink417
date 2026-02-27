package com.eactive.eai.data.entity.onl.adapter;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiad15")
@org.hibernate.annotations.Table(appliesTo = "tseaiad15", comment = "어뎁터 프라퍼티 정보")
@Audited
public class AdapterProp extends AbstractEntity<AdapterPropId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private AdapterPropId id;

	@Column(length = 2000)
	@Comment("프라퍼티 값")
	private String prpty2val;

	@ManyToOne
	@JoinColumn(name = "PRPTYGROUPNAME", insertable = false, updatable = false)
	@ToString.Exclude
	private AdapterPropGroup adapterPropGroup;

	@Override
	public AdapterPropId getId() {
		return id;
	}
}