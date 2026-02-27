package com.eactive.eai.common.logger;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.StatTranLog;
import com.eactive.eai.data.entity.onl.logger.StatTranLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class StatTranLogLogger extends AbstractDataLogger<StatTranLog, StatTranLogId, StatTranLogLoggerRepository> {

}
