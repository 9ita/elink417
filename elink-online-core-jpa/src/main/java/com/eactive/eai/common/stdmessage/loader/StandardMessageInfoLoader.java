package com.eactive.eai.common.stdmessage.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class StandardMessageInfoLoader
		extends AbstractDataLoader<StandardMessageInfo, String, StandardMessageInfoLoaderRepository> {

}
