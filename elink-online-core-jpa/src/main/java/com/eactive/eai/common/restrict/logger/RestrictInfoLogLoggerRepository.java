package com.eactive.eai.common.restrict.logger;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.restrict.RestrictInfoLog;
import com.eactive.eai.data.entity.onl.restrict.RestrictInfoLogId;
import com.eactive.eai.data.jpa.BaseRepository;

interface RestrictInfoLogLoggerRepository
		extends DataLoaderRepository<RestrictInfoLog>, BaseRepository<RestrictInfoLog, RestrictInfoLogId> {

}
