package com.eactive.eai.common.sysdomain.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.sysdomain.SysDomain;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class SysDomainLoader extends AbstractDataLoader<SysDomain, String, SysDomainLoaderRepository> {

}
