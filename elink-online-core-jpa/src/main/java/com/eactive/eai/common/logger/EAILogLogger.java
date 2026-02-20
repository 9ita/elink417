package com.eactive.eai.common.logger;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;

@Service
@Transactional
public class EAILogLogger {

	private EAILogLoggerRepository eaiLogRepository;

	@Autowired
	public EAILogLogger(EAILogLoggerRepository eaiLogRepository) {
		this.eaiLogRepository = eaiLogRepository;
	}

	public <S extends EAILog> Optional<EAILog> findById(Class<S> clazz, EAILogId eaiLogId) {
		return eaiLogRepository.findById(clazz, eaiLogId);
	}

	public void save(EAILog eaiLog) {
		eaiLogRepository.save(eaiLog);
	}

}
