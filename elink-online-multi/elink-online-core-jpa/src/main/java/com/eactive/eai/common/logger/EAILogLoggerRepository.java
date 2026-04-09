package com.eactive.eai.common.logger;

import com.eactive.eai.data.RollingTableRepository;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
interface EAILogLoggerRepository extends BaseRepository<EAILog, EAILogId>, RollingTableRepository<EAILog, EAILogId> {

}
