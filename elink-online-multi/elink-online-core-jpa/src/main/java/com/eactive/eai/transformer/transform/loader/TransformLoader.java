package com.eactive.eai.transformer.transform.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class TransformLoader extends AbstractDataLoader<TransformEntity, String, TransformLoaderRepository> {

	@Override
	public <S extends TransformEntity> S save(S entity) {
		entity.getTransformItemEntities().forEach(item -> item.setTransformEntity(entity));
		entity.getTransformTypeEntities().forEach(item -> item.setTransformEntity(entity));
		return repository.save(entity);
	}

}
