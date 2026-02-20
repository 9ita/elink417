package com.eactive.eai.common.sessioninfo.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.sessioninfo.SessionInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface SessionInfoLoaderRepository extends DataLoaderRepository<SessionInfo>, BaseRepository<SessionInfo, String> {

}
