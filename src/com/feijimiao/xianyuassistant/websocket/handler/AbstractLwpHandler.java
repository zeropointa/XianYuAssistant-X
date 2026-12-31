/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 */
package com.feijimiao.xianyuassistant.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class AbstractLwpHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AbstractLwpHandler.class);
    protected final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    protected AccountDisplayNameUtils displayNameUtils;

    public abstract String getLwpPath();

    protected String getDisplayName(String accountId) {
        return this.displayNameUtils.getDisplayName(accountId);
    }

    protected String logPrefix(String accountId) {
        return "\u3010" + this.getDisplayName(accountId) + "\u3011";
    }

    public final void handle(String accountId, Map<String, Object> messageData) {
        try {
            if (!this.preHandle(accountId, messageData)) {
                log.debug("\u3010\u8d26\u53f7{}\u3011\u524d\u7f6e\u5904\u7406\u5931\u8d25\uff0c\u8df3\u8fc7\u6d88\u606f\u5904\u7406: lwp={}", (Object)accountId, (Object)this.getLwpPath());
                return;
            }
            Object params = this.parseParams(accountId, messageData);
            if (params == null) {
                log.warn("\u3010\u8d26\u53f7{}\u3011\u89e3\u6790\u53c2\u6570\u5931\u8d25: lwp={}", (Object)accountId, (Object)this.getLwpPath());
                return;
            }
            Object result = this.doHandle(accountId, params, messageData);
            this.postHandle(accountId, result, messageData);
        }
        catch (Exception e) {
            this.handleException(accountId, messageData, e);
        }
    }

    protected boolean preHandle(String accountId, Map<String, Object> messageData) {
        log.debug("{}\u5f00\u59cb\u5904\u7406\u6d88\u606f: lwp={}", (Object)this.logPrefix(accountId), (Object)this.getLwpPath());
        return true;
    }

    protected abstract Object parseParams(String var1, Map<String, Object> var2);

    protected abstract Object doHandle(String var1, Object var2, Map<String, Object> var3);

    protected void postHandle(String accountId, Object result, Map<String, Object> messageData) {
        log.debug("{}\u6d88\u606f\u5904\u7406\u5b8c\u6210: lwp={}", (Object)this.logPrefix(accountId), (Object)this.getLwpPath());
    }

    protected void handleException(String accountId, Map<String, Object> messageData, Exception e) {
        log.error("{}\u5904\u7406\u6d88\u606f\u5f02\u5e38: lwp={}", new Object[]{this.logPrefix(accountId), this.getLwpPath(), e});
    }

    protected String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    protected Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number)value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        }
        catch (Exception e) {
            return null;
        }
    }

    protected Long getLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number)value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        }
        catch (Exception e) {
            return null;
        }
    }

    protected Map<String, Object> getMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Map) {
            return (Map)value;
        }
        return null;
    }

    protected List<Object> getList(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof List) {
            return (List)value;
        }
        return null;
    }
}

