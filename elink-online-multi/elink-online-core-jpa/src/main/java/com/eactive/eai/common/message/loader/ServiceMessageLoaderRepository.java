package com.eactive.eai.common.message.loader;

import java.util.List;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.jpa.BaseRepository;

interface ServiceMessageLoaderRepository extends DataLoaderRepository<ServiceMessageEntity>,
		BaseRepository<ServiceMessageEntity, ServiceMessageEntityId> {

	List<ServiceMessageEntity> findByIdEaisvcname(String eaisvcname);
}
