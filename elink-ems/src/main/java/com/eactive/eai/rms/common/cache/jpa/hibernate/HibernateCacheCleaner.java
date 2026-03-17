package com.eactive.eai.rms.common.cache.jpa.hibernate;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;

import jakarta.persistence.EntityManagerFactory;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.cache.jpa.JpaCacheCleaner;

@Service
public class HibernateCacheCleaner implements JpaCacheCleaner {

	private final EntityManagerFactory entityManagerFactory;
	private final EntityManagerFactory entityManagerFactoryForEMS;

	public HibernateCacheCleaner(
			EntityManagerFactory entityManagerFactory,
			@Qualifier("entityManagerFactoryForEMS") EntityManagerFactory entityManagerFactoryForEMS) {
		this.entityManagerFactory = entityManagerFactory;
		this.entityManagerFactoryForEMS = entityManagerFactoryForEMS;
	}

	@Override
	public Collection<String> findCacheNames() {
		// 2026.03.12 Hibernate 호환성: 내부 구현체 대신 SessionFactory statistics API로 region 목록을 조회한다.
		TreeSet<String> names = new TreeSet<>();
		names.addAll(Arrays.asList(entityManagerFactory.unwrap(SessionFactory.class).getStatistics().getSecondLevelCacheRegionNames()));
		names.addAll(Arrays.asList(entityManagerFactoryForEMS.unwrap(SessionFactory.class).getStatistics().getSecondLevelCacheRegionNames()));
		return names;
	}

	@Override
	public void clear() {
		// 2026.03.12 Hibernate 호환성: Hibernate 6 public cache API로 전체 region을 비운다.
		entityManagerFactory.unwrap(SessionFactory.class).getCache().evictAllRegions();
		entityManagerFactoryForEMS.unwrap(SessionFactory.class).getCache().evictAllRegions();
	}

	@Override
	public void clear(String cacheRegionName) {
		// 2026.03.12 Hibernate 호환성: SessionFactoryImpl 의존을 제거하고 public API만 사용한다.
		entityManagerFactory.unwrap(SessionFactory.class).getCache().evictRegion(cacheRegionName);
		entityManagerFactoryForEMS.unwrap(SessionFactory.class).getCache().evictRegion(cacheRegionName);
	}
}
