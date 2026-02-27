package com.eactive.eai.common.logger;

import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class EAIErrorLogLogger extends AbstractDataLogger<EAIErrorLog, EAIErrorLogId, EAIErrorLogLoggerRepository> {

	private EAIErrorLogLoggerRepository eaiErrorLogRepository;

	@Autowired
	public EAIErrorLogLogger(EAIErrorLogLoggerRepository eaiErrorLogRepository) {
		this.eaiErrorLogRepository = eaiErrorLogRepository;
	}

	public <S extends EAIErrorLog> Optional<EAIErrorLog> findById(Class<S> clazz, EAIErrorLogId eaiLogId) {
		return eaiErrorLogRepository.findById(clazz, eaiLogId);
	}

}
