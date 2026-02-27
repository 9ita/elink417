package com.eactive.eai.transformer.layout.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutTypeEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface LayoutTypeLoaderRepository
		extends DataLoaderRepository<LayoutTypeEntity>, BaseRepository<LayoutTypeEntity, String> {

}
