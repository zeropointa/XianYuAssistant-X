/*
 * Decompiled with CFR 0.152.
 */
package com.feijimiao.xianyuassistant.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public final class OrderDeliveryLockRegistry {
    private static final ConcurrentHashMap<String, LockRef> LOCKS = new ConcurrentHashMap();

    private OrderDeliveryLockRegistry() {
    }

    public static LockLease acquire(Long accountId, String orderId) {
        if (accountId == null || orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("accountId \u548c orderId \u4e0d\u80fd\u4e3a\u7a7a");
        }
        String key = accountId + ":" + orderId;
        LockRef ref = LOCKS.compute(key, (ignored, current) -> {
            LockRef value = current == null ? new LockRef() : current;
            value.references.incrementAndGet();
            return value;
        });
        ref.lock.lock();
        return new LockLease(key, ref);
    }

    private static final class LockRef {
        private final ReentrantLock lock = new ReentrantLock();
        private final AtomicInteger references = new AtomicInteger();

        private LockRef() {
        }
    }

    public static final class LockLease
    implements AutoCloseable {
        private final String key;
        private final LockRef ref;
        private boolean closed;

        private LockLease(String key, LockRef ref) {
            this.key = key;
            this.ref = ref;
        }

        @Override
        public void close() {
            if (this.closed) {
                return;
            }
            this.closed = true;
            this.ref.lock.unlock();
            LOCKS.computeIfPresent(this.key, (ignored, current) -> {
                if (current != this.ref) {
                    return current;
                }
                return this.ref.references.decrementAndGet() == 0 ? null : this.ref;
            });
        }
    }
}

