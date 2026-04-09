package com.eactive.eai.common.session;

import org.apache.ignite.events.CacheEvent;
import org.apache.ignite.events.EventType;
import org.apache.ignite.internal.binary.BinaryObjectImpl;

import javax.cache.event.CacheEntryEvent;

public class IgniteEventDataBundle {
    private String cacheName;
    private int eventType;
    private String key;
    private Object oldValue;
    private Object newValue;
    private SessionVO sessionVO;

    public IgniteEventDataBundle(CacheEvent event) {
        cacheName = event.cacheName();
        eventType = event.type();
        key = event.key();
        oldValue = event.oldValue();
        newValue = event.newValue();
        if (oldValue instanceof SessionVO) {
            sessionVO = (SessionVO) oldValue;
        }
        else if (oldValue instanceof BinaryObjectImpl) {
            BinaryObjectImpl b = (BinaryObjectImpl) oldValue;
            Object obj = b.deserialize();
            if (obj instanceof SessionVO){
                sessionVO = (SessionVO) obj;
            }
        }
    }

    public <K extends String, V> IgniteEventDataBundle(CacheEntryEvent<K , V> event) {
        cacheName = event.getSource().getName();
        switch (event.getEventType()) {
            case CREATED:
            case UPDATED:
                this.eventType = EventType.EVT_CACHE_OBJECT_PUT;
                break;
            case REMOVED:
                this.eventType = EventType.EVT_CACHE_OBJECT_REMOVED;
                break;
            case EXPIRED:
                this.eventType = EventType.EVT_CACHE_OBJECT_EXPIRED;
                break;
        }
        key = event.getKey();
        oldValue = event.getOldValue();
        newValue = event.getValue();
        if (oldValue instanceof SessionVO) {
            sessionVO = (SessionVO) oldValue;
        } else if (oldValue instanceof BinaryObjectImpl) {
            BinaryObjectImpl b = (BinaryObjectImpl) oldValue;
            sessionVO = (SessionVO) b.deserialize();
        }
    }

    public String getCacheName() {
        return cacheName;
    }

    public String getCacheNamePrefixRemoved() {
        if (this.cacheName.startsWith(SessionManagerForIgniteClient.CACHE_GROUP_PREFIX)) {
            return cacheName.replaceAll("^" + SessionManagerForIgniteClient.CACHE_GROUP_PREFIX, "");
        } else {
            return cacheName;
        }
    }

    public int getEventType() {
        return eventType;
    }

    public String getKey() {
        return key;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }

    public SessionVO getSessionVO() {
        return sessionVO;
    }
}
