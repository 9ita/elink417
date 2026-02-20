package com.eactive.eai.transformer.layout.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.jpa.BaseRepository;

interface LayoutItemLoaderRepository
		extends DataLoaderRepository<LayoutItemEntity>, BaseRepository<LayoutItemEntity, LayoutItemEntityId> {

}
