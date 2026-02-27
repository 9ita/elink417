package com.eactive.eai.common.property.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.property.Prop;
import com.eactive.eai.data.entity.onl.property.PropId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class PropLoader extends AbstractDataLoader<Prop, PropId, PropLoaderRepository> {

}
