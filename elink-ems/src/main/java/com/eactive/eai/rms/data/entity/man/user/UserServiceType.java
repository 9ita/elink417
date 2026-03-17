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
@Table(name = "tseairm07")
@org.hibernate.annotations.Table(appliesTo = "tseairm07", comment = "사용자 서비스타입")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class UserServiceType extends AbstractEntity<UserServiceTypeId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private UserServiceTypeId id;
}
