package com.eactive.eai.common.logger;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;

@Service
@Transactional
public class EAILogLogger {

	@PersistenceContext
	private EntityManager entityManager;

	public <S extends EAILog> Optional<EAILog> findById(Class<S> clazz, EAILogId eaiLogId) {
		return Optional.ofNullable(entityManager.find(clazz, eaiLogId));
	}

	public void save(EAILog eaiLog) {
		entityManager.merge(eaiLog);
	}

}
