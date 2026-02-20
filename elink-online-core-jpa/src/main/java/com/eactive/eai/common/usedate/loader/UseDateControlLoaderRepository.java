package com.eactive.eai.common.usedate.loader;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.useDate.UseDateControl;
import com.eactive.eai.data.entity.onl.useDate.UseDateControlId;
import com.eactive.eai.data.jpa.BaseRepository;

interface UseDateControlLoaderRepository
		extends DataLoaderRepository<UseDateControl>, BaseRepository<UseDateControl, UseDateControlId> {
	@Query("select u from UseDateControl u where u.id.type = :pType ")
	List<UseDateControl> findUseDateByType(@Param("pType") String pType);
}
