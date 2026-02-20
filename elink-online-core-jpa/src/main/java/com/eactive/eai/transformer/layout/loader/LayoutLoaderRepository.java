package com.eactive.eai.transformer.layout.loader;

import java.util.stream.Stream;

import org.springframework.data.jpa.repository.Query;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface LayoutLoaderRepository extends DataLoaderRepository<LayoutEntity>, BaseRepository<LayoutEntity, String> {

	@Query("from LayoutEntity l inner join fetch l.layoutItemEntities i "
			+ " inner join fetch l.layoutTypeEntity                     "
			+ " where useyn = '1' order by l.loutname, i.loutitemidname ")
	Stream<LayoutEntity> loadAll();

}
