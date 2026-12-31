/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.cache;

import com.feijimiao.xianyuassistant.cache.CacheService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LocalMapCacheServiceImpl
implements CacheService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(LocalMapCacheServiceImpl.class);
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap();

    @Override
    public void put(String key, Object value) {
        this.cache.put(key, new CacheEntry(value, -1L));
    }

    @Override
    public void put(String key, Object value, long timeout, TimeUnit unit) {
        long expireAt = System.currentTimeMillis() + unit.toMillis(timeout);
        this.cache.put(key, new CacheEntry(value, expireAt));
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        Object value = this.get(key);
        if (value == null) {
            return null;
        }
        return (T)value;
    }

    @Override
    public Object get(String key) {
        CacheEntry entry = this.cache.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            this.cache.remove(key);
            return null;
        }
        return entry.getValue();
    }

    @Override
    public void remove(String key) {
        this.cache.remove(key);
    }

    @Override
    public boolean containsKey(String key) {
        CacheEntry entry = this.cache.get(key);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            this.cache.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public long increment(String key) {
        CacheEntry entry = this.cache.get(key);
        if (entry == null || entry.isExpired()) {
            AtomicLong counter = new AtomicLong(1L);
            this.cache.put(key, new CacheEntry(counter, -1L));
            return 1L;
        }
        Object value = entry.getValue();
        if (value instanceof AtomicLong) {
            return ((AtomicLong)value).incrementAndGet();
        }
        AtomicLong counter = new AtomicLong(1L);
        this.cache.put(key, new CacheEntry(counter, -1L));
        return 1L;
    }

    @Override
    public void expire(String key, long timeout, TimeUnit unit) {
        CacheEntry entry = this.cache.get(key);
        if (entry != null) {
            long expireAt = System.currentTimeMillis() + unit.toMillis(timeout);
            this.cache.put(key, new CacheEntry(entry.getValue(), expireAt));
        }
    }

    @Override
    public long getExpire(String key) {
        CacheEntry entry = this.cache.get(key);
        if (entry == null) {
            return -2L;
        }
        if (entry.getExpireAt() == -1L) {
            return -1L;
        }
        long remaining = entry.getExpireAt() - System.currentTimeMillis();
        if (remaining <= 0L) {
            this.cache.remove(key);
            return -2L;
        }
        return remaining;
    }

    private static class CacheEntry {
        private final Object value;
        private final long expireAt;

        CacheEntry(Object value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        Object getValue() {
            return this.value;
        }

        long getExpireAt() {
            return this.expireAt;
        }

        boolean isExpired() {
            return this.expireAt != -1L && System.currentTimeMillis() > this.expireAt;
        }
    }
}

