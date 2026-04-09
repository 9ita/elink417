package com.eactive.eai.common.message.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.jpa.BaseRepository;

interface ServiceMessageLoaderRepository extends DataLoaderRepository<ServiceMessageEntity>,
		BaseRepository<ServiceMessageEntity, ServiceMessageEntityId> {

}
