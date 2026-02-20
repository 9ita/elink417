package com.eactive.eai.common.logger;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.StatLog;
import com.eactive.eai.data.entity.onl.logger.StatLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class StatLogLogger
		extends AbstractDataLogger<StatLog, StatLogId, StatLogLoggerRepository> {

}
