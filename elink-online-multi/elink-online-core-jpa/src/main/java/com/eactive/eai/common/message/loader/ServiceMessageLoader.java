package com.eactive.eai.common.message.loader;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class ServiceMessageLoader
		extends AbstractDataLoader<ServiceMessageEntity, ServiceMessageEntityId, ServiceMessageLoaderRepository> {

	public List<ServiceMessageEntity> findByEaisvcname(String eaisvcname) {
		return repository.findByIdEaisvcname(eaisvcname);
	}
}