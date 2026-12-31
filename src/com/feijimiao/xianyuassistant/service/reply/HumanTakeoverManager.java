/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.annotation.PostConstruct
 *  jakarta.annotation.PreDestroy
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.service.reply;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class HumanTakeoverManager {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(HumanTakeoverManager.class);
    private static final int DEFAULT_MINUTES = 10;
    private final ConcurrentHashMap<String, Long> takeoverMap = new ConcurrentHashMap();
    private ScheduledExecutorService cleanupScheduler;

    @PostConstruct
    public void init() {
        this.cleanupScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "human-takeover-cleanup");
            t.setDaemon(true);
            return t;
        });
        this.cleanupScheduler.scheduleAtFixedRate(this::cleanup, 1L, 1L, TimeUnit.MINUTES);
        log.info("\u4eba\u5de5\u63a5\u7ba1\u7ba1\u7406\u5668\u521d\u59cb\u5316\u5b8c\u6210");
    }

    @PreDestroy
    public void destroy() {
        this.takeoverMap.clear();
        if (this.cleanupScheduler != null) {
            this.cleanupScheduler.shutdown();
        }
    }

    public void takeover(Long accountId, String sId, int minutes) {
        String key = this.buildKey(accountId, sId);
        long now = System.currentTimeMillis();
        long expireTime = now + (long)(minutes * 60) * 1000L;
        this.takeoverMap.put(key, expireTime);
        log.info("\u3010\u8d26\u53f7{}\u3011\u4eba\u5de5\u63a5\u7ba1\u4f1a\u8bdd: sId={}, minutes={}, now={}, expireTime={}, duration={}ms", new Object[]{accountId, sId, minutes, now, expireTime, expireTime - now});
    }

    public void takeover(Long accountId, String sId) {
        this.takeover(accountId, sId, 10);
    }

    public boolean isTakenOver(Long accountId, String sId) {
        String key = this.buildKey(accountId, sId);
        Long expireTime = this.takeoverMap.get(key);
        long now = System.currentTimeMillis();
        log.debug("\u3010\u8d26\u53f7{}\u3011\u68c0\u67e5\u4eba\u5de5\u63a5\u7ba1\u72b6\u6001: sId={}, expireTime={}, now={}, isTakenOver={}", new Object[]{accountId, sId, expireTime, now, expireTime != null && now <= expireTime});
        if (expireTime == null) {
            return false;
        }
        if (now > expireTime) {
            this.takeoverMap.remove(key, expireTime);
            log.info("\u3010\u8d26\u53f7{}\u3011\u4eba\u5de5\u63a5\u7ba1\u5df2\u8fc7\u671f\uff0c\u81ea\u52a8\u6062\u590dAI\u56de\u590d: sId={}", (Object)accountId, (Object)sId);
            return false;
        }
        return true;
    }

    public int getActiveCount() {
        return (int)this.takeoverMap.entrySet().stream().filter(e -> (Long)e.getValue() > System.currentTimeMillis()).count();
    }

    private void cleanup() {
        try {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<String, Long>> it = this.takeoverMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Long> entry = it.next();
                if (entry.getValue() > now) continue;
                it.remove();
            }
        }
        catch (Exception e) {
            log.warn("\u6e05\u7406\u8fc7\u671f\u63a5\u7ba1\u6807\u8bb0\u5931\u8d25: {}", (Object)e.getMessage());
        }
    }

    private String buildKey(Long accountId, String sId) {
        return accountId + "_" + sId;
    }
}

