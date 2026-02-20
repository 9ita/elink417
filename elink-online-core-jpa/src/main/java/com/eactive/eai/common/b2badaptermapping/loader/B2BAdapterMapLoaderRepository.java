package com.eactive.eai.common.b2badaptermapping.loader;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.b2badaptermapping.B2BAdapterMap;
import com.eactive.eai.data.entity.onl.b2badaptermapping.B2BAdapterMapId;
import com.eactive.eai.data.jpa.BaseRepository;

interface B2BAdapterMapLoaderRepository
		extends DataLoaderRepository<B2BAdapterMap>, BaseRepository<B2BAdapterMap, B2BAdapterMapId> {

	List<B2BAdapterMap> findByIdEaisevrinstncname(String eaiSevrInstncName, Sort sort);

	Collection<B2BAdapterMap> findByIdEaisevrinstncnameAndIdEaisvcname(String eaiInstCd, String eaiSvcCd, Sort sort);

}
