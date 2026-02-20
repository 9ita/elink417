package com.kbstar.eai.common.businessday.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.businessday.BusinessDayEventLog;
import com.eactive.eai.data.entity.onl.businessday.BusinessDayEventLogId;
import com.eactive.eai.data.jpa.AbstractDataLogger;

@Service
@Transactional
public class BusinessDayEventLogLogger
		extends AbstractDataLogger<BusinessDayEventLog, BusinessDayEventLogId, BusinessDayEventLogLoggerRepository> {

}
