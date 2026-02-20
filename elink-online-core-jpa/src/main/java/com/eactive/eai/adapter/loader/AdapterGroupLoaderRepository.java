package com.eactive.eai.adapter.loader;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.jpa.BaseRepository;

interface AdapterGroupLoaderRepository extends BaseRepository<AdapterGroup, String>,
		QuerydslPredicateExecutor<AdapterGroup>, DataLoaderRepository<AdapterGroup> {

	@Query("from AdapterGroup where adptruseyn = '1' order by adptriodstcd desc")
	List<AdapterGroup> selectAllGroups();

	List<AdapterGroup> findByAdptrcd(String adptrcd, Sort by);

}
