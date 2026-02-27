package com.eactive.eai.common.message.loader;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class EAIMessageLoader extends AbstractDataLoader<EAIMessageEntity, String, EAIMessageLoaderRepository> {

	public List<EAIMessageEntity> findByUseynOrderByEaisvcname(String useyn) {
		return repository.findByUseynOrderByEaisvcname(useyn);
	}

}
