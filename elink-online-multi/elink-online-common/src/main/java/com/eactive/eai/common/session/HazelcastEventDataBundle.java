package com.eactive.eai.common.session;

import com.hazelcast.core.EntryEvent;

/**
 * Hazelcast EntryEvent 데이터 래퍼 클래스
 */
public class HazelcastEventDataBundle {
    private final EntryEvent<String, Object> event;
    private final String key;
    private final Object oldValue;
    private final Object newValue;
    private final String mapName;

    public HazelcastEventDataBundle(EntryEvent<String, Object> event) {
        this.event = event;
        this.key = event.getKey();
        this.oldValue = event.getOldValue();
        this.newValue = event.getValue();
        this.mapName = event.getName();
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

    public String getMapName() {
        return mapName;
    }

    public SessionVO getSessionVO() {
        Object value = newValue != null ? newValue : oldValue;
        if (value instanceof SessionVO) {
            return (SessionVO) value;
        }
        return null;
    }

    public EntryEvent<String, Object> getEvent() {
        return event;
    }

    @Override
    public String toString() {
        return "HazelcastEventDataBundle{" +
                "mapName='" + mapName + '\'' +
                ", key='" + key + '\'' +
                ", oldValue=" + oldValue +
                ", newValue=" + newValue +
                '}';
    }
}
