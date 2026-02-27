package com.eactive.eai.common.session;

import org.apache.ignite.events.CacheEvent;
import org.apache.ignite.lang.IgnitePredicate;

import com.eactive.eai.common.util.Logger;

public class IgniteCacheStopEvent implements IgnitePredicate<CacheEvent> {
	private static final long serialVersionUID = 1L;
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private SessionManagerForIgnite igniteManager;
	public IgniteCacheStopEvent(SessionManagerForIgnite manager) {
		this.igniteManager = manager;
	}
	
	@Override
	public boolean apply(CacheEvent event) {
		if (logger.isDebug()) {
			logger.debug("IgniteCacheStopEvent] local event<"+ event.name() +"> [name= " + event.cacheName());
		}		
		try {
			igniteManager.getOrCreateCache(event.cacheName());
		}		
		catch(Exception e) {
			logger.error("Cache start error - " + event.cacheName(), e);
		}
		return true; // Continue listening.
	}
}
