package com.eactive.eai.rms.data.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.eactive.eai.data.jpa.AbstractDataService;
import com.eactive.eai.data.jpa.BaseRepository;

public class AbstractEMSDataSerivce<T, I, R extends BaseRepository<T, I>>
		extends AbstractDataService<T, I, BaseRepository<T, I>> {

	@PersistenceContext(unitName = "entityManagerFactoryForEMS")
	@Override
	public void setEntityManager(EntityManager entityManager) {
		super.setEntityManager(entityManager);
	}

}
