package com.eactive.eai.common.pushinfo.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.pushinfo.PushInfoDetail;
import com.eactive.eai.data.jpa.BaseRepository;

interface PushInfoDetailLoaderRepository
		extends DataLoaderRepository<PushInfoDetail>, BaseRepository<PushInfoDetail, String> {

}
