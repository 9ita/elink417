package com.eactive.eai.rms.data.entity.onl.logger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.data.entity.onl.logger.EAILogId;

public interface EAILogService {

	Page<EAILogDto> findAll(Pageable pageable, EAILogSearch eaiLogSearch);

	EAILogDto getById(EAILogId eaiLogId);

}
