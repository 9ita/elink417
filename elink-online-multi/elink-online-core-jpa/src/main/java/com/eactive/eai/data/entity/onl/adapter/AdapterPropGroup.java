package com.eactive.eai.data.entity.onl.adapter;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Table(name = "tseaiad14")
@org.hibernate.annotations.Table(appliesTo = "tseaiad14", comment = "어뎁터 프라퍼티그룹 정보")
@Audited
public class AdapterPropGroup extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 50)
	@Comment("프라퍼티 그룹 명")
	private String prptygroupname;

	@Column(length = 200)
	@Comment("프라퍼티 그룹설명 ")
	private String prptygroupdesc;

	@Override
	public String getId() {
		return prptygroupname;
	}

	@OneToMany(mappedBy = "adapterPropGroup", cascade = CascadeType.ALL, orphanRemoval = true)
	@ToString.Exclude
	private List<AdapterProp> adapterProps;

}