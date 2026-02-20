package com.eactive.eai.data.entity.onl.authserver;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiau04")
@org.hibernate.annotations.Table(appliesTo = "tseaiau04", comment = "인증서버 ScopeRelation")
public class ScopeEntity extends AbstractEntity<ScopeEntityId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ScopeEntityId id;

	@Override
	public @NonNull ScopeEntityId getId() {
		return id;
	}
}
