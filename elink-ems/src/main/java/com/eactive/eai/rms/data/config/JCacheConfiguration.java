package com.eactive.eai.rms.data.config;

import java.net.URL;
import java.util.Arrays;
import java.util.Objects;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.CacheManager;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * JCache 설정 파일
 * EhCache2 -> EhCache3 + JCache
 * applicationContext-jpa.xml 파일의 EhCache2 관련 설정을 JCache로 변환
 */
@Configuration
public class JCacheConfiguration {

	private static final String DEFAULT_CACHE_CONFIG_FILE = "ehcache.xml";
	private static final String EHCACHE_CACHING_PROVIDER = "org.ehcache.jsr107.EhcacheCachingProvider";
	private static final String RMI_REPLICATION_PROFILE = "ehCacheRmiReplication";

	@Bean("jCacheManager")
	public javax.cache.CacheManager jCacheManager(Environment env) throws Exception {
		String configFile = resolveConfigFile(env);
		ClassLoader classLoader = JCacheConfiguration.class.getClassLoader();
		URL resource = Objects.requireNonNull(classLoader.getResource(configFile),
				"Cache config not found: " + configFile);

		System.setProperty(Caching.JAVAX_CACHE_CACHING_PROVIDER, EHCACHE_CACHING_PROVIDER);
		return loadEhcacheCachingProvider(classLoader).getCacheManager(resource.toURI(), classLoader);
	}

	@Bean("cacheManager")
	public CacheManager cacheManager(@Qualifier("jCacheManager") javax.cache.CacheManager jCacheManager) {
		JCacheCacheManager cacheManager = new JCacheCacheManager();
		cacheManager.setCacheManager(jCacheManager);
		cacheManager.setAllowNullValues(true);
		return cacheManager;
	}

	// 파일 선택 - {inst.Name}으로 들어온 이름 사용 or 기본 ehCache.xml
	private String resolveConfigFile(Environment env) {
		if (Arrays.stream(env.getActiveProfiles()).noneMatch(RMI_REPLICATION_PROFILE::equals)) {
			return DEFAULT_CACHE_CONFIG_FILE;
		}

		String instName = firstNonBlank(System.getProperty("inst.Name"), env.getProperty("inst.Name"));
		if (instName.isBlank()) {
			throw new IllegalStateException("inst.Name is required when ehCacheRmiReplication profile is active");
		}

		return "ehcache-" + instName + ".xml";
	}

	private String firstNonBlank(String... values) {
		for (String value : values) {
			if (value != null && !value.isBlank()) {
				return value;
			}
		}
		return "";
	}

	// Avoid javax.cache.Caching provider discovery because ServiceLoader touches Ignite first on Java 17.
	private CachingProvider loadEhcacheCachingProvider(ClassLoader classLoader) {
		try {
			Class<?> providerClass = classLoader.loadClass(EHCACHE_CACHING_PROVIDER);
			return CachingProvider.class.cast(providerClass.getDeclaredConstructor().newInstance());
		} catch (ReflectiveOperationException | LinkageError ex) {
			throw new IllegalStateException("Failed to initialize JCache provider: " + EHCACHE_CACHING_PROVIDER, ex);
		}
	}
}
