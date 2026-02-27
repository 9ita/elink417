package com.eactive.eai.common.restrict.logger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.restrict.RestrictInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class RestrictInfoLoader extends AbstractDataLoader<RestrictInfo, String, RestrictInfoLoaderRepository> {

}
