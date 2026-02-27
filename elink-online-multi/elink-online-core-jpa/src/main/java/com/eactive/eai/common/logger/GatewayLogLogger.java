package com.eactive.eai.common.logger;

import com.eactive.eai.data.entity.onl.logger.GatewayLogId;
import com.eactive.eai.data.jpa.AbstractDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GatewayLogLogger extends
		AbstractDataService<com.eactive.eai.data.entity.onl.logger.GatewayLog, GatewayLogId, GatewayLogLoggerRepository> {

}
