package com.eactive.eai.common.stdmessage.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayout;
import com.eactive.eai.data.jpa.BaseRepository;

interface StandardMessageLayoutLoaderRepository
		extends DataLoaderRepository<StandardMessageLayout>, BaseRepository<StandardMessageLayout, String> {

}
