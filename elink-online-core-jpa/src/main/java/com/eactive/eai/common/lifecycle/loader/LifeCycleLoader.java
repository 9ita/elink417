package com.eactive.eai.common.lifecycle.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.lifecycle.LifeCycle;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class LifeCycleLoader extends AbstractDataLoader<LifeCycle, String, LifeCycleLoaderRepository> {

}
