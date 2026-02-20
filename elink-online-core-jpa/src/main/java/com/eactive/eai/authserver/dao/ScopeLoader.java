package com.eactive.eai.authserver.dao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.authserver.ScopeEntity;
import com.eactive.eai.data.entity.onl.authserver.ScopeEntityId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class ScopeLoader extends AbstractDataLoader<ScopeEntity, ScopeEntityId, ScopeLoaderRepository> {

	public ScopeEntity findByIdBzwksvckeyname(String apiId) {
		return repository.findByIdBzwksvckeyname(apiId);
	}

	public ScopeEntity findByIdScopeid(String scopeId) {
		return repository.findByIdScopeid(scopeId);
	}

	public ScopeEntity findByIdBzwksvckeynameAndIdScopeid(String apiId, String scopeId) {
		return repository.findByIdBzwksvckeynameAndIdScopeid(apiId, scopeId);
	}

}
