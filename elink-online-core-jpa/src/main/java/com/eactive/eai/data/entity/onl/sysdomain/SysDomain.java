package com.eactive.eai.data.entity.onl.sysdomain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaisy01")
@org.hibernate.annotations.Table(appliesTo = "tseaisy01", comment = "시스템도메인 정보")
public class SysDomain extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 12)
	@Comment("시스템도메인명")
	private String sysdomnname;

	@Column(length = 400)
	@Comment("시스템도메인설명")
	private String sysdomndesc;

	@Override
	public @NonNull String getId() {
		return sysdomnname;
	}
}
