package com.eactive.eai.common.logger;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.StatAdapterLog;
import com.eactive.eai.data.entity.onl.logger.StatAdapterLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class StatAdapterLogLogger
		extends AbstractDataLogger<StatAdapterLog, StatAdapterLogId, StatAdapterLogLoggerRepository> {

}
