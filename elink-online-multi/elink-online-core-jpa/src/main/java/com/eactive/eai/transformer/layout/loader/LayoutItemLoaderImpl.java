package com.eactive.eai.transformer.layout.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class LayoutItemLoaderImpl
		extends AbstractDataLoader<LayoutItemEntity, LayoutItemEntityId, LayoutItemLoaderRepository> implements LayoutItemLoader {

}
