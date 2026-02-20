package com.eactive.eai.common.submessage.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.jpa.BaseRepository;

interface SubMessageInfoLoaderRepository
		extends DataLoaderRepository<SubMessageInfo>, BaseRepository<SubMessageInfo, String> {
}