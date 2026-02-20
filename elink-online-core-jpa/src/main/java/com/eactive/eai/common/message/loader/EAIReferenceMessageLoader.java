package com.eactive.eai.common.message.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.message.EAIReferenceMessage;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessageId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class EAIReferenceMessageLoader
		extends AbstractDataLoader<EAIReferenceMessage, EAIReferenceMessageId, EAIReferenceMessageLoaderRepository> {

}
