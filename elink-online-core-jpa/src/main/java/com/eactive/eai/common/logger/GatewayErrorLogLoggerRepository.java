package com.eactive.eai.common.logger;

import com.eactive.eai.data.entity.onl.logger.GatewayErrorLog;
import com.eactive.eai.data.entity.onl.logger.GatewayErrorLogId;
import com.eactive.eai.data.jpa.BaseRepository;

interface GatewayErrorLogLoggerRepository extends BaseRepository<GatewayErrorLog, GatewayErrorLogId>{
}