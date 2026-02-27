package com.eactive.eai.adapter.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.adapter.AdapterProp;
import com.eactive.eai.data.entity.onl.adapter.AdapterPropId;
import com.eactive.eai.data.jpa.BaseRepository;

interface AdapterPropLoaderRepository
		extends DataLoaderRepository<AdapterProp>, BaseRepository<AdapterProp, AdapterPropId> {

}
