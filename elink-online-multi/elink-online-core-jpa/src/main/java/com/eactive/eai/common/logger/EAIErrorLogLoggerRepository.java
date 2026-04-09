package com.eactive.eai.common.logger;

import com.eactive.eai.data.RollingTableRepository;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLogId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
interface EAIErrorLogLoggerRepository
		extends BaseRepository<EAIErrorLog, EAIErrorLogId>, RollingTableRepository<EAIErrorLog, EAIErrorLogId> {

}
