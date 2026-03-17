package com.eactive.eai.rms.data.entity.man.user;

import java.io.Serializable;

import jakarta.persistence.Cacheable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseairm04")
@org.hibernate.annotations.Table(appliesTo = "tseairm04", comment = "user role")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class UserRole extends AbstractEntity<UserRoleId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private UserRoleId id;

}
