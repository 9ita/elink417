package com.eactive.eai.inbound.error.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.inbound.error.InboundErrorInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface InboundErrorInfoLoaderRepository
		extends DataLoaderRepository<InboundErrorInfo>, BaseRepository<InboundErrorInfo, String> {

}
