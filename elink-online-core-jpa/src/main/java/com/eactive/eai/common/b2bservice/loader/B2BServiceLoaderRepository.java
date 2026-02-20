package com.eactive.eai.common.b2bservice.loader;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.b2bservice.B2BService;
import com.eactive.eai.data.entity.onl.b2bservice.B2BServiceId;
import com.eactive.eai.data.jpa.BaseRepository;

public interface B2BServiceLoaderRepository
		extends DataLoaderRepository<B2BService>, BaseRepository<B2BService, B2BServiceId> {

	List<B2BService> findByUseyn(String useyn, Sort sortByDefault);

	Collection<B2BService> findByIdExtnlinstiidnfiname(String extnlinstiidnfiname, Sort sortByDefault);

}
