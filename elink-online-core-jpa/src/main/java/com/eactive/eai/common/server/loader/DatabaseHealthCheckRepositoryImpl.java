package com.eactive.eai.common.server.loader;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import com.eactive.eai.data.entity.onl.server.EAIServer;

class DatabaseHealthCheckRepositoryImpl implements DatabaseHealthCheckRepository {

	@PersistenceContext
	private EntityManager em;

	@Override
	public boolean checkConnection() {
		CriteriaBuilder builder = em.getCriteriaBuilder();
		CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
		Root<EAIServer> root = countQuery.from(EAIServer.class);
		countQuery.select(builder.count(root));

		Long count = em.createQuery(countQuery).getSingleResult();

		return count > 0;
	}

}
