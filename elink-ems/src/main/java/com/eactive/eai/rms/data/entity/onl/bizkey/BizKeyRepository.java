package com.eactive.eai.rms.data.entity.onl.bizkey;

import java.util.Collection;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.jpa.BaseRepository;

interface BizKeyRepository extends BaseRepository<BizKey, BizKeyId> {

	Collection<BizKey> findByIdEaisvcnameAndIdEtractdstcd(String eaiSvcCd, String exrClsNm, Sort sortByDefault);

}
