package com.eactive.eai.common.server.loader;

import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.server.EAIServer;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class EAIServerLoader extends AbstractDataLoader<EAIServer, String, EAIServerLoaderRepository> {

	public Stream<EAIServer> loadAll() {
		return repository.loadAll();
	}

	public boolean checkConnection() {
		return repository.checkConnection();
	}

}