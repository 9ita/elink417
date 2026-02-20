package com.eactive.eai.common.duplication.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.duplication.DuplicationGuidData;
import com.eactive.eai.data.entity.onl.duplication.DuplicationGuidDataId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class DuplicationGuidDataLogger
		extends AbstractDataLogger<DuplicationGuidData, DuplicationGuidDataId, DuplicationGuidDataLoggerRepository> {

}