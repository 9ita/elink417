package com.eactive.eai.common.restrict.logger;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.restrict.RestrictInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface RestrictInfoLoaderRepository
		extends DataLoaderRepository<RestrictInfo>, BaseRepository<RestrictInfo, String> {

}
