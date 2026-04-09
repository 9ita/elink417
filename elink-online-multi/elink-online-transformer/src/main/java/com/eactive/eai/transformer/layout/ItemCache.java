package com.eactive.eai.transformer.layout;

import java.time.Duration;

import com.eactive.eai.transformer.util.Logger;

import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;

// unused
public class ItemCache {
    private static Logger logger = Logger.getLogger("transformer");

    private static final CacheManager CACHE_MANAGER = CacheManagerBuilder.newCacheManagerBuilder().build(true);

    static Cache<String, String> cache = null;
    
    static {
        try {
            Cache<String, String> oldCache = CACHE_MANAGER.getCache("item", String.class, String.class);
            if (oldCache != null) {
                CACHE_MANAGER.removeCache("item");
            }

            cache = CACHE_MANAGER.createCache(
                    "item",
                    CacheConfigurationBuilder.newCacheConfigurationBuilder(
                                    String.class,
                                    String.class,
                                    ResourcePoolsBuilder.heap(1000))
                            .withExpiry(ExpiryPolicyBuilder.timeToIdleExpiration(Duration.ofSeconds(60))));
        } catch(Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
    
    private ItemCache() {
    	
    }
    
    public static String get(String key) {
        try {
            return cache.get(key);
        } catch(Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        }
    }
    
    public static void put(String key, String value) {
    	cache.put(key, value);
    }
}    

