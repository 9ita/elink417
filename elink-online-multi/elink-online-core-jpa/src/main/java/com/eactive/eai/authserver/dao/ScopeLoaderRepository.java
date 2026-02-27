package com.eactive.eai.authserver.dao;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.authserver.ScopeEntity;
import com.eactive.eai.data.entity.onl.authserver.ScopeEntityId;
import com.eactive.eai.data.jpa.BaseRepository;

interface ScopeLoaderRepository extends DataLoaderRepository<ScopeEntity>, BaseRepository<ScopeEntity, ScopeEntityId> {

	ScopeEntity findByIdBzwksvckeyname(String apiId);

	ScopeEntity findByIdScopeid(String scopeId);

	ScopeEntity findByIdBzwksvckeynameAndIdScopeid(String apiId, String scopeId);
}
