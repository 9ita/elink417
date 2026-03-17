package com.eactive.eai.rms.data.entity.onl.logger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;

public interface EAILogRepository {

	EAILogDto getById(Class<? extends EAILog> clazz, EAILogId eaiLogId);

	Page<EAILogDto> findAll(Class<? extends EAILog> clazz, Pageable pageable, EAILogSearch eaiLogSearch);

}
