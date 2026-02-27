package com.eactive.eai.common.duplication.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.duplication.DuplicationGuidLog;
import com.eactive.eai.data.entity.onl.duplication.DuplicationGuidLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class DuplicationGuidLogLogger
		extends AbstractDataLogger<DuplicationGuidLog, DuplicationGuidLogId, DuplicationGuidLogLoggerRepository> {

}