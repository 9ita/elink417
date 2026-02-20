package com.eactive.eai.adapter.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.jpa.BaseRepository;

interface AdapterPropGroupLoaderRepository
		extends DataLoaderRepository<AdapterPropGroup>, BaseRepository<AdapterPropGroup, String> {

}
