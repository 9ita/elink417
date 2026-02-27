package com.kbstar.eai.common.businessday.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.businessday.BusinessDayEvent;
import com.eactive.eai.data.jpa.BaseRepository;

interface BusinessDayEventLoaderRepository
		extends DataLoaderRepository<BusinessDayEvent>, BaseRepository<BusinessDayEvent, String> {

}
