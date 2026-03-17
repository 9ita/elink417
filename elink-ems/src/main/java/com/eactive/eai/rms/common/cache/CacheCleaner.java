package com.eactive.eai.rms.common.cache;

import java.util.Collection;

public interface CacheCleaner {

	Collection<String> findCacheNames();

	void clear();

	void clear(String cacheName);

}