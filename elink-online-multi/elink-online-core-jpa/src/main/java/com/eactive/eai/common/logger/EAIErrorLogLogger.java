package com.eactive.eai.common.logger;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLogId;

@Service
@Transactional
public class EAIErrorLogLogger {

	@PersistenceContext
	private EntityManager entityManager;

	public <S extends EAIErrorLog> Optional<EAIErrorLog> findById(Class<S> clazz, EAIErrorLogId eaiLogId) {
		return Optional.ofNullable(entityManager.find(clazz, eaiLogId));
	}

	public void save(EAIErrorLog eaiLog) {
		entityManager.merge(eaiLog);
	}
}
