package com.eactive.eai.rms.data.entity.onl.logger;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLog;
import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLogId;
import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class HttpAdapterExtraLogService
		extends AbstractDataService<HttpAdapterExtraLog, HttpAdapterExtraLogId, HttpAdapterExtraLogRepository> {

}
