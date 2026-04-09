package com.eactive.eai.common.logger;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.logger.SubMessageLog;
import com.eactive.eai.data.entity.onl.logger.SubMessageLogId;

@Service
@Transactional
public class SubMessageLogLogger {

	@PersistenceContext
	private EntityManager entityManager;

	public <S extends SubMessageLog> Optional<SubMessageLog> findById(Class<S> clazz, SubMessageLogId subMessageLogId) {
		return Optional.ofNullable(entityManager.find(clazz, subMessageLogId));
	}

	public void save(SubMessageLog subMessageLog) {
		entityManager.merge(subMessageLog);
	}
}
