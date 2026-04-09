package com.eactive.eai.rms.common.cache.jpa.ehcache;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.cache.Cache;
import javax.cache.CacheManager;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.cache.jpa.NativeCacheCleaner;

@Service
public class EhcacheCacheCleanerImpl implements NativeCacheCleaner {

	private CacheManager ehCacheCacheManager;

	@Autowired
	public EhcacheCacheCleanerImpl(@Qualifier("jCacheManager") CacheManager ehCacheCacheManager) {
		this.ehCacheCacheManager = ehCacheCacheManager;
	}

	@Override
	public Collection<String> findCacheNames() {
		return StreamSupport.stream(ehCacheCacheManager.getCacheNames().spliterator(), false).sorted()
				.collect(Collectors.toSet());
	}

	@Override
	public void clear() {
		if (ehCacheCacheManager == null) {
			return;
		}

		for (String cacheName : ehCacheCacheManager.getCacheNames()) {
			clear(cacheName);
		}
	}

	@Override
	public void clear(String cacheName) {
		if (ehCacheCacheManager != null) {
			Cache<Object, Object> cache = ehCacheCacheManager.getCache(cacheName);
			if (cache != null) {
				cache.removeAll();
			}
		}
	}

}
