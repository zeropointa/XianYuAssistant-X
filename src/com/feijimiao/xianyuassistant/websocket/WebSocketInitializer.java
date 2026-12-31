/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feijimiao.xianyuassistant.config.BrowserFingerprintProvider;
import com.feijimiao.xianyuassistant.utils.AccountDisplayNameUtils;
import com.feijimiao.xianyuassistant.utils.XianyuDeviceUtils;
import com.feijimiao.xianyuassistant.websocket.XianyuWebSocketClient;
import java.util.HashMap;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WebSocketInitializer {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(WebSocketInitializer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private AccountDisplayNameUtils displayNameUtils;

    private String generateMid() {
        return XianyuDeviceUtils.generateMid();
    }

    private String getDisplayName(String accountId) {
        return this.displayNameUtils.getDisplayName(accountId);
    }

    private String logPrefix(String accountId) {
        return "\u3010" + this.getDisplayName(accountId) + "\u3011";
    }

    public void sendRegistrationMessage(XianyuWebSocketClient client, String token, String deviceId, String accountId) {
        try {
            HashMap<String, Object> message = new HashMap<String, Object>();
            message.put("lwp", "/reg");
            HashMap<String, Object> headers = new HashMap<String, Object>();
            headers.put("cache-header", "app-key token ua wv");
            headers.put("app-key", "444e9908a51d1cb236a27862abc769c9");
            headers.put("token", token);
            headers.put("ua", BrowserFingerprintProvider.userAgent() + " DingTalk(2.1.5) OS(Windows/10) Browser(Chrome/133.0.0.0) DingWeb/2.1.5 IMPaaS DingWeb/2.1.5");
            headers.put("dt", "j");
            headers.put("wv", "im:3,au:3,sy:6");
            headers.put("sync", "0,0;0;0;");
            headers.put("did", deviceId);
            headers.put("mid", this.generateMid());
            message.put("headers", headers);
            String jsonMessage = this.objectMapper.writeValueAsString(message);
            client.send(jsonMessage);
            log.info("{}\u5df2\u53d1\u9001\u6ce8\u518c\u6d88\u606f", (Object)this.logPrefix(accountId));
            log.info("{}\u6ce8\u518c\u6d88\u606f\u5185\u5bb9: {}", (Object)this.logPrefix(accountId), (Object)jsonMessage);
        }
        catch (Exception e) {
            log.error("{}\u53d1\u9001\u6ce8\u518c\u6d88\u606f\u5931\u8d25", (Object)this.logPrefix(accountId), (Object)e);
        }
    }

    public void sendSyncStatusMessage(XianyuWebSocketClient client, String accountId) {
        try {
            long currentTime = System.currentTimeMillis();
            HashMap<String, Object> message = new HashMap<String, Object>();
            message.put("lwp", "/r/SyncStatus/ackDiff");
            HashMap<String, String> headers = new HashMap<String, String>();
            headers.put("mid", this.generateMid());
            message.put("headers", headers);
            HashMap<String, Object> bodyItem = new HashMap<String, Object>();
            bodyItem.put("pipeline", "sync");
            bodyItem.put("tooLong2Tag", "PNM,1");
            bodyItem.put("channel", "sync");
            bodyItem.put("topic", "sync");
            bodyItem.put("highPts", 0);
            bodyItem.put("pts", currentTime * 1000L);
            bodyItem.put("seq", 0);
            bodyItem.put("timestamp", currentTime);
            message.put("body", new Object[]{bodyItem});
            String jsonMessage = this.objectMapper.writeValueAsString(message);
            client.send(jsonMessage);
            log.info("{}\u5df2\u53d1\u9001\u540c\u6b65\u72b6\u6001\u6d88\u606f", (Object)this.logPrefix(accountId));
            log.info("{}\u540c\u6b65\u72b6\u6001\u6d88\u606f\u5185\u5bb9: {}", (Object)this.logPrefix(accountId), (Object)jsonMessage);
            log.info("{}pts\u8bbe\u7f6e\u4e3a{} (currentTime * 1000)", (Object)this.logPrefix(accountId), (Object)(currentTime * 1000L));
        }
        catch (Exception e) {
            log.error("{}\u53d1\u9001\u540c\u6b65\u72b6\u6001\u6d88\u606f\u5931\u8d25", (Object)this.logPrefix(accountId), (Object)e);
        }
    }

    public void initialize(XianyuWebSocketClient client, String token, String deviceId, String accountId) {
        log.info("{}\u5f00\u59cbWebSocket\u521d\u59cb\u5316\u6d41\u7a0b...", (Object)this.logPrefix(accountId));
        log.info("{}\u8bbe\u5907ID: {}", (Object)this.logPrefix(accountId), (Object)deviceId);
        log.info("{}Token\u957f\u5ea6: {}", (Object)this.logPrefix(accountId), (Object)(token != null ? token.length() : 0));
        this.sendRegistrationMessage(client, token, deviceId, accountId);
        try {
            Thread.sleep(1000L);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.sendSyncStatusMessage(client, accountId);
        log.info("{}WebSocket\u521d\u59cb\u5316\u6d41\u7a0b\u5b8c\u6210", (Object)this.logPrefix(accountId));
    }
}

