package com.eactive.eai.common.pushinfo.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.pushinfo.PushInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class PushInfoLoader extends AbstractDataLoader<PushInfo, String, PushInfoLoaderRepository> {

}
