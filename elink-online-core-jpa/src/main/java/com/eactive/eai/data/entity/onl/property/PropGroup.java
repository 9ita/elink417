package com.eactive.eai.data.entity.onl.property;

import java.io.Serializable;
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
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Entity
@Table(name = "tseaicm02")
@org.hibernate.annotations.Table(appliesTo = "tseaicm02", comment = "프로퍼티 그룹 정보")
public class PropGroup extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "prptygroupname", unique = true, nullable = false, length = 50)
	@Comment("프로퍼티 그룹 명")
	private String prptygroupname;

	@Column(length = 200)
	@Comment("프로퍼티 그룹 설명")
	private String prptygroupdesc;

	@OneToMany(mappedBy = "propGroup", cascade = CascadeType.ALL, orphanRemoval = true)
	@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
	private List<Prop> props;

	@Override
	public @NonNull String getId() {
		return prptygroupname;
	}

}