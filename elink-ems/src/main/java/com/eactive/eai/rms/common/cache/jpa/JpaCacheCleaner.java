package com.eactive.eai.rms.common.cache.jpa;

import java.util.Collection;

public interface JpaCacheCleaner {

	Collection<String> findCacheNames();

	void clear();

	void clear(String cacheName);

}
