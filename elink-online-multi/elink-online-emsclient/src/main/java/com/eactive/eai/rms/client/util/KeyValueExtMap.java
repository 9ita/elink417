package com.eactive.eai.rms.client.util;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class KeyValueExtMap<K, V, E> {
    private final HashMap<K,V> keyMap = new HashMap<K,V>();
    private final HashMap<V,K> valueMap = new HashMap<V,K>();
    private final HashMap<K,E> extMap = new HashMap<K,E>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void put(K key, V value, E ext) {
        lock.writeLock().lock();
        try {
            keyMap.put(key,value);
            valueMap.put(value,key);
            extMap.put(key,ext);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public V getByKey(K key) {
        lock.readLock().lock();
        try {
            return keyMap.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    public K getByValue(V value) {
        lock.readLock().lock();
        try {
            return valueMap.get(value);
        } finally {
            lock.readLock().unlock();
        }
    }
    public E getExt(K key){
        lock.readLock().lock();
        try {
            return extMap.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }
    public Set<K> keySet(){
        lock.readLock().lock();
        try {
            return keyMap.keySet();
        } finally {
            lock.readLock().unlock();
        }
    }
    public Set<V> valueSet(){
        lock.readLock().lock();
        try {
            return valueMap.keySet();
        } finally {
            lock.readLock().unlock();
        }
    }
    public void clear(){
        lock.writeLock().lock();
        try {
            keyMap.clear();
            valueMap.clear();
            extMap.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }
    public void removeByKey(K key){
        lock.writeLock().lock();
        try {
            V value = keyMap.get(key);
            keyMap.remove(key);
            valueMap.remove(value);
            extMap.remove(key);
        } finally {
            lock.writeLock().unlock();
        }
    }
    public void removeByValue(V value){
        lock.writeLock().lock();
        try {
            K key = valueMap.get(value);
            valueMap.remove(value);
            keyMap.remove(key);
            extMap.remove(key);
        } finally {
            lock.writeLock().unlock();
        }
    }
    public static void main(String[] args) {
    }
}

