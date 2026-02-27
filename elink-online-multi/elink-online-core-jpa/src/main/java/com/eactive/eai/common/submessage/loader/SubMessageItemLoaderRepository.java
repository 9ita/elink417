package com.eactive.eai.common.submessage.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItem;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItemId;
import com.eactive.eai.data.jpa.BaseRepository;

interface SubMessageItemLoaderRepository
		extends DataLoaderRepository<SubMessageItem>, BaseRepository<SubMessageItem, SubMessageItemId> {
}