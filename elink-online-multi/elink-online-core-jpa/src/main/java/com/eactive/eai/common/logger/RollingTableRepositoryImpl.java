package com.eactive.eai.common.logger;

import java.io.Serializable;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.RollingTableRepository;

class RollingTableRepositoryImpl<T extends RollingTable, I extends Serializable>
		implements RollingTableRepository<T, I> {

	@PersistenceContext
	private EntityManager em;

	@Override
	public <S extends T> Optional<T> findById(Class<S> clazz, I id) {
		return Optional.ofNullable(em.find(clazz, id));
	}

}
