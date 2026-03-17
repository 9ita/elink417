package com.eactive.eai.rms.data.entity.onl.logger;

import com.eactive.eai.data.entity.onl.logger.SubMessageLog;
import com.eactive.eai.data.entity.onl.logger.SubMessageLogId;

public interface SubMessageLogService {

	SubMessageLog getById(String searchDate, SubMessageLogId subMessageLogId);

}
