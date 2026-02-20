package com.kbstar.eai.common.businessday.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.businessday.BusinessDay;
import com.eactive.eai.data.jpa.BaseRepository;

interface BusinessDayLoaderRepository extends DataLoaderRepository<BusinessDay>, BaseRepository<BusinessDay, String> {

}
