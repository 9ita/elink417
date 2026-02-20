package com.eactive.eai.common.stdmessage.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface StandardMessageInfoLoaderRepository
		extends DataLoaderRepository<StandardMessageInfo>, BaseRepository<StandardMessageInfo, String> {
}