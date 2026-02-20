package com.eactive.eai.common.messagekey.loader;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.messagekey.MessageKey;
import com.eactive.eai.data.entity.onl.messagekey.MessageKeyId;
import com.eactive.eai.data.jpa.BaseRepository;

interface MessageKeyLoaderRepository
		extends DataLoaderRepository<MessageKey>, BaseRepository<MessageKey, MessageKeyId> {
	@Query("from MessageKey u where u.id.adptrbzwkgroupname = :pAdptrbzwkgroupname and u.id.iodstcd = :pIodstcd order by u.id.groupinorno,u.id.fldprcssno")
	List<MessageKey> selectMessageKeyByNameAndIoDstCode(@Param("pAdptrbzwkgroupname") String adptrbzwkgroupname,
			@Param("pIodstcd") String iodstcd);
}