package com.eactive.eai.transformer.function.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.function.Parameter;
import com.eactive.eai.data.entity.onl.transformer.function.ParameterId;
import com.eactive.eai.data.jpa.BaseRepository;

interface ParameterLoaderRepository extends DataLoaderRepository<Parameter>, BaseRepository<Parameter, ParameterId> {

}
