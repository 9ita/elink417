package com.eactive.eai.adapter.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.adapter.Adapter;
import com.eactive.eai.data.entity.onl.adapter.AdapterId;
import com.eactive.eai.data.entity.onl.adapter.QAdapter;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class AdapterLoader extends AbstractDataLoader<Adapter, AdapterId, AdapterLoaderRepository> {

	public Iterable<Adapter> selectAdaptersByGroup(String defaultServer, String adapterGroupName,
			String localServerName) {
		QAdapter qAdapter = QAdapter.adapter;
		return repository
				.findAll(qAdapter.id.adptrbzwkgroupname
						.eq(adapterGroupName)
						.and(qAdapter.eaisevrinstncname.in(defaultServer, localServerName)));
	}

	// [추가 2025-12-29] JPA 마이그레이션 - 어댑터 그룹명으로 조회
	public Iterable<Adapter> findByAdptrbzwkgroupname(String adptrbzwkgroupname) {
		QAdapter qAdapter = QAdapter.adapter;
		return repository.findAll(qAdapter.id.adptrbzwkgroupname.eq(adptrbzwkgroupname));
	}

}
