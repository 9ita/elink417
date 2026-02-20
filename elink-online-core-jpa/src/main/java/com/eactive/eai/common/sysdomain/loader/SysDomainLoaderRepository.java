package com.eactive.eai.common.sysdomain.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.sysdomain.SysDomain;
import com.eactive.eai.data.jpa.BaseRepository;

interface SysDomainLoaderRepository extends DataLoaderRepository<SysDomain>, BaseRepository<SysDomain, String> {

}
