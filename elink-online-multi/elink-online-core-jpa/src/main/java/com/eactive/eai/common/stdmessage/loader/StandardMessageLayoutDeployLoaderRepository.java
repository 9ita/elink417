package com.eactive.eai.common.stdmessage.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutDeploy;
import com.eactive.eai.data.jpa.BaseRepository;

public interface StandardMessageLayoutDeployLoaderRepository
		extends DataLoaderRepository<StandardMessageLayoutDeploy>, BaseRepository<StandardMessageLayoutDeploy, String> {
}
