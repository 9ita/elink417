package com.eactive.eai.common.c2rservice.loader;

import java.util.List;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.c2rservice.C2RService;
import com.eactive.eai.data.entity.onl.c2rservice.C2RServiceId;
import com.eactive.eai.data.jpa.BaseRepository;

interface C2RServiceLoaderRepository extends DataLoaderRepository<C2RService>, BaseRepository<C2RService, C2RServiceId> {

	List<C2RService> findByUseyn(String string, Sort sortByDefault);

	C2RService findByIdExtnlinstiidnfiname(String c2rExtnlInstiCd, Sort sortByDefault);

}
