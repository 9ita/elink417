package com.eactive.eai.common.logger;

import com.eactive.eai.data.entity.onl.logger.GatewayLog;
import com.eactive.eai.data.entity.onl.logger.GatewayLogId;
import com.eactive.eai.data.jpa.BaseRepository;

interface GatewayLogLoggerRepository extends BaseRepository<GatewayLog, GatewayLogId>{
}