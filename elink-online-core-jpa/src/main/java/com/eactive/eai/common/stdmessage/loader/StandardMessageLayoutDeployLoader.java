package com.eactive.eai.common.stdmessage.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutDeploy;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class StandardMessageLayoutDeployLoader
		extends AbstractDataLoader<StandardMessageLayoutDeploy, String, StandardMessageLayoutDeployLoaderRepository> {
	
	public StandardMessageLayoutDeploy findFirst() {
		return repository.loadAll().findFirst().orElse(null);
	}

}
