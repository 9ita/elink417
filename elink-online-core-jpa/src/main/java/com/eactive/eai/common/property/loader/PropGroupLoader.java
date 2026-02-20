package com.eactive.eai.common.property.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.property.PropGroup;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class PropGroupLoader extends AbstractDataLoader<PropGroup, String, PropGroupLoaderRepository> {

}
