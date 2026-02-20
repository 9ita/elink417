package com.eactive.eai.adapter.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class AdapterPropGroupLoader
		extends AbstractDataLoader<AdapterPropGroup, String, AdapterPropGroupLoaderRepository> {

}
