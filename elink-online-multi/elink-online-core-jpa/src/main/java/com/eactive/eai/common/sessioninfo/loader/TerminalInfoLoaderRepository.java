package com.eactive.eai.common.sessioninfo.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.sessioninfo.TerminalInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface TerminalInfoLoaderRepository
		extends DataLoaderRepository<TerminalInfo>, BaseRepository<TerminalInfo, String> {

}
