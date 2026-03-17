package com.eactive.eai.rms.common.cache.jpa.ehcache;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;

import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.cache.jpa.NativeCacheCleaner;

@Service
public class EhcacheCacheCleanerImpl implements NativeCacheCleaner {

	// 2026.03.12 Spring 6 호환성: Spring CacheManager 대신 native Ehcache 2 manager를 직접 사용한다.
	private final CacheManager cacheManager;

	public EhcacheCacheCleanerImpl(CacheManager cacheManager) {
		this.cacheManager = cacheManager;
	}

	@Override
	public Collection<String> findCacheNames() {
		return new TreeSet<>(Arrays.asList(cacheManager.getCacheNames()));
	}

	@Override
	public void clear() {
		for (String cacheName : cacheManager.getCacheNames()) {
			clear(cacheName);
		}
	}

	@Override
	public void clear(String cacheName) {
		Cache cache = cacheManager.getCache(cacheName);
		if (cache != null) {
			cache.removeAll();
		}
	}
}
