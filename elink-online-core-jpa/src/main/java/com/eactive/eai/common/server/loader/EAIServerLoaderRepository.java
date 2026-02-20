package com.eactive.eai.common.server.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.server.EAIServer;
import com.eactive.eai.data.jpa.BaseRepository;

interface EAIServerLoaderRepository
		extends BaseRepository<EAIServer, String>, DatabaseHealthCheckRepository, DataLoaderRepository<EAIServer> {

}
