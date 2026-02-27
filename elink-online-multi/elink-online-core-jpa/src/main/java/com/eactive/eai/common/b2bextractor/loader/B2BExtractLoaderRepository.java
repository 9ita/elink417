package com.eactive.eai.common.b2bextractor.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtract;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtractId;
import com.eactive.eai.data.jpa.BaseRepository;

interface B2BExtractLoaderRepository
		extends DataLoaderRepository<B2BExtract>, BaseRepository<B2BExtract, B2BExtractId> {

	B2BExtract findByIdEaisvcname(String eaisvcname);
}
