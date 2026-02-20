package com.eactive.eai.authserver.dao;

import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.authserver.ClientEntity;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class ClientLoader extends AbstractDataLoader<ClientEntity, String, ClientLoaderRepository> {

	@Override
	public Stream<ClientEntity> loadAll() {
		return repository.loadAll();
	}

}
