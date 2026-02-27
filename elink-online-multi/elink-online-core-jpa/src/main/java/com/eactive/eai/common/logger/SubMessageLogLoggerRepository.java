package com.eactive.eai.common.logger;

import com.eactive.eai.data.RollingTableRepository;
import com.eactive.eai.data.entity.onl.logger.SubMessageLog;
import com.eactive.eai.data.entity.onl.logger.SubMessageLogId;
import com.eactive.eai.data.jpa.BaseRepository;

interface SubMessageLogLoggerRepository
		extends BaseRepository<SubMessageLog, SubMessageLogId>, RollingTableRepository<SubMessageLog, SubMessageLogId> {

}
