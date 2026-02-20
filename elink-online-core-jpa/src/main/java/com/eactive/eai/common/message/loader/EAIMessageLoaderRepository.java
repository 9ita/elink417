package com.eactive.eai.common.message.loader;

import java.util.List;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface EAIMessageLoaderRepository
		extends DataLoaderRepository<EAIMessageEntity>, BaseRepository<EAIMessageEntity, String> {

	List<EAIMessageEntity> findByUseynOrderByEaisvcname(String string);

}
