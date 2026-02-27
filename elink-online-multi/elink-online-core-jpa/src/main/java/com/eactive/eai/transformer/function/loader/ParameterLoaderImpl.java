package com.eactive.eai.transformer.function.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.function.Parameter;
import com.eactive.eai.data.entity.onl.transformer.function.ParameterId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class ParameterLoaderImpl extends AbstractDataLoader<Parameter, ParameterId, ParameterLoaderRepository>
		implements ParameterLoader {

}
