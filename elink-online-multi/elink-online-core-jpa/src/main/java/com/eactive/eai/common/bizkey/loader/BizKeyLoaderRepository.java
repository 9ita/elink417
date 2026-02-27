package com.eactive.eai.common.bizkey.loader;

import java.util.Collection;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.jpa.BaseRepository;

interface BizKeyLoaderRepository extends DataLoaderRepository<BizKey>, BaseRepository<BizKey, BizKeyId> {

	Collection<BizKey> findByIdEaisvcnameAndIdEtractdstcd(String eaiSvcCd, String exrClsNm, Sort sortByDefault);

}
