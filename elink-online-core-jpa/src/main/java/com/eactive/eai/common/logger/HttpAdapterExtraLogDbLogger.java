package com.eactive.eai.common.logger;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLog;
import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class HttpAdapterExtraLogDbLogger
		extends AbstractDataLogger<HttpAdapterExtraLog, HttpAdapterExtraLogId, HttpAdapterExtraLogLoggerRepository> {

}
