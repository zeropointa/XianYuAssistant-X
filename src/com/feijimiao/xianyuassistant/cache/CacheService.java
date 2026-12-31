/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.cache;

import java.util.concurrent.TimeUnit;

public interface CacheService {
    public void put(String var1, Object var2);

    public void put(String var1, Object var2, long var3, TimeUnit var5);

    public <T> T get(String var1, Class<T> var2);

    public Object get(String var1);

    public void remove(String var1);

    public boolean containsKey(String var1);

    public long increment(String var1);

    public void expire(String var1, long var2, TimeUnit var4);

    public long getExpire(String var1);
}

