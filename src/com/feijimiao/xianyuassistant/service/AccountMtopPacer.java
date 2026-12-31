/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AccountMtopPacer {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AccountMtopPacer.class);
    private static final long IDLE_EXPIRY_MS = TimeUnit.MINUTES.toMillis(10L);
    private static final long SLOW_WAIT_MS = TimeUnit.SECONDS.toMillis(10L);
    private final ConcurrentHashMap<String, AccountSchedule> schedules = new ConcurrentHashMap();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public long acquireSlotAndWait(String accountKey, PacingTier tier) {
        if (accountKey == null || accountKey.isBlank() || tier == null) {
            throw new IllegalArgumentException("\u8d26\u53f7\u6807\u8bc6\u548c\u8282\u6d41\u6863\u4f4d\u4e0d\u80fd\u4e3a\u7a7a");
        }
        AccountSchedule schedule = this.schedules.compute(accountKey, (ignored, current) -> {
            AccountSchedule value = current == null ? new AccountSchedule() : current;
            value.users.incrementAndGet();
            return value;
        });
        try {
            long waitMs;
            long now;
            schedule.lock.lock();
            try {
                now = System.currentTimeMillis();
                long slot = Math.max(now, schedule.nextSlotMs);
                waitMs = slot - now;
                long jitter = ThreadLocalRandom.current().nextLong(tier.jitterMs + 1L);
                schedule.nextSlotMs = slot + tier.intervalMs + jitter;
                schedule.lastAccessMs = now;
            }
            finally {
                schedule.lock.unlock();
            }
            if (waitMs > SLOW_WAIT_MS) {
                log.warn("\u8d26\u53f7\u8282\u62cd\u5668\u6392\u961f\u8f83\u4e45: accountKey={}, waitMs={}, tier={}", new Object[]{accountKey, waitMs, tier});
            }
            if (waitMs > 0L) {
                Thread.sleep(waitMs);
            }
            now = waitMs;
            return now;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("\u8d26\u53f7\u8282\u62cd\u5668\u7b49\u5f85\u88ab\u4e2d\u65ad", e);
        }
        finally {
            schedule.lastAccessMs = System.currentTimeMillis();
            schedule.users.decrementAndGet();
        }
    }

    @Scheduled(fixedDelay=60000L, initialDelay=60000L)
    public void cleanIdleAccounts() {
        long cutoff = System.currentTimeMillis() - IDLE_EXPIRY_MS;
        this.schedules.forEach((key, schedule) -> this.schedules.computeIfPresent((String)key, (ignored, current) -> {
            if (current == schedule && current.users.get() == 0 && current.lock.tryLock()) {
                try {
                    if (current.users.get() == 0 && current.lastAccessMs < cutoff) {
                        AccountSchedule accountSchedule = null;
                        return accountSchedule;
                    }
                }
                finally {
                    current.lock.unlock();
                }
            }
            return current;
        }));
    }

    private static final class AccountSchedule {
        private final ReentrantLock lock = new ReentrantLock();
        private final AtomicInteger users = new AtomicInteger();
        private long nextSlotMs;
        private volatile long lastAccessMs;

        private AccountSchedule() {
        }
    }

    public static enum PacingTier {
        INTERACTIVE(2000L, 1000L),
        BACKGROUND(5000L, 1000L),
        WS_SEND(600L, 400L);

        private final long intervalMs;
        private final long jitterMs;

        private PacingTier(long intervalMs, long jitterMs) {
            this.intervalMs = intervalMs;
            this.jitterMs = jitterMs;
        }
    }
}

