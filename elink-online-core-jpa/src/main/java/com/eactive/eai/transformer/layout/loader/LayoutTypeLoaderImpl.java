package com.eactive.eai.transformer.layout.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.layout.LayoutTypeEntity;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class LayoutTypeLoaderImpl extends AbstractDataLoader<LayoutTypeEntity, String, LayoutTypeLoaderRepository>
		implements LayoutTypeLoader {

}
