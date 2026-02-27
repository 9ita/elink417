package com.eactive.eai.inbound.error.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.inbound.error.InboundErrorInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class InboundErrorInfoLoader
		extends AbstractDataLoader<InboundErrorInfo, String, InboundErrorInfoLoaderRepository> {

}
