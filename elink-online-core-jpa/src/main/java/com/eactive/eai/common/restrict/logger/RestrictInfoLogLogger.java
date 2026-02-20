package com.eactive.eai.common.restrict.logger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.restrict.RestrictInfoLog;
import com.eactive.eai.data.entity.onl.restrict.RestrictInfoLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class RestrictInfoLogLogger
		extends AbstractDataLogger<RestrictInfoLog, RestrictInfoLogId, RestrictInfoLogLoggerRepository> {

}
