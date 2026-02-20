package com.eactive.eai.transformer.transform.loader;

import java.util.stream.Stream;

import org.springframework.data.jpa.repository.Query;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface TransformLoaderRepository
		extends DataLoaderRepository<TransformEntity>, BaseRepository<TransformEntity, String> {

	@Query("from TransformEntity t inner join fetch t.transformItemEntities where t.useyn = '1' order by t.cnvsnname")
	@Override
	Stream<TransformEntity> loadAll();

}
