package com.eactive.eai.common.session;

import com.eactive.eai.common.util.Logger;
import org.apache.ignite.events.CacheEvent;
import org.apache.ignite.lang.IgnitePredicate;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class IgniteEvent implements IgnitePredicate<CacheEvent> {
	private static final long serialVersionUID = 1L;
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	protected static final ExecutorService executor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
			new LinkedBlockingQueue<Runnable>());

	@Override
	public boolean apply(CacheEvent cacheEvent) {
		return false;
	}

	public void shutdown() {
		if(executor != null) {
			executor.shutdown();
		}
	}
}