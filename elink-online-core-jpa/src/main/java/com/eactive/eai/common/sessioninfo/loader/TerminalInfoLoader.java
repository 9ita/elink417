package com.eactive.eai.common.sessioninfo.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.sessioninfo.TerminalInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class TerminalInfoLoader extends AbstractDataLoader<TerminalInfo, String, TerminalInfoLoaderRepository> {

}
