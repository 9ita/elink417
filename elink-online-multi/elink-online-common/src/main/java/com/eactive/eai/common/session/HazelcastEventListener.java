package com.eactive.eai.common.session;

import com.eactive.eai.common.util.Logger;
import com.hazelcast.core.EntryEvent;
import com.hazelcast.core.EntryListener;
import com.hazelcast.map.MapEvent;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Hazelcast EntryListener 기본 구현
 */
public class HazelcastEventListener implements EntryListener<String, Object> {
    private static final long serialVersionUID = 1L;
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    protected static final ExecutorService executor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>());

    @Override
    public void entryAdded(EntryEvent<String, Object> event) {}

    @Override
    public void entryRemoved(EntryEvent<String, Object> event) {}

    @Override
    public void entryUpdated(EntryEvent<String, Object> event) {}

    @Override
    public void entryEvicted(EntryEvent<String, Object> event) {}

    @Override
    public void entryExpired(EntryEvent<String, Object> event) {}

    @Override
    public void mapEvicted(MapEvent event) {}

    @Override
    public void mapCleared(MapEvent event) {}

    public void shutdown() {
        executor.shutdown();
    }
}
