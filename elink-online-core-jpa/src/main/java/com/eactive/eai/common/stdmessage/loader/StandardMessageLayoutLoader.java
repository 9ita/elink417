package com.eactive.eai.common.stdmessage.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayout;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class StandardMessageLayoutLoader
		extends AbstractDataLoader<StandardMessageLayout, String, StandardMessageLayoutLoaderRepository> {

}
