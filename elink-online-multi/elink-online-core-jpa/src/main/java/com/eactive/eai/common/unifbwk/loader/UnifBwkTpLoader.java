package com.eactive.eai.common.unifbwk.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class UnifBwkTpLoader extends AbstractDataLoader<UnifBwkTp, String, UnifBwkTpLoaderRepository> {

}
