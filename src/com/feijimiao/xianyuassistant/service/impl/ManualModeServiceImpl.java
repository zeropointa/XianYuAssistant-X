/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 */
package com.feijimiao.xianyuassistant.service.impl;

import com.feijimiao.xianyuassistant.config.WebSocketConfig;
import com.feijimiao.xianyuassistant.service.ManualModeService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ManualModeServiceImpl
implements ManualModeService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ManualModeServiceImpl.class);
    private static final long LEGACY_ACCOUNT_ID = 0L;
    @Autowired
    private WebSocketConfig config;
    private final Map<String, Long> manualModeConversations = new ConcurrentHashMap<String, Long>();

    @Override
    public boolean isManualMode(String chatId) {
        return this.isManualMode(0L, chatId);
    }

    @Override
    public boolean isManualMode(Long accountId, String chatId) {
        String key = this.key(accountId, chatId);
        if (key == null) {
            return false;
        }
        Long timestamp = this.manualModeConversations.get(key);
        if (timestamp == null) {
            return false;
        }
        long currentTime = System.currentTimeMillis() / 1000L;
        long timeout = this.config.getManualModeTimeout();
        if (currentTime - timestamp > timeout) {
            this.manualModeConversations.remove(key, timestamp);
            log.info("\u4eba\u5de5\u63a5\u7ba1\u6a21\u5f0f\u8d85\u65f6\u9000\u51fa: accountId={}, chatId={}", (Object)accountId, (Object)chatId);
            return false;
        }
        return true;
    }

    @Override
    public String toggleManualMode(String chatId) {
        return this.toggleManualMode(0L, chatId);
    }

    @Override
    public String toggleManualMode(Long accountId, String chatId) {
        if (this.isManualMode(accountId, chatId)) {
            this.exitManualMode(accountId, chatId);
            return "auto";
        }
        this.enterManualMode(accountId, chatId);
        return "manual";
    }

    @Override
    public void enterManualMode(String chatId) {
        this.enterManualMode(0L, chatId);
    }

    @Override
    public void enterManualMode(Long accountId, String chatId) {
        String key = this.key(accountId, chatId);
        if (key == null) {
            return;
        }
        long currentTime = System.currentTimeMillis() / 1000L;
        this.manualModeConversations.put(key, currentTime);
        log.info("\u2705 \u8fdb\u5165\u4eba\u5de5\u63a5\u7ba1\u6a21\u5f0f: accountId={}, chatId={}", (Object)accountId, (Object)chatId);
    }

    @Override
    public void exitManualMode(String chatId) {
        this.exitManualMode(0L, chatId);
    }

    @Override
    public void exitManualMode(Long accountId, String chatId) {
        String key = this.key(accountId, chatId);
        if (key != null) {
            this.manualModeConversations.remove(key);
            log.info("\u2705 \u9000\u51fa\u4eba\u5de5\u63a5\u7ba1\u6a21\u5f0f: accountId={}, chatId={}", (Object)accountId, (Object)chatId);
        }
    }

    @Override
    public Map<String, Long> getAllManualModeConversations() {
        return new ConcurrentHashMap<String, Long>(this.manualModeConversations);
    }

    @Override
    public int cleanupExpiredManualModes() {
        int count = 0;
        long currentTime = System.currentTimeMillis() / 1000L;
        long timeout = this.config.getManualModeTimeout();
        for (Map.Entry<String, Long> entry : this.manualModeConversations.entrySet()) {
            if (currentTime - entry.getValue() <= timeout || !this.manualModeConversations.remove(entry.getKey(), entry.getValue())) continue;
            ++count;
        }
        if (count > 0) {
            log.info("\u6e05\u7406\u8d85\u65f6\u4eba\u5de5\u63a5\u7ba1\u6a21\u5f0f\u4f1a\u8bdd: {}\u4e2a", (Object)count);
        }
        return count;
    }

    @Scheduled(fixedRate=300000L)
    public void scheduledCleanup() {
        this.cleanupExpiredManualModes();
    }

    private String key(Long accountId, String chatId) {
        if (accountId == null || accountId < 0L || chatId == null || chatId.isBlank()) {
            return null;
        }
        return accountId + ":" + chatId;
    }
}

